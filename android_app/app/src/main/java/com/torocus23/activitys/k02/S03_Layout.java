package com.torocus23.activitys.k02;

import android.content.Context;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.PopupMenu;

import com.torocus23.R;
import com.torocus23.activitys.K02_SuddarMainActivity;
import com.torocus23.adapter.K01_CoinSpinnerAdapter;
import com.torocus23.adapter.K01_GameMoneySpinnerAdapter;
import com.torocus23.model.K01_CoinList;
import com.torocus23.model.K01_MoneyList;

import java.util.ArrayList;

public class S03_Layout
{
  private K02_SuddarMainActivity a;
  private Context c;
  public S01_ApiSlot s01_api_slot;
  public S02_ApiTorocus s02_api_torocus;
  public S03_Layout(K02_SuddarMainActivity _activity, Context _context)
  {
    this.a = _activity;
    this.c = _context;
  }

  public void showPopupMenu(View view)
  {
    // View当前PopupMenu显示的相对View的位置
    PopupMenu popupMenu = new PopupMenu(a, view);
    // menu布局
    popupMenu.getMenuInflater().inflate(R.menu.k01_menu, popupMenu.getMenu());

    popupMenu.getMenu().findItem(R.id.k01_menu_page1).setTitle(a.getResources().getString(R.string.k01_menu_page1));
    popupMenu.getMenu().findItem(R.id.k01_menu_page2).setTitle(a.getResources().getString(R.string.k01_menu_page2));
    popupMenu.getMenu().findItem(R.id.k01_menu_page3).setTitle(a.getResources().getString(R.string.k01_menu_page3));

    // menu的item点击事件
    popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener()
    {
      @Override
      public boolean onMenuItemClick(MenuItem item)
      {
        String message = null;
        switch (item.getItemId())
        {
          case R.id.k01_menu_page1:
            a.k01_page1_layout_bg.setVisibility(View.VISIBLE);
            a.k01_page2_layout_bg.setVisibility(View.INVISIBLE);
            a.k01_page3_layout_bg.setVisibility(View.INVISIBLE);
            s01_api_slot.refresh();
            break;
          case R.id.k01_menu_page2:
            a.k01_page1_layout_bg.setVisibility(View.INVISIBLE);
            a.k01_page2_layout_bg.setVisibility(View.VISIBLE);
            a.k01_page3_layout_bg.setVisibility(View.INVISIBLE);
            s02_api_torocus.swapLogs();
            s01_api_slot.refresh();
            break;
          case R.id.k01_menu_page3:
            a.k01_page1_layout_bg.setVisibility(View.INVISIBLE);
            a.k01_page2_layout_bg.setVisibility(View.INVISIBLE);
            a.k01_page3_layout_bg.setVisibility(View.VISIBLE);
            s01_api_slot.gameLog();
            s01_api_slot.refresh();
            break;
        }

        return true;
      }
    });
    // PopupMenu关闭事件
    popupMenu.setOnDismissListener(new PopupMenu.OnDismissListener()
    {
      @Override
      public void onDismiss(PopupMenu menu)
      {
        //Toast.makeText(getApplicationContext(), "关闭PopupMenu", Toast.LENGTH_SHORT).show();
      }
    });

