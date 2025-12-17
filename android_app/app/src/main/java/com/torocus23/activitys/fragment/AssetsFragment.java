package com.torocus23.activitys.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import java.util.concurrent.TimeUnit;
import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;
import org.json.JSONObject;
import org.json.JSONArray;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import java.io.IOException;

import com.torocus23.R;
import com.torocus23.activitys.CoinDetailActivity;
import com.torocus23.base.BaseFragment;
import com.torocus23.im.utils.NumberUtils;
import com.torocus23.model.AssetsBean;
import com.torocus23.model.BaseInfo;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.BaseUrl;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;

import com.torocus23.databinding.FragmentAssetsBinding;

/**
 * 资产
 */
public class AssetsFragment extends BaseFragment {
    private FragmentAssetsBinding binding;

    private AssetsBean assetsBean;
    private double previousPortfolioValue = 0.0;
    
    // 숨김 코인 목록 (strings.xml에서 읽어옴)
    private Set<String> hiddenCoins = new HashSet<>();

    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentAssetsBinding.inflate(inflater, container, false);
        mContext = this;
        return binding.getRoot();
    }

    @Override
    public void initData() {
        binding.refreshLayout.setColorSchemeResources(R.color.colorPrimary);

        binding.refreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                getWalletInfo();
            }
        });
        
        // 숨김 코인 목록 로드
        loadHiddenCoins();
        
        // 숨김 코인 레이아웃 숨기기
        hideCoins();
        
        // 클릭 리스너 설정 (initData에서도 설정)
        setupClickListeners();
    }
    
    /**
     * strings.xml에서 숨김 코인 목록 로드
     */
    private void loadHiddenCoins() {
        String hiddenCoinsStr = getResources().getString(R.string.hidden_coins);
        if (hiddenCoinsStr != null && !hiddenCoinsStr.trim().isEmpty()) {
            String[] coins = hiddenCoinsStr.split(",");
            hiddenCoins.clear();
            for (String coin : coins) {
                String trimmed = coin.trim();
                if (!trimmed.isEmpty()) {
                    hiddenCoins.add(trimmed.toUpperCase());
                }
            }
            android.util.Log.d("AssetsFragment", "🔒 Hidden coins: " + hiddenCoins);
        } else {
            hiddenCoins.clear();
            android.util.Log.d("AssetsFragment", "✅ No hidden coins");
        }
    }
    
    /**
     * 숨김 코인 레이아웃 숨기기
     * 4개 코인만 지원: USDT_TRC20, TRX, CNM, BNB
     * 기타 코인(ETH, BTC, SOL)은 항상 숨김
     */
    private void hideCoins() {
        View rootView = getView();
        if (rootView == null) return;
        
        // ETH, BTC, SOL 항상 숨기기 (4개 코인만 지원)
            View ethLayout = rootView.findViewById(R.id.eth_layout);
            if (ethLayout != null) {
                ethLayout.setVisibility(View.GONE);
            android.util.Log.d("AssetsFragment", "🔒 Hiding ETH (not supported)");
        }
        
            View btcLayout = rootView.findViewById(R.id.btc_layout);
            if (btcLayout != null) {
                btcLayout.setVisibility(View.GONE);
            android.util.Log.d("AssetsFragment", "🔒 Hiding BTC (not supported)");
        }
        
            View solLayout = rootView.findViewById(R.id.sol_layout);
            if (solLayout != null) {
                solLayout.setVisibility(View.GONE);
            android.util.Log.d("AssetsFragment", "🔒 Hiding SOL (not supported)");
        }
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        // View가 완전히 생성되고 렌더링된 후 클릭 리스너 설정
        view.post(new Runnable() {
            @Override
            public void run() {
                setupClickListeners();
            }
        });
    }
    
    /**
     * 코인 레이아웃 클릭 리스너 설정
     */
    private void setupClickListeners() {
        if (binding == null) {
            android.util.Log.e("AssetsFragment", "❌ Binding is null!");
            return;
        }
        
        // ViewBinding의 getRoot()를 사용하여 뷰 찾기
        View rootView = binding.getRoot();
        if (rootView == null) {
            android.util.Log.e("AssetsFragment", "❌ Root view is null!");
            return;
        }
        
        // 4개 코인만 지원: USDT_TRC20, TRX, CNM, BNB
        View usdtLayout = rootView.findViewById(R.id.usdt_layout);
        View trxLayout = rootView.findViewById(R.id.trx_layout);
        View bnbLayout = rootView.findViewById(R.id.bnb_layout);
        View cnmLayout = rootView.findViewById(R.id.cnm_layout);
        // ETH, BTC, SOL은 hideCoins()에서 숨겨짐
        
        android.util.Log.d("AssetsFragment", "🔍 Setting up click listeners...");
        android.util.Log.d("AssetsFragment", "  - USDT Layout: " + (usdtLayout != null ? "Found" : "NULL"));
        android.util.Log.d("AssetsFragment", "  - CNM Layout: " + (cnmLayout != null ? "Found" : "NULL"));
        android.util.Log.d("AssetsFragment", "  - CNM Layout visibility: " + (cnmLayout != null ? cnmLayout.getVisibility() : "N/A"));
        android.util.Log.d("AssetsFragment", "  - CNM Layout clickable: " + (cnmLayout != null ? cnmLayout.isClickable() : "N/A"));
        
        if (usdtLayout != null) {
            usdtLayout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (FastClickUtils.isFastClick()) return;
                    if (assetsBean == null || assetsBean.getUsdt() == null) {
                        showShortToast("데이터를 불러오는 중입니다...");
                        return;
                    }
                    openCoinDetailPage("USDT_TRC20", "USDT", 
                        assetsBean.getUsdt().getAddr(), 
                        parseAmount(assetsBean.getUsdt().getAmount()),
                        parseAmount(assetsBean.getUsdt().getPrice()),
                        parseChange(assetsBean.getUsdt().getChange24h()));
                }
            });
        }
        
        if (trxLayout != null) {
            trxLayout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (FastClickUtils.isFastClick()) return;
                    if (assetsBean == null || assetsBean.getTrx() == null) {
                        showShortToast("데이터를 불러오는 중입니다...");
                        return;
                    }
                    openCoinDetailPage("TRX", "Tron", 
                        assetsBean.getTrx().getAddr(), 
                        parseAmount(assetsBean.getTrx().getAmount()),
                        parseAmount(assetsBean.getTrx().getPrice()),
                        parseChange(assetsBean.getTrx().getChange24h()));
                }
            });
        }
        
        // ETH, BTC는 4개 코인만 지원하므로 제거됨 (hideCoins()에서 숨겨짐)
        
        if (bnbLayout != null) {
            bnbLayout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (FastClickUtils.isFastClick()) return;
                    if (assetsBean == null || assetsBean.getBnb() == null) {
                        showShortToast("데이터를 불러오는 중입니다...");
                        return;
                    }
                    openCoinDetailPage("BNB", "BNB", 
                        assetsBean.getBnb().getAddr(), 
                        parseAmount(assetsBean.getBnb().getAmount()),
                        parseAmount(assetsBean.getBnb().getPrice()),
                        parseChange(assetsBean.getBnb().getChange24h()));
                }
            });
        }
        
        // SOL은 4개 코인만 지원하므로 제거됨 (hideCoins()에서 숨겨짐)
        
        if (cnmLayout != null) {
            android.util.Log.d("AssetsFragment", "✅ CNM Layout found, setting click listener");
            // 다른 코인들과 동일하게 설정
            cnmLayout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    android.util.Log.d("AssetsFragment", "🖱️ CNM Layout clicked!");
                    if (FastClickUtils.isFastClick()) {
                        android.util.Log.d("AssetsFragment", "⚠️ Fast click ignored");
                        return;
                    }
                    
                    // assetsBean이 null이면 데이터 로드 시도
                    if (assetsBean == null) {
                        android.util.Log.w("AssetsFragment", "⚠️ assetsBean is null, loading wallet info...");
                        getWalletInfo();
                        showShortToast("데이터를 불러오는 중입니다...");
                        return;
                    }
                    
                    // CNM 데이터가 없어도 기본값으로 상세 페이지 열기
                    if (assetsBean.getCnm() == null) {
                        android.util.Log.w("AssetsFragment", "⚠️ CNM data is null, opening with default values");
                        openCoinDetailPage("CNM", "Chronomancer", 
                            "",  // 주소 없음
                            0.0,  // 잔액 0
                            0.0,  // 가격 0
                            0.0); // 변동률 0
                        return;
                    }
                    
                    android.util.Log.d("AssetsFragment", "🚀 Opening CNM detail page");
                    android.util.Log.d("AssetsFragment", "  - Address: " + (assetsBean.getCnm().getAddr() != null ? assetsBean.getCnm().getAddr() : "null"));
                    android.util.Log.d("AssetsFragment", "  - Amount: " + (assetsBean.getCnm().getAmount() != null ? assetsBean.getCnm().getAmount() : "null"));
                    openCoinDetailPage("CNM", "Chronomancer", 
                        assetsBean.getCnm().getAddr() != null ? assetsBean.getCnm().getAddr() : "", 
                        parseAmount(assetsBean.getCnm().getAmount()),
                        parseAmount(assetsBean.getCnm().getPrice()),
                        parseChange(assetsBean.getCnm().getChange24h()));
                }
            });
            android.util.Log.d("AssetsFragment", "✅ CNM click listener set successfully");
        } else {
            android.util.Log.e("AssetsFragment", "❌ CNM Layout is NULL!");
        }
    }
    
    /**
     * 코인 상세 페이지 열기
     */
    private void openCoinDetailPage(String coinType, String coinName, String address, 
                                    double balance, double price, double change24h) {
        CoinDetailActivity.launch(getContext(), coinType, coinName, address, balance, price, change24h);
    }
    
    /**
     * 변동률 파싱 (문자열에서 숫자만 추출)
     */
    private double parseChange(String changeText) {
        if (changeText == null || changeText.isEmpty()) return 0.0;
        try {
            // "+2.34%" 또는 "-1.23%" 형식에서 숫자만 추출
            String numericStr = changeText.replace("+", "").replace("%", "").trim();
            return Double.parseDouble(numericStr);
        } catch (Exception e) {
            return 0.0;
        }
    }

    /**
     * 获取资产详情
     */
    private void getWalletInfo() {
        showLoading(getResources().getString(R.string.loading));
        RetrofitManager.getApiService().getWalletInfo(ShareUtils.getString(getContext(), "sessionId", ""))
                .timeout(600, TimeUnit.SECONDS) // 10분 타임아웃 설정
                .compose(RxHelper.observableIO2Main(getContext()))
                .subscribe(new BaseObserver<AssetsBean>(getContext()) {
                    @Override
                    public void onSuccess(BaseInfo<AssetsBean> baseInfo) {
                        binding.refreshLayout.setRefreshing(false);
                        try {
                            hideLoading();
                            assetsBean = baseInfo.getData();
                            if (assetsBean != null) {
                                binding.total.setText("$" + NumberUtils.dataFormat(assetsBean.getTotal()));
                                
                                // USDT (TRC20)
                                if (assetsBean.getUsdt() != null) {
                                    binding.tvUsdtName.setText("USDT");
                                    binding.tvUsdtAmount.setText(NumberUtils.dataFormat(assetsBean.getUsdt().getAmount()));
                                    String initialUsdValue = NumberUtils.dataFormat(assetsBean.getUsdt().getMayeqlrmb());
                                    binding.tvUsdtRmb.setText("≈$" + initialUsdValue);
                                    android.util.Log.d("AssetsFragment", "📥 USDT Initial Data - Amount: " + assetsBean.getUsdt().getAmount() + ", USD Value: $" + assetsBean.getUsdt().getMayeqlrmb());
                                    // 가격과 변동률 업데이트
                                    if (assetsBean.getUsdt().getPrice() != null) {
                                        binding.tvUsdtPrice.setText(assetsBean.getUsdt().getPrice());
                                    }
                                    if (assetsBean.getUsdt().getChange24h() != null) {
                                        binding.tvUsdtChange.setText(assetsBean.getUsdt().getChange24h());
                                        // 변동률에 따라 색상 변경
                                        if (assetsBean.getUsdt().getChange24h().startsWith("+")) {
                                            binding.tvUsdtChange.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                                        } else {
                                            binding.tvUsdtChange.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                                        }
                                    }
                                }
                                
                                // TRX
                                if (assetsBean.getTrx() != null) {
                                    binding.tvTrxName.setText("TRX");
                                    binding.tvTrxAmount.setText(NumberUtils.dataFormat(assetsBean.getTrx().getAmount()));
                                    String initialUsdValue = NumberUtils.dataFormat(assetsBean.getTrx().getMayeqlrmb());
                                    binding.tvTrxRmb.setText("≈$" + initialUsdValue);
                                    android.util.Log.d("AssetsFragment", "📥 TRX Initial Data - Amount: " + assetsBean.getTrx().getAmount() + ", USD Value: $" + assetsBean.getTrx().getMayeqlrmb());
                                    // 가격과 변동률 업데이트
                                    if (assetsBean.getTrx().getPrice() != null) {
                                        binding.tvTrxPrice.setText(assetsBean.getTrx().getPrice());
                                    }
                                    if (assetsBean.getTrx().getChange24h() != null) {
                                        binding.tvTrxChange.setText(assetsBean.getTrx().getChange24h());
                                        // 변동률에 따라 색상 변경
                                        if (assetsBean.getTrx().getChange24h().startsWith("+")) {
                                            binding.tvTrxChange.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                                        } else {
                                            binding.tvTrxChange.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                                        }
                                    }
                                }
                                
                                // ETH, BTC는 4개 코인만 지원하므로 제거됨
                                // (이미 hideCoins()에서 레이아웃이 숨겨짐)
                                
                                // BNB
                                if (assetsBean.getBnb() != null) {
                                    binding.tvBnbName.setText("BNB");
                                    binding.tvBnbAmount.setText(NumberUtils.dataFormat(assetsBean.getBnb().getAmount()));
                                    String initialUsdValue = NumberUtils.dataFormat(assetsBean.getBnb().getMayeqlrmb());
                                    binding.tvBnbRmb.setText("≈$" + initialUsdValue);
                                    android.util.Log.d("AssetsFragment", "📥 BNB Initial Data - Amount: " + assetsBean.getBnb().getAmount() + ", USD Value: $" + assetsBean.getBnb().getMayeqlrmb());
                                    // 가격과 변동률 업데이트
                                    if (assetsBean.getBnb().getPrice() != null) {
                                        binding.tvBnbPrice.setText(assetsBean.getBnb().getPrice());
                                    }
                                    if (assetsBean.getBnb().getChange24h() != null) {
                                        binding.tvBnbChange.setText(assetsBean.getBnb().getChange24h());
                                        // 변동률에 따라 색상 변경
                                        if (assetsBean.getBnb().getChange24h().startsWith("+")) {
                                            binding.tvBnbChange.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                                        } else {
                                            binding.tvBnbChange.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                                        }
                                    }
                                }
                                
                                // SOL은 4개 코인만 지원하므로 제거됨
                                // (이미 hideCoins()에서 레이아웃이 숨겨짐)
                                
                                // CNM (BSC BEP-20)
                                if (assetsBean.getCnm() != null) {
                                    binding.tvCnmName.setText("CNM");
                                    binding.tvCnmAmount.setText(NumberUtils.dataFormat(assetsBean.getCnm().getAmount()));
                                    String initialUsdValue = NumberUtils.dataFormat(assetsBean.getCnm().getMayeqlrmb());
                                    binding.tvCnmRmb.setText("≈$" + initialUsdValue);
                                    android.util.Log.d("AssetsFragment", "📥 CNM Initial Data - Amount: " + assetsBean.getCnm().getAmount() + ", USD Value: $" + assetsBean.getCnm().getMayeqlrmb());
                                    // 가격과 변동률 업데이트
                                    if (assetsBean.getCnm().getPrice() != null) {
                                        binding.tvCnmPrice.setText(assetsBean.getCnm().getPrice());
                                    }
                                    if (assetsBean.getCnm().getChange24h() != null) {
                                        binding.tvCnmChange.setText(assetsBean.getCnm().getChange24h());
                                        // 변동률에 따라 색상 변경
                                        if (assetsBean.getCnm().getChange24h().startsWith("+")) {
                                            binding.tvCnmChange.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                                        } else {
                                            binding.tvCnmChange.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                                        }
                                    }
                                }
                            }
                            
                            // 지갑 정보 로드 성공 후 실시간 가격 가져오기
                            android.util.Log.d("AssetsFragment", "✅ Wallet info loaded, now fetching crypto prices...");
                            fetchCryptoPrices();
                            
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        binding.refreshLayout.setRefreshing(false);
                        hideLoading();
                        if (code == 401) {
                            LogoutUtils.logout(getContext());
                        } else {
                            showShortToast(errorMsg);
                        }
                    }
                });
    }

    @Override
    public void onResume() {
        super.onResume();
        getWalletInfo();
        // fetchCryptoPrices()는 getWalletInfo() 성공 후 호출됨
    }

    /**
     * 실시간 암호화폐 가격 정보 가져오기
     * 백엔드 API를 통해 캐싱된 가격 데이터를 가져옴
     */
    private void fetchCryptoPrices() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    OkHttpClient client = new OkHttpClient();
                    // 백엔드 가격 API (캐싱된 데이터, 인증 불필요)
                    String url = BaseUrl.url + "crypto/prices";
                    
                    android.util.Log.d("AssetsFragment", "📡 Fetching prices from: " + url);
                    
                    Request request = new Request.Builder()
                            .url(url)
                            .build();
                    
                    Response response = client.newCall(request).execute();
                    if (response.isSuccessful()) {
                        String jsonData = response.body().string();
                        android.util.Log.d("AssetsFragment", "✅ Price API Response: " + jsonData);
                        
                        JSONObject responseObject = new JSONObject(jsonData);
                        
                        // 응답 구조: {"ok": true, "code": "200", "msg": "성공", "data": {...}}
                        if (responseObject.optBoolean("ok", false)) {
                            JSONObject dataObject = responseObject.getJSONObject("data");
                            
                            // UI 스레드에서 업데이트
                            getActivity().runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    updatePriceData(dataObject);
                                }
                            });
                        } else {
                            android.util.Log.e("AssetsFragment", "❌ API Error: " + responseObject.optString("msg"));
                        }
                    } else {
                        android.util.Log.e("AssetsFragment", "❌ HTTP Error: " + response.code());
                    }
                } catch (Exception e) {
                    android.util.Log.e("AssetsFragment", "❌ Exception fetching prices", e);
                    e.printStackTrace();
                }
            }
        }).start();
    }

    /**
     * 가격 데이터 업데이트
     */
    private void updatePriceData(JSONObject priceData) {
        try {
            double totalPortfolioValue = 0.0;
            
            // BTC, ETH는 4개 코인만 지원하므로 제거됨
            
            // USDT
            if (priceData.has("tether")) {
                JSONObject usdt = priceData.getJSONObject("tether");
                double price = usdt.getDouble("usd");
                double change24h = usdt.getDouble("usd_24h_change");
                double coinValue = updateCoinPrice("USDT", price, change24h);
                totalPortfolioValue += coinValue;
            }
            
            // TRX
            if (priceData.has("tron")) {
                JSONObject trx = priceData.getJSONObject("tron");
                double price = trx.getDouble("usd");
                double change24h = trx.getDouble("usd_24h_change");
                double coinValue = updateCoinPrice("TRX", price, change24h);
                totalPortfolioValue += coinValue;
            }
            
            // BNB
            if (priceData.has("binancecoin")) {
                JSONObject bnb = priceData.getJSONObject("binancecoin");
                double price = bnb.getDouble("usd");
                double change24h = bnb.getDouble("usd_24h_change");
                double coinValue = updateCoinPrice("BNB", price, change24h);
                totalPortfolioValue += coinValue;
            }
            
            // SOL은 4개 코인만 지원하므로 제거됨
            
            // 총 포트폴리오 가치 업데이트
            updateTotalPortfolioValue(totalPortfolioValue);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 개별 코인 가격 업데이트
     */
    private double updateCoinPrice(String coinName, double price, double change24h) {
        String priceText = String.format("$%.2f", price);
        String changeText = String.format("%+.2f%%", change24h);
        double coinValue = 0.0;
        
        // AssetsBean에 가격 정보 저장 및 수량 대비 가치 계산
        if (assetsBean != null) {
            // 4개 코인만 지원: USDT_TRC20, TRX, CNM, BNB
            switch (coinName) {
                // BTC, ETH는 지원하지 않음
                case "USDT":
                    if (assetsBean.getUsdt() != null) {
                        assetsBean.getUsdt().setPrice(priceText);
                        assetsBean.getUsdt().setChange24h(changeText);
                        double usdtAmount = parseAmount(assetsBean.getUsdt().getAmount());
                        coinValue = usdtAmount * price;
                        String calculatedValue = String.format("%.2f", coinValue);
                        assetsBean.getUsdt().setMayeqlrmb(calculatedValue);
                        android.util.Log.d("AssetsFragment", "💰 USDT Update: " + usdtAmount + " × $" + price + " = $" + calculatedValue);
                    }
                    break;
                case "TRX":
                    if (assetsBean.getTrx() != null) {
                        assetsBean.getTrx().setPrice(priceText);
                        assetsBean.getTrx().setChange24h(changeText);
                        double trxAmount = parseAmount(assetsBean.getTrx().getAmount());
                        coinValue = trxAmount * price;
                        String calculatedValue = String.format("%.2f", coinValue);
                        assetsBean.getTrx().setMayeqlrmb(calculatedValue);
                        android.util.Log.d("AssetsFragment", "💰 TRX Update: " + trxAmount + " × $" + price + " = $" + calculatedValue);
                    }
                    break;
                case "BNB":
                    if (assetsBean.getBnb() != null) {
                        assetsBean.getBnb().setPrice(priceText);
                        assetsBean.getBnb().setChange24h(changeText);
                        double bnbAmount = parseAmount(assetsBean.getBnb().getAmount());
                        coinValue = bnbAmount * price;
                        String calculatedValue = String.format("%.2f", coinValue);
                        assetsBean.getBnb().setMayeqlrmb(calculatedValue);
                        android.util.Log.d("AssetsFragment", "💰 BNB Update: " + bnbAmount + " × $" + price + " = $" + calculatedValue);
                    }
                    break;
                // SOL은 지원하지 않음
                case "CNM":
                    if (assetsBean.getCnm() != null) {
                        assetsBean.getCnm().setPrice(priceText);
                        assetsBean.getCnm().setChange24h(changeText);
                        double cnmAmount = parseAmount(assetsBean.getCnm().getAmount());
                        coinValue = cnmAmount * price;
                        String calculatedValue = String.format("%.2f", coinValue);
                        assetsBean.getCnm().setMayeqlrmb(calculatedValue);
                        android.util.Log.d("AssetsFragment", "💰 CNM Update: " + cnmAmount + " × $" + price + " = $" + calculatedValue);
                    }
                    break;
            }
        }
        
        // UI 업데이트는 레이아웃에서 직접 처리
        updatePriceUI(coinName, priceText, changeText);
        
        return coinValue;
    }

    /**
     * 가격 UI 업데이트
     */
    private void updatePriceUI(String coinName, String price, String change) {
        // UI 스레드에서 직접 TextView 업데이트
        switch (coinName) {
            case "BTC":
                // 숨김 코인이 아닌 경우에만 UI 업데이트
                if (!hiddenCoins.contains("BTC")) {
                    if (binding.tvBtcPrice != null) binding.tvBtcPrice.setText(price);
                    if (binding.tvBtcChange != null) {
                        binding.tvBtcChange.setText(change);
                        if (change.startsWith("+")) {
                            binding.tvBtcChange.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                        } else {
                            binding.tvBtcChange.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                        }
                    }
                    // 총 가치 업데이트
                    if (assetsBean != null && assetsBean.getBtc() != null && binding.tvBtcRmb != null) {
                        String usdValue = assetsBean.getBtc().getMayeqlrmb();
                        binding.tvBtcRmb.setText("≈$" + usdValue);
                        android.util.Log.d("AssetsFragment", "🖼️ BTC UI Updated: ≈$" + usdValue);
                    }
                }
                break;
            case "ETH":
                // 숨김 코인이 아닌 경우에만 UI 업데이트
                if (!hiddenCoins.contains("ETH")) {
                    if (binding.tvEthPrice != null) binding.tvEthPrice.setText(price);
                    if (binding.tvEthChange != null) {
                        binding.tvEthChange.setText(change);
                        if (change.startsWith("+")) {
                            binding.tvEthChange.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                        } else {
                            binding.tvEthChange.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                        }
                    }
                    // 총 가치 업데이트
                    if (assetsBean != null && assetsBean.getEth() != null && binding.tvEthRmb != null) {
                        String usdValue = assetsBean.getEth().getMayeqlrmb();
                        binding.tvEthRmb.setText("≈$" + usdValue);
                        android.util.Log.d("AssetsFragment", "🖼️ ETH UI Updated: ≈$" + usdValue);
                    }
                }
                break;
            case "USDT":
                if (binding.tvUsdtPrice != null) binding.tvUsdtPrice.setText(price);
                if (binding.tvUsdtChange != null) {
                    binding.tvUsdtChange.setText(change);
                    if (change.startsWith("+")) {
                        binding.tvUsdtChange.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                    } else {
                        binding.tvUsdtChange.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                    }
                }
                // 총 가치 업데이트
                if (assetsBean != null && assetsBean.getUsdt() != null && binding.tvUsdtRmb != null) {
                    String usdValue = assetsBean.getUsdt().getMayeqlrmb();
                    binding.tvUsdtRmb.setText("≈$" + usdValue);
                    android.util.Log.d("AssetsFragment", "🖼️ USDT UI Updated: ≈$" + usdValue);
                }
                break;
            case "TRX":
                if (binding.tvTrxPrice != null) binding.tvTrxPrice.setText(price);
                if (binding.tvTrxChange != null) {
                    binding.tvTrxChange.setText(change);
                    if (change.startsWith("+")) {
                        binding.tvTrxChange.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                    } else {
                        binding.tvTrxChange.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                    }
                }
                // 총 가치 업데이트
                if (assetsBean != null && assetsBean.getTrx() != null && binding.tvTrxRmb != null) {
                    String usdValue = assetsBean.getTrx().getMayeqlrmb();
                    binding.tvTrxRmb.setText("≈$" + usdValue);
                    android.util.Log.d("AssetsFragment", "🖼️ TRX UI Updated: ≈$" + usdValue);
                }
                break;
            case "BNB":
                if (binding.tvBnbPrice != null) binding.tvBnbPrice.setText(price);
                if (binding.tvBnbChange != null) {
                    binding.tvBnbChange.setText(change);
                    if (change.startsWith("+")) {
                        binding.tvBnbChange.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                    } else {
                        binding.tvBnbChange.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                    }
                }
                // 총 가치 업데이트
                if (assetsBean != null && assetsBean.getBnb() != null && binding.tvBnbRmb != null) {
                    String usdValue = assetsBean.getBnb().getMayeqlrmb();
                    binding.tvBnbRmb.setText("≈$" + usdValue);
                    android.util.Log.d("AssetsFragment", "🖼️ BNB UI Updated: ≈$" + usdValue);
                }
                break;
            case "SOL":
                // 숨김 코인이 아닌 경우에만 UI 업데이트
                if (!hiddenCoins.contains("SOL")) {
                    if (binding.tvSolPrice != null) binding.tvSolPrice.setText(price);
                    if (binding.tvSolChange != null) {
                        binding.tvSolChange.setText(change);
                        if (change.startsWith("+")) {
                            binding.tvSolChange.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                        } else {
                            binding.tvSolChange.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                        }
                    }
                    // 총 가치 업데이트
                    if (assetsBean != null && assetsBean.getSol() != null && binding.tvSolRmb != null) {
                        String usdValue = assetsBean.getSol().getMayeqlrmb();
                        binding.tvSolRmb.setText("≈$" + usdValue);
                        android.util.Log.d("AssetsFragment", "🖼️ SOL UI Updated: ≈$" + usdValue);
                    }
                }
                break;
            case "CNM":
                if (binding.tvCnmPrice != null) binding.tvCnmPrice.setText(price);
                if (binding.tvCnmChange != null) {
                    binding.tvCnmChange.setText(change);
                    if (change.startsWith("+")) {
                        binding.tvCnmChange.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                    } else {
                        binding.tvCnmChange.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                    }
                }
                // 총 가치 업데이트
                if (assetsBean != null && assetsBean.getCnm() != null && binding.tvCnmRmb != null) {
                    String usdValue = assetsBean.getCnm().getMayeqlrmb();
                    binding.tvCnmRmb.setText("≈$" + usdValue);
                    android.util.Log.d("AssetsFragment", "🖼️ CNM UI Updated: ≈$" + usdValue);
                }
                break;
        }
    }

    /**
     * 수량 문자열을 double로 변환
     */
    private double parseAmount(String amountStr) {
        try {
            if (amountStr == null || amountStr.isEmpty()) {
                return 0.0;
            }
            return Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    /**
     * 총 포트폴리오 가치 업데이트
     */
    private void updateTotalPortfolioValue(double totalValue) {
        if (binding.total != null) {
            String totalText = String.format("$%.2f", totalValue);
            binding.total.setText(totalText);
            
            // AssetsBean의 total도 업데이트
            if (assetsBean != null) {
                assetsBean.setTotal(String.format("%.2f", totalValue));
            }
            
            // 포트폴리오 변동률과 수익/손실 계산
            updatePortfolioChange(totalValue);
        }
    }

    /**
     * 포트폴리오 변동률과 수익/손실 업데이트
     */
    private void updatePortfolioChange(double currentValue) {
        if (previousPortfolioValue > 0) {
            double changeAmount = currentValue - previousPortfolioValue;
            double changePercentage = (changeAmount / previousPortfolioValue) * 100;
            
            // 변동률 표시
            if (binding.tvPortfolioChange != null) {
                String changeText = String.format("%+.2f%%", changePercentage);
                binding.tvPortfolioChange.setText(changeText);
                
                // 색상 설정
                if (changePercentage >= 0) {
                    binding.tvPortfolioChange.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                } else {
                    binding.tvPortfolioChange.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                }
            }
            
            // 수익/손실 금액 표시
            if (binding.tvPortfolioChangeAmount != null) {
                String changeAmountText = String.format("%+.2f", changeAmount);
                binding.tvPortfolioChangeAmount.setText(changeAmountText);
                
                // 색상 설정
                if (changeAmount >= 0) {
                    binding.tvPortfolioChangeAmount.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                } else {
                    binding.tvPortfolioChangeAmount.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                }
            }
        } else {
            // 첫 번째 로드 시에는 변동률을 0으로 설정
            if (binding.tvPortfolioChange != null) {
                binding.tvPortfolioChange.setText("+0.00%");
                binding.tvPortfolioChange.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
            }
            if (binding.tvPortfolioChangeAmount != null) {
                binding.tvPortfolioChangeAmount.setText("+$0.00");
                binding.tvPortfolioChangeAmount.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
            }
        }
        
        // 현재 값을 이전 값으로 저장
        previousPortfolioValue = currentValue;
    }
}
