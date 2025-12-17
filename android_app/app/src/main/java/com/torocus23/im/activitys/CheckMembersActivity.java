package com.torocus23.im.activitys;

import android.content.Intent;
import android.view.View;
import android.widget.TextView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.torocus23.R;
import com.torocus23.base.BaseActivity;
import com.torocus23.im.adapter.CheckMembersAdapter;
import com.torocus23.im.model.GroupDetailsBean;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.ShareUtils;
import com.torocus23.view.GridSpacingItemDecoration;
import com.torocus23.databinding.ActivityCheckMembersBinding;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 查看群成员
 */
public class CheckMembersActivity extends BaseActivity {
    private ActivityCheckMembersBinding binding;
    private CheckMembersAdapter adapter;
    private GroupDetailsBean groupDetailsBean;
    List<GroupDetailsBean.MembersBean> mList = new ArrayList<>();
    private String userId;
    private int isManager;

    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }
    
    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivityCheckMembersBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
    }

    @Override
    public void initData() {
        setStatusBar(STATUSBAR_COLOR);
        binding.titleLayout.title.setText(getResources().getString(R.string.all_members));
        userId = ShareUtils.getString(this,"userId","");
        groupDetailsBean = (GroupDetailsBean)getIntent().getSerializableExtra("groupDetailsBean");
        if(groupDetailsBean != null){
            for(GroupDetailsBean.MembersBean g : groupDetailsBean.getMembers()){
                if(userId.equals(g.getUid())){
                    isManager = g.getManagerFlag();
                    break;
                }
            }
            mList.addAll(groupDetailsBean.getMembers());
            GroupDetailsBean.MembersBean membersBean = new GroupDetailsBean.MembersBean();
            membersBean.setAction("add");
            mList.add(membersBean);
            if(isManager != 0){
                GroupDetailsBean.MembersBean membersBean2 = new GroupDetailsBean.MembersBean();
                membersBean2.setAction("remove");
                mList.add(membersBean2);
            }
        }

        GridLayoutManager layoutManager = new GridLayoutManager(this,5);
        binding.rv.setLayoutManager(layoutManager);
        binding.rv.addItemDecoration(new GridSpacingItemDecoration(5, 30, true));
        adapter = new CheckMembersAdapter(this,mList);
        binding.rv.setAdapter(adapter);
        
        setupClickListeners();

        adapter.setonItemClickListener(new CheckMembersAdapter.onItemClickListener() {
            @Override
            public void onHeadClick(View view, int position, GroupDetailsBean.MembersBean data) {

            }

            @Override
            public void onAddItem() {
                List<GroupDetailsBean.MembersBean> list = new ArrayList<>();
                for(GroupDetailsBean.MembersBean gm : groupDetailsBean.getMembers()){
                    if(!groupDetailsBean.getCreator().equals(gm.getUid())){
                        list.add(gm);
                    }
                }
                Intent intent = new Intent(CheckMembersActivity.this,CreateGroupActivity.class);
                intent.putExtra("chatId",groupDetailsBean.getId());
                intent.putExtra("memberList",(Serializable) list);
                startActivity(intent);
                finish();
            }

            @Override
            public void onDeleteItem() {
                Intent intent = new Intent(CheckMembersActivity.this,GroupPowerActivity.class);
                intent.putExtra("groupDetailsBean",groupDetailsBean);
                intent.putExtra("type","delete");
                startActivity(intent);
                finish();
            }
        });
    }
    
    private void setupClickListeners() {
        binding.titleLayout.back.setOnClickListener(v -> {
            if(FastClickUtils.isFastClick()) return;
            finish();
        });
    }
}
