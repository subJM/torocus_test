package com.torocus23.activitys;

import android.content.Intent;
import android.net.Uri;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;

import com.torocus23.R;
import com.torocus23.base.BaseActivity;
import com.torocus23.model.BaseInfo;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;
import com.torocus23.databinding.ActivityAuthBinding;

/**
 * 授权登录
 */
public class AuthActivity extends BaseActivity {
    private ActivityAuthBinding binding;
    private String gsn;
    private String timestamp;
    private String sign;
    private String host;
    
    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }
    
    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivityAuthBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
    }

    @Override
    public void initData() {
        setStatusBar(STATUSBAR_IMG);
        try {
            Uri uri = Uri.parse(getIntent().getStringExtra("authData"));
            if (!TextUtils.isEmpty(uri.toString())) {
                gsn = uri.getQueryParameter("gsn");
                timestamp = uri.getQueryParameter("timestamp");
                sign = uri.getQueryParameter("sign");
                host = uri.getHost();
            }
        }catch (Exception e){
            e.printStackTrace();
        }
        setupClickListeners();
    }
    
    private void setupClickListeners() {
        binding.tvAuth.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            authLogin();
        });
    }

    /**
     * 授权登录
     */
    private void authLogin(){
        showLoading("正在授权...");
        RetrofitManager.getApiService().authLogin(gsn,timestamp,sign, ShareUtils.getString(this,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<Object>(this) {
                    @Override
                    public void onSuccess(BaseInfo<Object> baseInfo) {
                        hideLoading();
                        if(baseInfo.getData() != null){
                            Log.d("preToken是什么", baseInfo.getData().toString());
                            Intent intent = new Intent();
                            intent.setData(Uri.parse("game://"+host+"/auth_login?preToken="+baseInfo.getData().toString()));
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(intent);
                            finish();
                        }
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if(code == 401){
                            LogoutUtils.logout(AuthActivity.this);
                        }else{
                            showShortToast(errorMsg);
                            Intent intent = new Intent();
                            intent.setData(Uri.parse("game://"+host+"/auth_login?preToken="));
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(intent);
                            finish();
                        }
                    }
                });
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        try {
            Uri uri = Uri.parse(getIntent().getStringExtra("authData"));
            if (!TextUtils.isEmpty(uri.toString())) {
                gsn = uri.getQueryParameter("gsn");
                timestamp = uri.getQueryParameter("timestamp");
                sign = uri.getQueryParameter("sign");
                host = uri.getHost();
            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }
}
