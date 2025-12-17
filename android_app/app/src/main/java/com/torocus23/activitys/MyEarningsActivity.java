package com.torocus23.activitys;

import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.torocus23.R;
import com.torocus23.adapter.EarningsAdapter;
import com.torocus23.base.BaseActivity;
import com.torocus23.model.BaseInfo;
import com.torocus23.model.EarningsBean;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;
import com.torocus23.databinding.ActivityMyEarningsBinding;

public class MyEarningsActivity extends BaseActivity {
    private ActivityMyEarningsBinding binding;

    private int pageNo = 1,pageSize =20;
    private LinearLayoutManager layoutManager;
    private EarningsAdapter adapter;
    private boolean isHaveData;
    private String totalBalance;

    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }
    
    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivityMyEarningsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
    }

    @Override
    public void initData() {
        setStatusBar(STATUSBAR_COLOR);
        binding.titleLayout.title.setText(getResources().getString(R.string.my_earnings));
        totalBalance = getIntent().getStringExtra("totalBalance");
        layoutManager = new LinearLayoutManager(this);
        binding.rv.setLayoutManager(layoutManager);
        adapter = new EarningsAdapter(this,1);
        binding.rv.setAdapter(adapter);
        getData();
        binding.refreshLayout.setColorSchemeResources(R.color.colorPrimary);

        binding.refreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                adapter.clearData();
                pageNo = 1;
                getData();
            }
        });



        binding.rv.setOnScrollListener(new RecyclerView.OnScrollListener() {
            //用来标记是否正在向最后一个滑动
            boolean isSlidingToLast = false;

            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                LinearLayoutManager manager = (LinearLayoutManager) recyclerView.getLayoutManager();
                // 当不滚动时
                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    //获取最后一个完全显示的ItemPosition
                    int lastVisibleItem = manager.findLastCompletelyVisibleItemPosition();
                    int totalItemCount = manager.getItemCount();

                    // 判断是否滚动到底部，并且是向右滚动
                    if (lastVisibleItem == (totalItemCount - 1) && isSlidingToLast) {
                        //加载更多功能的代码
                        if (isHaveData) {
                            pageNo ++;
                            getData();
                        }
                    }
                }
            }

            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                //dx用来判断横向滑动方向，dy用来判断纵向滑动方向
                //dx>0:向右滑动,dx<0:向左滑动
                //dy>0:向下滑动,dy<0:向上滑动
                if (dy > 0) {
                    //大于0表示正在向右滚动
                    isSlidingToLast = true;
                } else {
                    //小于等于0表示停止或向左滚动
                    isSlidingToLast = false;
                }
            }
        });

    }

    private void getData(){
        showLoading(getResources().getString(R.string.loading));
        RetrofitManager.getApiService().rebate(pageNo,pageSize, ShareUtils.getString(this,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<EarningsBean>(this) {
                    @Override
                    public void onSuccess(BaseInfo<EarningsBean> baseInfo) {
                        hideLoading();
                        binding.refreshLayout.setRefreshing(false);
                        if(baseInfo.getData() != null){
                            isHaveData = true;
                            // 총 수익 - 소수점 2자리로 표시
                            try {
                                double totalAmount = Double.parseDouble(baseInfo.getData().getTotalAmount());
                                binding.tvTotal.setText(getResources().getString(R.string.total_earnings)+": "+String.format("%.2f USDT", totalAmount));
                            } catch (Exception e) {
                                binding.tvTotal.setText(getResources().getString(R.string.total_earnings)+": "+baseInfo.getData().getTotalAmount()+" USDT");
                            }
                            adapter.addData(baseInfo.getData().getList());
                        }else{
                            isHaveData = false;
                        }
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        isHaveData = false;
                        binding.refreshLayout.setRefreshing(false);
                        if(code == 401){
                            LogoutUtils.logout(MyEarningsActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }

                    }
                });
        setupClickListeners();
    }
    
    private void setupClickListeners() {
        binding.titleLayout.back.setOnClickListener(v -> finish());
    }
}
