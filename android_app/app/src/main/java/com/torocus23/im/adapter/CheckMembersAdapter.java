package com.torocus23.im.adapter;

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
import com.torocus23.im.model.GroupDetailsBean;
import com.torocus23.util.GlideUtils;

import java.util.ArrayList;
import java.util.List;
import com.torocus23.databinding.ItemCheckMembersBinding;

/**
 * 全部成员
 */
public class CheckMembersAdapter extends RecyclerView.Adapter<CheckMembersAdapter.ViewHolder> {

    private Context mContext;
    private List<GroupDetailsBean.MembersBean> mList = new ArrayList<>();

    public CheckMembersAdapter(Context mContext, List<GroupDetailsBean.MembersBean> mList) {
        this.mContext = mContext;
        this.mList = mList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemCheckMembersBinding.inflate(LayoutInflater.from(mContext), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        GroupDetailsBean.MembersBean data = mList.get(position);
        if(TextUtils.isEmpty(data.getAction())){
            holder.itemNickname.setVisibility(View.VISIBLE);
            holder.itemNickname.setText(TextUtils.isEmpty(data.getQname()) ? data.getMemberNickName() :data.getQname());
            GlideUtils.rectangleImg(mContext,data.getHeadUrl(),holder.itemHead);
        }else if("add".equals(data.getAction())) {
            holder.itemHead.setBackgroundResource(R.mipmap.member_add);
            holder.itemNickname.setVisibility(View.INVISIBLE);
        }else if("remove".equals(data.getAction())){
            holder.itemHead.setBackgroundResource(R.mipmap.member_reduce);
            holder.itemNickname.setVisibility(View.INVISIBLE);
        }
        holder.itemLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(TextUtils.isEmpty(data.getAction())){
                    mOnItemClickListener.onHeadClick(view,position,data);
                }else if("add".equals(data.getAction())) {
                    mOnItemClickListener.onAddItem();
                }else if("remove".equals(data.getAction())){
                    mOnItemClickListener.onDeleteItem();
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return mList == null ? 0 : mList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private ItemCheckMembersBinding binding;
        LinearLayout itemLayout;
        ImageView itemHead;
        TextView itemNickname;
        
        public ViewHolder(@NonNull ItemCheckMembersBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.itemLayout = binding.itemLayout;
            this.itemHead = binding.itemHead;
            this.itemNickname = binding.itemNickname;
        }
    }

    public onItemClickListener mOnItemClickListener;
    public interface onItemClickListener {
        void onHeadClick(View view, int position, GroupDetailsBean.MembersBean data);
        void onAddItem();
        void onDeleteItem();
    }
    public void setonItemClickListener(onItemClickListener listener) {
        this.mOnItemClickListener = listener;
    }
}
