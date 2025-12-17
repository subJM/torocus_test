package com.torocus23.activitys;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import com.torocus23.R;
import com.torocus23.base.BaseActivity;
import com.torocus23.model.BaseInfo;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;
import com.torocus23.util.SoftKeyboardUtil;
import com.torocus23.databinding.ActivityApplyAddFriendBinding;

/**
 * 申请添加朋友
 */
public class ApplyAddFreindActivity extends BaseActivity {
    private ActivityApplyAddFriendBinding binding;

    private String fid;

    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }
    
    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivityApplyAddFriendBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
    }

    @Override
    public void initData() {
        setStatusBar(STATUSBAR_COLOR);
        binding.titleLayout.title.setText(getResources().getString(R.string.add_friends));
        fid = getIntent().getStringExtra("fid");
        binding.content.setText(getResources().getString(R.string.i_am)+ ShareUtils.getString(mContext,"nickname","")+getResources().getString(R.string.apply_add_friend));
        setupClickListeners();
    }
    
    private void setupClickListeners() {
        binding.titleLayout.back.setOnClickListener(v -> {
            SoftKeyboardUtil.hideSoftKeyboard(this);
            finish();
        });
        
        binding.submit.setOnClickListener(v -> {
            SoftKeyboardUtil.hideSoftKeyboard(this);
            addFriend();
        });
    }

    private void addFriend(){
        showLoading(getResources().getString(R.string.requesting));
        RetrofitManager.getApiService().addFriend(fid,binding.note.getText().toString().trim(),binding.content.getText().toString().trim()
                ,ShareUtils.getString(this,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<Object>(this) {
                    @Override
                    public void onSuccess(BaseInfo<Object> baseInfo) {
                        hideLoading();
                        finish();
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if(code == 401){
                            LogoutUtils.logout(ApplyAddFreindActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });
    }


}
