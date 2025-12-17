package com.torocus23.activitys;

import android.content.Intent;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;

import com.torocus23.R;
import com.torocus23.base.BaseActivity;
import com.torocus23.model.AssetsBean;
import com.torocus23.model.BaseInfo;
import com.torocus23.model.UserBean;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;
import com.torocus23.view.TransferDialog;
import com.torocus23.view.TransferDialog.Builder.OntemClickListener;
import com.torocus23.databinding.ActivityAssetTransferBinding;

/**
 * 资产划转
 */
public class AssetTransferActivity extends BaseActivity {
    private ActivityAssetTransferBinding binding;
    private boolean exchange;
    private int type =1;//（1usdt->游戏金 2游戏金->usdt  4返利金->usdt  6返利金->游戏금）
    private UserBean user;
    private AssetsBean assetsBean; // 실시간 자산 정보
    
    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }
    
    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivityAssetTransferBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
    }

    @Override
    public void initData() {
        setStatusBar(STATUSBAR_COLOR);
        binding.titleLayout.title.setText(getResources().getString(R.string.asset_transfer));
        binding.titleLayout.titleRight.setText(getResources().getString(R.string.details));
        user = (UserBean)getIntent().getSerializableExtra("user");
        
        // 실시간 자산 로드
        loadRealTimeAssets();
        setupClickListeners();
    }
    
    private void setupClickListeners() {
        binding.titleLayout.back.setOnClickListener(v -> {
            if(FastClickUtils.isFastClick()) return;
            finish();
        });
        
        binding.titleLayout.titleRight.setOnClickListener(v -> {
            if(FastClickUtils.isFastClick()) return;
            startActivity(new Intent(this,TransferRecordsActivity.class));
        });
        
        binding.exchange.setOnClickListener(v -> {
            if(FastClickUtils.isFastClick()) return;
            TransferDialog.Builder transferDialog = new TransferDialog.Builder(this);
            transferDialog.create().show();
            transferDialog.setOnItemClickListener(new OntemClickListener() {
                @Override
                public void onClick(int types) {
                    type = types;
                    if(type == 1){
                        // USDT → 게임자산
                        binding.tvFrom.setText(getResources().getString(R.string.torocus_asset));
                        binding.tvTo.setText(getResources().getString(R.string.game_assets));
                    }else if(type == 2){
                        // 게임자산 → USDT
                        binding.tvFrom.setText(getResources().getString(R.string.game_assets));
                        binding.tvTo.setText(getResources().getString(R.string.torocus_asset));
                    }else if(type == 4){
                        // 나의수익 → USDT
                        binding.tvFrom.setText(getResources().getString(R.string.rebate_assets));
                        binding.tvTo.setText(getResources().getString(R.string.torocus_asset));
                    }else if(type == 6){
                        // 나의수익 → 게임자산
                        binding.tvFrom.setText(getResources().getString(R.string.rebate_assets));
                        binding.tvTo.setText(getResources().getString(R.string.game_assets));
                    }
                    // 타입 변경 시 잔액 표시 업데이트
                    updateBalanceDisplay();
                }
            });
        });
        
        binding.sure.setOnClickListener(v -> {
            if(FastClickUtils.isFastClick()) return;
            if(TextUtils.isEmpty(binding.etNumber.getText().toString().trim())){
                showShortToast(getResources().getString(R.string.please_input_transfer_number));
                return;
            }
            transfer();
        });
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // 화면 복귀 시 실시간 자산 재로드
        loadRealTimeAssets();
    }
    
    /**
     * 실시간 자산 정보 로드 (API 호출)
     */
    private void loadRealTimeAssets() {
        RetrofitManager.getApiService().getWalletInfo(ShareUtils.getString(this, "sessionId", ""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<AssetsBean>(this) {
                    @Override
                    public void onSuccess(BaseInfo<AssetsBean> baseInfo) {
                        assetsBean = baseInfo.getData();
                        updateBalanceDisplay();
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        if(code == 401){
                            LogoutUtils.logout(AssetTransferActivity.this);
                        } else {
                            // 실패 시 기존 UserBean 데이터 사용
                            if(user != null){
                                try {
                                    double balance = Double.parseDouble(user.getTorocusBalance());
                                    binding.tvAmount.setText(String.format(getResources().getString(R.string.use_number), String.format("%.2f", balance)));
                                } catch (Exception e) {
                                    binding.tvAmount.setText(String.format(getResources().getString(R.string.use_number),user.getTorocusBalance()));
                                }
                            }
                        }
                    }
                });
    }
    
    /**
     * 잔액 표시 업데이트
     */
    private void updateBalanceDisplay() {
        if(assetsBean == null) return;
        
        binding.unit.setText("USDT");
        
        if(type == 1){
            // USDT → 게임자산: 실시간 USDT 잔액 표시
            if(assetsBean.getUsdt() != null && assetsBean.getUsdt().getAmount() != null) {
                try {
                    double balance = Double.parseDouble(assetsBean.getUsdt().getAmount());
                    binding.tvAmount.setText(String.format(getResources().getString(R.string.use_number), String.format("%.2f", balance)));
                } catch (Exception e) {
                    binding.tvAmount.setText(String.format(getResources().getString(R.string.use_number), assetsBean.getUsdt().getAmount()));
                }
            } else {
                // USDT 데이터가 없으면 UserBean 사용
                if(user != null && user.getTorocusBalance() != null){
                    try {
                        double balance = Double.parseDouble(user.getTorocusBalance());
                        binding.tvAmount.setText(String.format(getResources().getString(R.string.use_number), String.format("%.2f", balance)));
                    } catch (Exception e) {
                        binding.tvAmount.setText(String.format(getResources().getString(R.string.use_number), user.getTorocusBalance()));
                    }
                }
            }
        } else if(type == 2){
            // 게임자산 → USDT: 게임자산 잔액 표시
            if(user != null){
                try {
                    double balance = Double.parseDouble(user.getGameBalance());
                    binding.tvAmount.setText(String.format(getResources().getString(R.string.use_number), String.format("%.2f", balance)));
                } catch (Exception e) {
                    binding.tvAmount.setText(String.format(getResources().getString(R.string.use_number),user.getGameBalance()));
                }
            }
        } else if(type == 4){
            // 나의수익 → USDT: 나의수익 잔액 표시
            if(user != null){
                try {
                    double balance = Double.parseDouble(user.getRebateBalance());
                    binding.tvAmount.setText(String.format(getResources().getString(R.string.use_number), String.format("%.2f", balance)));
                } catch (Exception e) {
                    binding.tvAmount.setText(String.format(getResources().getString(R.string.use_number),user.getRebateBalance()));
                }
            }
        } else if(type == 6){
            // 나의수익 → 게임자산: 나의수익 잔액 표시
            if(user != null){
                try {
                    double balance = Double.parseDouble(user.getRebateBalance());
                    binding.tvAmount.setText(String.format(getResources().getString(R.string.use_number), String.format("%.2f", balance)));
                } catch (Exception e) {
                    binding.tvAmount.setText(String.format(getResources().getString(R.string.use_number),user.getRebateBalance()));
                }
            }
        }
    }

    private void transfer(){
        showLoading(getResources().getString(R.string.requesting));
        RetrofitManager.getApiService().transfrTro(binding.etNumber.getText().toString().trim(),type, ShareUtils.getString(this,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<Object>(this) {
                    @Override
                    public void onSuccess(BaseInfo<Object> baseInfo) {
                        hideLoading();
                        showShortToast(baseInfo.getMsg());
                        finish();
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if(code == 401){
                            LogoutUtils.logout(AssetTransferActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });
    }

}
