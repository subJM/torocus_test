package com.torocus23.activitys;

import android.content.Intent;
import android.view.View;
import android.widget.TextView;

import com.torocus23.R;
import com.torocus23.base.BaseActivity;
import com.torocus23.util.FastClickUtils;
import com.torocus23.databinding.ActivityWalletBinding;

/**
 * 我的钱包
 */
public class MyWalletActivity extends BaseActivity {
    private ActivityWalletBinding binding;

    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }
    
    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivityWalletBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
    }

    @Override
    public void initData() {
        setStatusBar(STATUSBAR_COLOR);
        binding.titleLayout.title.setText(getResources().getString(R.string.my_wallet));
        setupClickListeners();
    }
    
    private void setupClickListeners() {
        binding.titleLayout.back.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            finish();
        });
        
        binding.myBill.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            startActivity(new Intent(this, MyBillActivity.class));
        });
    }
}
