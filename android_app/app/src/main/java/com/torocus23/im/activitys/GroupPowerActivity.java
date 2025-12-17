package com.torocus23.im.activitys;

import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.torocus23.R;
import com.torocus23.base.BaseActivity;
import com.torocus23.databinding.ActivityCreateGroupBinding;
import com.torocus23.im.adapter.GroupPowerAdapter;
import com.torocus23.im.adapter.SelectMembersAdapter;
import com.torocus23.im.model.GroupDetailsBean;
import com.torocus23.model.BaseInfo;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;
import com.torocus23.view.CommonDialog;

import java.util.ArrayList;
import java.util.List;

/**
 * 转让群主，删除群成员、管理员添加
 */
public class GroupPowerActivity extends BaseActivity {
    private ActivityCreateGroupBinding binding;
    private String type;
    private GroupDetailsBean groupDetailsBean;
    private List<GroupDetailsBean.MembersBean> mList = new ArrayList<>();

    private SelectMembersAdapter selectMembersAdapter;
    private GroupPowerAdapter groupPowerAdapter;
    private LinearLayoutManager linearLayoutManager1,linearLayoutManager2;
    private List<GroupDetailsBean.MembersBean> selectData = new ArrayList<>();

    @Override
    public int bindLayout() {
        return R.layout.activity_create_group;
    }

    @Override
    public void initData() {
        setStatusBar(STATUSBAR_COLOR);
        binding.titleLayout.title.setText(getResources().getString(R.string.select_contact));
        type = getIntent().getStringExtra("type");
        groupDetailsBean = (GroupDetailsBean)getIntent().getSerializableExtra("groupDetailsBean");

        linearLayoutManager1 = new LinearLayoutManager(this);
        linearLayoutManager1.setOrientation(LinearLayoutManager.HORIZONTAL);
        binding.seletRv.setLayoutManager(linearLayoutManager1);
        selectMembersAdapter = new SelectMembersAdapter(this);
        binding.seletRv.setAdapter(selectMembersAdapter);


        linearLayoutManager2 = new LinearLayoutManager(this);
        linearLayoutManager2.setOrientation(LinearLayoutManager.VERTICAL);
        binding.contactsRv.setLayoutManager(linearLayoutManager2);
        groupPowerAdapter = new GroupPowerAdapter(this,type);
        binding.contactsRv.setAdapter(groupPowerAdapter);
        binding.seletRv.setVisibility(View.GONE);
        if("transfer".equals(type)){
            //转让 删除
            for (GroupDetailsBean.MembersBean gm : groupDetailsBean.getMembers()){
                if(!groupDetailsBean.getCreator().equals(gm.getUid())){
                    mList.add(gm);
                }
            }

        }else if("delete".equals(type)){
            binding.titleLayout.titleRight.setText(getResources().getString(R.string.delete));
            for (GroupDetailsBean.MembersBean gm : groupDetailsBean.getMembers()){
                if(!groupDetailsBean.getCreator().equals(gm.getUid())){
                    mList.add(gm);
                }
            }
        }else if("manager".equals(type)){
            //添加管理员  群主和已经是管理员不显示
            binding.titleLayout.title.setText(getResources().getString(R.string.add_manager));
            binding.titleLayout.titleRight.setText(getResources().getString(R.string.add));
            for (GroupDetailsBean.MembersBean gm : groupDetailsBean.getMembers()){
                if(!groupDetailsBean.getCreator().equals(gm.getUid()) && gm.getManagerFlag() !=1){
                    mList.add(gm);
                }
            }
        }

        groupPowerAdapter.addData(mList);

        groupPowerAdapter.setOnItemClickListener(new GroupPowerAdapter.onItemClickListener() {
            @Override
            public void onSelectItem(GroupDetailsBean.MembersBean data) {
                if(data.isSelect()){
                    selectData.add(data);
                    selectMembersAdapter.addData(selectData);
                }else{
                    for(int i=0;i<selectData.size();i++){
                        if(data.getUid().equals(selectData.get(i).getUid())){
                            selectData.remove(i);
                            selectMembersAdapter.removeData(i);
                            break;
                        }
                    }
                }
                if(selectMembersAdapter.getItemCount() > 0){
                    binding.seletRv.setVisibility(View.VISIBLE);
                    if("manager".equals(type)){
                        binding.titleLayout.titleRight.setText(getResources().getString(R.string.add)+"("+selectMembersAdapter.getItemCount()+")");
                    }else if("delete".equals(type)){
                        binding.titleLayout.titleRight.setText(getResources().getString(R.string.delete)+"("+selectMembersAdapter.getItemCount()+")");
                    }
                }else {
                    binding.seletRv.setVisibility(View.GONE);
                    if("manager".equals(type)){
                        binding.titleLayout.titleRight.setText(getResources().getString(R.string.add));
                    }else if("delete".equals(type)){
                        binding.titleLayout.titleRight.setText(getResources().getString(R.string.delete));
                    }
                }
            }

            @Override
            public void onTransferItem(GroupDetailsBean.MembersBean data) {
                CommonDialog commonDialog = new CommonDialog(GroupPowerActivity.this);
                commonDialog.setTitle(getResources().getString(R.string.group_transfer))
                        .setContent(getResources().getString(R.string.transfer)
                                + (TextUtils.isEmpty(data.getQname()) ? data.getMemberNickName() : data.getQname())
                                +getResources().getString(R.string.lose_leader)  ).builder().show();
                commonDialog.setOnItemClickListener(new CommonDialog.OntemClickListener() {
                    @Override
                    public void onClick() {
                        transfer(data.getUid());
                    }
                });
            }
        });
        setupClickListeners();
    }
    
    private void setupClickListeners() {
        binding.titleLayout.back.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            finish();
        });
        
        binding.titleLayout.titleRight.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            if(selectData != null && selectData.size() > 0){
                ArrayList<String> ids = new ArrayList<>();
                String idStr = "";
                for(GroupDetailsBean.MembersBean gm : selectData){
                    ids.add(gm.getUid());
                    idStr += gm.getUid() + ",";
                }
                if("delete".equals(type)){
                    removeMembers(ids);
                }else if("manager".equals(type)){
                    setManager(ids);
                }
            }
        });
    }
    /**
     * 转让群主
     */
    private void transfer(String uid){
        showLoading(getResources().getString(R.string.requesting));
        RetrofitManager.getApiService().transfer(groupDetailsBean.getId(),uid, ShareUtils.getString(this,"sessionId",""))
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
                            LogoutUtils.logout(GroupPowerActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });
    }

    /**
     * 设置和取消管理员
     * @param ids
     */
    private void setManager(ArrayList<String> ids){
        showLoading(getResources().getString(R.string.requesting));
        RetrofitManager.getApiService().setManager(groupDetailsBean.getId(),ids,1, ShareUtils.getString(this,"sessionId",""))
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
                            LogoutUtils.logout(GroupPowerActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });
    }


    /**
     * 踢人
     * @param ids
     */
    private void removeMembers(ArrayList<String> ids){
        showLoading(getResources().getString(R.string.requesting));
        RetrofitManager.getApiService().removeMembers(groupDetailsBean.getId(),ids, ShareUtils.getString(this,"sessionId",""))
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
                            LogoutUtils.logout(GroupPowerActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });
    }

}
