package com.torocus23.im.activitys;

import android.content.Intent;
import android.text.TextUtils;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.torocus23.R;
import com.torocus23.activitys.MainActivity;
import com.torocus23.base.BaseActivity;
import com.torocus23.im.Constants;
import com.torocus23.im.GlobalVariable;
import com.torocus23.im.adapter.GroupDetailMenmberAdapter;
import com.torocus23.im.event.GroupListEvent;
import com.torocus23.im.model.GroupDetailsBean;
import com.torocus23.im.utils.ChatRecordUtils;
import com.torocus23.model.BaseInfo;
import com.torocus23.network.ApiService;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;

import org.greenrobot.eventbus.EventBus;
import com.torocus23.databinding.ActivityGroupDetailsBinding;

/**
 * 群详情
 */
public class GroupDetailsActivity extends BaseActivity {
    private ActivityGroupDetailsBinding binding;


    private GroupDetailMenmberAdapter adapter;
    private String chatId;
    private GroupDetailsBean groupDetailsBean;
    private String userId;
    private int isManager,mute;
    private boolean isFirst;

    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }
    
    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivityGroupDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
    }

    @Override
    public void initData() {
        setStatusBar(STATUSBAR_COLOR);
        userId = ShareUtils.getString(this,"userId","");
        binding.titleLayout.title.setText(getResources().getString(R.string.chat_details));
        chatId = getIntent().getStringExtra("chatId");

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setOrientation(LinearLayoutManager.HORIZONTAL);
        binding.groupRv.setLayoutManager(layoutManager);
        adapter = new GroupDetailMenmberAdapter(this);
        binding.groupRv.setAdapter(adapter);

        binding.swithMute.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                mute = b ? 1 : 0;
                if(isFirst){
                    setMute();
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
        
        binding.checkMembers.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            if(groupDetailsBean != null){
                Intent intent = new Intent(this,CheckMembersActivity.class);
                intent.putExtra("groupDetailsBean",groupDetailsBean);
                startActivity(intent);
            }
        });
        
        binding.groupNameLayout.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            Intent intent = new Intent(this,ModifyGroupNameActivity.class);
            intent.putExtra("chatId",chatId);
            startActivity(intent);
        });
        
        binding.groupNicknameLayout.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            Intent intent = new Intent(this,MineGroupNoteActivity.class);
            intent.putExtra("chatId",chatId);
            startActivity(intent);
        });
        
        binding.groupQrLayout.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            if(groupDetailsBean != null){
                Intent intent = new Intent(this,QrCodeActivity.class);
                intent.putExtra("chatType", Constants.GROUP_CHAT);
                intent.putExtra("chatId", chatId);
                intent.putExtra("name", groupDetailsBean.getName());
                startActivity(intent);
            }
        });
        
        binding.groupOddsLayout.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            Intent intent = new Intent(this,OddsActivity.class);
            intent.putExtra("chatId", chatId);
            startActivity(intent);
        });
        
        binding.groupNoticeLayout.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            if( groupDetailsBean != null && userId.equals(groupDetailsBean.getCreator())){
                Intent intent = new Intent(this,GroupNoticeActivity.class);
                startActivity(intent);
            }
        });
        
        binding.groupManageLayout.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            if(groupDetailsBean != null){
                Intent intent = new Intent(this,GroupManagementActivity.class);
                intent.putExtra("groupDetailsBean",groupDetailsBean);
                startActivity(intent);
            }
        });
        
        binding.groupApplyLayout.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            Intent intent = new Intent(this, GroupApplyListActivity.class);
            intent.putExtra("chatId",chatId);
            startActivity(intent);
        });
        
        binding.groupComplaintLayout.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            Intent intent = new Intent(this,ComplaintActivity.class);
            intent.putExtra("chatId", chatId);
            startActivity(intent);
        });
        
        binding.tvGroupQuit.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            if(groupDetailsBean != null){
                if(userId.equals(groupDetailsBean.getCreator())){
                    // TODO: 解散群聊 기능
                }else{
                    exitGroup();
                }
            }
        });
    }


    /**
     * 获取群信息
     */
    private void getGroupInfo() {
        isFirst = false;
        showLoading(getResources().getString(R.string.loading));
        ApiService apiService = RetrofitManager.getApiService();
        apiService.getGroupInfo(Long.parseLong(chatId), ShareUtils.getString(this, "sessionId", ""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<GroupDetailsBean>(this) {
                    @Override
                    public void onSuccess(BaseInfo<GroupDetailsBean> baseInfo) {
                        if (baseInfo.getData() != null) {
                            groupDetailsBean = baseInfo.getData();
                            GlobalVariable.groupDetailsBean = groupDetailsBean;
                            if (baseInfo.getData().getIsDel() == 1 || baseInfo.getData().getIsRemove() == 1) {
                                if (baseInfo.getData().getIsDel() == 1) {
                                    showShortToast(getResources().getString(R.string.group_dismiss));
                                } else {
                                    showShortToast(getResources().getString(R.string.you_are_no_longer_in_the_group));
                                }
                                finish();
                            } else {
                                adapter.addData(groupDetailsBean.getMembers(),groupDetailsBean.getCreator());
                                binding.tvGroupName.setText(groupDetailsBean.getName());
                                binding.tvGroupNotice.setText(TextUtils.isEmpty(groupDetailsBean.getNotice())? getResources().getString(R.string.not_set) : groupDetailsBean.getNotice());
                                if(groupDetailsBean.getApplyCount() > 0 ){
                                    binding.tvGroupApplyNum.setVisibility(View.VISIBLE);
                                    if(groupDetailsBean.getApplyCount() > 99){
                                        binding.tvGroupApplyNum.setText("99+");
                                    }else{
                                        binding.tvGroupApplyNum.setText(groupDetailsBean.getApplyCount()+"");
                                    }

                                }else{
                                    binding.tvGroupApplyNum.setVisibility(View.GONE);
                                }
                                for(GroupDetailsBean.MembersBean g : groupDetailsBean.getMembers()){
                                    if(userId.equals(g.getUid())){
                                        isManager = g.getManagerFlag();
                                        mute = g.getMute();
                                        binding.swithMute.setChecked(mute == 0 ? false : true);
                                        break;
                                    }
                                }

                                if(userId.equals(groupDetailsBean.getCreator())){
                                    binding.tvGroupQuit.setText(getResources().getString(R.string.delete_quit));
                                    binding.groupManageLayout.setVisibility(View.VISIBLE);
                                }else{
                                    binding.tvGroupQuit.setText(getResources().getString(R.string.quit));
                                    binding.groupManageLayout.setVisibility(View.GONE);
                                    if(isManager == 0){
                                        binding.groupApplyLayout.setVisibility(View.GONE);
                                    }

                                }

                                isFirst = true;
                            }
                        }
                        hideLoading();
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if (code == 401) {
                            LogoutUtils.logout(GroupDetailsActivity.this);
                        } else {
                            showShortToast(errorMsg);
                        }
                    }
                });
    }



    /**
     * 退出群聊
     */
    private void exitGroup(){
        showLoading(getResources().getString(R.string.requesting));
        RetrofitManager.getApiService().exit(chatId,ShareUtils.getString(this,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<Object>(this) {
                    @Override
                    public void onSuccess(BaseInfo<Object> baseInfo) {
                        ChatRecordUtils chatRecordUtils = new ChatRecordUtils(GroupDetailsActivity.this);
                        chatRecordUtils.delete(Constants.GROUP_CHAT,chatId);
                        startActivity(new Intent(GroupDetailsActivity.this, MainActivity.class));
                        EventBus.getDefault().post(new GroupListEvent());
                        finish();
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if (code == 401) {
                            LogoutUtils.logout(GroupDetailsActivity.this);
                        } else {
                            showShortToast(errorMsg);
                        }
                    }
                });
    }


    /**
     * 设置声音
     */
    private void setMute(){
        RetrofitManager.getApiService().setGroupMute(chatId,mute,ShareUtils.getString(this,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<Object>(this) {
                    @Override
                    public void onSuccess(BaseInfo<Object> baseInfo) {

                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        if (code == 401) {
                            LogoutUtils.logout(GroupDetailsActivity.this);
                        } else {
                            showShortToast(errorMsg);
                        }
                    }
                });
    }
    @Override
    protected void onResume() {
        super.onResume();
        getGroupInfo();
    }
}
