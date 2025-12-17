package com.torocus23.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.torocus23.R;
import com.torocus23.activitys.ApplyAddFreindActivity;
import com.torocus23.activitys.MobileConractActivity;
import com.torocus23.model.K01_swapLogs;
import com.torocus23.model.K01_swapLogs;
import com.torocus23.model.K01_swapLogs;
import com.torocus23.util.GlideUtils;
import com.torocus23.util.K01_Tools;

import java.util.ArrayList;
import java.util.List;
import com.torocus23.databinding.ItemK01Page2rvBinding;

public class K01_Page2RV1Adapter extends RecyclerView.Adapter<K01_Page2RV1Adapter.ViewHolder>
{
  private Context mContext;
  private List<K01_swapLogs> mList = new ArrayList<>();

  public K01_Page2RV1Adapter(Context mContext)
  {
    this.mContext = mContext;
  }

  public void addData(List<K01_swapLogs> list)
  {
    mList.clear();
    mList.addAll(list);
    notifyDataSetChanged();
  }

  @NonNull
  @Override
  public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType)
  {
    return new ViewHolder(ItemK01Page2rvBinding.inflate(LayoutInflater.from(mContext), parent, false));
  }

  @Override
  public void onBindViewHolder(@NonNull K01_Page2RV1Adapter.ViewHolder holder, int position)
  {
    K01_swapLogs data = mList.get(position);
    String gmt_type = data.getGmtType();
    if (gmt_type.equalsIgnoreCase("IN") == true)
    {
      holder.k01_game_money_exchange_log_item.setText(mContext.getResources().getString(R.string.k01_page2_type2));
    }
    else if (gmt_type.equalsIgnoreCase("OUT") == true)
    {
      holder.k01_game_money_exchange_log_item.setText(mContext.getResources().getString(R.string.k01_page2_type1));
    }

    String str_CoinAmount = K01_Tools.int_money(String.valueOf(data.getCoinAmount()));
    holder.k01_amount_item.setText(str_CoinAmount);
    String str_CoinForward = K01_Tools.int_money(String.valueOf(data.getCoinForward()));
    holder.k01_exchange_forward_item.setText(str_CoinForward);
    String str_CoinBalance = K01_Tools.int_money(String.valueOf(data.getCoinBalance()));
    holder.k01_exchange_back_item.setText(str_CoinBalance);

    holder.itemView1.setOnClickListener(new View.OnClickListener()
    {
      @Override
      public void onClick(View view)
      {
        try
        {
          //            Intent intent = new Intent(mContext, ApplyAddFreindActivity.class);
          //            intent.putExtra("fid", data.getExistsInfo().getId());
          //            mContext.startActivity(intent);
        } catch (Exception e)
        {
          e.printStackTrace();
        }

      }
    });

  }


  @Override
  public int getItemCount()
  {
    return mList == null ? 0 : mList.size();
  }


  public class ViewHolder extends RecyclerView.ViewHolder
  {
    private ItemK01Page2rvBinding binding;
    TextView k01_game_money_exchange_log_item;
    TextView k01_amount_item;
    TextView k01_exchange_forward_item;
    TextView k01_exchange_back_item;
    View itemView1;

    public ViewHolder(@NonNull ItemK01Page2rvBinding binding)
    {
      super(binding.getRoot());
      this.binding = binding;
      this.itemView1 = binding.getRoot();
      this.k01_game_money_exchange_log_item = binding.k01GameMoneyExchangeLogItem;
      this.k01_amount_item = binding.k01AmountItem;
      this.k01_exchange_forward_item = binding.k01ExchangeForwardItem;
      this.k01_exchange_back_item = binding.k01ExchangeBackItem;
    }
  }
}
