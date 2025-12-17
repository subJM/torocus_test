package com.torocus23.adapter;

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
import com.torocus23.model.ApplyBean;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.GlideUtils;

import java.util.ArrayList;
import java.util.List;
import com.torocus23.databinding.ItemApplyBinding;

public class ApplyAdapter extends RecyclerView.Adapter<ApplyAdapter.ViewHolder> {

    private Context mContext;
    private List<ApplyBean> mList = new ArrayList<>();

    public ApplyAdapter(Context mContext) {
        this.mContext = mContext;
    }
    public void addData(List<ApplyBean> list){
        this.mList.addAll(list);
        notifyDataSetChanged();
    }

    public void updateList(int pos, int status){
        mList.get(pos).setStatus(status);
        notifyItemChanged(pos);
    }
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemApplyBinding.inflate(LayoutInflater.from(mContext), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        ApplyBean data = mList.get(position);
        holder.tvName.setText(data.getNickname());
        GlideUtils.groupHead(mContext, data.getHeadimgurl(),holder.ivHead);
        if(TextUtils.isEmpty(data.getRemark())){
            holder.tvTime.setText(mContext.getResources().getString(R.string.i_am)+data.getNickname()+ mContext.getResources().getString(R.string.add_friend_tip));
        }else{
            holder.tvTime.setText(data.getRemark());
        }
        if(data.getStatus() == 0 ){
            holder.tvApplyPass.setVisibility(View.VISIBLE);
            holder.tvProcessed.setVisibility(View.GONE);
        }else if(data.getStatus() == 1){
            holder.tvApplyPass.setVisibility(View.GONE);
            holder.tvProcessed.setVisibility(View.VISIBLE);
        }


        holder.tvApplyPass.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(FastClickUtils.isFastClick())
                    return;
                mOnItemClickListener.onPassClick(v,position,data);
            }
        });
    }

    @Override
    public int getItemCount() {
        return mList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private ItemApplyBinding binding;
        ImageView ivHead;
        TextView tvApplyPass;
        TextView tvProcessed;
        TextView tvName;
        TextView tvTime;
        
        public ViewHolder(@NonNull ItemApplyBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.ivHead = binding.itemApplyHead;
            this.tvApplyPass = binding.itemApplyPass;
            this.tvProcessed = binding.itemApplyProcessed;
            this.tvName = binding.itemApplyName;
            this.tvTime = binding.itemApplyTime;
        }
    }

    public onItemClickListener mOnItemClickListener;
    public interface onItemClickListener {
        //通过
        void onPassClick(View view, int position, ApplyBean applyBean);
    }
    public void setonItemClickListener(onItemClickListener listener) {
        this.mOnItemClickListener = listener;
    }
}
