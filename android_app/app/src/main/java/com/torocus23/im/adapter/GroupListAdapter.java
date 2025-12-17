package com.torocus23.im.adapter;

import android.content.Context;
import android.content.Intent;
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
import com.torocus23.im.model.GroupBean;
import com.torocus23.util.GlideUtils;

import java.util.ArrayList;
import java.util.List;
import com.torocus23.databinding.ItemGroupListBinding;

public class GroupListAdapter extends RecyclerView.Adapter<GroupListAdapter.ViewHolder> {

    private Context mContext;
    private List<GroupBean> mList = new ArrayList<>();

    public GroupListAdapter(Context context) {
        this.mContext = context;
    }

    public void addData(List<GroupBean> list) {
        this.mList.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemGroupListBinding.inflate(LayoutInflater.from(mContext), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        GroupBean groupBean = mList.get(position);
        GlideUtils.groupHead2(mContext,groupBean.getImg(),holder.itemHead);
        holder.itemName.setText(groupBean.getName() == null ? mContext.getResources().getString(R.string.group) : groupBean.getName());
        holder.itemLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(mContext, ConversationActivity.class);
                intent.putExtra("chatId",groupBean.getId());
                intent.putExtra("chatType", Constants.GROUP_CHAT);
                mContext.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return mList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private ItemGroupListBinding binding;
        LinearLayout itemLayout;
        ImageView itemHead;
        TextView itemName;
        
        public ViewHolder(@NonNull ItemGroupListBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.itemLayout = binding.itemLayout;
            this.itemHead = binding.itemHead;
            this.itemName = binding.itemName;
        }
    }
}
