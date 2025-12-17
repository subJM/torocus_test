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
import com.torocus23.model.K01_gameLog;
import com.torocus23.model.K01_swapLogs;
import com.torocus23.util.GlideUtils;
import com.torocus23.util.K01_Tools;

import java.util.ArrayList;
import java.util.List;
import com.torocus23.databinding.ItemK01Page3rvBinding;

public class K01_Page3RV1Adapter extends RecyclerView.Adapter<K01_Page3RV1Adapter.ViewHolder>
{
  private Context mContext;
  private List<K01_gameLog> mList = new ArrayList<>();

  public K01_Page3RV1Adapter(Context mContext)
  {
    this.mContext = mContext;
  }

  public void addData(List<K01_gameLog> list)
  {
    mList.clear();
    mList.addAll(list);

    notifyDataSetChanged();
  }

  @NonNull
  @Override
  public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType)
  {
    return new ViewHolder(ItemK01Page3rvBinding.inflate(LayoutInflater.from(mContext), parent, false));
  }

  @Override
  public void onBindViewHolder(@NonNull K01_Page3RV1Adapter.ViewHolder holder, int position)
  {
    K01_gameLog data = mList.get(position);

    holder.k01_created_time_item.setText(String.valueOf(data.getCreated()));
    holder.k01_log_num_item.setText(String.valueOf(data.getLogNumber()));
    holder.k01_game_name_item.setText(String.valueOf(data.getGameName()));
    holder.k01_payout_item.setText(String.valueOf(data.getGamePayout()));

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
    private ItemK01Page3rvBinding binding;
    TextView k01_created_time_item;
    TextView k01_log_num_item;
    TextView k01_game_name_item;
    TextView k01_payout_item;
    View itemView1;

    public ViewHolder(@NonNull ItemK01Page3rvBinding binding)
    {
      super(binding.getRoot());
      this.binding = binding;
      this.itemView1 = binding.getRoot();
      this.k01_created_time_item = binding.k01CreatedTimeItem;
      this.k01_log_num_item = binding.k01LogNumItem;
      this.k01_game_name_item = binding.k01GameNameItem;
      this.k01_payout_item = binding.k01PayoutItem;
    }
  }
}
