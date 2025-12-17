package com.torocus23.activitys;

import android.content.Intent;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.torocus23.R;
import com.torocus23.adapter.InviteFriendAdapter;
import com.torocus23.adapter.InviteFriendAdapter.onItemClickListener;
import com.torocus23.base.BaseActivity;
import com.torocus23.im.Constants;
import com.torocus23.im.GlobalVariable;
import com.torocus23.im.activitys.ConversationActivity;
import com.torocus23.im.model.MsgGameBean;
import com.torocus23.model.BaseInfo;
import com.torocus23.model.Contact;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;
import com.torocus23.databinding.ActivityInviteFriendBinding;

public class InviteFriendActivity extends BaseActivity {
    private ActivityInviteFriendBinding binding;
    private InviteFriendAdapter adapter;
    private String gameName;
    
    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }
    
    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivityInviteFriendBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
    }

    @Override
    public void initData() {
        gameName = getIntent().getStringExtra("gameName");
        binding.rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new InviteFriendAdapter(this);
        binding.rv.setAdapter(adapter);

        adapter.addData(GlobalVariable.ContactsList);

        adapter.setonItemClickListener(new onItemClickListener() {
            @Override
            public void onClick(Contact data) {
                invateGame(gameName,data.getFid());
            }
        });
        
        setupClickListeners();
    }
    
    private void setupClickListeners() {
        binding.titleLayout.back.setOnClickListener(v -> finish());
    }


    private void invateGame(String name,String chatId){
        showLoading(getResources().getString(R.string.requesting));
        RetrofitManager.getApiService().invateGame(name,chatId, ShareUtils.getString(this,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<MsgGameBean>(this) {
                    @Override
                    public void onSuccess(BaseInfo<MsgGameBean> baseInfo) {
                        hideLoading();
                        if(baseInfo.getData() != null){
                            Intent intent = new Intent(InviteFriendActivity.this, ConversationActivity.class);
                            intent.putExtra("chatType", Constants.SINGLE_CHAT);
                            intent.putExtra("chatId",chatId);
                            startActivity(intent);
                            finish();
                        }

                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if(401 == code){
                            LogoutUtils.logout(InviteFriendActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });
    }
}
