package com.torocus23.im.activitys;

import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import com.torocus23.R;
import com.torocus23.base.BaseActivity;
import com.torocus23.event.MsgFragmentEvent;
import com.torocus23.model.BaseInfo;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;
import com.torocus23.databinding.ActivityModifyGroupNameBinding;

import org.greenrobot.eventbus.EventBus;

/**
 * 修改群名称
 */
public class ModifyGroupNameActivity extends BaseActivity {
    private ActivityModifyGroupNameBinding binding;
    private String chatId;
    
    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }
    
    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivityModifyGroupNameBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
    }

    @Override
    public void initData() {
        setStatusBar(STATUSBAR_COLOR);
        binding.titleLayout.title.setText(getResources().getString(R.string.modify_group_name));
        chatId = getIntent().getStringExtra("chatId");
        setupClickListeners();
    }
    
    private void setupClickListeners() {
        binding.titleLayout.back.setOnClickListener(v -> {
            if(FastClickUtils.isFastClick()) return;
            finish();
        });
        
        binding.confirm.setOnClickListener(v -> {
            if(FastClickUtils.isFastClick()) return;
            if(!TextUtils.isEmpty(binding.etContent.getText().toString().trim())){
                modifyGroupName(binding.etContent.getText().toString().trim());
            }
        });
    }

    private void modifyGroupName(String name){
        showLoading(getResources().getString(R.string.requesting));
        RetrofitManager.getApiService().updateGroupName(chatId,name, ShareUtils.getString(this,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<Object>(this) {
                    @Override
                    public void onSuccess(BaseInfo<Object> baseInfo) {
                        EventBus.getDefault().post(new MsgFragmentEvent(1));
                        finish();
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if(code == 401){
                            LogoutUtils.logout(ModifyGroupNameActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });
    }
}
