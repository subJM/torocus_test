package com.torocus23.activitys;


import android.content.Intent;
import android.text.Html;
import android.text.TextUtils;
import android.text.method.LinkMovementMethod;
import android.util.Log;
import android.view.View;

import com.torocus23.R;
import com.torocus23.base.BaseActivity;
import com.torocus23.databinding.ActivityLoginBinding;
import com.torocus23.event.LogoutEvent;
//import com.torocus23.jpush.RegisterJpush;
import com.torocus23.model.BaseInfo;
import com.torocus23.model.UserBean;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.CountDownTimerUtils;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.ShareUtils;
import com.torocus23.util.ToastUtils;
import com.torocus23.util.ValidateUtils;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

/**
 * 登录界面
 */
public class LoginActivity extends BaseActivity
{
    private ActivityLoginBinding binding;

    private boolean loginType;
    private int type = 0;//1手机号验证,2邮箱验证
    private CountDownTimerUtils mCountDownTimerUtils;
    private String authData;

    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }

    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState);
    }

    @Override
    public void initData() {
        EventBus.getDefault().register(this);
        setStatusBar(STATUSBAR_IMG);
        binding.loginAccount.setText(ShareUtils.getString(this, "account", ""));
        authData = getIntent().getStringExtra("authData");
        setPrivacyText();
        setupClickListeners();
    }

    private void setPrivacyText()
    {
        String strContext = "약관동의 <a href='http://47.241.93.178:9999/private/private.html'>《프라이버시 프로토콜》</a><a href='http://47.241.93.178:9999/private/terms.html'>《팀 서비스》</a>";
        binding.tvPrivacy.setText(Html.fromHtml(strContext));
        binding.tvPrivacy.setMovementMethod(LinkMovementMethod.getInstance());
    }

    private void setupClickListeners() {
        binding.register.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            startActivity(new Intent(this, RegisterActivity.class));
        });

        binding.loginSubmit.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            if (TextUtils.isEmpty(binding.loginAccount.getText().toString().trim()) ||
                    !ValidateUtils.isStrNum(binding.loginAccount.getText().toString().trim()) &&
                            !ValidateUtils.isEmail(binding.loginAccount.getText().toString().trim())) {
                showShortToast(getResources().getString(R.string.pelase_input_phone_or_email));
                return;
            } else if (ValidateUtils.isStrNum(binding.loginAccount.getText().toString().trim())) {
                type = 1;
            } else if (ValidateUtils.isEmail(binding.loginAccount.getText().toString().trim())) {
                type = 2;
            }

            if (TextUtils.isEmpty(binding.loginPassword.getText().toString().trim())) {
                showShortToast(getResources().getString(R.string.pelase_input_password));
                return;
            } else if (binding.loginPassword.getText().toString().trim().length() < 8 || 
                       binding.loginPassword.getText().toString().trim().length() > 16) {
                showShortToast(getResources().getString(R.string.pelase_input_password));
                return;
            } else {
                accountLogin(binding.loginAccount.getText().toString().trim(), 
                           binding.loginPassword.getText().toString().trim());
            }
        });

        binding.swithLogin.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            // 기능 비활성화됨
        });

        binding.forgetPassword.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            startActivity(new Intent(this, ForgetPasswordActivity.class));
        });
    }

    /**
     * 账号密码登录
     *
     * @param account
     * @param pwd
     */
    private void accountLogin(String account, String pwd) {
        showLoading(getResources().getString(R.string.requesting));
        RetrofitManager.getApiService().accountLogin(account, pwd, type)
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<UserBean>(this) {
                    @Override
                    public void onSuccess(BaseInfo<UserBean> baseInfo) {
                        hideLoading();
                        if (baseInfo.getData() != null) {
                            ShareUtils.putString(LoginActivity.this, "account", account);
                            ShareUtils.putString(LoginActivity.this, "sessionId", baseInfo.getData().getSessionId());
                            ShareUtils.putString(LoginActivity.this, "userId", baseInfo.getData().getId());
                            ShareUtils.putString(LoginActivity.this, "nickname", baseInfo.getData().getNickName());
                            if (TextUtils.isEmpty(authData)) {
                                startActivity(new Intent(LoginActivity.this, MainActivity.class));
                                finish();
                            } else {
                                Intent intent = new Intent(LoginActivity.this, AuthActivity.class);
                                intent.putExtra("authData", authData);
                                startActivity(intent);
                                finish();
                            }
                        }
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        showShortToast(errorMsg);
                    }
                });
    }

    /**
     * 验证码登录
     *
     * @param account
     * @param code
     */
    private void codeLogin(String account, String code) {
        showLoading(getResources().getString(R.string.requesting));
        RetrofitManager.getApiService().codeLogin(account, code, type)
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<UserBean>(this) {
                    @Override
                    public void onSuccess(BaseInfo<UserBean> baseInfo) {
                        hideLoading();
                        if (baseInfo.getData() != null) {

//                            Logger.json(new Gson().toJson(baseInfo.getData()));


                            ShareUtils.putString(LoginActivity.this, "account", account);
                            ShareUtils.putString(LoginActivity.this, "sessionId", baseInfo.getData().getSessionId());
                            ShareUtils.putString(LoginActivity.this, "userId", baseInfo.getData().getId());
                            /*if(TextUtils.isEmpty(baseInfo.getData().getNickName())){
                                startActivity(new Intent(LoginActivity.this, PerfectPersonalInfoActivity.class));
                            }else{
                                startActivity(new Intent(LoginActivity.this,MainActivity.class));
                            }*/
//                            showDialog(baseInfo.getData().getNickName());
                        }

                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        showShortToast(errorMsg);
                    }
                });
    }


//    private void showDialog(String name){
//        NoticeDialog noticeDialog = new NoticeDialog(this);
//        noticeDialog.setTitle("")
//                .setContent("코인원 상장 이벤트 프로모션 애니멀팦(애니팡), 온더블록(테트리스) 이벤트기간 1월1일부터 ~ 4월30일까지 입니다.").builder().show();
//        noticeDialog.setOnItemClickListener(new NoticeDialog.OntemClickListener() {
//            @Override
//            public void onClick() {
//                if(TextUtils.isEmpty(name)){
//                    startActivity(new Intent(LoginActivity.this, PerfectPersonalInfoActivity.class));
//                }else{
//                    startActivity(new Intent(LoginActivity.this,MainActivity.class));
//                }
//                finish();
//            }
//
//        });
//    }


    @Subscribe(threadMode = ThreadMode.MAIN)
    public void finishPage(LogoutEvent event) {
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        EventBus.getDefault().unregister(this);
        if (binding != null) {
            binding = null;
        }
    }

}
