package com.torocus23.activitys;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.components.XAxis;
import org.json.JSONArray;
import org.json.JSONObject;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import com.torocus23.R;
import com.torocus23.adapter.CoinTransactionAdapter;
import com.torocus23.base.BaseActivity;
import com.torocus23.model.AssetsBean;
import com.torocus23.model.BaseInfo;
import com.torocus23.model.BillBean;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.ShareUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.torocus23.databinding.ActivityCoinDetailBinding;

/**
 * 코인 상세 페이지
 * - 코인 잔액 및 가격 표시
 * - 입금/출금/전환/교환 기능
 * - 가격 차트 (간단한 구현)
 * - 지갑 주소 및 QR 코드
 * - 거래 내역
 */
public class CoinDetailActivity extends BaseActivity {
    private ActivityCoinDetailBinding binding;

    private String coinType; // 4개 코인만 지원: "USDT_TRC20", "TRX", "CNM", "BNB"
    private String coinName;
    private String walletAddress;
    private double balance;
    private double currentPrice;
    private double priceChange24h;
    
    private CoinTransactionAdapter transactionAdapter;
    private List<BillBean.ListBean> allTransactions = new ArrayList<>();
    private String currentTab = "all";
    private String currentChartPeriod = "7";
    
    // 차트 데이터 캐싱
    private Map<String, CachedChartData> chartCache = new HashMap<>();
    private static final long CACHE_DURATION = 15 * 60 * 1000; // 15분 (Rate Limit 완화)
    
    // 차트 로딩 재시도
    private int chartLoadRetryCount = 0;
    private static final int MAX_RETRY = 3;
    private android.os.Handler chartTimeoutHandler = new android.os.Handler();
    
    /**
     * 차트 데이터 캐시 클래스
     */
    private static class CachedChartData {
        List<Entry> entries;
        long timestamp;
        
        CachedChartData(List<Entry> entries) {
            this.entries = entries;
            this.timestamp = System.currentTimeMillis();
        }
        
