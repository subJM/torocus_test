package com.torocus23.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.torocus23.R;
import com.torocus23.model.K01_MoneyList;

import java.util.List;

public class K01_GameMoneySpinnerAdapter extends BaseAdapter
{
  private List<K01_MoneyList> mData;
  private Context context;

  public K01_GameMoneySpinnerAdapter(List<K01_MoneyList> mData, Context context)
  {
    this.mData = mData;
    this.context = context;
  }

  @Override
  public int getCount()
  {
    return mData != null ? mData.size() : 0;
  }

  @Override
  public Object getItem(int position)
  {
    return mData.get(position);
  }

  @Override
  public long getItemId(int position)
  {
    return position;
  }

  @Override
  public View getView(int position, View convertView, ViewGroup parent)
  {
    K01_MoneySpinner_ViewHolder holder = null;
    if (convertView == null)
    {
      holder = new K01_MoneySpinner_ViewHolder();
      convertView = LayoutInflater.from(context).inflate(R.layout.item_k01_money_spinner, parent, false);
      holder.name = (TextView) convertView.findViewById(R.id.k01_money_spinner_name);
      convertView.setTag(holder);
    }
    else
    {
      holder = (K01_MoneySpinner_ViewHolder) convertView.getTag();
    }
    holder.name.setText(mData.get(position).getValue());
    return convertView;
  }

  static class K01_MoneySpinner_ViewHolder
  {
    private TextView name;
  }
}
