package com.torocus23.im.activitys;

import android.content.Intent;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.Switch;
import android.widget.TextView;

import com.torocus23.R;
import com.torocus23.base.BaseActivity;
import com.torocus23.im.model.AttributesBean;
import com.torocus23.im.model.GroupDetailsBean;
import com.torocus23.model.BaseInfo;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.GsonUtils;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;
import com.torocus23.databinding.ActivityGroupManageBinding;

/**
 * 群管理
 */
public class GroupManagementActivity extends BaseActivity {
    private ActivityGroupManageBinding binding;
    private GroupDetailsBean groupDetailsBean;
    private boolean isFirst;
    private AttributesBean attributesBean;
    
    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }
    
    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivityGroupManageBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
    }

    @Override
    public void initData() {
        setStatusBar(STATUSBAR_COLOR);
        binding.titleLayout.title.setText(getResources().getString(R.string.group_management));
        groupDetailsBean = (GroupDetailsBean)getIntent().getSerializableExtra("groupDetailsBean");
        if(groupDetailsBean != null){
            binding.tvGroupNumber.setText(groupDetailsBean.getId());
            if(groupDetailsBean.getManagerCount() > 0){
                binding.tvGroupManager.setText(groupDetailsBean.getManagerCount() + getResources().getString(R.string.people));
            }
            attributesBean = GsonUtils.getResultBeanFromJsonString(groupDetailsBean.getAttributes(),AttributesBean.class);
            if(attributesBean !=null){
                attributesBean.setGroupId(groupDetailsBean.getId());
                binding.swithAuth.setChecked(attributesBean.isJionAuth());
                isFirst = true;
            }

        }

        binding.swithAuth.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if(isFirst){
                    if(attributesBean !=null){
                        attributesBean.setJionAuth(b);
                        binding.swithAuth.setChecked(attributesBean.isJionAuth());
                        setGroupAttr();
                    }
                }
            }
        });
        setupClickListeners();
    }
    
    private void setupClickListeners() {
        binding.titleLayout.back.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            finish();
        });
        
        binding.groupManageLayout.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            Intent intent = new Intent(this,ManagerListActivity.class);
            intent.putExtra("chatId",groupDetailsBean.getId());
            startActivity(intent);
        });
        
        binding.groupManageTransferLayout.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            Intent intent = new Intent(this,GroupPowerActivity.class);
            intent.putExtra("type","transfer");
            intent.putExtra("groupDetailsBean",groupDetailsBean);
            startActivity(intent);
            finish();
        });
    }

    private void setGroupAttr(){
        RetrofitManager.getApiService().setGroupAttr(attributesBean, ShareUtils.getString(this,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<Object>(this) {
                    @Override
                    public void onSuccess(BaseInfo<Object> baseInfo) {

                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        if(code == 401){
                            LogoutUtils.logout(GroupManagementActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });
    }
}
