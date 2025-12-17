package com.torocus23.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.torocus23.R;
import com.torocus23.model.GameListBean;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.ShareUtils;

import java.util.ArrayList;
import java.util.List;
import com.torocus23.databinding.ItemGameListBinding;

public class GameListAdapter extends RecyclerView.Adapter<GameListAdapter.ViewHolder>
{

  private Context mContext;
  private List<GameListBean> mList = new ArrayList<>();
  private String userId;

  public GameListAdapter(Context mContext)
  {
    this.mContext = mContext;
    userId = ShareUtils.getString(mContext, "userId", "");
  }

  public void addData(List<GameListBean> list)
  {
    mList.clear();
    mList.addAll(list);
    notifyDataSetChanged();
  }

  @NonNull
  @Override
  public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType)
  {
    return new ViewHolder(ItemGameListBinding.inflate(LayoutInflater.from(mContext), parent, false));
  }

  @Override
  public void onBindViewHolder(@NonNull ViewHolder holder, @SuppressLint("RecyclerView") int position)
  {
    GameListBean data = mList.get(position);
    if ("xxl".equals(data.getGameName()))
    {
      holder.itemGameImg.setBackgroundResource(R.mipmap.chat_toolbar_game_xxl);
    }
    else
    {
      holder.itemGameImg.setBackgroundResource(R.mipmap.chat_toolbar_game_elsfk);
    }
    holder.itemDeposit.setText(data.getDepositAmount() + mContext.getResources().getString(R.string.integral));
    if (userId.equals(data.getStartUid()))
    {
      holder.itemJion.setVisibility(View.VISIBLE);
      holder.itemRefuse.setVisibility(View.GONE);
      holder.itemPass.setVisibility(View.GONE);
    }
    else
    {
      holder.itemJion.setVisibility(View.GONE);
      holder.itemRefuse.setVisibility(View.VISIBLE);
      holder.itemPass.setVisibility(View.VISIBLE);
    }

    holder.itemPass.setOnClickListener(new View.OnClickListener()
    {
      @Override
      public void onClick(View view)
      {
        if (FastClickUtils.isFastClick())
          return;
        mOnItemClickListener.onAcceptClick(view, position, data);
      }
    });

    holder.itemRefuse.setOnClickListener(new View.OnClickListener()
    {
      @Override
      public void onClick(View view)
      {
        mOnItemClickListener.onRefuseClick(view, position, data);
      }
    });
  }

  @Override
  public int getItemCount()
  {
    return mList.size();
  }

  public static class ViewHolder extends RecyclerView.ViewHolder
  {
    private ItemGameListBinding binding;
    ImageView itemGameImg;
    TextView itemDeposit;
    TextView itemJion;
    TextView itemRefuse;
    TextView itemPass;

    public ViewHolder(@NonNull ItemGameListBinding binding)
    {
      super(binding.getRoot());
      this.binding = binding;
      this.itemGameImg = binding.itemGameImg;
      this.itemDeposit = binding.itemDeposit;
      this.itemJion = binding.itemJion;
      this.itemRefuse = binding.itemRefuse;
      this.itemPass = binding.itemPass;
    }
  }

  public onItemClickListener mOnItemClickListener;

  public interface onItemClickListener
  {
    //通过
    void onAcceptClick(View view, int position, GameListBean data);

    void onRefuseClick(View view, int position, GameListBean data);
  }

  public void setonItemClickListener(onItemClickListener listener)
  {
    this.mOnItemClickListener = listener;
  }
}
