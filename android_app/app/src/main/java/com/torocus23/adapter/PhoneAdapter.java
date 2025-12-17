package com.torocus23.adapter;


import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.text.TextUtils;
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
import com.torocus23.model.PhoneBean;
import com.torocus23.model.TelPhoneBean;
import com.torocus23.util.GlideUtils;

import java.util.ArrayList;
import java.util.List;
import com.torocus23.databinding.ItemPhoneBinding;

/**
 * 手机联系人
 */
public class PhoneAdapter extends RecyclerView.Adapter<PhoneAdapter.ViewHolder>
{

  private List<TelPhoneBean> mList = new ArrayList<>();
  private Context mContext;

  public PhoneAdapter(Context mContext)
  {
    this.mContext = mContext;
  }

  public void addData(List<TelPhoneBean> list)
  {
    mList.clear();
    mList.addAll(list);
    notifyDataSetChanged();
  }


  @NonNull
  @Override
  public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType)
  {
    return new ViewHolder(ItemPhoneBinding.inflate(LayoutInflater.from(mContext), parent, false));
  }

  @Override
  public void onBindViewHolder(@NonNull ViewHolder holder, int position)
  {
    TelPhoneBean data = mList.get(position);
    String phoneName = "";
    if (MobileConractActivity.mList.size() > 0)
    {
      for (PhoneBean p : MobileConractActivity.mList)
      {
        if (data.getPhone().equals(p.getTelPhone()))
        {
          phoneName = p.getName();
          break;
        }
      }
    }
    if (!data.isIsExists())
    {
      holder.itemName.setText(phoneName);
      holder.itemStatus.setText(mContext.getResources().getString(R.string.no_register));
      GlideUtils.groupHead(mContext, "", holder.itemHead);
      holder.itemStatus.setBackground(null);
      holder.itemStatus.setTextColor(Color.parseColor("#C1C1C1"));
    }
    else
    {
      if (data.isIsFriends())
      {
        holder.itemStatus.setText(mContext.getResources().getString(R.string.added));
        GlideUtils.groupHead(mContext, data.getExistsInfo().getHeadimgurl(), holder.itemHead);
        if (TextUtils.isEmpty(phoneName))
        {
          holder.itemName.setText(data.getExistsInfo().getNickName());
        }
        else
        {
          holder.itemName.setText(phoneName + "\n" + data.getExistsInfo().getNickName());
        }
        holder.itemStatus.setBackground(null);
        holder.itemStatus.setTextColor(Color.parseColor("#C1C1C1"));
      }
      else
      {
        holder.itemStatus.setText(mContext.getResources().getString(R.string.add));
        GlideUtils.groupHead(mContext, data.getExistsInfo().getHeadimgurl(), holder.itemHead);
        if (TextUtils.isEmpty(phoneName))
        {
          holder.itemName.setText(data.getExistsInfo().getNickName());
        }
        else
        {
          holder.itemName.setText(phoneName + "\n" + data.getExistsInfo().getNickName());
        }
        holder.itemStatus.setBackgroundResource(R.drawable.login_btn_bg);
        holder.itemStatus.setTextColor(Color.parseColor("#ffffff"));
      }
    }

    holder.itemStatus.setOnClickListener(new View.OnClickListener()
    {
      @Override
      public void onClick(View view)
      {
        try
        {
          if (data.isIsExists() && !data.isIsFriends())
          {
            Intent intent = new Intent(mContext, ApplyAddFreindActivity.class);
            intent.putExtra("fid", data.getExistsInfo().getId());
            mContext.startActivity(intent);
          }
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
    private ItemPhoneBinding binding;
    ImageView itemHead;
    TextView itemName;
    TextView itemStatus;

    public ViewHolder(@NonNull ItemPhoneBinding binding)
    {
      super(binding.getRoot());
      this.binding = binding;
      this.itemHead = binding.itemHead;
      this.itemName = binding.itemName;
      this.itemStatus = binding.itemStatus;
    }
  }
}
