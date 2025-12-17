package com.torocus23.im.activitys;

import android.widget.TextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.torocus23.R;
import com.torocus23.base.BaseActivity;
import com.torocus23.im.GlobalVariable;
import com.torocus23.im.adapter.GroupListAdapter;
import com.torocus23.im.event.GroupListEvent;
import com.torocus23.im.model.GroupBean;
import com.torocus23.model.BaseInfo;
import com.torocus23.network.ApiService;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import com.torocus23.databinding.ActivityGroupListBinding;
import java.util.List;

/**
 * 群列表
 */
public class GroupListActivity extends BaseActivity {
    private ActivityGroupListBinding binding;
    private GroupListAdapter adapter;
    
    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }
    
    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivityGroupListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
    }

    @Override
    public void initData() {
        setStatusBar(STATUSBAR_COLOR);
        EventBus.getDefault().register(this);
        binding.titleLayout.title.setText(getResources().getString(R.string.group));
        binding.rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new GroupListAdapter(this);
        binding.rv.setAdapter(adapter);
        setupClickListeners();
        getGroupList();
    }

    /**
     * 获取群列表
     */
    private void getGroupList(){
        showLoading(getResources().getString(R.string.loading));
        ApiService mApiService = RetrofitManager.getApiService();
        mApiService.getGroupList(ShareUtils.getString(this,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<List<GroupBean>>(this) {
                    @Override
                    public void onSuccess(BaseInfo<List<GroupBean>> baseInfo) {
                        if(baseInfo.getData() != null && baseInfo.getData().size() >0){
                            adapter.addData(baseInfo.getData());
                            GlobalVariable.groupBean.clear();
                            GlobalVariable.groupBean.addAll(baseInfo.getData());
                        }
                        hideLoading();
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if(401 == code ){
                            LogoutUtils.logout(GroupListActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });

    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void refresh(GroupListEvent event){
        if(event != null){
            getGroupList();
        }
    }

    private void setupClickListeners() {
        binding.titleLayout.back.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            finish();
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        EventBus.getDefault().unregister(this);
    }
}
