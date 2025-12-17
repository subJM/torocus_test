package com.torocus23.im.adapter;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.torocus23.R;
import com.torocus23.im.model.GroupDetailsBean;
import com.torocus23.util.GlideUtils;

import java.util.ArrayList;
import java.util.List;
import com.torocus23.databinding.ItemMembersBinding;

public class GroupDetailMenmberAdapter extends RecyclerView.Adapter<GroupDetailMenmberAdapter.ViewHolder> {
    private Context mContext;
    private List<GroupDetailsBean.MembersBean> mList = new ArrayList<>();
    private String groupOwner;

    public GroupDetailMenmberAdapter(Context mContext) {
        this.mContext = mContext;
    }

    public void addData(List<GroupDetailsBean.MembersBean> list , String groupOwner){
        this.groupOwner = groupOwner;
        this.mList.clear();
        this.mList.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemMembersBinding.inflate(LayoutInflater.from(mContext), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        GroupDetailsBean.MembersBean data = mList.get(position);
        if(TextUtils.isEmpty(data.getQname())){
            holder.tvName.setText(data.getMemberNickName());
        }else{
            holder.tvName.setText(data.getQname());
        }

        GlideUtils.rectangleImg(mContext, data.getHeadUrl(),holder.ivHead);
        if(groupOwner.equals(data.getUid())){
            holder.tvManager.setText(mContext.getResources().getString(R.string.group_leader));
            holder.tvManager.setVisibility(View.VISIBLE);
            holder.tvManager.setBackgroundResource(R.drawable.corners_yellow);
        }else{
            if(data.getManagerFlag() == 1){
                holder.tvManager.setText(mContext.getResources().getString(R.string.manager));
                holder.tvManager.setVisibility(View.VISIBLE);
                holder.tvManager.setBackgroundResource(R.drawable.corners_red);
            }else{
                holder.tvManager.setText("");
                holder.tvManager.setVisibility(View.INVISIBLE);
                holder.tvManager.setBackground(null);
            }
        }
    }

    @Override
    public int getItemCount() {
        return mList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder{
        private ItemMembersBinding binding;
        TextView tvManager;
        ImageView ivHead;
        TextView tvName;
        
        public ViewHolder(@NonNull ItemMembersBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.tvManager = binding.manager;
            this.ivHead = binding.head;
            this.tvName = binding.name;
        }
    }
}
