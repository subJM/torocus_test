package com.torocus23.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.RecyclerView.Adapter;

import com.torocus23.R;
import com.torocus23.model.DepositBean;
import com.torocus23.util.FastClickUtils;

import java.util.ArrayList;
import java.util.List;
import com.torocus23.databinding.ItemDepositBinding;

public class DepositAdapter extends Adapter<DepositAdapter.ViewHolder> {
    private Context mContext;
    private List<DepositBean.ListCfgBean> mList = new ArrayList<>();

    public DepositAdapter(Context mContext) {
        this.mContext = mContext;
    }

    public void addData(List<DepositBean.ListCfgBean> list){
        mList.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemDepositBinding.inflate(LayoutInflater.from(mContext), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.itemAount.setText(mList.get(position).getDeposit());
        holder.itemAount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(FastClickUtils.isFastClick())
                    return;
                mOnClickListener.onClick(mList.get(position));
            }
        });
    }

    @Override
    public int getItemCount() {
        return mList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private ItemDepositBinding binding;
        TextView itemAount;
        
        public ViewHolder(@NonNull ItemDepositBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.itemAount = binding.itemAmount;
        }
    }

    public interface OnClickListener {
        void onClick(DepositBean.ListCfgBean data);
    }

    private OnClickListener mOnClickListener;//声明自定义的接口

    //定义方法并传给外面的使用者
    public void setOnClickListener(OnClickListener listener) {
        this.mOnClickListener = listener;
    }
}