        boolean isValid() {
            return (System.currentTimeMillis() - timestamp) < CACHE_DURATION;
        }
    }

    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        binding = ActivityCoinDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState);
    }
    
    @Override
    public void initData() {
        android.util.Log.d("CoinDetail", "🚀 initData() called!");
        
        // BaseActivity에서 요구하는 메소드 구현
        // Intent로부터 데이터 수신
        coinType = getIntent().getStringExtra("coinType");
        coinName = getIntent().getStringExtra("coinName");
        walletAddress = getIntent().getStringExtra("walletAddress");
        balance = getIntent().getDoubleExtra("balance", 0);
        currentPrice = getIntent().getDoubleExtra("currentPrice", 0);
        priceChange24h = getIntent().getDoubleExtra("priceChange24h", 0);
        
        android.util.Log.d("CoinDetail", "📥 Received data - coinType: " + coinType + ", coinName: " + coinName);
        android.util.Log.d("CoinDetail", "💰 Balance: " + balance + ", Price: " + currentPrice + ", Change: " + priceChange24h);
        
        initUI();
        loadTransactions();
    }
    
    private void initUI() {
        android.util.Log.d("CoinDetail", "🎨 initUI() called!");
        android.util.Log.d("CoinDetail", "━━━━━━━━━━━━━━━━━━━━━━");
        android.util.Log.d("CoinDetail", "💰 Calculating USD Value");
        android.util.Log.d("CoinDetail", "  - Balance: " + balance);
        android.util.Log.d("CoinDetail", "  - Current Price: $" + currentPrice);
        android.util.Log.d("CoinDetail", "━━━━━━━━━━━━━━━━━━━━━━");
        
        setupClickListeners();
        
        // 코인 정보 설정
        binding.tvCoinName.setText(coinName);
        binding.tvCoinSymbol.setText(coinType.replace("_ERC20", "").replace("_TRC20", ""));
        
        // 코인 로고 설정
        int logoRes = getCoinLogoResource(coinType);
        binding.ivCoinLogo.setImageResource(logoRes);
        
        // 잔액 표시 (소수점 2자리)
        binding.tvBalance.setText(String.format("%.2f", balance));
        
        // USD 가치 계산 및 표시
        updateUsdValue(balance, currentPrice);
        
        // 현재 가격 표시 (가격에 따라 형식 조정)
        binding.tvCurrentPrice.setText(formatPrice(currentPrice));
        
        // 24시간 변동률 표시
        if (priceChange24h >= 0) {
            binding.tvPriceChange.setText(String.format("+%.2f%%", priceChange24h));
            binding.tvPriceChange.setTextColor(Color.parseColor("#4CAF50"));
            binding.tvPriceChange.setBackgroundResource(R.drawable.price_change_bg);
        } else {
            binding.tvPriceChange.setText(String.format("%.2f%%", priceChange24h));
            binding.tvPriceChange.setTextColor(Color.parseColor("#FF6B6B"));
            binding.tvPriceChange.setBackgroundColor(Color.parseColor("#1AFF6B6B"));
        }
        
        // 지갑 주소 표시
        if (walletAddress != null && !walletAddress.isEmpty()) {
            binding.tvWalletAddress.setText(walletAddress);
            generateQRCode(walletAddress);
        } else {
            binding.tvWalletAddress.setText(getString(R.string.no_address));
        }
        
        // 네트워크 정보
        String network = getNetworkInfo(coinType);
        binding.tvNetworkInfo.setText(getString(R.string.network, network));
        
        // RecyclerView 설정
        transactionAdapter = new CoinTransactionAdapter(this, new ArrayList<>());
        binding.rvTransactions.setLayoutManager(new LinearLayoutManager(this));
        binding.rvTransactions.setAdapter(transactionAdapter);
        
        android.util.Log.d("CoinDetail", "📊 About to initialize price chart...");
        
        // 가격 차트 초기화
        initPriceChart();
        
        android.util.Log.d("CoinDetail", "✅ initUI() completed!");
        
        // 차트 탭 클릭 리스너
        binding.tvChart7d.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                currentChartPeriod = "7";
                loadChartData("7");
                updateChartTabSelection(binding.tvChart7d);
            }
        });
        
        binding.tvChart30d.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                currentChartPeriod = "30";
                loadChartData("30");
                updateChartTabSelection(binding.tvChart30d);
            }
        });
        
        binding.tvChart90d.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                currentChartPeriod = "90";
                loadChartData("90");
                updateChartTabSelection(binding.tvChart90d);
            }
        });
    }
    
    private int getCoinLogoResource(String coinType) {
        // 4개 코인만 지원: USDT_TRC20, TRX, CNM, BNB
        switch (coinType) {
            case "USDT_TRC20":
                return R.drawable.ic_coin_usdt;
            case "TRX":
                return R.drawable.ic_coin_trx;
            case "BNB":
                return R.drawable.ic_coin_bnb;
            case "CNM":
                return R.drawable.ic_coin_cnm;
            default:
                return R.drawable.ic_coin_usdt; // Default to USDT logo
        }
    }
    
    private String getNetworkInfo(String coinType) {
        // 4개 코인만 지원: USDT_TRC20, TRX, CNM, BNB
        switch (coinType) {
            case "USDT_TRC20":
                return getString(R.string.network_tron_trc20);
            case "TRX":
                return getString(R.string.network_tron_trc20);
            case "BNB":
                return getString(R.string.network_bnb_bep20);
            case "CNM":
                return getString(R.string.network_bnb_bep20);
            default:
                return getString(R.string.network_unknown);
        }
    }
    
    private void generateQRCode(String address) {
        try {
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix bitMatrix = writer.encode(address, BarcodeFormat.QR_CODE, 512, 512);
            int width = bitMatrix.getWidth();
            int height = bitMatrix.getHeight();
            Bitmap bmp = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);
            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    bmp.setPixel(x, y, bitMatrix.get(x, y) ? Color.BLACK : Color.WHITE);
                }
            }
            binding.ivQrCode.setImageBitmap(bmp);
        } catch (WriterException e) {
            e.printStackTrace();
        }
    }
    
    private void loadTransactions() {
        android.util.Log.d("CoinDetail", "🔍 Loading transactions for: " + coinType);
        
        // API 호출하여 거래 내역 가져오기 (최신 50개만)
        RetrofitManager.getApiService().getBill(1, 50, ShareUtils.getString(this, "sessionId", ""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<BillBean>(this) {
                    @Override
                    public void onSuccess(BaseInfo<BillBean> baseInfo) {
                        android.util.Log.d("CoinDetail", "✅ API Success!");
                        
                        if (baseInfo != null && baseInfo.getData() != null) {
                            BillBean data = baseInfo.getData();
                            android.util.Log.d("CoinDetail", "📊 Total transactions: " + 
                                (data.getList() != null ? data.getList().size() : 0));
                            
                            if (data.getList() != null) {
                                // 모든 거래 타입 출력 (처음 5개만)
                                int count = Math.min(5, data.getList().size());
                                for (int i = 0; i < count; i++) {
                                    BillBean.ListBean item = data.getList().get(i);
                                    android.util.Log.d("CoinDetail", "  - Type: " + item.getType() + 
                                        ", Amount: " + item.getAmount());
                                }
                                
                                // 해당 코인의 거래만 필터링
                                allTransactions = filterByCoin(data.getList(), coinType);
                                android.util.Log.d("CoinDetail", "🎯 Filtered transactions for " + 
                                    coinType + ": " + allTransactions.size());
                                
                                filterTransactions(currentTab);
                            } else {
                                android.util.Log.d("CoinDetail", "⚠️ Transaction list is null");
                                allTransactions = new ArrayList<>();
                                filterTransactions(currentTab);
                            }
                        } else {
                            android.util.Log.d("CoinDetail", "⚠️ BaseInfo or data is null");
                            allTransactions = new ArrayList<>();
                            filterTransactions(currentTab);
                        }
                    }
                    
                    @Override
                    public void onFailure(int code, String msg) {
                        android.util.Log.e("CoinDetail", "❌ API Failed: code=" + code + ", msg=" + msg);
                        // 거래 내역 로드 실패 시 빈 리스트 표시
                        allTransactions = new ArrayList<>();
                        filterTransactions(currentTab);
                    }
                });
    }
    
    /**
     * 코인별 거래 필터링
     */
    private List<BillBean.ListBean> filterByCoin(List<BillBean.ListBean> list, String coinType) {
        List<BillBean.ListBean> filtered = new ArrayList<>();
        if (list == null) return filtered;
        
        // 4개 코인만 지원: USDT_TRC20, TRX, CNM, BNB
        for (BillBean.ListBean item : list) {
            String type = item.getType();
            if (type != null) {
                boolean matches = false;
                switch (coinType) {
                    case "USDT_TRC20":
                        matches = type.contains("usdt") || type.contains("USDT") || type.contains("USDT_TRC20");
                        break;
                    case "TRX":
                        matches = type.contains("trx") || type.contains("TRX");
                        break;
                    case "BNB":
                        matches = type.contains("bnb") || type.contains("BNB");
                        break;
                    case "CNM":
                        matches = type.contains("cnm") || type.contains("CNM");
                        break;
                }
                if (matches) {
                    filtered.add(item);
                }
            }
        }
        return filtered;
    }
    
    private void filterTransactions(String tab) {
        android.util.Log.d("CoinDetail", "🔄 Filtering transactions by tab: " + tab);
        
        currentTab = tab;
        List<BillBean.ListBean> filtered = new ArrayList<>();
        
        for (BillBean.ListBean transaction : allTransactions) {
            String type = transaction.getType();
            
            switch (tab) {
                case "all":
                    filtered.add(transaction);
                    break;
                case "deposit":
                    if (type.contains("_add")) {
                        filtered.add(transaction);
                    }
                    break;
                case "withdraw":
                    if (type.contains("_dec")) {
                        filtered.add(transaction);
                    }
                    break;
                case "transfer":
                    if (type.contains("transfer") || type.contains("game")) {
                        filtered.add(transaction);
                    }
                    break;
            }
        }
        
        android.util.Log.d("CoinDetail", "📝 Filtered result: " + filtered.size() + " transactions");
        
        // 빈 상태 메시지 표시/숨김
        if (filtered.isEmpty()) {
            android.util.Log.d("CoinDetail", "💭 No transactions - showing empty state");
            binding.tvEmptyTransactions.setVisibility(View.VISIBLE);
            binding.rvTransactions.setVisibility(View.GONE);
        } else {
            android.util.Log.d("CoinDetail", "✅ Has transactions - showing list");
            binding.tvEmptyTransactions.setVisibility(View.GONE);
            binding.rvTransactions.setVisibility(View.VISIBLE);
        }
        
        // 최신 5개만 표시
        if (filtered.size() > 5) {
            filtered = filtered.subList(0, 5);
            android.util.Log.d("CoinDetail", "✂️ Trimmed to 5 transactions");
        }
        
        transactionAdapter.updateData(filtered);
        updateTabStyles(tab);
    }
    
    private void updateTabStyles(String selectedTab) {
        // 모든 탭 초기화
        int textSecondaryColor = getResources().getColor(R.color.text_secondary);
        binding.tabAll.setTextColor(textSecondaryColor);
        binding.tabDeposit.setTextColor(textSecondaryColor);
        binding.tabWithdraw.setTextColor(textSecondaryColor);
        binding.tabTransfer.setTextColor(textSecondaryColor);
        
        binding.tabAll.setTypeface(null);
        binding.tabDeposit.setTypeface(null);
        binding.tabWithdraw.setTypeface(null);
        binding.tabTransfer.setTypeface(null);
        
        // 선택된 탭 강조
        int primaryColor = getResources().getColor(R.color.colorPrimary);
        switch (selectedTab) {
            case "all":
                binding.tabAll.setTextColor(primaryColor);
                binding.tabAll.setTypeface(null, android.graphics.Typeface.BOLD);
                break;
            case "deposit":
                binding.tabDeposit.setTextColor(primaryColor);
                binding.tabDeposit.setTypeface(null, android.graphics.Typeface.BOLD);
                break;
            case "withdraw":
                binding.tabWithdraw.setTextColor(primaryColor);
                binding.tabWithdraw.setTypeface(null, android.graphics.Typeface.BOLD);
                break;
            case "transfer":
                binding.tabTransfer.setTextColor(primaryColor);
                binding.tabTransfer.setTypeface(null, android.graphics.Typeface.BOLD);
                break;
        }
    }
    
    private void setupClickListeners() {
        binding.btnBack.setOnClickListener(v -> finish());
        
        binding.btnFavorite.setOnClickListener(v -> 
            Toast.makeText(this, getString(R.string.favorite_feature_coming_soon), Toast.LENGTH_SHORT).show());
        
        binding.btnCopyAddress.setOnClickListener(v -> {
            copyToClipboard(walletAddress);
            Toast.makeText(this, getString(R.string.address_copied), Toast.LENGTH_SHORT).show();
        });
        
        binding.btnDeposit.setOnClickListener(v -> openDepositPage());
        binding.btnWithdraw.setOnClickListener(v -> openWithdrawPage());
        binding.btnTransfer.setOnClickListener(v -> openTransferPage());
        
        binding.btnSwap.setOnClickListener(v -> 
            Toast.makeText(this, getString(R.string.exchange_feature_coming_soon), Toast.LENGTH_SHORT).show());
        
        binding.tvViewAll.setOnClickListener(v -> openFullTransactionHistory());
        
        binding.tabAll.setOnClickListener(v -> filterTransactions("all"));
        binding.tabDeposit.setOnClickListener(v -> filterTransactions("deposit"));
        binding.tabWithdraw.setOnClickListener(v -> filterTransactions("withdraw"));
        binding.tabTransfer.setOnClickListener(v -> filterTransactions("transfer"));
    }
    
    private void copyToClipboard(String text) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("wallet_address", text);
        clipboard.setPrimaryClip(clip);
    }
    
    private void openDepositPage() {
        try {
            // 이미 표시 중인 BottomSheet가 있으면 제거
            androidx.fragment.app.Fragment existingFragment = getSupportFragmentManager().findFragmentByTag("deposit");
            if (existingFragment != null && existingFragment.isAdded()) {
                androidx.fragment.app.FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
                ft.remove(existingFragment);
                ft.commitAllowingStateLoss();
            }
            
            // 현대적인 Bottom Sheet 사용
            com.torocus23.view.DepositBottomSheet bottomSheet = 
                com.torocus23.view.DepositBottomSheet.newInstance(coinType, coinName, walletAddress, balance);
            bottomSheet.show(getSupportFragmentManager(), "deposit");
        } catch (Exception e) {
            android.util.Log.e("CoinDetailActivity", "Error opening deposit page", e);
        }
    }
    
    private void openWithdrawPage() {
        try {
            // 이미 표시 중인 BottomSheet가 있으면 제거
            androidx.fragment.app.Fragment existingFragment = getSupportFragmentManager().findFragmentByTag("withdraw");
            if (existingFragment != null && existingFragment.isAdded()) {
                androidx.fragment.app.FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
                ft.remove(existingFragment);
                ft.commitAllowingStateLoss();
            }
            
            // 현대적인 Bottom Sheet 사용
            com.torocus23.view.WithdrawBottomSheet bottomSheet = 
                com.torocus23.view.WithdrawBottomSheet.newInstance(coinType, coinName, balance, currentPrice);
            bottomSheet.show(getSupportFragmentManager(), "withdraw");
        } catch (Exception e) {
            android.util.Log.e("CoinDetailActivity", "Error opening withdraw page", e);
        }
    }
    
    private void openTransferPage() {
        Intent intent = new Intent(this, AssetTransferActivity.class);
        startActivity(intent);
    }
    
    private void openFullTransactionHistory() {
        Intent intent = new Intent(this, WithdrawCoinActivity.class);
        intent.putExtra("coinType", coinType);
        intent.putExtra("singleCoinMode", true); // ⭐ 단일 코인 모드 활성화
        startActivity(intent);
    }
    
    /**
     * Static helper method to launch this activity
     */
    public static void launch(Context context, String coinType, String coinName, 
                              String walletAddress, double balance, 
                              double currentPrice, double priceChange24h) {
        Intent intent = new Intent(context, CoinDetailActivity.class);
        intent.putExtra("coinType", coinType);
        intent.putExtra("coinName", coinName);
        intent.putExtra("walletAddress", walletAddress);
        intent.putExtra("balance", balance);
        intent.putExtra("currentPrice", currentPrice);
        intent.putExtra("priceChange24h", priceChange24h);
        context.startActivity(intent);
    }
    
    /**
     * 가격 차트 초기화
     */
    private void initPriceChart() {
        android.util.Log.d("CoinDetail", "📊 initPriceChart() called!");
        
        // priceChart null 체크
        if (binding.priceChart == null) {
            android.util.Log.e("CoinDetail", "❌ priceChart is NULL!");
            Toast.makeText(this, "차트를 초기화할 수 없습니다", Toast.LENGTH_SHORT).show();
            return;
        }
        
        android.util.Log.d("CoinDetail", "✅ priceChart is not null!");
        
        // 차트 기본 설정
        binding.priceChart.setTouchEnabled(true);
        binding.priceChart.setDragEnabled(true);
        binding.priceChart.setScaleEnabled(true);
        binding.priceChart.setPinchZoom(true);
        binding.priceChart.setDrawGridBackground(false);
        binding.priceChart.getDescription().setEnabled(false);
        binding.priceChart.getLegend().setEnabled(false);
        
        // 기본 "로딩 중" 메시지 설정
        binding.priceChart.setNoDataText(getString(R.string.loading_chart));
        int textSecondaryColor = getResources().getColor(R.color.text_secondary);
        binding.priceChart.setNoDataTextColor(textSecondaryColor);
        binding.priceChart.invalidate();
        
        // X축 설정
        XAxis xAxis = binding.priceChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setTextColor(textSecondaryColor);
        xAxis.setEnabled(true);
        
        // Y축 설정
        binding.priceChart.getAxisRight().setEnabled(false);
        binding.priceChart.getAxisLeft().setDrawGridLines(true);
        int dividerColor = getResources().getColor(R.color.divider);
        binding.priceChart.getAxisLeft().setGridColor(dividerColor);
        binding.priceChart.getAxisLeft().setTextColor(textSecondaryColor);
        
        android.util.Log.d("CoinDetail", "✅ Chart configured! Loading data...");
        
        // 초기 탭 선택 상태 설정 (7일)
        updateChartTabSelection(binding.tvChart7d);
        
        // 초기 데이터 로드 (7일)
        loadChartData("7");
    }
    
    /**
     * 차트 데이터 로드 (CoinGecko API) - 캐싱 지원, 재시도, 타임아웃
     */
    private void loadChartData(String days) {
        final String cacheKey = coinType + "_" + days;
        
        android.util.Log.d("CoinDetail", "━━━━━━━━━━━━━━━━━━━━━━");
        android.util.Log.d("CoinDetail", "📊 Chart Loading Started");
        android.util.Log.d("CoinDetail", "  - Coin: " + coinType);
        android.util.Log.d("CoinDetail", "  - Period: " + days + " days");
        android.util.Log.d("CoinDetail", "  - Retry Count: " + chartLoadRetryCount);
        android.util.Log.d("CoinDetail", "━━━━━━━━━━━━━━━━━━━━━━");
        
        // 캐시 확인
        CachedChartData cached = chartCache.get(cacheKey);
        if (cached != null && cached.isValid()) {
            android.util.Log.d("CoinDetail", "📦 Using cached data for " + coinType + " (" + days + " days)");
            updateChart(cached.entries);
            hideChartError();
            // 캐시 사용 시에는 로딩 표시 안 함
            return;
        }
        
        android.util.Log.d("CoinDetail", "🌐 Fetching fresh data for: " + coinType + ", days: " + days);
        
        // 에러 메시지 숨김
        hideChartError();
        
        // 첫 로딩 시에만 로딩 인디케이터 표시
        showChartLoading();
        
        // 10초 타임아웃 설정
        final Runnable timeoutRunnable = new Runnable() {
            @Override
            public void run() {
                if (binding.chartLoading.getVisibility() == View.VISIBLE) {
                    android.util.Log.e("CoinDetail", "⏰ Chart loading timeout!");
                    hideChartLoading();
                    showChartError();
                    chartLoadRetryCount = 0; // 리셋
                }
            }
        };
        chartTimeoutHandler.postDelayed(timeoutRunnable, 10000); // 10초
        
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    android.util.Log.d("CoinDetail", "🌐 API Request sent");
                    
                    OkHttpClient client = new OkHttpClient();
                    
                    // 코인 ID 매핑
                    String coinId = getCoinGeckoId(coinType);
                    
                    // 백엔드 차트 API (캐싱된 데이터)
                    String url = String.format(
                        "%scrypto/chart/%s/%s",
                        com.torocus23.network.BaseUrl.url, coinId, days
                    );
                    
                    android.util.Log.d("CoinDetail", "🔗 Backend Chart URL: " + url);
                    
                    Request request = new Request.Builder()
                        .url(url)
                        .build();
                    
                    Response response = client.newCall(request).execute();
                    
                    android.util.Log.d("CoinDetail", "📥 API Response received: " + response.code());
                    
                    // 타임아웃 취소
                    chartTimeoutHandler.removeCallbacks(timeoutRunnable);
                    
                    if (response.isSuccessful()) {
                        String jsonData = response.body().string();
                        android.util.Log.d("CoinDetail", "📦 Response size: " + jsonData.length() + " bytes");
                        
                        JSONObject jsonObject = new JSONObject(jsonData);
                        JSONArray prices = jsonObject.getJSONArray("prices");
                        
                        android.util.Log.d("CoinDetail", "📈 Price data points: " + prices.length());
                        
                        // 차트 데이터 생성
                        List<Entry> entries = new ArrayList<>();
                        for (int i = 0; i < prices.length(); i++) {
                            JSONArray point = prices.getJSONArray(i);
                            long timestamp = point.getLong(0);
                            double price = point.getDouble(1);
                            entries.add(new Entry(i, (float) price));
                        }
                        
                        // 캐시에 저장
                        chartCache.put(cacheKey, new CachedChartData(entries));
                        android.util.Log.d("CoinDetail", "💾 Cached " + entries.size() + " data points for " + cacheKey);
                        
                        // 재시도 카운트 리셋
                        chartLoadRetryCount = 0;
                        
                        // UI 스레드에서 차트 업데이트
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                hideChartLoading();
                                hideChartError();
                                updateChart(entries);
                                android.util.Log.d("CoinDetail", "✅ Chart updated successfully!");
                            }
                        });
                    } else if (response.code() == 429) {
                        // Rate Limit 초과 - 재시도 또는 캐시 사용
                        android.util.Log.w("CoinDetail", "⚠️ Rate limit exceeded (429) for " + cacheKey);
                        
                        if (chartLoadRetryCount < MAX_RETRY) {
                            chartLoadRetryCount++;
                            android.util.Log.d("CoinDetail", "🔄 Retrying... (" + chartLoadRetryCount + "/" + MAX_RETRY + ")");
                            
                            // 5초 후 재시도 (Rate Limit 회복 대기)
                            Thread.sleep(5000);
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    loadChartData(days);
                                }
                            });
                        } else {
                            // 최대 재시도 초과 - 더미 데이터 표시
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    hideChartLoading();
                                    CachedChartData expiredCache = chartCache.get(cacheKey);
                                    if (expiredCache != null) {
                                        // 오래된 캐시 사용
                                        hideChartError();
                                        updateChart(expiredCache.entries);
                                        Toast.makeText(CoinDetailActivity.this, 
                                            getString(R.string.showing_cached_data), Toast.LENGTH_SHORT).show();
                                    } else {
                                        // 캐시도 없으면 더미 데이터 표시
                                        showDummyChart(coinType);
                                    }
                                    chartLoadRetryCount = 0;
                                }
                            });
                        }
                    } else {
                        // 기타 API 오류 - 재시도
                        android.util.Log.e("CoinDetail", "❌ API Error: " + response.code() + " " + response.message());
                        
                        if (chartLoadRetryCount < MAX_RETRY) {
                            chartLoadRetryCount++;
                            android.util.Log.d("CoinDetail", "🔄 Retrying... (" + chartLoadRetryCount + "/" + MAX_RETRY + ")");
                            
                            // 2초 후 재시도 (일반 오류)
                            Thread.sleep(2000);
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    loadChartData(days);
                                }
                            });
                        } else {
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    hideChartLoading();
                                    showRateLimitError();
                                    chartLoadRetryCount = 0;
                                }
                            });
                        }
                    }
                } catch (Exception e) {
                    android.util.Log.e("CoinDetail", "💥 Error loading chart", e);
                    
                    // 타임아웃 취소
                    chartTimeoutHandler.removeCallbacks(timeoutRunnable);
                    
                    // 재시도 또는 에러 표시
                    if (chartLoadRetryCount < MAX_RETRY) {
                        chartLoadRetryCount++;
                        android.util.Log.d("CoinDetail", "🔄 Retrying after exception... (" + chartLoadRetryCount + "/" + MAX_RETRY + ")");
                        
                        try {
                            Thread.sleep(2000);
                        } catch (InterruptedException ie) {
                            ie.printStackTrace();
                        }
                        
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                loadChartData(days);
                            }
                        });
                    } else {
                        // 에러 발생 시 캐시 사용 시도
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                hideChartLoading();
                                CachedChartData expiredCache = chartCache.get(cacheKey);
                                if (expiredCache != null) {
                                    hideChartError();
                                    updateChart(expiredCache.entries);
                                    Toast.makeText(CoinDetailActivity.this, 
                                        getString(R.string.network_error_cached_data), Toast.LENGTH_SHORT).show();
                                } else {
                                    // 캐시도 없으면 더미 데이터 표시
                                    showDummyChart(coinType);
                                }
                                chartLoadRetryCount = 0;
                            }
                        });
                    }
                }
            }
        }).start();
    }
    
    /**
     * 차트 업데이트
     */
    private void updateChart(List<Entry> entries) {
        android.util.Log.d("CoinDetail", "🎨 updateChart called with entries: " + (entries == null ? "null" : entries.size()));
        
        if (entries == null || entries.isEmpty()) {
            android.util.Log.w("CoinDetail", "⚠️ Empty chart data! Setting no data text");
            binding.priceChart.setNoDataText(getString(R.string.chart_loading));
            binding.priceChart.setNoDataTextColor(getResources().getColor(R.color.text_secondary));
            binding.priceChart.invalidate();
            return;
        }
        
        android.util.Log.d("CoinDetail", "✅ Creating LineDataSet with " + entries.size() + " entries");
        LineDataSet dataSet = new LineDataSet(entries, "Price");
        
        // 라인 스타일 - CHRONOMANCER 블루
        int primaryColor = getResources().getColor(R.color.colorPrimary);
        dataSet.setColor(primaryColor);
        dataSet.setLineWidth(2f);
        dataSet.setDrawCircles(false);
        dataSet.setDrawValues(false);
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        dataSet.setCubicIntensity(0.2f);
        
        // 그라데이션 채우기
        dataSet.setDrawFilled(true);
        dataSet.setFillColor(primaryColor);
        dataSet.setFillAlpha(50);
        
        LineData lineData = new LineData(dataSet);
        binding.priceChart.setData(lineData);
        binding.priceChart.animateX(1000);
        binding.priceChart.invalidate();
        
        android.util.Log.d("CoinDetail", "🎉 Chart updated successfully!");
        
        // 최신 가격 가져오기 (차트의 마지막 데이터 포인트)
        Entry lastEntry = entries.get(entries.size() - 1);
        double latestPrice = lastEntry.getY();
        
        android.util.Log.d("CoinDetail", "📊 Latest price from chart: $" + latestPrice);
        
        // 현재 가격 업데이트
        currentPrice = latestPrice;
        
        // USD 가치 재계산
        updateUsdValue(balance, currentPrice);
        
        // 가격 표시 업데이트
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                binding.tvCurrentPrice.setText(formatPrice(currentPrice));
            }
        });
    }
    
    /**
     * CoinGecko API 코인 ID 매핑
     */
    private String getCoinGeckoId(String coinType) {
        // 4개 코인만 지원: USDT_TRC20, TRX, CNM, BNB
        switch (coinType) {
            case "USDT_TRC20":
                return "tether";
            case "TRX":
                return "tron";
            case "BNB":
                return "binancecoin";
            case "CNM":
                // CNM은 CoinGecko에 없을 수 있으므로 BNB를 기본값으로 사용
                // 또는 CNM 전용 가격 API를 사용할 수 있음
                return "binancecoin"; // 임시로 BNB 사용
            default:
                return "tether"; // Default to USDT
        }
    }
    
    /**
     * 차트 탭 선택 업데이트
     */
    private void updateChartTabSelection(TextView selectedTab) {
        // 모든 탭 기본 색상으로 변경
        int textSecondaryColor = getResources().getColor(R.color.text_secondary);
        binding.tvChart7d.setTextColor(textSecondaryColor);
        binding.tvChart30d.setTextColor(textSecondaryColor);
        binding.tvChart90d.setTextColor(textSecondaryColor);
        
        // 선택된 탭만 강조 색상
        int primaryColor = getResources().getColor(R.color.colorPrimary);
        selectedTab.setTextColor(primaryColor);
    }
    
    /**
     * 차트 로딩 시작
     */
    private void showChartLoading() {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                binding.chartLoading.setVisibility(View.VISIBLE);
                binding.priceChart.setAlpha(0.3f); // 차트를 반투명하게
            }
        });
    }
    
    /**
     * 차트 로딩 완료
     */
    private void hideChartLoading() {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                binding.chartLoading.setVisibility(View.GONE);
                binding.priceChart.setAlpha(1.0f); // 차트를 불투명하게
            }
        });
    }
    
    /**
     * 차트 에러 메시지 표시
     */
    private void showChartError() {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                binding.tvChartError.setVisibility(View.VISIBLE);
                binding.priceChart.setVisibility(View.GONE);
            }
        });
    }
    
    /**
     * 차트 에러 메시지 숨김
     */
    private void hideChartError() {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                binding.tvChartError.setVisibility(View.GONE);
                binding.priceChart.setVisibility(View.VISIBLE);
            }
        });
    }
    
    /**
     * USD 가치 계산 및 업데이트
     */
    private void updateUsdValue(double balance, double price) {
        double usdValue = balance * price;
        
        android.util.Log.d("CoinDetail", "💵 USD Value Calculation:");
        android.util.Log.d("CoinDetail", "  " + balance + " × $" + price + " = $" + usdValue);
        
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                binding.tvBalanceUsd.setText(String.format("≈ $%.2f", usdValue));
            }
        });
    }
    
    /**
     * 가격 형식 지정 (가격대에 따라 소수점 자리수 조정)
     */
    private String formatPrice(double price) {
        if (price < 0.01) {
            // $0.001234 (소수점 6자리)
            return String.format("$%.6f", price);
        } else if (price < 1) {
            // $0.1234 (소수점 4자리)
            return String.format("$%.4f", price);
        } else if (price < 100) {
            // $12.34 (소수점 2자리)
            return String.format("$%.2f", price);
        } else if (price < 10000) {
            // $1,234.56 (소수점 2자리 + 천 단위 구분)
            return String.format("$%,.2f", price);
        } else {
            // $65,432.12 (소수점 2자리 + 천 단위 구분)
            return String.format("$%,.2f", price);
        }
    }
    
    /**
     * 더미 차트 데이터 생성 및 표시 (Rate Limit 초과 시 폴백)
     */
    private void showDummyChart(String coinType) {
        android.util.Log.d("CoinDetail", "📊 Showing dummy chart data for " + coinType);
        
        List<Entry> dummyEntries = new ArrayList<>();
        
        // 현재 가격을 기준으로 약간의 변동 추가
        float basePrice = (float) currentPrice;
        
        // 기본 가격이 0이면 코인 타입별 기본값 사용
        if (basePrice == 0) {
            switch (coinType) {
                // 4개 코인만 지원: USDT_TRC20, TRX, CNM, BNB
                case "USDT_TRC20":
                    basePrice = 1f;
                    break;
                case "TRX":
                    basePrice = 0.32f;
                    break;
                case "BNB":
                    basePrice = 580f;
                    break;
                case "CNM":
                    basePrice = 0.1f; // CNM 기본 가격 (실제 가격으로 교체 필요)
                    break;
                default:
                    basePrice = 1f;
            }
        }
        
        // 7일 데이터 (168개 포인트, 1시간 간격)
        for (int i = 0; i < 168; i++) {
            // 랜덤 변동 (-3% ~ +3%)
            float variation = (float) (Math.random() * 0.06 - 0.03);
            float price = basePrice * (1 + variation);
            dummyEntries.add(new Entry(i, price));
        }
        
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                hideChartLoading();
                hideChartError();
                updateChart(dummyEntries);
                Toast.makeText(CoinDetailActivity.this, 
                    "샘플 차트 데이터 (실제 가격: " + formatPrice(currentPrice) + ")", 
                    Toast.LENGTH_SHORT).show();
                android.util.Log.d("CoinDetail", "✅ Dummy chart displayed successfully!");
            }
        });
    }
    
    /**
     * Rate Limit 전용 에러 메시지 표시
     */
    private void showRateLimitError() {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (binding.tvChartError != null) {
                    binding.tvChartError.setText(getString(R.string.chart_rate_limit_error));
                    binding.tvChartError.setVisibility(View.VISIBLE);
                }
                if (binding.priceChart != null) {
                    binding.priceChart.setVisibility(View.GONE);
                }
                android.util.Log.w("CoinDetail", "⚠️ Rate limit error message displayed");
            }
        });
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (binding != null) {
            binding = null;
        }
    }
}

