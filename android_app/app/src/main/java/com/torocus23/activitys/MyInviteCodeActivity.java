package com.torocus23.activitys;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.zxing.util.QRCodeUtil;
import com.torocus23.R;
import com.torocus23.base.BaseActivity;
import com.torocus23.databinding.ActivityMyInviteCodeBinding;
import com.torocus23.network.BaseUrl;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.SavePhoto;
import com.torocus23.util.ShareUtils;

/**
 * 내 추천코드 페이지 - 네이티브 구현
 */
public class MyInviteCodeActivity extends BaseActivity {
    private ActivityMyInviteCodeBinding binding;
    
    private String inviteCode;
    private Bitmap qrCodeBitmap;
    private String inviteLink;

    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용
    }

    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivityMyInviteCodeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState);
    }

    @Override
    public void initData() {
        binding.titleLayout.title.setText(getResources().getString(R.string.my_invite_code));
        setStatusBar(STATUSBAR_COLOR);
        
        inviteCode = getIntent().getStringExtra("inviteCode");
        if (TextUtils.isEmpty(inviteCode)) {
            inviteCode = "TEST";
        }
        
        // 추천코드 표시
        binding.tvInviteCode.setText(inviteCode);
        
        // 초대 링크 생성
        String language = ShareUtils.getString(this, "language", "ko_KR");
        String langParam = "zh_CN".equals(language) ? "zh-cn" : "ko";
        inviteLink = BaseUrl.url + "invite/index.html?inviteCode=" + inviteCode + "&language=" + langParam;
        
        // QR 코드 생성
        generateQRCode();
        
        setupClickListeners();
    }

    /**
     * QR 코드 생성
     */
    private void generateQRCode() {
        try {
            qrCodeBitmap = QRCodeUtil.createQRCodeBitmap(
                inviteLink,
                400, 400,
                "UTF-8",
                "H",
                "0",
                android.graphics.Color.BLACK,
                android.graphics.Color.WHITE,
                null,
                0.2F,
                null
            );
            binding.ivQrCode.setImageBitmap(qrCodeBitmap);
        } catch (Exception e) {
            e.printStackTrace();
            showShortToast("QR 코드 생성 실패");
        }
    }

    private void setupClickListeners() {
        binding.titleLayout.back.setOnClickListener(v -> finish());
        
        binding.btnCopyCode.setOnClickListener(v -> onCopyCodeClick());
        binding.btnSaveQr.setOnClickListener(v -> onSaveQrClick());
        binding.btnShareLink.setOnClickListener(v -> onShareLinkClick());
        binding.btnShareSms.setOnClickListener(v -> onShareSmsClick());
    }

    /**
     * 추천코드 복사
     */
    private void onCopyCodeClick() {
        if (FastClickUtils.isFastClick()) return;
        
        ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("invite_code", inviteCode);
        clipboard.setPrimaryClip(clip);
        
        showShortToast(getResources().getString(R.string.copy_success));
    }

    /**
     * QR 코드 저장
     */
    private void onSaveQrClick() {
        if (FastClickUtils.isFastClick()) return;
        
        if (qrCodeBitmap == null) {
            showShortToast("QR 코드를 먼저 생성해주세요");
            return;
        }
        
        try {
            showLoading("");
            String[] PERMISSIONS = {
                "android.permission.READ_EXTERNAL_STORAGE",
                "android.permission.WRITE_EXTERNAL_STORAGE"
            };
            
            int permission = ContextCompat.checkSelfPermission(this,
                "android.permission.WRITE_EXTERNAL_STORAGE");
            if (permission != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, PERMISSIONS, 1);
                hideLoading();
                return;
            }
            
            SavePhoto savePhoto = new SavePhoto(this);
            savePhoto.saveBitmap(qrCodeBitmap);
            hideLoading();
            showShortToast(getResources().getString(R.string.qr_code_saved));
        } catch (Exception e) {
            hideLoading();
            e.printStackTrace();
            showShortToast("저장 실패: " + e.getMessage());
        }
    }

    /**
     * 링크 공유
     */
    private void onShareLinkClick() {
        if (FastClickUtils.isFastClick()) return;
        
        // 링크 복사
        ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("invite_link", inviteLink);
        clipboard.setPrimaryClip(clip);
        
        showShortToast(getResources().getString(R.string.invite_link_copied));
        
        // 공유 인텐트도 실행
        shareInviteLink();
    }

    /**
     * 문자 공유
     */
    private void onShareSmsClick() {
        if (FastClickUtils.isFastClick()) return;
        
        Intent smsIntent = new Intent(Intent.ACTION_SENDTO);
        smsIntent.setData(Uri.parse("smsto:"));
        smsIntent.putExtra("sms_body", getShareMessage());
        
        if (smsIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(smsIntent);
        } else {
            // SMS 앱이 없으면 일반 공유
            shareInviteLink();
        }
    }

    /**
     * 공유 메시지 생성
     */
    private String getShareMessage() {
        String language = ShareUtils.getString(this, "language", "ko_KR");
        if ("zh_CN".equals(language)) {
            return "CHRONOMANCER에 가입하고 보상을 받으세요! 추천코드: " + inviteCode + "\n" + inviteLink;
        } else {
            return "CHRONOMANCER에 가입하고 보상을 받으세요! 추천코드: " + inviteCode + "\n" + inviteLink;
        }
    }

    /**
     * 공유 인텐트 실행
     */
    private void shareInviteLink() {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, getShareMessage());
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, getResources().getString(R.string.invite_code_title));
        
        Intent chooser = Intent.createChooser(shareIntent, getResources().getString(R.string.share_invite_code));
        if (shareIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(chooser);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // 권한이 승인되면 다시 저장 시도
                onSaveQrClick();
            } else {
                showShortToast("저장 권한이 필요합니다");
            }
        }
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (binding != null) {
            binding = null;
        }
    }
}
