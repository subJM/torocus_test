package com.torocus23.activitys;

import android.webkit.WebSettings;
import android.webkit.WebView;

import com.torocus23.R;
import com.torocus23.base.BaseActivity;
import com.torocus23.util.FastClickUtils;
import com.torocus23.databinding.ActivityAgreenBinding;

public class AgreenActivity extends BaseActivity {
    private ActivityAgreenBinding binding;
    
    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }
    
    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivityAgreenBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
    }

    @Override
    public void initData() {
        setStatusBar(STATUSBAR_COLOR);
        initWeb();
        setupClickListeners();
    }
    
    private void setupClickListeners() {
        binding.titleLayout.back.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            finish();
        });
    }

    private void initWeb(){
        WebSettings webSettings = binding.webView.getSettings();
        // 让WebView能够执行javaScript
        webSettings.setJavaScriptEnabled(true);
        // 让JavaScript可以自动打开windows
        webSettings.setJavaScriptCanOpenWindowsAutomatically(true);
        // 将图片调整到合适的大小
        webSettings.setUseWideViewPort(true);
        // 支持内容重新布局,一共有四种方式
        // 默认的是NARROW_COLUMNS
        webSettings.setLayoutAlgorithm(WebSettings.LayoutAlgorithm.SINGLE_COLUMN);
        webSettings.setDomStorageEnabled(true);

        binding.webView.loadUrl("http://47.241.7.115:8899/static/register.html");
    }

}
