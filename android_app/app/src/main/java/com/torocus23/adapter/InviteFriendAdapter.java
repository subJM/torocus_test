package com.torocus23.adapter;


import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.torocus23.R;
import com.torocus23.model.Contact;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.GlideUtils;

import java.util.ArrayList;
import java.util.List;
import com.torocus23.databinding.ItemContactBinding;

/**
 * 通讯录适配器
 */
public class InviteFriendAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int TYPE_ITEM = 0;
    private static final int TYPE_FOOTER = 1;

    private List<Contact> mList = new ArrayList<>();
    private Context mContext;

    public InviteFriendAdapter(Context mContext) {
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
        GlideUtils.groupHead(mContext, data.getHeadimgurl(),viewHolder.itemHead);
        viewHolder.itemUserName.setText(TextUtils.isEmpty(data.getNote()) ? data.getNickName() :data.getNote());
        viewHolder.itemLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(FastClickUtils.isFastClick()){
                    return;
                }else{
                    mOnItemClickListener.onClick(data);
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


    public onItemClickListener mOnItemClickListener;
    public interface onItemClickListener {
        void onClick(Contact data);
    }
    public void setonItemClickListener(onItemClickListener listener) {
        this.mOnItemClickListener = listener;
    }
}
