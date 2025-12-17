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
import com.torocus23.im.model.GroupApplyBean;
import com.torocus23.util.DateUtil;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.GlideUtils;

import java.util.ArrayList;
import java.util.List;
import com.torocus23.databinding.ItemGroupApplyBinding;

public class GroupApplyAdapter extends RecyclerView.Adapter<GroupApplyAdapter.ViewHolder> {

    private Context mContext;
    private List<GroupApplyBean.ListBean> mList = new ArrayList<>();

    public GroupApplyAdapter(Context mContext) {
        this.mContext = mContext;
    }
    public void addData(List<GroupApplyBean.ListBean> list){
        this.mList.addAll(list);
        notifyDataSetChanged();
    }

    public void updateList(int pos, int status){
        mList.get(pos).setStatus(status);
        notifyDataSetChanged();
    }

    public void clearData(){
        mList.clear();
        notifyDataSetChanged();
    }
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemGroupApplyBinding.inflate(LayoutInflater.from(mContext), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        GroupApplyBean.ListBean data = mList.get(position);
        GlideUtils.rectangleImg(mContext,data.getHeadImgUrl(),holder.ivHead);
        holder.tvName.setText(data.getNickname());
        if(data.getType().equals("FRIENDS")){
            holder.tvTime.setText(DateUtil.getDateToString(data.getCreated(),"yyyy-MM-dd HH:mm:ss") +mContext.getResources().getString(R.string.apply_jion_group) );
        }else if(data.getType().equals("GROUP")){
            holder.tvTime.setText(data.getCreated() +mContext.getResources().getString(R.string.invite_jion_group) );
        }
        if(data.getStatus() == 0){
            holder.tvApplyRefuse.setVisibility(View.VISIBLE);
            holder.tvApplyPass.setVisibility(View.VISIBLE);
            holder.tvProcessed.setVisibility(View.GONE);
        }else if(data.getStatus() == 1){
            holder.tvApplyRefuse.setVisibility(View.GONE);
            holder.tvApplyPass.setVisibility(View.GONE);
            holder.tvProcessed.setVisibility(View.VISIBLE);
            holder.tvProcessed.setText(mContext.getResources().getString(R.string.passed));
        }else if(data.getStatus() == 2){
            holder.tvApplyRefuse.setVisibility(View.GONE);
            holder.tvApplyPass.setVisibility(View.GONE);
            holder.tvProcessed.setVisibility(View.VISIBLE);
            holder.tvProcessed.setText(mContext.getResources().getString(R.string.refused));
        }


        holder.tvApplyRefuse.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(FastClickUtils.isFastClick())
                    return;
                mOnItemClickListener.onRefuseClick(v,position,data);
            }
        });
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
        private ItemGroupApplyBinding binding;
        ImageView ivHead;
        TextView tvApplyRefuse;
        TextView tvApplyPass;
        TextView tvProcessed;
        TextView tvName;
        TextView tvTime;
        
        public ViewHolder(@NonNull ItemGroupApplyBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.ivHead = binding.itemApplyHead;
            this.tvApplyRefuse = binding.itemApplyRefuse;
            this.tvApplyPass = binding.itemApplyPass;
            this.tvProcessed = binding.itemApplyProcessed;
            this.tvName = binding.itemApplyName;
            this.tvTime = binding.itemApplyTime;
        }
    }

    public onItemClickListener mOnItemClickListener;
    public interface onItemClickListener {
        //拒绝
        void onRefuseClick(View view, int position, GroupApplyBean.ListBean applyBean);
        //通过
        void onPassClick(View view, int position, GroupApplyBean.ListBean applyBean);
    }
    public void setonItemClickListener(onItemClickListener listener) {
        this.mOnItemClickListener = listener;
    }
}
