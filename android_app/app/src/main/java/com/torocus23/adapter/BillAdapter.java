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
import com.torocus23.model.BillBean;
import com.torocus23.util.DateUtil;

import java.util.ArrayList;
import java.util.List;
import com.torocus23.databinding.ItemBillBinding;

public class BillAdapter extends RecyclerView.Adapter<BillAdapter.ViewHolder> {
    private Context mContext;
    private List<BillBean.ListBean> mList = new ArrayList<>();

    public BillAdapter(Context context) {
        this.mContext = context;
    }

    public void addData(List<BillBean.ListBean> list) {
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
        BillBean.ListBean data = mList.get(position);
        holder.itemBillTime.setText(DateUtil.getDateToString(data.getCreated()));
        
        // 거래 타입에 따라 아이콘과 배경색 설정
        String type = data.getType();
        if (type != null) {
            if (type.contains("_add")) {
                // 입금: ↓ 파란색
                holder.itemBillIcon.setText("↓");
                holder.itemBillIconBg.setBackgroundResource(R.drawable.transfer_icon_bg_blue);
            } else if (type.contains("_dec")) {
                // 출금: ↑ 주황색
                holder.itemBillIcon.setText("↑");
                holder.itemBillIconBg.setBackgroundResource(R.drawable.transfer_icon_bg_orange);
            } else if (type.contains("game") || type.contains("transfer")) {
                // 전환: ⇄ 초록색
                holder.itemBillIcon.setText("⇄");
                holder.itemBillIconBg.setBackgroundResource(R.drawable.transfer_icon_bg_green);
            } else if (type.contains("redpackets") || type.contains("rebate") || type.contains("invite_reward")) {
                // 보상: ★ 보라색
                holder.itemBillIcon.setText("★");
                holder.itemBillIconBg.setBackgroundResource(R.drawable.transfer_icon_bg_purple);
            } else {
                // 기타: • 회색
                holder.itemBillIcon.setText("•");
                holder.itemBillIconBg.setBackgroundResource(R.drawable.transfer_icon_bg_gray);
            }
        }
        if("sendredpackets".equals(data.getType())){
            holder.itemBillType.setText(mContext.getResources().getString(R.string.bill_type_sendredpackets));
        }else if("rcredpackets".equals(data.getType())){
            holder.itemBillType.setText(mContext.getResources().getString(R.string.bill_type_rcredpackets));
        }else if("rtredpackets".equals(data.getType())){
            holder.itemBillType.setText(mContext.getResources().getString(R.string.bill_type_rtredpackets));
        }else if("claimout".equals(data.getType())){
            holder.itemBillType.setText(mContext.getResources().getString(R.string.bill_type_claimout));
        }else if("claimin".equals(data.getType())){
            holder.itemBillType.setText(mContext.getResources().getString(R.string.bill_type_claimin));
        }else if("game_cash_pledge".equals(data.getType())){
            holder.itemBillType.setText(mContext.getResources().getString(R.string.bill_type_game_cash_pledge));
        }else if("return_game_cash_pledge".equals(data.getType())){
            holder.itemBillType.setText(mContext.getResources().getString(R.string.bill_type_return_game_cash_pledge));
        }else if("game_bonus".equals(data.getType())){
            holder.itemBillType.setText(mContext.getResources().getString(R.string.bill_type_game_bonus));
        }else if("bit_ustd_add".equals(data.getType())){
            holder.itemBillType.setText("USDT 입금");
        }else if("bit_ustd_dec".equals(data.getType())){
            holder.itemBillType.setText("USDT 출금");
        }else if("bit_eth_add".equals(data.getType())){
            holder.itemBillType.setText("ETH 입금");
        }else if("bit_eth_dec".equals(data.getType())){
            holder.itemBillType.setText("ETH 출금");
        }else if("bit_btc_add".equals(data.getType())){
            holder.itemBillType.setText("BTC 입금");
        }else if("bit_btc_dec".equals(data.getType())){
            holder.itemBillType.setText("BTC 출금");
        }else if("bit_bnb_add".equals(data.getType())){
            holder.itemBillType.setText("BNB 입금");
        }else if("bit_bnb_dec".equals(data.getType())){
            holder.itemBillType.setText("BNB 출금");
        }else if("bit_sol_add".equals(data.getType())){
            holder.itemBillType.setText("SOL 입금");
        }else if("bit_sol_dec".equals(data.getType())){
            holder.itemBillType.setText("SOL 출금");
        }else if("torocus_to_game".equals(data.getType())){
            holder.itemBillType.setText("게임금 전환");
        }else if("torocus_from_game".equals(data.getType())){
            holder.itemBillType.setText("게임 수익");
        }else if("invite_reward".equals(data.getType())){
            holder.itemBillType.setText("초대 보상");
        }else if("rebate".equals(data.getType())){
            holder.itemBillType.setText("리베이트");
        }else{
            holder.itemBillType.setText(data.getType() != null ? data.getType() : "기타");
        }
        // 수량을 소수점 2자리로 강제 포맷
        String formattedAmount = formatAmount(data.getAmount());
        
        if("sendredpackets".equals(data.getType()) || "claimout".equals(data.getType()) || "game_cash_pledge".equals(data.getType()) || 
           "bit_ustd_dec".equals(data.getType()) || "bit_eth_dec".equals(data.getType()) || "bit_btc_dec".equals(data.getType()) || 
           "bit_bnb_dec".equals(data.getType()) || "bit_sol_dec".equals(data.getType()) || "torocus_to_game".equals(data.getType())){
            holder.itemBillAmount.setText("-" + formattedAmount);
            holder.itemBillAmount.setTextColor(Color.parseColor("#000000"));
        }else{
            holder.itemBillAmount.setText("+" + formattedAmount);
            holder.itemBillAmount.setTextColor(Color.parseColor("#F60E1C"));
        }
    }

    @Override
    public int getItemCount() {
        return mList.size();
    }
    
    /**
     * 수량을 소수점 2자리로 포맷
     */
    private String formatAmount(String amount) {
        try {
            double value = Double.parseDouble(amount);
            // 소수점 2자리로 포맷하되, 천 단위 구분자 추가
            if (value >= 1000) {
                return String.format("%,.2f", value);
            } else {
                return String.format("%.2f", value);
            }
        } catch (Exception e) {
            return "0.00";
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private ItemBillBinding binding;
        TextView itemBillType;
        TextView itemBillAmount;
        TextView itemBillTime;
        TextView itemBillIcon;
        View itemBillIconBg;
        
        public ViewHolder(@NonNull ItemBillBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.itemBillType = binding.itemBillType;
            this.itemBillAmount = binding.itemBillAmount;
            this.itemBillTime = binding.itemBillTime;
            this.itemBillIcon = binding.itemBillIcon;
            this.itemBillIconBg = binding.itemBillIconBg;
        }
    }
}
