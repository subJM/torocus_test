package com.torocus23.activitys;

import android.content.Intent;
import android.text.TextUtils;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;

import com.torocus23.R;
import com.torocus23.base.BaseActivity;
import com.torocus23.databinding.ActivityRegisterBinding;
import com.torocus23.model.BaseInfo;
import com.torocus23.model.RequstRegisterBean;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.CommonApi;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.CountDownTimerUtils;
import com.torocus23.util.ValidateUtils;

/**
 * 회원가입 (이메일 인증)
 */
public class RegisterActivity extends BaseActivity {
    private ActivityRegisterBinding binding;
    
    // 이메일 인증 전용 (type = 2)
    private final int type = 2;

    private CountDownTimerUtils mCountDownTimerUtils;

    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용
    }

    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState);
    }

    @Override
    public void initData() {
        // Title is already set in layout XML
        setStatusBar(STATUSBAR_COLOR);
        // 이메일 입력 힌트 설정
        binding.registerAccount.setHint(R.string.please_input_email);
        
        setupClickListeners();
    }

    private void setupClickListeners() {
        binding.back.setOnClickListener(v -> finish());
        
        binding.getCode.setOnClickListener(v -> {
            // 이메일 인증코드 발송
            String email = binding.registerAccount.getText().toString().trim();
            if(TextUtils.isEmpty(email) || !ValidateUtils.isEmail(email)){
                showShortToast(getResources().getString(R.string.please_input_valid_email));
                return;
            }
            // 이메일 인증코드 발송 API 호출
            sendEmailCode(email);
        });
        
        binding.tvAgreen.setOnClickListener(v -> startActivity(new Intent(this, AgreenActivity.class)));
        
        binding.submit.setOnClickListener(v -> {
            // 이메일 형식 검증
            String accountEmail = binding.registerAccount.getText().toString().trim();
            if(TextUtils.isEmpty(accountEmail) || !ValidateUtils.isEmail(accountEmail)){
                showShortToast(getResources().getString(R.string.please_input_valid_email));
                return;
            }
            if(TextUtils.isEmpty(binding.registerCode.getText().toString().trim())){
                showShortToast(getResources().getString(R.string.pelase_input_verification_code));
                return;
            }else if(TextUtils.isEmpty(binding.registerPassword.getText().toString().trim())){
                showShortToast(getResources().getString(R.string.pelase_input_password));
                return;
            }else if(binding.registerPassword.getText().toString().trim().length() < 8 || binding.registerPassword.getText().toString().trim().length() >16){
                showShortToast(getResources().getString(R.string.pelase_input_password));
                return;
            }else if(TextUtils.isEmpty(binding.registerConfirmPassword.getText().toString().trim())){
                showShortToast(getResources().getString(R.string.confirm_passwords));
                return;
            }else if(binding.registerConfirmPassword.getText().toString().trim().length() < 8 || binding.registerConfirmPassword.getText().toString().trim().length() >16){
                showShortToast(getResources().getString(R.string.confirm_passwords));
                return;
            }else if(!binding.registerConfirmPassword.getText().toString().trim().equals(binding.registerPassword.getText().toString().trim())){
                showShortToast(getResources().getString(R.string.the_two_passwords_do_not_match));
                return;
            }else if(!binding.cb.isChecked()){
                showShortToast(getResources().getString(R.string.agreen));
                return;
            }else{
                RequstRegisterBean requstRegisterBean = new RequstRegisterBean();
                requstRegisterBean.setAccount(accountEmail);
                requstRegisterBean.setType(type);
                requstRegisterBean.setSmsValidCode(binding.registerCode.getText().toString().trim());
                requstRegisterBean.setPassword(binding.registerPassword.getText().toString().trim());
                requstRegisterBean.setInviteCode(binding.inviteCode.getText().toString().trim());
                register(requstRegisterBean);
            }
        });
    }
    
    /**
     * 이메일 인증코드 발송
     */
    private void sendEmailCode(String email) {
        showLoading(getResources().getString(R.string.requesting));
        RetrofitManager.getApiService().sendEmailCode(email)
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<String>(this) {
                    @Override
                    public void onSuccess(BaseInfo<String> baseInfo) {
                        hideLoading();
                        showShortToast(getResources().getString(R.string.verification_code_sent));
                        mCountDownTimerUtils = new CountDownTimerUtils(RegisterActivity.this, binding.getCode, 60000, 1000, false);
                        mCountDownTimerUtils.start();
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        showShortToast(errorMsg);
                    }
                });
    }

    /**
     * 注册
     * @param requstRegisterBean
     */
    private void register(RequstRegisterBean requstRegisterBean){
        showLoading(getResources().getString(R.string.requesting));
        RetrofitManager.getApiService().register(requstRegisterBean)
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<String>(this) {
                    @Override
                    public void onSuccess(BaseInfo<String> baseInfo) {
                        hideLoading();
                        finish();
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        showShortToast(errorMsg);
                    }
                });
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (binding != null) {
            binding = null;
        }
    }
}
