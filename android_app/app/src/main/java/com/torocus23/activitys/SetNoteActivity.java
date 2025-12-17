package com.torocus23.activitys;

import android.content.Intent;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import com.torocus23.R;
import com.torocus23.base.BaseActivity;
import com.torocus23.event.ContactEvent;
import com.torocus23.model.BaseInfo;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;

import org.greenrobot.eventbus.EventBus;
import com.torocus23.databinding.ActivitySetNoteBinding;

/**
 * 修改备注
 */
public class SetNoteActivity extends BaseActivity {
    private ActivitySetNoteBinding binding;
    private String fid;

    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }
    
    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivitySetNoteBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
    }

    @Override
    public void initData() {
        setStatusBar(STATUSBAR_COLOR);
        binding.titleLayout.title.setText(getResources().getString(R.string.modify_note));
        fid = getIntent().getStringExtra("fid");
        setupClickListeners();
    }
    
    private void setupClickListeners() {
        binding.titleLayout.back.setOnClickListener(v -> finish());
        
        binding.confirm.setOnClickListener(v -> {
            if(!TextUtils.isEmpty(binding.note.getText().toString().trim())){
                if(TextUtils.isEmpty(fid)){
                    Intent intent = new Intent();
                    intent.putExtra("note",binding.note.getText().toString().trim());
                    setResult(200,intent);
                    finish();
                }else{
                    modifyNote(binding.note.getText().toString().trim());
                }
            }
        });
    }

    /**
     * 修改好友备注
     * @param note
     */
    private void modifyNote(String note){
        showLoading(getResources().getString(R.string.requesting));
        RetrofitManager.getApiService().modifyFriendNote(fid,note, ShareUtils.getString(this,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<Object>(this) {
                    @Override
                    public void onSuccess(BaseInfo<Object> baseInfo) {
                        hideLoading();
                        EventBus.getDefault().post(new ContactEvent());
                        Intent intent = new Intent();
                        intent.putExtra("note",note);
                        setResult(RESULT_OK,intent);
                        finish();
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if(code == 401){
                            LogoutUtils.logout(SetNoteActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });
    }
}
