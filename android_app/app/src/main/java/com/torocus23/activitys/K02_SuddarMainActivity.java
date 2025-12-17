package com.torocus23.activitys;

import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.torocus23.R;
import com.torocus23.activitys.k01.H01_ApiSlot;
import com.torocus23.activitys.k01.H02_ApiTorocus;
import com.torocus23.activitys.k01.H03_Layout;
import com.torocus23.activitys.k02.S01_ApiSlot;
import com.torocus23.activitys.k02.S02_ApiTorocus;
import com.torocus23.activitys.k02.S03_Layout;
import com.torocus23.adapter.K01_CoinSpinnerAdapter;
import com.torocus23.adapter.K01_GameMoneySpinnerAdapter;
import com.torocus23.adapter.K01_Page2RV1Adapter;
import com.torocus23.adapter.K01_Page3RV1Adapter;
import com.torocus23.base.BaseActivity;
import com.torocus23.model.K01_CoinList;
import com.torocus23.model.K01_MoneyList;
import com.torocus23.model.K01_gameLog;
import com.torocus23.model.K01_swapLogs;
import com.torocus23.util.K01_Tools;
import com.torocus23.util.PackageUtils;
import com.torocus23.util.ShareUtils;
import com.torocus23.util.ToastUtils;

import java.util.ArrayList;
import java.util.List;
import com.torocus23.databinding.ActivityK02SuddarMainBinding;

public class K02_SuddarMainActivity extends BaseActivity implements AdapterView.OnItemSelectedListener
{
  private ActivityK02SuddarMainBinding binding;
  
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


  private static final String TAG = K02_SuddarMainActivity.class.getSimpleName();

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
  public S01_ApiSlot s01_api_slot;
  public S02_ApiTorocus s02_api_torocus;
  public S03_Layout s03_layout;

  @Override
  public int bindLayout()
  {
    return 0; // ViewBinding 사용 시 0 반환
  }
  
  @Override
  protected void onCreate(android.os.Bundle savedInstanceState) {
    binding = ActivityK02SuddarMainBinding.inflate(getLayoutInflater());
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

    s01_api_slot = new S01_ApiSlot(this, this);
    s02_api_torocus = new S02_ApiTorocus(this, this);
    s03_layout = new S03_Layout(this, this);

    s01_api_slot.s02_api_torocus = s02_api_torocus;
    s03_layout.s01_api_slot = s01_api_slot;
    s03_layout.s02_api_torocus = s02_api_torocus;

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
        s03_layout.showPopupMenu(k01_btn_show_menu);
      }
    });

    k01_torocus_slot.setText(mContext.getResources().getString(R.string.k02_torocus_suddar));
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

    s03_layout.init_page2_spinner_menu_value();
    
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
      s01_api_slot.auth_token();


    }
    else
    {
      //如果有token,先退出登录,在重新登录
      boolean is_login = true;
      s01_api_slot.logout(is_login);
    }


    //s01_api_slot.installURL();

    s02_api_torocus.K01_UserInfo();
  }


  @Override
  public void onItemSelected(AdapterView<?> parent, View view, int position, long id)
  {
    s03_layout.onItemSelected(parent, view, position, id);
  }

  @Override
  public void onNothingSelected(AdapterView<?> parent)
  {

  }

  //读取COIN和游戏币
  public void ShowCoinAndGameMoney()
  {
    s01_api_slot.user_info();
    s02_api_torocus.K01_UserInfo();

    s01_api_slot.installURL();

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
      if (K01_Tools.checkPackInfo("com.torocus.torosuddar"))
      {
        PackageUtils.openPackageSlot(this, "com.torocus.torosuddar");

        //CheckAppInstalledUtil.openAppSlot(this, "com.jimei.slot");

        // activity 종료료
        K02_SuddarMainActivity.this.finish();
      }
      else
      {

        // china CDN
        //Uri uri = Uri.parse("https://tapp.dfabu.com/8eL6");

        //]
        String strURL = ShareUtils.getString(mContext, "k01_installURL", "");

        Log.d(TAG, "k01_installURL : " + strURL.toString());

        if(strURL.length() != 0 ) {
          //Uri uri = Uri.parse("https://app.effi.io/builds/17631/7K0hU2TcV6Kve1EzR2uH#build6c325baf27a992efcdb101faa1767468");
          Uri uri = Uri.parse(strURL.toString());
          Intent intent = new Intent(Intent.ACTION_VIEW, uri);
          startActivity(intent);
        }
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

      s01_api_slot.user_info();
      if( is_run_game == true) {
        ToastUtils.showShortToast(this, "게임 종료 후 이용해 주세요.");
        return;

      }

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
        s01_api_slot.CoinToGameMoney();
      }
  }

  //第二页,游戏币,转,torocus币
  public void k01_btn_gamemoney_to_coin(View view)
  {

    s01_api_slot.user_info();
    if( is_run_game == true) {
      ToastUtils.showShortToast(this, "게임 종료 후 이용해 주세요.");
      return;

    }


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
      s01_api_slot.GameMoneyToCoin();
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
    s01_api_slot.logout(is_login);
  }

  @Override
  public void onDestroy()
  {
    boolean is_login = false;
    s01_api_slot.logout(is_login);
    super.onDestroy();
  }
}
