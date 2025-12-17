package com.torocus23.adapter;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.torocus23.R;
import com.torocus23.im.model.MyGameBean;
import com.torocus23.util.DateUtil;
import com.torocus23.util.ShareUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import com.torocus23.databinding.ItemMyGameBinding;

public class MyGameAdapter extends RecyclerView.Adapter<MyGameAdapter.ViewHolder> {

    private Context mContext;
    private List<MyGameBean> mList = new ArrayList<>();
    private String userId;
    private String strGameName;

    public MyGameAdapter(Context context) {
        this.mContext = context;
        userId = ShareUtils.getString(mContext,"userId","");
    }

    public void addData(List<MyGameBean> list, String gameName) {
        mList.addAll(list);
        strGameName = gameName;
        notifyDataSetChanged();
    }

    public void clearData() {
        mList.clear();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemMyGameBinding.inflate(LayoutInflater.from(mContext), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MyGameBean data = mList.get(position);


        if("xxl".equals(data.getGameName()) || "elsfk".equals(data.getGameName())){
            holder.itemType.setText(mContext.getString(R.string.deposit_game));
            String amount =  new BigDecimal(data.getWinAmount()).setScale(0,BigDecimal.ROUND_DOWN).toString();
            if("xxl".equals(data.getGameName())){
                holder.itemGameImg.setBackgroundResource(R.mipmap.chat_toolbar_game_xxl);
            }else{
                holder.itemGameImg.setBackgroundResource(R.mipmap.chat_toolbar_game_elsfk);
            }
            if(data.getStatus() == 3){
                holder.itemWin.setVisibility(View.VISIBLE);
                if(TextUtils.isEmpty(data.getWinUid()) && TextUtils.isEmpty(data.getLossUid())){
                    //平局
                    holder.itemDeposit.setText("+" + data.getDepositAmount() + mContext.getResources().getString(R.string.integral));
                    holder.itemWin.setBackgroundResource(R.mipmap.my_game_image_tie);
                }else if(!TextUtils.isEmpty(data.getWinUid()) && userId.equals(data.getWinUid())){
                    //赢局
                    holder.itemWin.setBackgroundResource(R.mipmap.my_game_image_win);
                    holder.itemDeposit.setText("+"  +amount+ mContext.getResources().getString(R.string.integral));
                }else if(!TextUtils.isEmpty(data.getLossUid())){
                    //输局
                    holder.itemWin.setBackgroundResource(R.mipmap.my_game_image_lose);
                    holder.itemDeposit.setText("+0"+ mContext.getResources().getString(R.string.integral));
                }else{
                    holder.itemWin.setVisibility(View.GONE);
                }
            }else{
                holder.itemWin.setVisibility(View.GONE);
            }
            holder.itemTime.setText(DateUtil.getDateToString(data.getEndTime()));
        } else {
            if (TextUtils.isEmpty(data.getBitAmount())){
                String amount =  new BigDecimal(data.getWinAmount()).setScale(0,BigDecimal.ROUND_DOWN).toString();
                holder.itemGameImg.setBackgroundResource(R.mipmap.login_logo);
                if(data.getStatus() == 1){
                    //赢局
                    holder.itemWin.setBackgroundResource(R.mipmap.my_game_image_win);
                    holder.itemDeposit.setText("+"  +amount+ mContext.getResources().getString(R.string.integral));
                }else if(data.getStatus() == 2){
                    //输局
                    holder.itemWin.setBackgroundResource(R.mipmap.my_game_image_lose);
                    holder.itemDeposit.setText("+0"+ mContext.getResources().getString(R.string.integral));
                }else{
                    holder.itemWin.setVisibility(View.GONE);
                }
                holder.itemTime.setText(DateUtil.getDateToString(data.getEndTime()));
                holder.itemType.setText(mContext.getString(R.string.deposit_game));
            }else {
                holder.itemWin.setVisibility(View.GONE);
                holder.itemType.setText("게임 재충전");
                if(strGameName.equals("sg"))
                {
                    holder.itemGameImg.setBackgroundResource(R.mipmap.sg_game);
                }else if(strGameName.equals("slot")){
                    holder.itemGameImg.setBackgroundResource(R.mipmap.slot_log);
                }
                String amount2 =  new BigDecimal(data.getBitAmount()).setScale(0,BigDecimal.ROUND_DOWN).toString();
                holder.itemDeposit.setText("-"+amount2);
                holder.itemTime.setText(DateUtil.getDateToString(data.getCreated()));
            }
        }
    }

    @Override
    public int getItemCount() {
        return mList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private ItemMyGameBinding binding;
        ImageView itemGameImg;
        TextView itemDeposit;
        ImageView itemWin;
        TextView itemTime;
        TextView itemType;
        
        public ViewHolder(@NonNull ItemMyGameBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.itemGameImg = binding.itemGameImg;
            this.itemDeposit = binding.itemDeposit;
            this.itemWin = binding.itemWin;
            this.itemTime = binding.itemTime;
            this.itemType = binding.tvType;
        }
    }
}
