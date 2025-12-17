package com.torocus23.activitys;

import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import com.torocus23.R;
import com.torocus23.base.BaseActivity;
import com.torocus23.model.BaseInfo;
import com.torocus23.model.RequstRegisterBean;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.CommonApi;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.CountDownTimerUtils;
import com.torocus23.util.ValidateUtils;
import com.torocus23.databinding.ActivityForgetPasswordBinding;

/**
 * 忘记密码
 */
public class ForgetPasswordActivity extends BaseActivity {
    private ActivityForgetPasswordBinding binding;
    private int type;
    private CountDownTimerUtils mCountDownTimerUtils;
    
    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용
    }

    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivityForgetPasswordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState);
    }

    @Override
    public void initData() {
        // Title is already set in layout XML
        setStatusBar(STATUSBAR_COLOR);
        setupClickListeners();
    }

    private void setupClickListeners() {
        binding.back.setOnClickListener(v -> finish());
        
        binding.getCode.setOnClickListener(v -> {
            if(TextUtils.isEmpty(binding.account.getText().toString().trim()) ||
                    !ValidateUtils.isStrNum(binding.account.getText().toString().trim()) &&
                            !ValidateUtils.isEmail(binding.account.getText().toString().trim())){
                showShortToast(getResources().getString(R.string.pelase_input_phone_or_email));
                return;
            }else if(ValidateUtils.isStrNum(binding.account.getText().toString().trim())){
                type = 1;
                CommonApi.sendMsg(this, binding.account.getText().toString().trim());
                mCountDownTimerUtils = new CountDownTimerUtils(this, binding.getCode, 60000, 1000, false);
                mCountDownTimerUtils.start();
            }else if(ValidateUtils.isEmail(binding.account.getText().toString().trim())){
                type = 2;
            }
        });
        
        binding.submit.setOnClickListener(v -> {
            if(TextUtils.isEmpty(binding.account.getText().toString().trim()) ||
                    !ValidateUtils.isStrNum(binding.account.getText().toString().trim()) &&
                            !ValidateUtils.isEmail(binding.account.getText().toString().trim())){
                showShortToast(getResources().getString(R.string.pelase_input_phone_or_email));
                return;
            }else if(ValidateUtils.isStrNum(binding.account.getText().toString().trim())){
                type = 1;
            }else if(ValidateUtils.isEmail(binding.account.getText().toString().trim())){
                type = 2;
            }else if(TextUtils.isEmpty(binding.code.getText().toString().trim())){
                showShortToast(getResources().getString(R.string.pelase_input_verification_code));
                return;
            }

            if(TextUtils.isEmpty(binding.newPasswprd.getText().toString().trim())){
                showShortToast(getResources().getString(R.string.please_intput_new_password));
                return;
            }else if(TextUtils.isEmpty(binding.confirmPassword.getText().toString().trim())){
                showShortToast(getResources().getString(R.string.the_two_passwords_do_not_match));
                return;
            }else if(!binding.newPasswprd.getText().toString().trim().equals(binding.confirmPassword.getText().toString().trim())){
                showShortToast(getResources().getString(R.string.pelase_input_password));
                return;
            }else if(binding.confirmPassword.getText().toString().trim().length() < 8 || binding.confirmPassword.getText().toString().trim().length() >16){
                showShortToast(getResources().getString(R.string.pelase_input_password));
                return;
            }else{
                RequstRegisterBean requstRegisterBean = new RequstRegisterBean();
                requstRegisterBean.setAccount(binding.account.getText().toString().trim());
                requstRegisterBean.setType(type);
                requstRegisterBean.setSmsValidCode(binding.code.getText().toString().trim());
                requstRegisterBean.setPassword(binding.newPasswprd.getText().toString().trim());
                forget(requstRegisterBean);
            }
        });
    }

    /**
     * 找回密码
     * @param requstRegisterBean
     */
    private void forget(RequstRegisterBean requstRegisterBean){
        showLoading(getResources().getString(R.string.requesting));
        RetrofitManager.getApiService().forget(requstRegisterBean)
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