    popupMenu.show();
  }

  public void onItemSelected(AdapterView<?> parent, View view, int position, long id)
  {
    switch (parent.getId())
    {
      case R.id.k01_page2_spinner_game_money:
        if (a.money_selected)
        {
          K01_MoneyList items = (K01_MoneyList) parent.getSelectedItem();
          a.k01_page2_spinner_game_money_val = items.getId();
          //Toast.makeText(this, money_selected_val+"=="+items.getValue(), Toast.LENGTH_SHORT).show();
        }
        else
        {
          a.money_selected = true;
          K01_MoneyList items = (K01_MoneyList) parent.getSelectedItem();
          a.k01_page2_spinner_game_money_val = items.getId();
          //Toast.makeText(this, money_selected_val+"=="+items.getValue(), Toast.LENGTH_SHORT).show();
        }
        break;
      case R.id.k01_page2_spinner_coin:
        if (a.money_selected)
        {
          K01_CoinList items = (K01_CoinList) parent.getSelectedItem();
          a.k01_page2_spinner_coin_val = items.getId();
          //Toast.makeText(this, coin_selected_val + "==" + items.getValue(), Toast.LENGTH_SHORT).show();
        }
        else
        {
          a.money_selected = true;
          K01_CoinList items = (K01_CoinList) parent.getSelectedItem();
          a.k01_page2_spinner_coin_val = items.getId();
          //Toast.makeText(this, coin_selected_val + "==" + items.getValue(), Toast.LENGTH_SHORT).show();
        }
        break;
    }
  }
  public void init_page2_spinner_menu_value()
  {
    //android:prompt="@string/spin_title"
    //-------------------------------------
    a.money_list = new ArrayList<K01_MoneyList>();
    a.money_list.add(new K01_MoneyList("1", "1 Coin to 4,000 Game Money"));
    a.money_list.add(new K01_MoneyList("5", "5 Coin to 20,000 Game Money"));
    a.money_list.add(new K01_MoneyList("10", "10 Coin to 40,000 Game Money"));
    a.money_list.add(new K01_MoneyList("50", "50 Coin to 200,000 Game Money"));
    a.money_list.add(new K01_MoneyList("100", "100 Coin to 400,000 Game Money"));
    a.money_list.add(new K01_MoneyList("200", "200 Coin to 800,000 Game Money"));
    a.money_list.add(new K01_MoneyList("500", "500 Coin to 2,000,000 Game Money"));
    a.money_list.add(new K01_MoneyList("1000", "1,000 Coin to 4,000,000 Game Money"));
    a.money_list.add(new K01_MoneyList("5000", "5,000 Coin to 20,000,000 Game Money"));
    a.money_list.add(new K01_MoneyList("10000", "10,000 Coin to 40,000,000 Game Money"));


    a.gamemoney_spinnerAdapter = new K01_GameMoneySpinnerAdapter(a.money_list, a);
    a.k01_page2_spinner_game_money.setAdapter(a.gamemoney_spinnerAdapter);
    a.k01_page2_spinner_game_money.setOnItemSelectedListener(a);
    //-------------------------------------
    a.coin_list = new ArrayList<K01_CoinList>();
    //a.coin_list.add(new K01_CoinList("1", "4,000 게임머니를 1 코인으로"));
    //a.coin_list.add(new K01_CoinList("5", "20,000 게임머니를 5 코인으로"));
    //a.coin_list.add(new K01_CoinList("10", "40,000  게임머니를 10 코인으로"));
    //a.coin_list.add(new K01_CoinList("50", "200,000 게임머니를 50 코인으로"));
    a.coin_list.add(new K01_CoinList("100", "400,000 Game Money to 100 Coin"));
    a.coin_list.add(new K01_CoinList("200", "800,000 Game Money to 200 Coin"));
    a.coin_list.add(new K01_CoinList("500", "2,000,000 Game Money to 500 Coin"));
    a.coin_list.add(new K01_CoinList("1000", "4,000,000 Game Money to 1,000 Coin"));
    a.coin_list.add(new K01_CoinList("5000", "20,000,000 Game Money to 5,000 Coin"));
    a.coin_list.add(new K01_CoinList("10000", "40,000,000 Game Money to 10,000 Coin"));


    a.coin_spinnerAdapter = new K01_CoinSpinnerAdapter(a.coin_list, a);
    a.k01_page2_spinner_coin.setAdapter(a.coin_spinnerAdapter);
    a.k01_page2_spinner_coin.setOnItemSelectedListener(a);
    //-------------------------------------
  }
}
