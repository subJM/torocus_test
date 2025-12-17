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
import com.torocus23.im.utils.NumberUtils;
import com.torocus23.model.BitBean;
import com.torocus23.util.DateUtil;
import java.util.ArrayList;
import java.util.List;
import com.torocus23.databinding.ItemBillBinding;

public class CoinAdapter extends RecyclerView.Adapter<CoinAdapter.ViewHolder> {
    private Context mContext;
    private List<BitBean.ListBean> mList = new ArrayList<>();

    public CoinAdapter(Context context) {
        this.mContext = context;
    }

    public void addData(List<BitBean.ListBean> list) {
        mList.addAll(list);
        notifyDataSetChanged();
    }

    public void clearData() {
        mList.clear();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemBillBinding.inflate(LayoutInflater.from(mContext), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BitBean.ListBean data = mList.get(position);
        if(data.getInoutType() == 1){
            holder.itemBillType.setText(mContext.getResources().getString(R.string.bit_with)+"-"+data.getBitName().replace("_ERC20","").replace("_TRC20",""));
            holder.itemBillAmount.setText("+"+ NumberUtils.dataFormat(data.getBitAmount()));
            holder.itemBillAmount.setTextColor(Color.parseColor("#F60E1B"));
        }else if(data.getInoutType() == 2){
            holder.itemBillType.setText(mContext.getResources().getString(R.string.with_coin)+"-"+data.getBitName().replace("_ERC20","").replace("_TRC20",""));
            holder.itemBillAmount.setText("-"+NumberUtils.dataFormat(data.getBitAmount()));
            holder.itemBillAmount.setTextColor(Color.parseColor("#2F2F2F"));
        }else if(data.getInoutType() == 3){
            holder.itemBillType.setText(mContext.getResources().getString(R.string.torocus_to_game)+"-"+data.getBitName().replace("_ERC20","").replace("_TRC20",""));
            holder.itemBillAmount.setText("-"+NumberUtils.dataFormat(data.getBitAmount()));
            holder.itemBillAmount.setTextColor(Color.parseColor("#2F2F2F"));
        }else if(data.getInoutType() == 4){
            holder.itemBillType.setText(mContext.getResources().getString(R.string.game_from_torocus)+"-"+data.getBitName().replace("_ERC20","").replace("_TRC20",""));
            holder.itemBillAmount.setText("+"+NumberUtils.dataFormat(data.getBitAmount()));
            holder.itemBillAmount.setTextColor(Color.parseColor("#2F2F2F"));
        }else if(data.getInoutType() == 5){
            holder.itemBillType.setText(mContext.getResources().getString(R.string.rebate_to_torocuse)+"-"+data.getBitName().replace("_ERC20","").replace("_TRC20",""));
            holder.itemBillAmount.setText("+"+NumberUtils.dataFormat(data.getBitAmount()));
            holder.itemBillAmount.setTextColor(Color.parseColor("#2F2F2F"));
        }
        holder.itemBillTime.setText(DateUtil.getDateToString(data.getCreated()));
    }

    @Override
    public int getItemCount() {
        return mList == null ? 0 : mList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private ItemBillBinding binding;
        TextView itemBillType;
        TextView itemBillAmount;
        TextView itemBillTime;
        
        public ViewHolder(@NonNull ItemBillBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.itemBillType = binding.itemBillType;
            this.itemBillAmount = binding.itemBillAmount;
            this.itemBillTime = binding.itemBillTime;
        }
    }
}
