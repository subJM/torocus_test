package com.torocus23.activitys;

import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.torocus23.R;
import com.torocus23.activitys.k01.H01_ApiSlot;
import com.torocus23.activitys.k01.H02_ApiTorocus;
import com.torocus23.activitys.k01.H03_Layout;
import com.torocus23.adapter.K01_CoinSpinnerAdapter;
import com.torocus23.adapter.K01_GameMoneySpinnerAdapter;
import com.torocus23.adapter.K01_Page2RV1Adapter;
import com.torocus23.adapter.K01_Page3RV1Adapter;
import com.torocus23.adapter.PhoneAdapter;
import com.torocus23.base.BaseActivity;
import com.torocus23.base.MyApplication;
import com.torocus23.dialog.LoadingView;
import com.torocus23.model.BaseInfo;
import com.torocus23.model.K01_CoinList;
import com.torocus23.model.K01_CoinToGameMoney;
import com.torocus23.model.K01_GameMoneyToCoin;
import com.torocus23.model.K01_MoneyList;
import com.torocus23.model.K01_Token;
import com.torocus23.model.K01_UserInfo;
import com.torocus23.model.K01_changeLog;
import com.torocus23.model.K01_gameLog;
import com.torocus23.model.K01_swapLogs;
import com.torocus23.model.K01_swapMoney;
import com.torocus23.model.PhoneBean;
import com.torocus23.model.UserBean;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RetrofitManager_k01;
import com.torocus23.network.RxHelper;
import com.torocus23.util.CheckAppInstalledUtil;
import com.torocus23.util.K01_Tools;
import com.torocus23.util.PackageUtils;
import com.torocus23.util.ShareUtils;
import com.torocus23.util.ToastUtils;

import java.util.ArrayList;
import java.util.List;
import com.torocus23.databinding.ActivityK01SlotMainBinding;

public class K01_SlotMainActivity extends BaseActivity implements AdapterView.OnItemSelectedListener
{
  private ActivityK01SlotMainBinding binding;
  
  // 기존 필드 유지 (다른 클래스에서 접근)
  public TextView k01_torocus_slot;
  public ImageView k01_btn_show_menu;
  public TextView k01_coin_name;
  public TextView k01_coin_value;
  public TextView k01_gamemoney_name;
  public TextView k01_gamemoney_value;
  public TextView k01_page1_game_state1;
  public Spinner k01_page2_spinner_game_money;
  public Button k01_btn_coin_to_gamemoney;
  public Spinner k01_page2_spinner_coin;
  public Button k01_btn_gamemoney_to_coin;
  public TextView k01_game_money_exchange_log;
  public TextView k01_amount;
  public TextView k01_exchange_forward;
  public TextView k01_exchange_back;
  public TextView k01_game_log;
  public LinearLayout k01_page1_layout_bg;
  public LinearLayout k01_page2_layout_bg;
  public LinearLayout k01_page3_layout_bg;


  private static final String TAG = K01_SlotMainActivity.class.getSimpleName();

  public String gameName;
  public boolean is_run_game = true;

  //游戏币下拉菜单
  public ArrayList<K01_MoneyList> money_list;
  public K01_GameMoneySpinnerAdapter gamemoney_spinnerAdapter;
  //判断是否为刚进去时触发onItemSelected的标志
  public boolean money_selected = false;
  public String k01_page2_spinner_game_money_val = "0";

  //coin下拉菜单
  public ArrayList<K01_CoinList> coin_list;
  public K01_CoinSpinnerAdapter coin_spinnerAdapter;
  //判断是否为刚进去时触发onItemSelected的标志
  public boolean coin_selected = false;
  public String k01_page2_spinner_coin_val = "0";

  //兑换记录
  public RecyclerView k01_page2_rv;
  public K01_Page2RV1Adapter mAdapterPage2RV1;
  public static List<K01_swapLogs> mList = new ArrayList<>();

  //提交后临时保存的,结果收到后清楚掉""
  public String request_game_money = "";
  public String request_coin = "";
  //两个按扭,判断,不让连续单击,判断值
  public boolean is_k01_btn_coin_to_gamemoney = false;
  public boolean is_k01_btn_gamemoney_to_coin = false;

  //固定值
  public String gsn = "2022033117138888";


  //兑换记录
  public RecyclerView k01_page3_rv;
  public K01_Page3RV1Adapter mAdapterPage3RV1;
  public static List<K01_gameLog> mList3 = new ArrayList<>();

  //分文件
  public H01_ApiSlot h01_api_slot;
  public H02_ApiTorocus h02_api_torocus;
  public H03_Layout h03_layout;

  @Override
  public int bindLayout()
  {
    return 0; // ViewBinding 사용 시 0 반환
  }
  
