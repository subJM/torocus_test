package com.torocus23.view;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.google.android.material.button.MaterialButton;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.zxing.activity.CaptureActivity;
import com.torocus23.R;
import com.torocus23.base.Constant;
import com.torocus23.im.model.WithdrawalAllocationBean;
import com.torocus23.model.BaseInfo;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;
import com.torocus23.util.StartQrCode;
import com.torocus23.view.paypassword.PayOrderFragment;
import com.torocus23.view.paypassword.PayPassWordView;

import com.torocus23.databinding.BottomSheetWithdrawBinding;

import static android.app.Activity.RESULT_OK;

/**
 * 출금 Bottom Sheet
 * - 주소 입력 (QR 스캔 지원)
 * - 금액 입력 및 검증
 * - 수수료 계산
 * - 비밀번호 확인 및 API 호출
 */
public class WithdrawBottomSheet extends BottomSheetDialogFragment implements PayPassWordView.InputCallBack {
    private BottomSheetWithdrawBinding binding;

    private String coinType;
    private String coinName;
    private double balance;
    private double currentPrice;
    private double feeAmount = 1.0; // 기본 수수료
    private String feeMode = "fixed"; // "fixed" or "rate"
    private double minWithdrawAmount = 10.0;

    private PayOrderFragment paymentFragment;

    public static WithdrawBottomSheet newInstance(String coinType, String coinName, double balance, double currentPrice) {
        WithdrawBottomSheet fragment = new WithdrawBottomSheet();
        Bundle args = new Bundle();
        args.putString("coinType", coinType);
        args.putString("coinName", coinName);
        args.putDouble("balance", balance);
        args.putDouble("currentPrice", currentPrice);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = BottomSheetWithdrawBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Arguments 가져오기
        if (getArguments() != null) {
            coinType = getArguments().getString("coinType", "USDT_TRC20");
            coinName = getArguments().getString("coinName", "USDT");
            balance = getArguments().getDouble("balance", 0.0);
            currentPrice = getArguments().getDouble("currentPrice", 0.0);
        }

        initUI();
        setupListeners();
        setupClickListeners();
        loadWithdrawConfig();
    }

    private void initUI() {
        // 제목 설정
        binding.tvTitle.setText(getString(R.string.withdraw_title_format, coinName));

        // 코인 아이콘 설정
        int iconRes = getCoinIconResource(coinType);
        binding.ivCoinIcon.setImageResource(iconRes);

        // 잔액 표시
        binding.tvAvailableBalance.setText(String.format("%.2f", balance));
        binding.tvCoinSymbol.setText(coinName);

        // 수수료 및 받을 금액 초기화
        updateFeeAndReceiveAmount();
    }

    private void setupListeners() {
        // 금액 입력 리스너
        binding.etWithdrawAmount.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateFeeAndReceiveAmount();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }
    
    private void setupClickListeners() {
        binding.btnClose.setOnClickListener(v -> dismiss());
        
        binding.btnScanQr.setOnClickListener(v -> openQRScanner());
        
        binding.btnMaxAmount.setOnClickListener(v -> {
            double maxAmount = balance - feeAmount;
            if (maxAmount < 0) maxAmount = 0;
            binding.etWithdrawAmount.setText(String.format("%.2f", maxAmount));
        });
        
        binding.btnWithdraw.setOnClickListener(v -> validateAndWithdraw());
    }

    private void updateFeeAndReceiveAmount() {
        String amountStr = binding.etWithdrawAmount.getText().toString().trim();
        
        if (TextUtils.isEmpty(amountStr)) {
            binding.tvFeeAmount.setText("0.00 " + coinName);
            binding.tvReceiveAmount.setText("0.00 " + coinName);
            return;
        }

        try {
            double amount = Double.parseDouble(amountStr);
            double fee = calculateFee(amount);
            double receiveAmount = amount - fee;

            if (receiveAmount < 0) {
                receiveAmount = 0;
            }

            binding.tvFeeAmount.setText(String.format("%.2f %s", fee, coinName));
            binding.tvReceiveAmount.setText(String.format("%.2f %s", receiveAmount, coinName));
        } catch (NumberFormatException e) {
            binding.tvFeeAmount.setText("0.00 " + coinName);
            binding.tvReceiveAmount.setText("0.00 " + coinName);
        }
    }

    private double calculateFee(double amount) {
        if ("rate".equals(feeMode)) {
            return amount * feeAmount; // feeAmount가 비율인 경우 (예: 0.01 = 1%)
        } else {
            return feeAmount; // 고정 수수료
        }
    }


    private void openQRScanner() {
        if (getContext() == null) return;

        if (StartQrCode.startQrCode(getActivity())) {
            Intent intent = new Intent(getContext(), CaptureActivity.class);
            intent.putExtra("language", ShareUtils.getString(getContext(), "language", "ko_KR"));
            startActivityForResult(intent, Constant.REQ_QR_CODE);
        }
    }

