package com.torocus23.activitys;

import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import com.torocus23.R;
import com.torocus23.base.BaseActivity;
import com.torocus23.model.BaseInfo;
import com.torocus23.network.ApiService;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;
import com.torocus23.databinding.ActivityModifyPasswordBinding;

/**
 * 修改密码
 */
public class ModifyPwActivity extends BaseActivity {
    private ActivityModifyPasswordBinding binding;

    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }
    
    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivityModifyPasswordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
    }

    @Override
    public void initData() {
        setStatusBar(STATUSBAR_COLOR);
        binding.titleLayout.title.setText(getResources().getString(R.string.modify_password));
        setupClickListeners();
    }
    
    private void setupClickListeners() {
        binding.titleLayout.back.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            finish();
        });
        
        binding.submit.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            if(TextUtils.isEmpty(binding.oldPassword.getText().toString().trim())){
                showShortToast(getResources().getString(R.string.please_intput_old_password));
                return;
            }else if(TextUtils.isEmpty(binding.newPassword1.getText().toString().trim())){
                showShortToast(getResources().getString(R.string.set_new_password));
                return;
            }else if(TextUtils.isEmpty(binding.newPassword2.getText().toString().trim())){
                showShortToast(getResources().getString(R.string.confirm_password));
                return;
            }else if(!binding.newPassword1.getText().toString().trim().equals(binding.newPassword2.getText().toString().trim())){
                showShortToast(getResources().getString(R.string.the_two_passwords_do_not_match));
                return;
            }else if(binding.newPassword2.getText().toString().trim().length() < 8 || binding.newPassword2.getText().toString().trim().length() >16){
                showShortToast(getResources().getString(R.string.pelase_input_password));
                return;
            }/*else if(!ValidateUtils.checkPassword(binding.newPassword1.getText().toString().trim())) {
                showShortToast(getResources().getString(R.string.the_password_consists_of_8_16_letters_and_numbers));
                return;
            }*/else{
                modifyPwd();
            }
        });
    }

    /**
     * 通过旧密码修改密码
     */
    private void modifyPwd(){
        showLoading(getResources().getString(R.string.requesting));
        ApiService apiService = RetrofitManager.getApiService();
        apiService.modifyPw(binding.oldPassword.getText().toString().trim(),binding.newPassword1.getText().toString().trim(),
                ShareUtils.getString(this,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<Object>(this) {
                    @Override
                    public void onSuccess(BaseInfo<Object> baseInfo) {
                        hideLoading();
                        LogoutUtils.logout(ModifyPwActivity.this);
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if(code == 401){
                            LogoutUtils.logout(ModifyPwActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });

    }
}
