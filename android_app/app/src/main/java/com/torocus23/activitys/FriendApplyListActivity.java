package com.torocus23.activitys;

import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.torocus23.R;
import com.torocus23.adapter.ApplyAdapter;
import com.torocus23.base.BaseActivity;
import com.torocus23.event.ContactEvent;
import com.torocus23.model.ApplyBean;
import com.torocus23.model.BaseInfo;
import com.torocus23.network.ApiService;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;


import org.greenrobot.eventbus.EventBus;

import java.util.List;
import com.torocus23.databinding.ActivityFriendApplyListBinding;

/**
 * 好友申请列表
 */
public class FriendApplyListActivity extends BaseActivity {
    private ActivityFriendApplyListBinding binding;
    private ApplyAdapter adapter;
    
    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }
    
    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivityFriendApplyListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
    }

    @Override
    public void initData() {
        setStatusBar(STATUSBAR_COLOR);
        binding.rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ApplyAdapter(this);
        binding.rv.setAdapter(adapter);

        getApplyList();

        adapter.setonItemClickListener(new ApplyAdapter.onItemClickListener() {
            @Override
            public void onPassClick(View view, int position, ApplyBean applyBean) {
                processed(position,applyBean.getUid(),1);
            }
        });
        
        setupClickListeners();
    }
    
    private void setupClickListeners() {
        binding.titleLayout.back.setOnClickListener(v -> finish());
    }


    /**
     * 获取申请列表
     */
    private void getApplyList() {
        showLoading(getResources().getString(R.string.loading));
        ApiService mApiService = RetrofitManager.getApiService();
        mApiService.getApplyList(ShareUtils.getString(this,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<List<ApplyBean>>(this) {
                    @Override
                    public void onSuccess(BaseInfo<List<ApplyBean>> baseInfo) {
                        if(baseInfo.getData() != null && baseInfo.getData().size() >0){
                            adapter.addData(baseInfo.getData());

                        }
                        hideLoading();
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if(401 == code ){
                            LogoutUtils.logout(FriendApplyListActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });

    }
    private void processed(final int position,String fid,final Integer type){
        showLoading(getResources().getString(R.string.requesting));
        ApiService apiService = RetrofitManager.getApiService();
        apiService.addApply(fid,type, ShareUtils.getString(this,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<Object>(this) {
                    @Override
                    public void onSuccess(BaseInfo<Object> baseInfo) {
                        adapter.updateList(position,type);
                        EventBus.getDefault().post(new ContactEvent());
                        hideLoading();
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if(code == 401){
                            LogoutUtils.logout(mContext);
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });
    }
}
