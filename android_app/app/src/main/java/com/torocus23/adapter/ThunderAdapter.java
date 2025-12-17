package com.torocus23.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;


import com.torocus23.R;

import java.util.ArrayList;
import java.util.List;
import com.torocus23.databinding.ItemThunderBinding;

public class ThunderAdapter extends RecyclerView.Adapter<ThunderAdapter.ViewHolder>{
    private Context mContext;
    private List<String> mList = new ArrayList<>();
    private String thunderVaule;
    private List<String> selectVaule = new ArrayList<>();
    public ThunderAdapter(Context mContext, List<String> list, String value) {
        this.mContext = mContext;
        this.mList.clear();
        this.mList.addAll(list);
        this.thunderVaule = value;
    }




    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemThunderBinding.inflate(LayoutInflater.from(mContext), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.setIsRecyclable(false);
        holder.tvName.setText(mList.get(position));
        if(thunderVaule.equals(mList.get(position))){
            holder.tvName.setBackgroundResource(R.drawable.corners_select_thunder);
            holder.tvName.setTextColor(Color.parseColor("#ffffff"));
        }else{
            holder.tvName.setBackgroundResource(R.drawable.corners_thunder);
            holder.tvName.setTextColor(Color.parseColor("#333333"));
        }
        if(mList.get(position).equals("error") ||mList.get(position).equals("right")){
            holder.tvName.setVisibility(View.INVISIBLE);
        }else{
            holder.tvName.setVisibility(View.VISIBLE);
        }
        holder.tvName.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mOnClickListener.sure(mList.get(position));
            }
        });

    }


    @Override
    public int getItemCount() {
        return mList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder{
        private ItemThunderBinding binding;
        TextView tvName;
        
        public ViewHolder(@NonNull ItemThunderBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.tvName = binding.itemName;
        }
    }
    public interface OnClickListener {
        void sure(String str);
    }

    private OnClickListener mOnClickListener;//声明自定义的接口

    //定义方法并传给外面的使用者
    public void setOnClickListener(OnClickListener listener) {
        this.mOnClickListener = listener;
    }
}

