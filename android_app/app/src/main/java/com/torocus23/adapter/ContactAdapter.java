package com.torocus23.adapter;


import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.torocus23.R;
import com.torocus23.activitys.FriendApplyListActivity;
import com.torocus23.activitys.FriendInfoActivity;
import com.torocus23.activitys.MobileConractActivity;
import com.torocus23.im.activitys.GroupListActivity;
import com.torocus23.model.Contact;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.GlideUtils;

import java.util.ArrayList;
import java.util.List;
import com.torocus23.databinding.ItemContactBinding;

/**
 * 通讯录适配器
 */
public class ContactAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int TYPE_ITEM = 0;
    private static final int TYPE_FOOTER = 1;

    private List<Contact> mList = new ArrayList<>();
    private Context mContext;

    public ContactAdapter(Context mContext) {
        this.mContext = mContext;
    }

    public void addData(List<Contact> list) {
        mList.clear();
        mList.addAll(list);
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        if (position + 1 == getItemCount()) {
            return TYPE_FOOTER;
        } else {
            return TYPE_ITEM;
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemContactBinding.inflate(LayoutInflater.from(mContext), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        ViewHolder viewHolder = (ViewHolder)holder;
        Contact data = mList.get(position);
        if(position == 0 ){
            Glide.with(mContext).load(R.mipmap.addressbook_add_friend).into(viewHolder.itemHead);
            if(data.getNum() >0){
                viewHolder.itemAddNum.setVisibility(View.VISIBLE);
                viewHolder.itemAddNum.setText(data.getNum()+"");
            }else{
                viewHolder.itemAddNum.setVisibility(View.GONE);
            }
        }else if(position == 1){
            viewHolder.itemAddNum.setVisibility(View.GONE);
            Glide.with(mContext).load(R.mipmap.addressbook_group_chat).into(viewHolder.itemHead);
        }else if(position == 2){
            viewHolder.itemAddNum.setVisibility(View.GONE);
            Glide.with(mContext).load(R.mipmap.addressbook_phone_contact).into(viewHolder.itemHead);
        }else if(position > 2){
            viewHolder.itemAddNum.setVisibility(View.GONE);
            GlideUtils.groupHead(mContext, data.getHeadimgurl(),viewHolder.itemHead);
        }

        viewHolder.itemUserName.setText(TextUtils.isEmpty(data.getNote()) ? data.getNickName() :data.getNote());
        viewHolder.itemLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(FastClickUtils.isFastClick()){
                    return;
                }else{
                    Intent intent = new Intent();
                    if(position == 0){
                        intent.setClass(mContext, FriendApplyListActivity.class);
                    }else if(position == 1){
                        intent.setClass(mContext, GroupListActivity.class);
                    }else if(position == 2){
                        intent.setClass(mContext, MobileConractActivity.class);
                    }else{
                        intent.putExtra("fid",data.getFid());
                        intent.putExtra("isAdd",false);
                        intent.setClass(mContext, FriendInfoActivity.class);
                    }
                    mContext.startActivity(intent);
                }
            }
        });



    }


    @Override
    public int getItemCount() {
        return mList == null ? 0 : mList.size();
    }



    public class ViewHolder extends RecyclerView.ViewHolder {
        private ItemContactBinding binding;
        ImageView itemHead;
        TextView itemUserName;
        LinearLayout itemLayout;
        TextView itemAddNum;
        
        public ViewHolder(@NonNull ItemContactBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.itemHead = binding.itemHead;
            this.itemUserName = binding.itemUserName;
            this.itemLayout = binding.itemLayout;
            this.itemAddNum = binding.itemAddNum;
        }
    }
}
