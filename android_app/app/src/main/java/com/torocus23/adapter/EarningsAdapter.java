package com.torocus23.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.torocus23.R;
import com.torocus23.model.EarningsBean;
import com.torocus23.util.DateUtil;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import com.torocus23.databinding.ItemEarningsBinding;

public class EarningsAdapter extends RecyclerView.Adapter<EarningsAdapter.ViewHolder> {
    private Context mContext;
    private List<EarningsBean.ListBean> mList = new ArrayList<>();
    private int type;

    public EarningsAdapter(Context context,int type) {
        this.mContext = context;
        this.type = type;
    }

    public void addData(List<EarningsBean.ListBean> list) {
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
        return new ViewHolder(ItemEarningsBinding.inflate(LayoutInflater.from(mContext), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        EarningsBean.ListBean data = mList.get(position);
        String types = "+";
        boolean isIncome = true; // 입금(+) = true, 출금(-) = false
        
        if(type == 1){
            if("be_invite_reward".equals(data.getType())){
                holder.itemName.setText(mContext.getResources().getString(R.string.be_invite_reward));
                isIncome = true;
            }else if("invite_reward".equals(data.getType())){
                holder.itemName.setText(mContext.getResources().getString(R.string.invite_reward));
                types = "+";
                isIncome = true;
            }else if("game_from_torocus".equals(data.getType())){
                holder.itemName.setText(mContext.getResources().getString(R.string.game_from_torocus));
                types = "+";
                isIncome = true;
            }else if("torocus_from_game".equals(data.getType())){
                holder.itemName.setText(mContext.getResources().getString(R.string.torocus_to_game));
                types = "+";
                isIncome = true;
            }else if("torocus_to_game".equals(data.getType())){
                holder.itemName.setText(mContext.getResources().getString(R.string.torocus_to_game));
                types = "-";
                isIncome = false;
            }else if("game_to_torocus".equals(data.getType())){
                holder.itemName.setText(mContext.getResources().getString(R.string.game_from_torocus));
                types = "-";
                isIncome = false;
            }else if("rebate".equals(data.getType())){
                holder.itemName.setText(mContext.getResources().getString(R.string.game_earnings));
                types = "+";
                isIncome = true;
            }else if("sys_cash_to_app_rebate".equals(data.getType())){
                holder.itemName.setText(mContext.getResources().getString(R.string.withdrawal_of_agency_income));
                types = "+";
                isIncome = true;
            }else{
                types = "";
                holder.itemName.setText("");
                isIncome = true;
            }
        }else{
            if("game_from_torocus".equals(data.getType())){
                holder.itemName.setText(mContext.getResources().getString(R.string.transfer2));
                types = "+";
                isIncome = true;
            }else if("torocus_to_game".equals(data.getType())){
                holder.itemName.setText(mContext.getResources().getString(R.string.transfer2));
                types = "-";
                isIncome = false;
            }else if("torocus_from_game".equals(data.getType())){
                holder.itemName.setText(mContext.getResources().getString(R.string.transfer1));
                types = "+";
                isIncome = true;
            }else if("game_to_torocus".equals(data.getType())){
                holder.itemName.setText(mContext.getResources().getString(R.string.transfer1));
                types = "-";
                isIncome = false;
            }else if("game_from_rebate".equals(data.getType())){
                holder.itemName.setText(mContext.getResources().getString(R.string.transfer4));
                types = "+";
                isIncome = true;
            }else if("rebate_to_game".equals(data.getType())){
                holder.itemName.setText(mContext.getResources().getString(R.string.transfer4));
                types = "-";
                isIncome = false;
            }else if("rebate_to_torocus".equals(data.getType())){
                holder.itemName.setText(mContext.getResources().getString(R.string.transfer3));
                types = "-";
                isIncome = false;
            }else if("torocus_from_rebate".equals(data.getType())){
                holder.itemName.setText(mContext.getResources().getString(R.string.transfer3));
                types = "+";
                isIncome = true;
            }
        }

        // 아이콘 및 색상 설정
        if(isIncome){
            // 입금 (+): 파란색 배경, 위쪽 화살표
            holder.itemIconBg.setBackgroundResource(R.drawable.transfer_icon_bg_blue);
            holder.itemIconArrow.setText("↑");
            holder.itemAmount.setTextColor(Color.parseColor("#00A8FF")); // 파란색
        }else{
            // 출금 (-): 주황색 배경, 아래쪽 화살표
            holder.itemIconBg.setBackgroundResource(R.drawable.transfer_icon_bg_orange);
            holder.itemIconArrow.setText("↓");
            holder.itemAmount.setTextColor(Color.parseColor("#FF6B6B")); // 빨간색
        }

        holder.itemTime.setText(DateUtil.getDateToString(data.getCreated()));
        String amount =  new BigDecimal(data.getAmount()).setScale(2,BigDecimal.ROUND_DOWN).toString();
        holder.itemAmount.setText(types + amount+" USDT");

    }

    @Override
    public int getItemCount() {
        return mList == null ? 0 : mList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private ItemEarningsBinding binding;
        TextView itemAmount;
        TextView itemName;
        TextView itemTime;
        ImageView itemIconBg;
        TextView itemIconArrow;
        
        public ViewHolder(@NonNull ItemEarningsBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.itemAmount = binding.itemAmount;
            this.itemName = binding.itemName;
            this.itemTime = binding.itemTime;
            this.itemIconBg = binding.itemIconBg;
            this.itemIconArrow = binding.itemIconArrow;
        }
    }
}
