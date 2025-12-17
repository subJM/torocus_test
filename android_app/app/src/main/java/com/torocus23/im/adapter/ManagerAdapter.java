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
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.GlideUtils;

import java.util.ArrayList;
import java.util.List;
import com.torocus23.databinding.ItemManagerBinding;

public class ManagerAdapter extends RecyclerView.Adapter<ManagerAdapter.ViewHolder> {

    private Context mContext;
    private List<GroupDetailsBean.MembersBean> mList = new ArrayList<>();

    public ManagerAdapter(Context mContext) {
        this.mContext = mContext;
    }

    public void addData(List<GroupDetailsBean.MembersBean> list) {
        mList.clear();
        mList.addAll(list);
        notifyDataSetChanged();
    }

    public void remove(int pos){
        mList.remove(pos);
        notifyItemRemoved(pos);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemManagerBinding.inflate(LayoutInflater.from(mContext), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        GroupDetailsBean.MembersBean data = mList.get(position);
        if(TextUtils.isEmpty(data.getQname())){
            holder.itemUserName.setText(data.getMemberNickName());
        }else{
            holder.itemUserName.setText(data.getQname());
        }
        GlideUtils.rectangleImg(mContext,data.getHeadUrl(),holder.itemHead);
        holder.itemCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(FastClickUtils.isFastClick())
                    return;
                mOnItemClickListener.onDeleteItem(data,position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return mList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private ItemManagerBinding binding;
        ImageView itemHead;
        TextView itemUserName;
        TextView itemCancel;
        
        public ViewHolder(@NonNull ItemManagerBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.itemHead = binding.itemHead;
            this.itemUserName = binding.itemUserName;
            this.itemCancel = binding.itemCancel;
        }
    }

    public onItemClickListener mOnItemClickListener;
    public interface onItemClickListener {
        void onDeleteItem(GroupDetailsBean.MembersBean data,int position);
    }
    public void setonItemClickListener(onItemClickListener listener) {
        this.mOnItemClickListener = listener;
    }
}