  @Override
  protected void onCreate(android.os.Bundle savedInstanceState) {
    binding = ActivityK01SlotMainBinding.inflate(getLayoutInflater());
    setContentView(binding.getRoot());
    mContext = this;
    super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
    
    // 기존 필드를 binding의 뷰로 초기화
    k01_torocus_slot = binding.k01TorocusSlot;
    k01_btn_show_menu = binding.k01BtnShowMenu;
    k01_coin_name = binding.k01CoinName;
    k01_coin_value = binding.k01CoinValue;
    k01_gamemoney_name = binding.k01GamemoneyName;
    k01_gamemoney_value = binding.k01GamemoneyValue;
    k01_page1_game_state1 = binding.k01Page1GameState1;
    k01_page2_spinner_game_money = binding.k01Page2SpinnerGameMoney;
    k01_btn_coin_to_gamemoney = binding.k01BtnCoinToGamemoney;
    k01_page2_spinner_coin = binding.k01Page2SpinnerCoin;
    k01_btn_gamemoney_to_coin = binding.k01BtnGamemoneyToCoin;
    k01_game_money_exchange_log = binding.k01GameMoneyExchangeLog2;
    k01_amount = binding.k01Amount2;
    k01_exchange_forward = binding.k01ExchangeForward2;
    k01_exchange_back = binding.k01ExchangeBack2;
    k01_game_log = binding.k01GameLog;
    k01_page1_layout_bg = binding.k01Page1LayoutBg;
    k01_page2_layout_bg = binding.k01Page2LayoutBg;
    k01_page3_layout_bg = binding.k01Page3LayoutBg;
    k01_page2_rv = binding.k01Page2Rv;
    k01_page3_rv = binding.k01Page3Rv;
  }

  @Override
  public void initData()
  {

    setStatusBar(STATUSBAR_COLOR);

    h01_api_slot = new H01_ApiSlot(this, this);
    h02_api_torocus = new H02_ApiTorocus(this, this);
    h03_layout = new H03_Layout(this, this);

    h01_api_slot.h02_api_torocus = h02_api_torocus;
    h03_layout.h01_api_slot = h01_api_slot;
    h03_layout.h02_api_torocus = h02_api_torocus;

    k01_page2_rv.setLayoutManager(new LinearLayoutManager(this));
    mAdapterPage2RV1 = new K01_Page2RV1Adapter(this);
    k01_page2_rv.setAdapter(mAdapterPage2RV1);

    k01_page3_rv.setLayoutManager(new LinearLayoutManager(this));
    mAdapterPage3RV1 = new K01_Page3RV1Adapter(this);
    k01_page3_rv.setAdapter(mAdapterPage3RV1);

    k01_page1_layout_bg.setVisibility(View.VISIBLE);
    k01_page2_layout_bg.setVisibility(View.INVISIBLE);
    k01_page3_layout_bg.setVisibility(View.INVISIBLE);

    k01_btn_show_menu.setOnClickListener(new View.OnClickListener()
    {
      @Override
      public void onClick(View view)
      {
        h03_layout.showPopupMenu(k01_btn_show_menu);
      }
    });

    k01_torocus_slot.setText(mContext.getResources().getString(R.string.k01_torocus_slot));
    k01_coin_name.setText(mContext.getResources().getString(R.string.k01_coin_name));
    k01_coin_value.setText(mContext.getResources().getString(R.string.k01_coin_value));
    k01_gamemoney_name.setText(mContext.getResources().getString(R.string.k01_gamemoney_name));
    k01_gamemoney_value.setText(mContext.getResources().getString(R.string.k01_gamemoney_value));

    k01_btn_coin_to_gamemoney.setText(mContext.getResources().getString(R.string.k01_btn_coin_to_gamemoney));
    k01_btn_gamemoney_to_coin.setText(mContext.getResources().getString(R.string.k01_btn_gamemoney_to_coin));

    k01_game_money_exchange_log.setText(mContext.getResources().getString(R.string.k01_game_money_exchange_log));
    k01_amount.setText(mContext.getResources().getString(R.string.k01_amount));
    k01_exchange_forward.setText(mContext.getResources().getString(R.string.k01_exchange_forward));
    k01_exchange_back.setText(mContext.getResources().getString(R.string.k01_exchange_back));

    k01_game_log.setText(mContext.getResources().getString(R.string.k01_game_log));

    h03_layout.init_page2_spinner_menu_value();
    
    // 클릭 리스너 설정
    k01_page1_layout_bg.setOnClickListener(v -> onClick());
    k01_btn_coin_to_gamemoney.setOnClickListener(v -> k01_btn_coin_to_gamemoney(v));
    k01_btn_gamemoney_to_coin.setOnClickListener(v -> k01_btn_gamemoney_to_coin(v));

    gameName = getIntent().getStringExtra("name");
    //获得名字: slot
    Log.e("获得名字", gameName);

    String str_token = ShareUtils.getString(this, "k01_token", "");
    if (str_token.equals(""))
    {
      //获得token
      h01_api_slot.auth_token();
    }
    else
    {
      //如果有token,先退出登录,在重新登录
      boolean is_login = true;
      h01_api_slot.logout(is_login);
    }

    h02_api_torocus.K01_UserInfo();
  }


