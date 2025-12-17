package com.torocus23.im.adapter;


import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.torocus23.R;
import com.torocus23.im.model.GroupDetailsBean;

import java.util.ArrayList;
import java.util.List;
import com.torocus23.databinding.ItemSelectContactBinding;

public class GroupPowerAdapter extends RecyclerView.Adapter<GroupPowerAdapter.ViewHolder> {

    private List<GroupDetailsBean.MembersBean> mList = new ArrayList<>();
    private Context mContext;
    private String type;

    public GroupPowerAdapter(Context mContext,String type) {
        this.mContext = mContext;
        this.type = type;
    }

    public void addData(List<GroupDetailsBean.MembersBean> list) {
        mList.clear();
        mList.addAll(list);
        notifyDataSetChanged();
    }


    @NonNull
    @Override
    public GroupPowerAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemSelectContactBinding.inflate(LayoutInflater.from(mContext), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull GroupPowerAdapter.ViewHolder holder, int position) {
        holder.setIsRecyclable(false);
        GroupDetailsBean.MembersBean data = mList.get(position);

        holder.itemUserName.setText(TextUtils.isEmpty(data.getQname()) ? data.getMemberNickName() :data.getQname());
        if("transfer".equals(type)){
            holder.itemCb.setVisibility(View.GONE);
        }else{
            holder.itemCb.setVisibility(View.VISIBLE);
        }
        holder.itemCb.setChecked(data.isSelect());

        holder.itemCb.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                mList.get(position).setSelect(b);
                mOnItemClickListener.onSelectItem(data);
            }
        });

        holder.itemLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if("transfer".equals(type)){
                    mOnItemClickListener.onTransferItem(data);
                }
            }
        });
    }


    @Override
    public int getItemCount() {
        return mList == null ? 0 : mList.size();
    }


    public class ViewHolder extends RecyclerView.ViewHolder {
        private ItemSelectContactBinding binding;
        CheckBox itemCb;
        ImageView itemHead;
        TextView itemUserName;
        LinearLayout itemLayout;
        
        public ViewHolder(@NonNull ItemSelectContactBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.itemCb = binding.itemCb;
            this.itemHead = binding.itemHead;
            this.itemUserName = binding.itemUserName;
            this.itemLayout = binding.itemLayout;
        }
    }

    public onItemClickListener mOnItemClickListener;
    public interface onItemClickListener{
        void onSelectItem(GroupDetailsBean.MembersBean data);
        void onTransferItem(GroupDetailsBean.MembersBean data);

    }

    public void setOnItemClickListener(onItemClickListener onItemClickListener){
        this.mOnItemClickListener = onItemClickListener;
    }
}
