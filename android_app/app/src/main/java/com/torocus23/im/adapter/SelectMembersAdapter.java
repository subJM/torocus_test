package com.torocus23.im.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.torocus23.R;
import com.torocus23.im.model.GroupDetailsBean;
import com.torocus23.util.GlideUtils;

import java.util.ArrayList;
import java.util.List;
import com.torocus23.databinding.ItemSelectBinding;

public class SelectMembersAdapter extends RecyclerView.Adapter<SelectMembersAdapter.ViewHolder> {
    private List<GroupDetailsBean.MembersBean> mList = new ArrayList<>();
    private Context mContext;
    public SelectMembersAdapter(Context context){
        this.mContext = context;
    }
    public void addData(List<GroupDetailsBean.MembersBean> list){
        mList.clear();
        this.mList.addAll(list);
        notifyDataSetChanged();
    }
    public void removeData(int position){
        mList.remove(position);
        notifyItemRemoved(position);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemSelectBinding.inflate(LayoutInflater.from(mContext), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        GlideUtils.rectangleImg(mContext,mList.get(position).getHeadUrl(),holder.ivHead);
    }

    @Override
    public int getItemCount() {
        return mList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder{
        private ItemSelectBinding binding;
        ImageView ivHead;
        
        public ViewHolder(@NonNull ItemSelectBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.ivHead = binding.itemHead;
        }
    }

}