    private void validateAndWithdraw() {
        String address = binding.etWithdrawAddress.getText().toString().trim();
        String amountStr = binding.etWithdrawAmount.getText().toString().trim();

        // 검증
        if (TextUtils.isEmpty(address)) {
            Toast.makeText(getContext(), getString(R.string.withdraw_error_address_empty), Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(amountStr)) {
            Toast.makeText(getContext(), getString(R.string.withdraw_error_amount_empty), Toast.LENGTH_SHORT).show();
            return;
        }

        double amount = 0;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), getString(R.string.withdraw_error_amount_invalid), Toast.LENGTH_SHORT).show();
            return;
        }

        // 최소 금액 체크
        if (amount < minWithdrawAmount) {
            Toast.makeText(getContext(),
                    getString(R.string.withdraw_error_min_amount, minWithdrawAmount, coinName),
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // 잔액 체크
        if (amount > balance) {
            Toast.makeText(getContext(), getString(R.string.withdraw_error_insufficient_balance), Toast.LENGTH_SHORT).show();
            return;
        }

        // 비밀번호 입력 창 표시
        paymentFragment = new PayOrderFragment();
        paymentFragment.setPaySuccessCallBack(this);
        paymentFragment.show(getChildFragmentManager(), "Pay");
    }

    private void loadWithdrawConfig() {
        if (getContext() == null) return;

        String sessionId = ShareUtils.getString(getContext(), "sessionId", "");
        
        RetrofitManager.getApiService()
                .getWithdrawalAllocationNew(sessionId)
                .compose(RxHelper.observableIO2Main(getContext()))
                .subscribe(new BaseObserver<WithdrawalAllocationBean>(getContext()) {
                    @Override
                    public void onSuccess(BaseInfo<WithdrawalAllocationBean> baseInfo) {
                        // 수수료 정보 파싱 (기존 CoinManageActivity 로직 참조)
                        // 실제 데이터로 수수료 업데이트
                        if (baseInfo.getData() != null) {
                            // TODO: WithdrawalAllocationBean에서 실제 수수료 정보 파싱
                            // 현재는 기본값 사용
                        }
                        updateWithdrawTips();
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        if (code == 401 && getContext() != null) {
                            LogoutUtils.logout(getActivity());
                        }
                        updateWithdrawTips();
                    }
                });
    }

    private void updateWithdrawTips() {
        String tips = getString(
                R.string.withdraw_tips_template,
                String.format("%.0f", minWithdrawAmount),
                coinName);
        binding.tvWithdrawTips.setText(tips);
    }

    @Override
    public void onInputFinish(String password) {
        if (paymentFragment != null) {
            paymentFragment.dismiss();
        }
        submitWithdraw(password);
    }

    private void submitWithdraw(String password) {
        if (getContext() == null) return;

        String address = binding.etWithdrawAddress.getText().toString().trim();
        String amount = binding.etWithdrawAmount.getText().toString().trim();
        String sessionId = ShareUtils.getString(getContext(), "sessionId", "");

        RetrofitManager.getApiService()
                .bitTransfer(coinType, password, amount, address, "", sessionId)
                .compose(RxHelper.observableIO2Main(getContext()))
                .subscribe(new BaseObserver<Object>(getContext()) {
                    @Override
                    public void onSuccess(BaseInfo<Object> baseInfo) {
                Toast.makeText(getContext(), getString(R.string.withdraw_success), Toast.LENGTH_SHORT).show();
                        dismiss();
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        if (code == 401 && getContext() != null) {
                            LogoutUtils.logout(getActivity());
                        } else {
                            Toast.makeText(getContext(), errorMsg, Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (requestCode == Constant.REQ_QR_CODE && resultCode == RESULT_OK && data != null) {
            Bundle bundle = data.getExtras();
            if (bundle != null) {
                String scanResult = bundle.getString(Constant.INTENT_EXTRA_KEY_QR_SCAN);
                binding.etWithdrawAddress.setText(scanResult);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        
        if (requestCode == Constant.REQ_PERM_CAMERA) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openQRScanner();
            } else {
                Toast.makeText(getContext(), "카메라 권한이 필요합니다", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private int getCoinIconResource(String coinType) {
        String type = coinType.replace("_ERC20", "").replace("_TRC20", "");
        switch (type) {
            case "USDT":
                return R.drawable.ic_coin_usdt;
            case "TRX":
                return R.drawable.ic_coin_trx;
            case "ETH":
                return R.drawable.ic_coin_eth;
            case "BTC":
                return R.drawable.ic_coin_btc;
            case "BNB":
                return R.drawable.ic_coin_bnb;
            case "SOL":
                return R.drawable.ic_coin_sol;
            case "CNM":
                return R.drawable.ic_coin_cnm;
            default:
                return R.drawable.ic_coin_usdt;
        }
    }

    @Override
    public int getTheme() {
        return R.style.BottomSheetDialogTheme;
    }
}

