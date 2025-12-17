package com.torocus23.im.activitys;


import android.content.Intent;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.torocus23.R;
import com.torocus23.base.BaseActivity;
import com.torocus23.im.Constants;
import com.torocus23.im.GlobalVariable;
import com.torocus23.im.adapter.CreateGroupAdapter;
import com.torocus23.im.adapter.SelectAdapter;
import com.torocus23.im.model.GroupDetailsBean;
import com.torocus23.im.model.RequstCreateGroupBean;
import com.torocus23.model.BaseInfo;
import com.torocus23.model.Contact;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;
import java.util.ArrayList;
import java.util.List;
import com.torocus23.databinding.ActivityCreateGroupBinding;

/**
 * 发起群聊/群成员退出/邀请成员
 */
public class CreateGroupActivity extends BaseActivity {
    private ActivityCreateGroupBinding binding;
    private SelectAdapter selectAdapter;
    private CreateGroupAdapter createGroupAdapter;
    private LinearLayoutManager linearLayoutManager1,linearLayoutManager2;
    private List<Contact> selectData = new ArrayList<>();
    private String chatId;
    private List<GroupDetailsBean.MembersBean> membersBeanList;

    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }
    
    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivityCreateGroupBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
    }

    @Override
    public void initData() {
        setStatusBar(STATUSBAR_COLOR);

        binding.titleLayout.title.setText(getResources().getString(R.string.select_contact));
        binding.titleLayout.titleRight.setText(getResources().getString(R.string.sure));
        try{
            chatId = getIntent().getStringExtra("chatId");
            membersBeanList = (List<GroupDetailsBean.MembersBean>) getIntent().getSerializableExtra("memberList");
        }catch (Exception e){
            e.printStackTrace();
        }
        binding.seletRv.setVisibility(View.GONE);
        linearLayoutManager1 = new LinearLayoutManager(this);
        linearLayoutManager1.setOrientation(LinearLayoutManager.HORIZONTAL);
        binding.seletRv.setLayoutManager(linearLayoutManager1);
        selectAdapter = new SelectAdapter(this);
        binding.seletRv.setAdapter(selectAdapter);


        linearLayoutManager2 = new LinearLayoutManager(this);
        linearLayoutManager2.setOrientation(LinearLayoutManager.VERTICAL);
        binding.contactsRv.setLayoutManager(linearLayoutManager2);
        createGroupAdapter = new CreateGroupAdapter(this);
        binding.contactsRv.setAdapter(createGroupAdapter);
        if(GlobalVariable.ContactsList != null && GlobalVariable.ContactsList.size() > 0){
            List<Contact> mList = new ArrayList<>();
            if(TextUtils.isEmpty(chatId)){
                mList.addAll(GlobalVariable.ContactsList);
            }else{
                boolean isHave = false;
                for(int i =0;i<GlobalVariable.ContactsList.size();i++){
                    for(int j=0;j<membersBeanList.size();j++){
                        if(GlobalVariable.ContactsList.get(i).getFid().equals(membersBeanList.get(j).getUid())){
                            isHave = true;
                            break;
                        }else{
                            isHave = false;
                        }
                    }
                    if(!isHave){
                        mList.add(GlobalVariable.ContactsList.get(i));
                    }

                }
            }

            createGroupAdapter.addData(mList);
        }

        createGroupAdapter.setOnItemClickListener(new CreateGroupAdapter.onItemClickListener() {
            @Override
            public void onSelectItem(Contact data) {
                if(data.isSelect()){
                    selectData.add(data);
                    selectAdapter.addData(selectData);
                }else{
                    for(int i=0;i<selectData.size();i++){
                        if(data.getFid().equals(selectData.get(i).getFid())){
                            selectData.remove(i);
                            selectAdapter.removeData(i);
                            break;
                        }
                    }
                }
                if(selectAdapter.getItemCount() > 0){
                    binding.seletRv.setVisibility(View.VISIBLE);
                    binding.titleLayout.titleRight.setText(getResources().getString(R.string.sure)+"("+selectAdapter.getItemCount()+")");
                }else {
                    binding.seletRv.setVisibility(View.GONE);
                    binding.titleLayout.titleRight.setText(getResources().getString(R.string.sure));
                }

            }
        });
        setupClickListeners();
    }
    
    private void setupClickListeners() {
        binding.titleLayout.back.setOnClickListener(v -> {
            if(FastClickUtils.isFastClick()) return;
            finish();
        });
        
        binding.titleLayout.titleRight.setOnClickListener(v -> {
            if(FastClickUtils.isFastClick()) return;
            if(selectData != null && selectData.size() > 0){
                ArrayList<String> ids = new ArrayList<>();
                for(Contact c : selectData){
                    ids.add(c.getFid());
                }
                if(TextUtils.isEmpty(chatId)){
                    createGroup(ids);
                }else{
                    addGroupMembers(ids);
                }
            }
        });
    }

    /**
     * 创建群聊
     * @param ids
     */
    private void createGroup(ArrayList<String> ids){
        showLoading(getResources().getString(R.string.requesting));
        RequstCreateGroupBean requstCreateGroupBean = new RequstCreateGroupBean();
        requstCreateGroupBean.setGroupName(getResources().getString(R.string.group));
        requstCreateGroupBean.setMemberIds(ids);
        RetrofitManager.getApiService().createGroup(requstCreateGroupBean, ShareUtils.getString(this,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<String>(this) {
                    @Override
                    public void onSuccess(BaseInfo<String> baseInfo) {
                        if(baseInfo.getData() != null){
                            for(int i=0;i< GlobalVariable.ContactsList.size();i++){
                                GlobalVariable.ContactsList.get(i).setSelect(false);
                            }
                            Intent intent = new Intent(CreateGroupActivity.this,ConversationActivity.class);
                            intent.putExtra("chatType", Constants.GROUP_CHAT);
                            intent.putExtra("chatId",baseInfo.getData());
                            startActivity(intent);
                            finish();
                        }
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if(401 == code){
                            LogoutUtils.logout(CreateGroupActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });
    }

    /**
     * 添加群成员
     * @param ids
     */
    private void addGroupMembers(ArrayList<String> ids){
        showLoading(getResources().getString(R.string.requesting));
        RetrofitManager.getApiService().addMembers(chatId,ids,ShareUtils.getString(this,"sessionId",""))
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
                        if(401 == code){
                            LogoutUtils.logout(CreateGroupActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });
    }
}
