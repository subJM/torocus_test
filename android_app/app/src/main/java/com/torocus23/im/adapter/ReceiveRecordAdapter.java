package com.torocus23.im.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;


import com.torocus23.R;
import com.torocus23.im.model.CheckRedpackageBean;
import com.torocus23.util.DateUtil;
import com.torocus23.util.GlideUtils;

import java.util.ArrayList;
import java.util.List;
import com.torocus23.databinding.ItemReceiveRecordBinding;

public class ReceiveRecordAdapter extends RecyclerView.Adapter<ReceiveRecordAdapter.ViewHolder> {

    private Context mContext;
    private List<CheckRedpackageBean.UsersBean> mList = new ArrayList<>();

    public ReceiveRecordAdapter(Context mContext) {
        this.mContext = mContext;
    }

    public void addData(List<CheckRedpackageBean.UsersBean> list) {
        this.mList.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemReceiveRecordBinding.inflate(LayoutInflater.from(mContext), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CheckRedpackageBean.UsersBean data = mList.get(position);
        holder.itemName.setText(data.getNickname());
        holder.itemTime.setText(DateUtil.getDateToString(data.getCreateTime(),"yyyy-MM-dd HH:mm:ss"));
        holder.itemAmount.setText(data.getAmount()+mContext.getResources().getString(R.string.integral));
        GlideUtils.groupHead(mContext, data.getHeadUrl(),holder.itemHead);
        if(data.getIsThundered() == 1){
            holder.ivThunder.setVisibility(View.VISIBLE);
            holder.itemPayFor.setVisibility(View.VISIBLE);
            holder.itemPayFor.setText(mContext.getResources().getString(R.string.compensate_for)+data.getOddAmount()+mContext.getResources().getString(R.string.integral));
        }else{
            holder.ivThunder.setVisibility(View.GONE);
            holder.itemPayFor.setVisibility(View.GONE);
        }

    }

    @Override
    public int getItemCount() {
        return mList == null ? 0 : mList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private ItemReceiveRecordBinding binding;
        TextView itemPayFor;
        TextView itemAmount;
        ImageView itemHead;
        TextView itemName;
        TextView itemTime;
        ImageView ivThunder;
        
        public ViewHolder(@NonNull ItemReceiveRecordBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.itemPayFor = binding.itemPayfor;
            this.itemAmount = binding.itemAmount;
            this.itemHead = binding.itemHead;
            this.itemName = binding.itemName;
            this.itemTime = binding.itemTime;
            this.ivThunder = binding.thunder;
        }
    }
}
