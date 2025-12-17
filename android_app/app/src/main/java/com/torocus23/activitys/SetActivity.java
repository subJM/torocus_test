package com.torocus23.activitys;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.torocus23.R;
import com.torocus23.base.BaseActivity;
import com.torocus23.network.BaseUrl;
import com.torocus23.util.CacheUtils;
import com.torocus23.util.PackageUtils;
import com.torocus23.databinding.ActivitySetBinding;

/**
 * 设置
 */
public class SetActivity extends BaseActivity {
    private ActivitySetBinding binding;
    private String payPassword;

    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용
    }

    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivitySetBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState);
    }

    @Override
    public void initData() {
        setStatusBar(STATUSBAR_COLOR);
        binding.titleLayout.title.setText(getResources().getString(R.string.set));
        payPassword = getIntent().getStringExtra("payPassword");
        if(TextUtils.isEmpty(payPassword)){
            binding.modifyPayPw.setText(getResources().getString(R.string.set_pay_password));
        }else{
            binding.modifyPayPw.setText(getResources().getString(R.string.modify_pay_password));
        }
        binding.versionCode.setText(PackageUtils.getVersionName(this));
        setupClickListeners();
    }

    private void setupClickListeners() {
        binding.titleLayout.back.setOnClickListener(v -> finish());
        
        binding.modifyLoginPw.setOnClickListener(v -> 
            startActivity(new Intent(this, ModifyPwActivity.class)));
        
        binding.modifyPayPw.setOnClickListener(v -> {
            Intent intent = new Intent();
            intent.setClass(this, ModifyPayPwdActivity.class);
            intent.putExtra("payPassword", payPassword);
            startActivityForResult(intent, 200);
        });
        
        binding.language.setOnClickListener(v -> 
            startActivity(new Intent(this, ChangeLanguageActivity.class)));
        
        binding.share.setOnClickListener(v -> {
            ClipboardManager clipboardManager = (ClipboardManager) this.getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clipData = ClipData.newPlainText("url", BaseUrl.imageUrl+"/static/torocus.apk");
            clipboardManager.setPrimaryClip(clipData);
            showShortToast(getResources().getString(R.string.copy_link_succeeded));
        });
        
        binding.userAgreement.setOnClickListener(v -> {
            // 기능 없음
        });
        
        binding.clearCache.setOnClickListener(v -> {
            try {
                if("OK".equals(CacheUtils.getTotalCacheSize(this))){
                    showShortToast(getResources().getString(R.string.no_cache));
                }else{
                    CacheUtils.clearAllCache(this);
                    showShortToast(getResources().getString(R.string.clear_success));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if(requestCode == 200 && data != null){
            payPassword = data.getStringExtra("payPassword");
            binding.modifyPayPw.setText(getResources().getString(R.string.modify_pay_password));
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
