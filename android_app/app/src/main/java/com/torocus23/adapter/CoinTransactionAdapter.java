package com.torocus23.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.torocus23.R;
import com.torocus23.model.BillBean;
import com.torocus23.util.DateUtil;

import java.math.BigDecimal;
import java.util.List;
import com.torocus23.databinding.ItemCoinTransactionBinding;

/**
 * 코인 상세 페이지의 거래 내역 어댑터
 */
public class CoinTransactionAdapter extends RecyclerView.Adapter<CoinTransactionAdapter.ViewHolder> {

    private Context context;
    private List<BillBean.ListBean> transactions;

    public CoinTransactionAdapter(Context context, List<BillBean.ListBean> transactions) {
        this.context = context;
        this.transactions = transactions;
    }

    public void updateData(List<BillBean.ListBean> newTransactions) {
        this.transactions = newTransactions;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemCoinTransactionBinding.inflate(LayoutInflater.from(context), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BillBean.ListBean transaction = transactions.get(position);
        String type = transaction.getType();
        
        // 거래 타입 및 아이콘 설정
        boolean isIncome = false;
        String typeName = "";
        
        if (type.contains("_add")) {
            // 입금
            isIncome = true;
            typeName = "입금";
            holder.transactionIconBg.setBackgroundResource(R.drawable.transfer_icon_bg_blue);
            holder.transactionIcon.setText("↓");
            holder.transactionAmount.setTextColor(Color.parseColor("#00A8FF"));
        } else if (type.contains("_dec")) {
            // 출금
            isIncome = false;
            typeName = "출금";
            holder.transactionIconBg.setBackgroundResource(R.drawable.transfer_icon_bg_orange);
            holder.transactionIcon.setText("↑");
            holder.transactionAmount.setTextColor(Color.parseColor("#FF6B6B"));
        } else if (type.contains("game")) {
            // 게임 관련
            if (type.contains("to_game")) {
                isIncome = false;
                typeName = "게임 전환";
                holder.transactionIconBg.setBackgroundResource(R.drawable.transfer_icon_bg_green);
                holder.transactionIcon.setText("→");
                holder.transactionAmount.setTextColor(Color.parseColor("#FF6B6B"));
            } else {
                isIncome = true;
                typeName = "게임 수익";
                holder.transactionIconBg.setBackgroundResource(R.drawable.transfer_icon_bg_green);
                holder.transactionIcon.setText("←");
                holder.transactionAmount.setTextColor(Color.parseColor("#4CAF50"));
            }
        } else if (type.contains("transfer")) {
            // 전환
            isIncome = false;
            typeName = "자산 전환";
            holder.transactionIconBg.setBackgroundResource(R.drawable.transfer_icon_bg_purple);
            holder.transactionIcon.setText("⇄");
            holder.transactionAmount.setTextColor(Color.parseColor("#9C27B0"));
        } else {
            typeName = type;
            holder.transactionIconBg.setBackgroundResource(R.drawable.transfer_icon_bg_blue);
            holder.transactionIcon.setText("•");
        }
        
        holder.transactionType.setText(typeName);
        
        // 시간 표시
        holder.transactionTime.setText(DateUtil.getDateToString(transaction.getCreated()));
        
        // 금액 표시 (소수점 2자리로 통일)
        String amount = formatAmount(transaction.getAmount());
        String prefix = isIncome ? "+" : "-";
        holder.transactionAmount.setText(prefix + amount);
        
        // USD 가치 표시 (옵션)
        // 현재는 간단하게 표시만
        holder.transactionAmountUsd.setVisibility(View.GONE);
    }

    @Override
    public int getItemCount() {
        return transactions.size();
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

    static class ViewHolder extends RecyclerView.ViewHolder {
        private ItemCoinTransactionBinding binding;
        FrameLayout transactionIconBg;
        TextView transactionIcon;
        TextView transactionType;
        TextView transactionTime;
        TextView transactionAmount;
        TextView transactionAmountUsd;

        ViewHolder(ItemCoinTransactionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.transactionIconBg = binding.transactionIconBg;
            this.transactionIcon = binding.transactionIcon;
            this.transactionType = binding.transactionType;
            this.transactionTime = binding.transactionTime;
            this.transactionAmount = binding.transactionAmount;
            this.transactionAmountUsd = binding.transactionAmountUsd;
        }
    }
}

