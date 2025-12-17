package com.torocus23.activitys;

import android.content.Intent;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import com.torocus23.R;
import com.torocus23.base.BaseActivity;
import com.torocus23.model.BaseInfo;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;
import com.torocus23.databinding.ActivityModifyPayPwdBinding;

/**
 * 支付密码
 */
public class ModifyPayPwdActivity extends BaseActivity {
    private ActivityModifyPayPwdBinding binding;
    private String payPassword;
    
    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }
    
    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivityModifyPayPwdBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
    }

    @Override
    public void initData() {
        setStatusBar(STATUSBAR_COLOR);
        payPassword = getIntent().getStringExtra("payPassword");
        if(TextUtils.isEmpty(payPassword)){
            binding.titleLayout.title.setText(getResources().getString(R.string.set_pay_password));
            binding.oldPassword.setVisibility(View.GONE);
        }else{
            binding.titleLayout.title.setText(getResources().getString(R.string.modify_pay_password));
        }
        setupClickListeners();
    }
    
    private void setupClickListeners() {
        binding.titleLayout.back.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            finish();
        });
        
        binding.submit.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            if(TextUtils.isEmpty(payPassword)){
                if(TextUtils.isEmpty(binding.newPassword1.getText().toString().trim())){
                    showShortToast(getResources().getString(R.string.please_intput_new_password));
                    return;
                }else if(TextUtils.isEmpty(binding.newPassword2.getText().toString().trim())){
                    showShortToast(getResources().getString(R.string.please_again_input_password));
                    return;
                }else if(!binding.newPassword1.getText().toString().trim().equals(binding.newPassword2.getText().toString().trim())){
                    showShortToast(getResources().getString(R.string.the_two_passwords_do_not_match));
                }else{
                    setPayPassword();
                }
            }else{
                if(TextUtils.isEmpty(binding.oldPassword.getText().toString().trim())){
                    showShortToast(getResources().getString(R.string.please_intput_old_password));
                    return;
                }else if(TextUtils.isEmpty(binding.newPassword1.getText().toString().trim())){
                    showShortToast(getResources().getString(R.string.please_intput_new_password));
                    return;
                }else if(TextUtils.isEmpty(binding.newPassword2.getText().toString().trim())){
                    showShortToast(getResources().getString(R.string.please_again_input_password));
                    return;
                }else if(!binding.newPassword1.getText().toString().trim().equals(binding.newPassword2.getText().toString().trim())){
                    showShortToast(getResources().getString(R.string.the_two_passwords_do_not_match));
                }else{
                    setPayPassword();
                }
            }
        });
    }

    /**
     * 设置支付密码和修改支付密码
     */
    private void setPayPassword(){
        showLoading(getResources().getString(R.string.requesting));
        RetrofitManager.getApiService().setPayPassword(binding.oldPassword.getText().toString().trim(),
                binding.newPassword1.getText().toString().trim(),
                ShareUtils.getString(this,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<Object>(this) {
                    @Override
                    public void onSuccess(BaseInfo<Object> baseInfo) {
                        hideLoading();
                        if(TextUtils.isEmpty(binding.oldPassword.getText().toString().trim())){
                            showShortToast(getResources().getString(R.string.set_success));
                        }else{
                            showShortToast(getResources().getString(R.string.modify_success));
                            Intent intent = new Intent();
                            intent.putExtra("payPassword",binding.newPassword1.getText().toString().trim());
                            setResult(200,intent);
                        }
                        finish();
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if(401 == code){
                            LogoutUtils.logout(ModifyPayPwdActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });
    }
}
