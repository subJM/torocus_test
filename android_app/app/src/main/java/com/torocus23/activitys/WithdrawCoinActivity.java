package com.torocus23.activitys;

import android.graphics.Color;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.torocus23.R;
import com.torocus23.base.BaseActivity;
import com.torocus23.adapter.BillAdapter;
import com.torocus23.model.BaseInfo;
import com.torocus23.model.BitBean;
import com.torocus23.model.BillBean;
import com.torocus23.model.BillBean.ListBean;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;

import java.util.ArrayList;
import java.util.List;

import com.torocus23.databinding.ActivityWithdrawCoinBinding;

/**
 * 提币明细
 */
public class WithdrawCoinActivity extends BaseActivity {
    private ActivityWithdrawCoinBinding binding;

    private int pageNo = 1,pageSize =50,totalCount;
    private LinearLayoutManager layoutManager;
    private BillAdapter adapter;
    private String bitName = "USDT_ERC20";
    private boolean isHaveData;
    private boolean isSingleCoinMode = false;
    
    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }
    
    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivityWithdrawCoinBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
    }

    @Override
    public void initData() {
        setStatusBar(STATUSBAR_COLOR);
        
        // 전달받은 코인 타입 및 모드 확인
        String selectedCoinType = getIntent().getStringExtra("coinType");
        isSingleCoinMode = getIntent().getBooleanExtra("singleCoinMode", false);
        
        if (isSingleCoinMode && selectedCoinType != null) {
            // 단일 코인 모드: 해당 코인만 표시
            bitName = selectedCoinType;
            showSingleCoinMode(selectedCoinType);
        } else {
            // 전체 코인 모드: 모든 탭 표시
            showAllCoinsMode();
            // 전달받은 코인이 있으면 해당 탭 선택 (기존 로직 유지)
            if (selectedCoinType != null) {
                bitName = selectedCoinType;
                selectCoinTab(selectedCoinType);
            }
        }

        layoutManager = new LinearLayoutManager(this);
        binding.rv.setLayoutManager(layoutManager);
        adapter = new BillAdapter(this);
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
        
        setupClickListeners();
    }
    
    private void setupClickListeners() {
        binding.titleLayout.back.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            finish();
        });
        
        binding.tvUsdt.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            bitName = "USDT_ERC20";
            selectTab();
        });
        
        binding.tvTrx.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            bitName = "TRX";
            selectTab();
        });
        
        binding.tvEth.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            bitName = "ETH";
            selectTab();
        });
        
        binding.tvBtc.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            bitName = "BTC";
            selectTab();
        });
        
        binding.tvBnb.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            bitName = "BNB";
            selectTab();
        });
        
        binding.tvSol.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            bitName = "SOL";
            selectTab();
        });
    }

    private void selectTab(){
        adapter.clearData();
        getData();
        
        // 모든 탭을 기본 상태로 초기화 (회색 텍스트 + 흰색 배경)
        binding.tvUsdt.setTextColor(Color.parseColor("#727272"));
        binding.tvTrx.setTextColor(Color.parseColor("#727272"));
        binding.tvEth.setTextColor(Color.parseColor("#727272"));
        binding.tvBtc.setTextColor(Color.parseColor("#727272"));
        binding.tvBnb.setTextColor(Color.parseColor("#727272"));
        binding.tvSol.setTextColor(Color.parseColor("#727272"));
        
        binding.tvUsdt.setBackgroundResource(R.drawable.coin_tab_unselected);
        binding.tvTrx.setBackgroundResource(R.drawable.coin_tab_unselected);
        binding.tvEth.setBackgroundResource(R.drawable.coin_tab_unselected);
        binding.tvBtc.setBackgroundResource(R.drawable.coin_tab_unselected);
        binding.tvBnb.setBackgroundResource(R.drawable.coin_tab_unselected);
        binding.tvSol.setBackgroundResource(R.drawable.coin_tab_unselected);
        
        binding.ivUsdt.setVisibility(View.INVISIBLE);
        binding.ivTrx.setVisibility(View.INVISIBLE);
        binding.ivEth.setVisibility(View.INVISIBLE);
        binding.ivBtc.setVisibility(View.INVISIBLE);
        binding.ivBnb.setVisibility(View.INVISIBLE);
        binding.ivSol.setVisibility(View.INVISIBLE);
        
        // 선택된 탭에 파란색 그라데이션 배경 + 흰색 텍스트 적용
        switch (bitName){
            case "USDT_ERC20":
                binding.tvUsdt.setTextColor(Color.parseColor("#FFFFFF"));
                binding.tvUsdt.setBackgroundResource(R.drawable.coin_tab_selected);
                binding.ivUsdt.setVisibility(View.VISIBLE);
                break;
            case "TRX":
                binding.tvTrx.setTextColor(Color.parseColor("#FFFFFF"));
                binding.tvTrx.setBackgroundResource(R.drawable.coin_tab_selected);
                binding.ivTrx.setVisibility(View.VISIBLE);
                break;
            case "ETH":
                binding.tvEth.setTextColor(Color.parseColor("#FFFFFF"));
                binding.tvEth.setBackgroundResource(R.drawable.coin_tab_selected);
                binding.ivEth.setVisibility(View.VISIBLE);
                break;
            case "BTC":
                binding.tvBtc.setTextColor(Color.parseColor("#FFFFFF"));
                binding.tvBtc.setBackgroundResource(R.drawable.coin_tab_selected);
                binding.ivBtc.setVisibility(View.VISIBLE);
                break;
            case "BNB":
                binding.tvBnb.setTextColor(Color.parseColor("#FFFFFF"));
                binding.tvBnb.setBackgroundResource(R.drawable.coin_tab_selected);
                binding.ivBnb.setVisibility(View.VISIBLE);
                break;
            case "SOL":
                binding.tvSol.setTextColor(Color.parseColor("#FFFFFF"));
                binding.tvSol.setBackgroundResource(R.drawable.coin_tab_selected);
                binding.ivSol.setVisibility(View.VISIBLE);
                break;
        }
    }

    private void getData(){
        showLoading(getResources().getString(R.string.loading));
        RetrofitManager.getApiService().getBill(pageNo,pageSize, ShareUtils.getString(this,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<BillBean>(this) {
                    @Override
                    public void onSuccess(BaseInfo<BillBean> baseInfo) {
                        hideLoading();
                        binding.refreshLayout.setRefreshing(false);
                        if(baseInfo.getData() != null){
                            totalCount = baseInfo.getData().getTotal();
                            List<ListBean> rawList = baseInfo.getData().getList();
                            
                            // 코인별 필터링
                            List<ListBean> filteredList = filterByCoin(rawList, bitName);
                            
                            // 디버깅 로그
                            android.util.Log.d("WithdrawCoin", "━━━━━━━━━━━━━━━━━━━━━━");
                            android.util.Log.d("WithdrawCoin", "📊 API Response");
                            android.util.Log.d("WithdrawCoin", "  - Page: " + pageNo);
                            android.util.Log.d("WithdrawCoin", "  - Coin: " + bitName);
                            android.util.Log.d("WithdrawCoin", "  - Total Count: " + totalCount);
                            android.util.Log.d("WithdrawCoin", "  - Raw List Size: " + (rawList != null ? rawList.size() : 0));
                            
                            // 실제 거래 타입들 출력 (디버깅)
                            if (rawList != null && rawList.size() > 0) {
                                android.util.Log.d("WithdrawCoin", "  - All " + rawList.size() + " Transaction Types:");
                                for (int i = 0; i < rawList.size(); i++) {
                                    String transType = rawList.get(i).getType();
                                    boolean matches = false;
                                    if (bitName.equals("BTC")) {
                                        matches = transType.contains("btc") || transType.contains("BTC");
                                    }
                                    String matchStr = matches ? " ✅ MATCH" : "";
                                    android.util.Log.d("WithdrawCoin", "    [" + i + "] " + transType + matchStr);
                                }
                            }
                            
                            android.util.Log.d("WithdrawCoin", "  - After Filter: " + (filteredList != null ? filteredList.size() : 0));
                            android.util.Log.d("WithdrawCoin", "━━━━━━━━━━━━━━━━━━━━━━");
                            
                            // 필터링된 데이터가 있으면 추가
                            if (filteredList != null && filteredList.size() > 0) {
                                isHaveData = true;
                                adapter.addData(filteredList);
                                android.util.Log.d("WithdrawCoin", "✅ Data added: " + filteredList.size() + " items");
                            } else {
                                // 필터링 후 데이터가 없으면 다음 페이지 로드 시도
                                if (rawList != null && rawList.size() > 0) {
                                    // API에서 데이터는 받았지만 필터링 후 0개 → 다음 페이지 시도
                                    isHaveData = true;
                                    android.util.Log.d("WithdrawCoin", "⚠️ No data after filter, but raw data exists → try next page");
                                } else {
                                    // API에서 데이터도 없음 → 더 이상 로드 안 함
                                    isHaveData = false;
                                    android.util.Log.d("WithdrawCoin", "❌ No more data");
                                }
                            }
                        }
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        binding.refreshLayout.setRefreshing(false);
                        if(code == 401){
                            LogoutUtils.logout(WithdrawCoinActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }

                    }
                });
    }
    
    private List<ListBean> filterByCoin(List<ListBean> list, String coinType) {
        if (list == null) return new ArrayList<>();
        
        List<ListBean> filtered = new ArrayList<>();
        for (ListBean item : list) {
            String type = item.getType();
            if (type == null) continue;
            
            // 코인별 필터링 로직 (CoinDetailActivity와 동일하게 통일)
            boolean matches = false;
            switch (coinType) {
                case "USDT_ERC20":
                    matches = type.contains("usdt") || type.contains("USDT");
                    break;
                case "TRX":
                    matches = type.contains("trx") || type.contains("TRX");
                    break;
                case "ETH":
                    matches = type.contains("eth") || type.contains("ETH");
                    break;
                case "BTC":
                    matches = type.contains("btc") || type.contains("BTC");
                    break;
                case "BNB":
                    matches = type.contains("bnb") || type.contains("BNB");
                    break;
                case "SOL":
                    matches = type.contains("sol") || type.contains("SOL");
                    break;
            }
            
            if (matches) {
                filtered.add(item);
            }
        }
        return filtered;
    }
    
    /**
     * 전달받은 코인 타입에 따라 해당 탭 선택
     */
    private void selectCoinTab(String coinType) {
        // 모든 탭 초기화
        resetAllTabs();
        
        // 해당 코인 탭 선택
        switch (coinType) {
            case "USDT_ERC20":
                selectUsdtTab();
                break;
            case "TRX":
                selectTrxTab();
                break;
            case "ETH":
                selectEthTab();
                break;
            case "BTC":
                selectBtcTab();
                break;
            case "BNB":
                selectBnbTab();
                break;
            case "SOL":
                selectSolTab();
                break;
            default:
                selectUsdtTab(); // 기본값은 USDT
                break;
        }
    }
    
    /**
     * 모든 탭 초기화
     */
    private void resetAllTabs() {
        binding.tvUsdt.setTextColor(Color.parseColor("#666666"));
        binding.tvTrx.setTextColor(Color.parseColor("#666666"));
        binding.tvEth.setTextColor(Color.parseColor("#666666"));
        binding.tvBtc.setTextColor(Color.parseColor("#666666"));
        binding.tvBnb.setTextColor(Color.parseColor("#666666"));
        binding.tvSol.setTextColor(Color.parseColor("#666666"));
        
        binding.ivUsdt.setBackgroundResource(R.drawable.coin_tab_unselected);
        binding.ivTrx.setBackgroundResource(R.drawable.coin_tab_unselected);
        binding.ivEth.setBackgroundResource(R.drawable.coin_tab_unselected);
        binding.ivBtc.setBackgroundResource(R.drawable.coin_tab_unselected);
        binding.ivBnb.setBackgroundResource(R.drawable.coin_tab_unselected);
        binding.ivSol.setBackgroundResource(R.drawable.coin_tab_unselected);
    }
    
    /**
     * 각 코인 탭 선택 메소드들
     */
    private void selectUsdtTab() {
        binding.tvUsdt.setTextColor(Color.parseColor("#FFFFFF"));
        binding.ivUsdt.setBackgroundResource(R.drawable.coin_tab_selected);
    }
    
    private void selectTrxTab() {
        binding.tvTrx.setTextColor(Color.parseColor("#FFFFFF"));
        binding.ivTrx.setBackgroundResource(R.drawable.coin_tab_selected);
    }
    
    private void selectEthTab() {
        binding.tvEth.setTextColor(Color.parseColor("#FFFFFF"));
        binding.ivEth.setBackgroundResource(R.drawable.coin_tab_selected);
    }
    
    private void selectBtcTab() {
        binding.tvBtc.setTextColor(Color.parseColor("#FFFFFF"));
        binding.ivBtc.setBackgroundResource(R.drawable.coin_tab_selected);
    }
    
    private void selectBnbTab() {
        binding.tvBnb.setTextColor(Color.parseColor("#FFFFFF"));
        binding.ivBnb.setBackgroundResource(R.drawable.coin_tab_selected);
    }
    
    private void selectSolTab() {
        binding.tvSol.setTextColor(Color.parseColor("#FFFFFF"));
        binding.ivSol.setBackgroundResource(R.drawable.coin_tab_selected);
    }
    
    /**
     * 단일 코인 모드: 선택된 코인만 표시
     */
    private void showSingleCoinMode(String coinType) {
        // 제목 변경
        String coinName = getCoinDisplayName(coinType);
        binding.titleLayout.title.setText(getString(R.string.coin_transaction_history, coinName));
        
        // 코인 탭 영역 숨김
        hideAllCoinTabs();
    }
    
    /**
     * 전체 코인 모드: 모든 탭 표시
     */
    private void showAllCoinsMode() {
        binding.titleLayout.title.setText(getResources().getString(R.string.withdrawal_details));
        showAllCoinTabs();
    }
    
    /**
     * 코인 탭 숨김
     */
    private void hideAllCoinTabs() {
        // 탭이 포함된 HorizontalScrollView 찾기
        View coinTabsLayout = findViewById(R.id.coin_tabs_scroll);
        if (coinTabsLayout != null) {
            coinTabsLayout.setVisibility(View.GONE);
        }
    }
    
    /**
     * 코인 탭 표시
     */
    private void showAllCoinTabs() {
        View coinTabsLayout = findViewById(R.id.coin_tabs_scroll);
        if (coinTabsLayout != null) {
            coinTabsLayout.setVisibility(View.VISIBLE);
        }
    }
    
    /**
     * 코인 타입을 표시명으로 변환
     */
    private String getCoinDisplayName(String coinType) {
        switch (coinType) {
            case "USDT_ERC20":
            case "USDT_TRC20":
                return "USDT";
            case "TRX":
                return "TRX";
            case "ETH":
                return "ETH";
            case "BTC":
                return "BTC";
            case "BNB":
                return "BNB";
            case "SOL":
                return "SOL";
            case "CNM":
                return "CNM";
            default:
                return coinType;
        }
    }
}
