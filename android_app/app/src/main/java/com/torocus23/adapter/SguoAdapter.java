package com.torocus23.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.torocus23.R;
import com.torocus23.im.model.SguoBean;
import com.torocus23.util.DateUtil;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import com.torocus23.databinding.ItemSanGuoBinding;

public class SguoAdapter extends RecyclerView.Adapter<SguoAdapter.ViewHolder> {

    private Context mContext;
    private List<SguoBean> mList = new ArrayList<>();


    public SguoAdapter(Context context) {
        this.mContext = context;
    }

    public void addData(List<SguoBean> list) {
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
        return new ViewHolder(ItemSanGuoBinding.inflate(LayoutInflater.from(mContext), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SguoBean data = mList.get(position);
        String amount =  new BigDecimal(data.getBitAmount()).setScale(0,BigDecimal.ROUND_DOWN).toString();
        holder.itemDeposit.setText(amount);
        holder.itemTime.setText(DateUtil.getDateToString(data.getCreated()));
//        if("xxl".equals(data.getGameName()) || "elsfk".equals(data.getGameName())){
//            if("xxl".equals(data.getGameName())){
//                holder.itemGameImg.setBackgroundResource(R.mipmap.chat_toolbar_game_xxl);
//            }else{
//                holder.itemGameImg.setBackgroundResource(R.mipmap.chat_toolbar_game_elsfk);
//            }
//            if(data.getStatus() == 3){
//                holder.itemWin.setVisibility(View.VISIBLE);
//                if(TextUtils.isEmpty(data.getWinUid()) && TextUtils.isEmpty(data.getLossUid())){
//                    //平局
//                    holder.itemDeposit.setText("+" + data.getDepositAmount() + mContext.getResources().getString(R.string.integral));
//                    holder.itemWin.setBackgroundResource(R.mipmap.my_game_image_tie);
//                }else if(!TextUtils.isEmpty(data.getWinUid()) && userId.equals(data.getWinUid())){
//                    //赢局
//                    holder.itemWin.setBackgroundResource(R.mipmap.my_game_image_win);
//                    holder.itemDeposit.setText("+"  +amount+ mContext.getResources().getString(R.string.integral));
//                }else if(!TextUtils.isEmpty(data.getLossUid())){
//                    //输局
//                    holder.itemWin.setBackgroundResource(R.mipmap.my_game_image_lose);
//                    holder.itemDeposit.setText("+0"+ mContext.getResources().getString(R.string.integral));
//                }else{
//                    holder.itemWin.setVisibility(View.GONE);
//                }
//            }else{
//                holder.itemWin.setVisibility(View.GONE);
//            }
//            holder.itemTime.setText(DateUtil.getDateToString(data.getEndTime()));
//        } else {
//            holder.itemGameImg.setBackgroundResource(R.mipmap.login_logo);
//            if(data.getStatus() == 1){
//                //赢局
//                holder.itemWin.setBackgroundResource(R.mipmap.my_game_image_win);
//                holder.itemDeposit.setText("+"  +amount+ mContext.getResources().getString(R.string.integral));
//            }else if(data.getStatus() == 2){
//                //输局
//                holder.itemWin.setBackgroundResource(R.mipmap.my_game_image_lose);
//                holder.itemDeposit.setText("+0"+ mContext.getResources().getString(R.string.integral));
//            }else{
//                holder.itemWin.setVisibility(View.GONE);
//            }
//        }


    }

    @Override
    public int getItemCount() {
        return mList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private ItemSanGuoBinding binding;
        ImageView itemGameImg;
        TextView itemDeposit;
        TextView itemTime;
        
        public ViewHolder(@NonNull ItemSanGuoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.itemGameImg = binding.itemGameImg;
            this.itemDeposit = binding.itemDeposit;
            this.itemTime = binding.itemTime;
        }
    }
}
