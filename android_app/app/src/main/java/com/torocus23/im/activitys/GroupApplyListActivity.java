package com.torocus23.im.activitys;

import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.torocus23.R;
import com.torocus23.base.BaseActivity;
import com.torocus23.im.adapter.GroupApplyAdapter;
import com.torocus23.im.model.GroupApplyBean;
import com.torocus23.model.BaseInfo;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;
import com.torocus23.databinding.ActivityGroupApplyBinding;

import java.util.ArrayList;
import java.util.List;

/**
 * 群申请列表
 */
public class GroupApplyListActivity extends BaseActivity {
    private ActivityGroupApplyBinding binding;
    private GroupApplyAdapter adapter;
    private List<GroupApplyBean> applyList = new ArrayList<>();
    private LinearLayoutManager layoutManager;
    private int pageNo = 1,pageSize =20,totalCount;
    private String chatId;

    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }
    
    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivityGroupApplyBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
    }

    @Override
    public void initData() {
        setStatusBar(STATUSBAR_COLOR);
        binding.titleLayout.title.setText(getResources().getString(R.string.apply_list));

        chatId = getIntent().getStringExtra("chatId");

        layoutManager = new LinearLayoutManager(this);
        binding.rv.setLayoutManager(layoutManager);
        adapter = new GroupApplyAdapter(this);
        binding.rv.setAdapter(adapter);
        
        setupClickListeners();



        adapter.setonItemClickListener(new GroupApplyAdapter.onItemClickListener() {
            @Override
            public void onRefuseClick(View view, int position, GroupApplyBean.ListBean applyBean) {
                processed(applyBean,2,position);
            }

            @Override
            public void onPassClick(View view, int position, GroupApplyBean.ListBean applyBean) {
                processed(applyBean,1,position);
            }
        });


        binding.refreshLayout.setColorSchemeResources(R.color.colorPrimary);

        binding.refreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                adapter.clearData();
                getData();
            }
        });
        binding.rv.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
            }

            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                int lastVisibleItemPosition = layoutManager.findLastVisibleItemPosition();
                if (lastVisibleItemPosition + 1 == adapter.getItemCount()) {
                    Log.d("test", "loading executed");

                    boolean isRefreshing = binding.refreshLayout.isRefreshing();
                    if (isRefreshing && totalCount % pageSize == 0) {
                        pageNo ++;
                        getData();
                        return;
                    }
                }
            }
        });

        getData();
    }

    private void getData(){
        RetrofitManager.getApiService().getGroupApply(chatId,pageNo,pageSize, ShareUtils.getString(this,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<GroupApplyBean>(this) {
                    @Override
                    public void onSuccess(BaseInfo<GroupApplyBean> baseInfo) {
                        binding.refreshLayout.setRefreshing(false);
                        if(baseInfo.getData() != null){
                            totalCount = baseInfo.getData().getTotal();
                            adapter.addData(baseInfo.getData().getList());
                        }
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        if(code == 401){
                            LogoutUtils.logout(GroupApplyListActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }

                    }
                });
    }
    
    private void setupClickListeners() {
        binding.titleLayout.back.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            finish();
        });
    }


    /**
     * 处理通过还是拒绝
     */
    private void processed(GroupApplyBean.ListBean ga,int status,final int position){
        showLoading(getResources().getString(R.string.requesting));
        RetrofitManager.getApiService().dealWith(ga.getGroupId(),ga.getUid(),status,ShareUtils.getString(this,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<Object>(this) {

                    @Override
                    public void onSuccess(BaseInfo<Object> baseInfo) {
                        hideLoading();
                        adapter.updateList(position,status);
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if(code == 401){
                            LogoutUtils.logout(GroupApplyListActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }

                    }
                });
    }

}
