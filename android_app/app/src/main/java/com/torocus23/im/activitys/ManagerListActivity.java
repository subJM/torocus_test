package com.torocus23.im.activitys;

import android.content.Intent;
import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.torocus23.R;
import com.torocus23.base.BaseActivity;
import com.torocus23.im.adapter.ManagerAdapter;
import com.torocus23.im.model.GroupDetailsBean;
import com.torocus23.model.BaseInfo;
import com.torocus23.network.ApiService;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;
import com.torocus23.databinding.ActivityManagerListBinding;
import java.util.ArrayList;
import java.util.List;

/**
 * 群管理员
 */
public class ManagerListActivity extends BaseActivity {
    private ActivityManagerListBinding binding;
    private GroupDetailsBean groupDetailsBean;
    private String chatId;
    private List<GroupDetailsBean.MembersBean> mList = new ArrayList<>();
    private ManagerAdapter adapter;
    
    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }
    
    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivityManagerListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
    }

    @Override
    public void initData() {
        setStatusBar(STATUSBAR_COLOR);
        binding.titleLayout.title.setText(getResources().getString(R.string.group_manager));
        binding.titleLayout.titleRight.setText(getResources().getString(R.string.add));
        chatId = getIntent().getStringExtra("chatId");

        binding.rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ManagerAdapter(this);
        binding.rv.setAdapter(adapter);
        
        setupClickListeners();

        adapter.setonItemClickListener(new ManagerAdapter.onItemClickListener() {
            @Override
            public void onDeleteItem(GroupDetailsBean.MembersBean data, int position) {
                ArrayList<String> ids = new ArrayList<>();
                ids.add(data.getUid());
                setManager(ids,position);
            }
        });
    }
    
    private void setupClickListeners() {
        binding.titleLayout.back.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            finish();
        });
        
        binding.titleLayout.titleRight.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            Intent intent = new Intent(this,GroupPowerActivity.class);
            intent.putExtra("type","manager");
            intent.putExtra("groupDetailsBean",groupDetailsBean);
            startActivity(intent);
        });
    }

    /**
     * 获取群信息
     */
    private void getGroupInfo() {
        showLoading(getResources().getString(R.string.loading));
        ApiService apiService = RetrofitManager.getApiService();
        apiService.getGroupInfo(Long.parseLong(chatId), ShareUtils.getString(this, "sessionId", ""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<GroupDetailsBean>(this) {
                    @Override
                    public void onSuccess(BaseInfo<GroupDetailsBean> baseInfo) {
                        if (baseInfo.getData() != null) {
                            groupDetailsBean = baseInfo.getData();
                            for(GroupDetailsBean.MembersBean gm : groupDetailsBean.getMembers()){
                                if(gm.getManagerFlag() == 1 && !groupDetailsBean.getCreator().equals(gm.getUid())){
                                    mList.add(gm);
                                }
                            }
                            adapter.addData(mList);
                        }
                        hideLoading();
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if (code == 401) {
                            LogoutUtils.logout(ManagerListActivity.this);
                        } else {
                            showShortToast(errorMsg);
                        }
                    }
                });
    }

    /**
     * 设置和取消管理员
     * @param ids
     */
    private void setManager(ArrayList<String> ids,final int pos){
        showLoading(getResources().getString(R.string.requesting));
        RetrofitManager.getApiService().setManager(chatId,ids,0, ShareUtils.getString(this,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<Object>(this) {
                    @Override
                    public void onSuccess(BaseInfo<Object> baseInfo) {
                        hideLoading();
                        adapter.remove(pos);
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if(code == 401){
                            LogoutUtils.logout(ManagerListActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        getGroupInfo();
    }
}
