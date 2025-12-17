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

import com.torocus23.R;
import com.torocus23.im.Constants;
import com.torocus23.im.activitys.ConversationActivity;
import com.torocus23.model.SearchBean;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.GlideUtils;

import java.util.ArrayList;
import java.util.List;
import com.torocus23.databinding.ItemSearchBinding;

public class SearchAdapter extends RecyclerView.Adapter<SearchAdapter.ViewHolder> {

    private List<SearchBean> mList = new ArrayList<>();
    private Context mContext;

    public SearchAdapter(Context mContext) {
        this.mContext = mContext;
    }

    public void addData(List<SearchBean> list) {
        this.mList.clear();
        this.mList.addAll(list);
        notifyDataSetChanged();
    }

    public void clearData() {
        mList.clear();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemSearchBinding.inflate(LayoutInflater.from(mContext), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SearchBean data = mList.get(position);

        if(data.getType() == 2){
            holder.itemId.setVisibility(View.GONE);
            GlideUtils.groupHead(mContext,data.getHeadImgUrl(),holder.itemHead);
        }else{
            holder.itemId.setVisibility(View.VISIBLE);
            holder.itemId.setText("ID:"+data.getId());
            GlideUtils.rectangleImg(mContext,data.getHeadImgUrl(),holder.itemHead);
        }
        if(data.getType() == 1){
            holder.itemName.setText(TextUtils.isEmpty(data.getCnote())? data.getNickname() : data.getCnote());
        }else{
            holder.itemName.setText(TextUtils.isEmpty(data.getNote())? data.getNickname() : data.getNote());
        }

        holder.itemLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(FastClickUtils.isFastClick()){
                    return;
                }else{
                    Intent intent = new Intent(mContext, ConversationActivity.class);
                    intent.putExtra("isRefresh",true);
                    if(data.getType() == 2){
                        intent.putExtra("groupId",data.getId());
                        intent.putExtra("chatType", Constants.GROUP_CHAT);
                    }else{
                        intent.putExtra("fid",data.getId());
                        intent.putExtra("chatType", Constants.SINGLE_CHAT);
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
        private ItemSearchBinding binding;
        LinearLayout itemLayout;
        ImageView itemHead;
        TextView itemName;
        TextView itemId;
        
        public ViewHolder(@NonNull ItemSearchBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.itemLayout = binding.itemLayout;
            this.itemHead = binding.itemHead;
            this.itemName = binding.itemName;
            this.itemId = binding.itemId;
        }
    }
}
