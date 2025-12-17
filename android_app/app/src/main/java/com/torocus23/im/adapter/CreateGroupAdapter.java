package com.torocus23.im.adapter;


import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.torocus23.R;
import com.torocus23.model.Contact;
import com.torocus23.util.GlideUtils;

import java.util.ArrayList;
import java.util.List;
import com.torocus23.databinding.ItemSelectContactBinding;

/**
 * 发起群聊适配器
 */
public class CreateGroupAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private List<Contact> mList = new ArrayList<>();
    private Context mContext;

    public CreateGroupAdapter(Context mContext) {
        this.mContext = mContext;
    }

    public void addData(List<Contact> list) {
        mList.clear();
        mList.addAll(list);
        notifyDataSetChanged();
    }


    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemSelectContactBinding.inflate(LayoutInflater.from(mContext), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        holder.setIsRecyclable(false);
        ViewHolder viewHolder = (ViewHolder)holder;
        Contact data = mList.get(position);
        GlideUtils.groupHead(mContext,data.getHeadimgurl(),((ViewHolder) holder).itemHead);
        viewHolder.itemUserName.setText(TextUtils.isEmpty(data.getNote()) ? data.getNickName() :data.getNote());

        viewHolder.itemCb.setChecked(data.isSelect());

        viewHolder.itemCb.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                mList.get(position).setSelect(b);
                mOnItemClickListener.onSelectItem(data);
            }
        });
    }


    @Override
    public int getItemCount() {
        return mList == null ? 0 : mList.size();
    }


    public class ViewHolder extends RecyclerView.ViewHolder {
        private ItemSelectContactBinding binding;
        CheckBox itemCb;
        ImageView itemHead;
        TextView itemUserName;
        LinearLayout itemLayout;
        
        public ViewHolder(@NonNull ItemSelectContactBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.itemCb = binding.itemCb;
            this.itemHead = binding.itemHead;
            this.itemUserName = binding.itemUserName;
            this.itemLayout = binding.itemLayout;
        }
    }

    public onItemClickListener mOnItemClickListener;
    public interface onItemClickListener{
        void onSelectItem(Contact data);
    }

    public void setOnItemClickListener(onItemClickListener onItemClickListener){
        this.mOnItemClickListener = onItemClickListener;
    }
}
