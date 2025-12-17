package com.torocus23.view;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.google.android.material.button.MaterialButton;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.torocus23.R;
import com.torocus23.activitys.WithdrawCoinActivity;

import com.torocus23.databinding.BottomSheetDepositBinding;

/**
 * 입금 Bottom Sheet
 * - QR 코드 표시
 * - 지갑 주소 복사
 * - 거래 내역 보기
 */
public class DepositBottomSheet extends BottomSheetDialogFragment {
    private BottomSheetDepositBinding binding;

    private String coinType;
    private String coinName;
    private String walletAddress;
    private double balance;

    public static DepositBottomSheet newInstance(String coinType, String coinName, String walletAddress, double balance) {
        DepositBottomSheet fragment = new DepositBottomSheet();
        Bundle args = new Bundle();
        args.putString("coinType", coinType);
        args.putString("coinName", coinName);
        args.putString("walletAddress", walletAddress);
        args.putDouble("balance", balance);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = BottomSheetDepositBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Arguments 가져오기
        if (getArguments() != null) {
            coinType = getArguments().getString("coinType", "USDT_TRC20");
            coinName = getArguments().getString("coinName", "USDT");
            walletAddress = getArguments().getString("walletAddress", "");
            balance = getArguments().getDouble("balance", 0.0);
        }

        initUI();
        generateQRCode();
        setupClickListeners();
    }

    private void initUI() {
        // 제목 설정
        binding.tvTitle.setText(getString(R.string.deposit_title_format, coinName));

        // 코인 아이콘 설정
        int iconRes = getCoinIconResource(coinType);
        binding.ivCoinIcon.setImageResource(iconRes);

        // 지갑 주소 설정
        binding.tvWalletAddress.setText(walletAddress);

        // 네트워크 정보 설정
        String networkInfo = getNetworkInfo(coinType);
        binding.tvNetworkInfo.setText(networkInfo);

        // 안내사항 설정
        String tips = getDepositTips(coinType);
        binding.tvDepositTips.setText(tips);
    }
    
    private void setupClickListeners() {
        binding.btnClose.setOnClickListener(v -> dismiss());
        
        binding.btnCopyAddress.setOnClickListener(v -> {
            copyToClipboard(walletAddress);
            Toast.makeText(getContext(), getString(R.string.deposit_copy_success), Toast.LENGTH_SHORT).show();
        });
        
        binding.btnViewTransactions.setOnClickListener(v -> openTransactionHistory());
    }

    private void generateQRCode() {
        if (walletAddress == null || walletAddress.isEmpty()) {
            return;
        }

        try {
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix bitMatrix = writer.encode(walletAddress, BarcodeFormat.QR_CODE, 512, 512);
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
            Toast.makeText(getContext(), "QR 코드 생성 실패", Toast.LENGTH_SHORT).show();
        }
    }


    private void copyToClipboard(String text) {
        if (getContext() == null) return;

        ClipboardManager clipboard = (ClipboardManager) getContext().getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("wallet_address", text);
        clipboard.setPrimaryClip(clip);
    }

    private void openTransactionHistory() {
        if (getContext() == null) return;

        Intent intent = new Intent(getContext(), WithdrawCoinActivity.class);
        intent.putExtra("coinType", coinType);
        intent.putExtra("singleCoinMode", true);
        startActivity(intent);
        dismiss();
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

    private String getNetworkInfo(String coinType) {
        if (coinType.contains("TRC20") || coinType.equals("TRX")) {
            return getString(R.string.network_trc20);
        } else if (coinType.contains("ERC20")) {
            return getString(R.string.network_erc20);
        } else if (coinType.equals("BTC")) {
            return getString(R.string.network_btc);
        } else if (coinType.equals("ETH")) {
            return getString(R.string.network_eth);
        } else if (coinType.equals("BNB")) {
            return getString(R.string.network_bnb);
        } else if (coinType.equals("SOL")) {
            return getString(R.string.network_sol);
        } else if (coinType.equals("CNM")) {
            return getString(R.string.network_cnm);
        }
        return getString(R.string.network_default);
    }

    private String getDepositTips(String coinType) {
        String network = getNetworkInfo(coinType);
        String minAmount = getMinDepositAmount(coinType);

        return getString(R.string.deposit_tips_template,
                network,
                minAmount);
    }

    private String getMinDepositAmount(String coinType) {
        String type = coinType.replace("_ERC20", "").replace("_TRC20", "");
        switch (type) {
            case "USDT":
            case "TRX":
                return "10 " + type;
            case "ETH":
                return "0.01 ETH";
            case "BTC":
                return "0.001 BTC";
            case "BNB":
                return "0.1 BNB";
            case "SOL":
                return "0.5 SOL";
            default:
                return "10 " + type;
        }
    }

    @Override
    public int getTheme() {
        return R.style.BottomSheetDialogTheme;
    }
}


