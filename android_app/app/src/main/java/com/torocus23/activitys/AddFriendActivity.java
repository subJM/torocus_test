package com.torocus23.activitys;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.google.zxing.activity.CaptureActivity;
import com.torocus23.R;
import com.torocus23.base.BaseActivity;
import com.torocus23.base.Constant;
import com.torocus23.im.Constants;
import com.torocus23.im.activitys.QrCodeActivity;
import com.torocus23.model.BaseInfo;
import com.torocus23.model.FriendBean;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;
import com.torocus23.util.StartQrCode;
import com.torocus23.databinding.ActivityAddFriendBinding;

/**
 * 搜索添加朋友
 */
public class AddFriendActivity extends BaseActivity {
    private ActivityAddFriendBinding binding;

    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }
    
    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivityAddFriendBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
    }

    @Override
    public void initData() {
        setStatusBar(STATUSBAR_COLOR);
        binding.titleLayout.title.setText(getResources().getString(R.string.add_friends));
        binding.tvUserId.setText(" : "+ShareUtils.getString(this,"userId","") +" ");
        binding.searchId.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                if(s.length() > 0){
                    binding.showSearchId.setText(s.toString());
                    binding.searchLayout.setVisibility(View.VISIBLE);
                    binding.clear.setVisibility(View.VISIBLE);
                }else{
                    binding.showSearchId.setText("");
                    binding.searchLayout.setVisibility(View.GONE);
                    binding.clear.setVisibility(View.GONE);
                }
            }
        });
        setupClickListeners();
    }
    
    private void setupClickListeners() {
        binding.titleLayout.back.setOnClickListener(v -> finish());
        
        binding.searchLayout.setOnClickListener(v -> searchNewFriend(binding.searchId.getText().toString().trim()));
        
        binding.mineQrCodeLayout.setOnClickListener(v -> {
            Intent intent = new Intent();
            intent.setClass(this, QrCodeActivity.class);
            intent.putExtra("chatType", Constants.GROUP_CHAT);
            intent.putExtra("chatId", ShareUtils.getString(this,"userId",""));
            intent.putExtra("name", ShareUtils.getString(this,"nickname",""));
            startActivity(intent);
        });
        
        binding.scan.setOnClickListener(v -> {
            if(StartQrCode.startQrCode(this)){
                // 二维码扫码
                Intent intents = new Intent(this, CaptureActivity.class);
                startActivityForResult(intents, Constant.REQ_QR_CODE);
            }
        });
        
        binding.clear.setOnClickListener(v -> binding.searchId.setText(""));
    }

    private void searchNewFriend(String id){
        showLoading(getResources().getString(R.string.requesting));
        RetrofitManager.getApiService().searchNewFriend(id, ShareUtils.getString(this,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<FriendBean>(this) {
                    @Override
                    public void onSuccess(BaseInfo<FriendBean> baseInfo) {
                        if(baseInfo.getData() != null){
                            Intent intent = new Intent(AddFriendActivity.this,FriendInfoActivity.class);
                            intent.putExtra("isAdd",true);
                            intent.putExtra("friend",baseInfo.getData());
                            startActivity(intent);
                        }
                        hideLoading();
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if(code == 401){
                            LogoutUtils.logout(AddFriendActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case Constant.REQ_PERM_CAMERA:
                // 摄像头权限申请
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // 获得授权
                    if(StartQrCode.startQrCode(AddFriendActivity.this)){
                        // 二维码扫码
                        Intent intent = new Intent(AddFriendActivity.this, CaptureActivity.class);
                        startActivityForResult(intent, Constant.REQ_QR_CODE);
                    }
                } else {
                    // 被禁止授权
                    showShortToast(getResources().getString(R.string.permission_camera));
                }
                break;
            case Constant.REQ_PERM_EXTERNAL_STORAGE:
                // 文件读写权限申请
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // 获得授权
                    if(StartQrCode.startQrCode(AddFriendActivity.this)){
                        // 二维码扫码
                        Intent intent = new Intent(AddFriendActivity.this, CaptureActivity.class);
                        startActivityForResult(intent, 200);
                    }
                } else {
                    // 被禁止授权
                    showShortToast(getResources().getString(R.string.permission_external_storage));
                }
                break;
        }
    }


    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        //扫描结果回调
        if (requestCode == Constant.REQ_QR_CODE && resultCode == RESULT_OK) {
            Bundle bundle = data.getExtras();
            String scanResult = bundle.getString(Constant.INTENT_EXTRA_KEY_QR_SCAN);
            searchNewFriend(scanResult);
        }
    }
}