  @Override
  public void onItemSelected(AdapterView<?> parent, View view, int position, long id)
  {
    h03_layout.onItemSelected(parent, view, position, id);
  }

  @Override
  public void onNothingSelected(AdapterView<?> parent)
  {

  }

  //读取COIN和游戏币
  public void ShowCoinAndGameMoney()
  {
    h01_api_slot.user_info();
    h02_api_torocus.K01_UserInfo();
  }


  //第一页,单机开始游戏按扭事件
  public void onClick()
  {
    //    if(is_run_game==true)
    //    {
    //    }
    //CheckAppInstalledUtil.openAppSlot(this, "com.game.matgo");
    String str =k01_page1_game_state1.getText().toString();

    Log.d(TAG, "userId : " + ShareUtils.getString(mContext, "userId", ""));
    Log.d(TAG, "platform : " + "torocus");


    //if( k01_page1_game_state1.getText().equals("Game Play") || is_run_game == false ) {
    if(  is_run_game == false ) {
      if (K01_Tools.checkPackInfo("com.nexnet.globalslot"))
      {
        PackageUtils.openPackageSlot(this, "com.nexnet.globalslot");

        //CheckAppInstalledUtil.openAppSlot(this, "com.jimei.slot");

        // activity 종료료
        K01_SlotMainActivity.this.finish();
      }
      else
      {

        // china CDN
        //Uri uri = Uri.parse("https://tapp.dfabu.com/8eL6");

        // 
        Uri uri = Uri.parse("https://asglobal.s3.amazonaws.com/toro_live/lastbuild/update_release.apk");
        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
        startActivity(intent);
      }
    }
    else {
      ToastUtils.showShortToast(this, "유저가 게임 중 입니다.");
    }


/*
    //finish();
    //如果安装了,slot游戏,就执行slot游戏
    if (checkPackInfo("com.jimei.slot"))
    {

      CheckAppInstalledUtil.openAppSlot(this, "com.jimei.slot");
      //PackageUtils.openPackage(this, "com.jimei.slot");
    }
    //如果没有安装,就打开网址,让用户在网页上,下载slot游戏
    else
    {
      Uri uri = Uri.parse("https://svip.dfabu.com/ZFN7");
      Intent intent = new Intent(Intent.ACTION_VIEW, uri);
      startActivity(intent);
    }
    */
  }

  //第二页,torocus币,转,游戏币
  public void k01_btn_coin_to_gamemoney(View view)
  {
    if (is_k01_btn_coin_to_gamemoney == false)
    {
      String strCoin = k01_coin_value.getText().toString();
      strCoin = strCoin.replaceAll(",", "");
      int nCoin = Integer.parseInt(strCoin);

      if( nCoin <= 0) {
        ToastUtils.showShortToast(this, "보유하신 게임자산(코인)이 부족합니다.");
        return;
      }

      is_k01_btn_coin_to_gamemoney = true;
      h01_api_slot.CoinToGameMoney();
    }
  }

  //第二页,游戏币,转,torocus币
  public void k01_btn_gamemoney_to_coin(View view)
  {
    if (is_k01_btn_gamemoney_to_coin == false)
    {


      String strGameMoney = k01_gamemoney_value.getText().toString();
      strGameMoney = strGameMoney.replaceAll(",", "");

      int nGameMoney = Integer.parseInt(strGameMoney);

      if( nGameMoney <= 0) {
        ToastUtils.showShortToast(this, "보유하신 게임머니가 부족합니다.");
        return;
      }


      is_k01_btn_gamemoney_to_coin = true;
      h01_api_slot.GameMoneyToCoin();
    }
  }

  // Back Button 눌렀을때 종료 팜업업
  @Override
  public void onBackPressed()
  {

    //退出登录
    boolean is_login = false;
    Log.d("T是11","1");
    Log.d("T是1",""+is_login);
    h01_api_slot.logout(is_login);
  }

  @Override
  public void onDestroy()
  {
    boolean is_login = false;
    h01_api_slot.logout(is_login);
    super.onDestroy();
  }
}
