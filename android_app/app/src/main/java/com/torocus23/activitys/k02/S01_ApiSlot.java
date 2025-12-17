package com.torocus23.activitys.k02;

import android.app.Activity;
import android.content.Context;
import android.util.Log;

import com.torocus23.R;
import com.torocus23.activitys.K02_SuddarMainActivity;
import com.torocus23.base.BaseActivity;
import com.torocus23.model.BaseInfo;
import com.torocus23.model.K01_CoinToGameMoney;
import com.torocus23.model.K01_GameMoneyToCoin;
import com.torocus23.model.K01_Token;
import com.torocus23.model.K01_UserInfo;
import com.torocus23.model.K01_changeLog;
import com.torocus23.model.K01_gameLog;
import com.torocus23.model.K01_installURL;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager_k02;
import com.torocus23.network.RxHelper;
import com.torocus23.util.ShareUtils;

import java.util.List;

public class S01_ApiSlot
{

  private static final String TAG = S01_ApiSlot.class.getSimpleName();

  private K02_SuddarMainActivity a;
  private Context c;
  public S02_ApiTorocus s02_api_torocus;
  public String token = "";

  public S01_ApiSlot(K02_SuddarMainActivity _activity, Context _context)
  {
    this.a = _activity;
    this.c = _context;
  }

  /**
   * 授权登录
   */
  public void auth_token()
  {
    a.showLoading(a.getResources().getString(R.string.requesting));


    // dev String accessKey = "ec13121f00a74ad89dd7fa57c4cbb528";

    // live
    String accessKey = "3a2f95249d0beb092ca7d86f5721e808";



    String userPhone = "010-1234-1234";
    String userWalletAddress = "TEST_WALLET";
    String sign = "TEST_WALLET";

    String userID = ShareUtils.getString(a, "userId", "");

    Log.d(TAG, "Game Request(auth_token) -- accessKey : " + userID.toString() + ", userID " + userID.toString() + ", userPhone : " + userPhone.toString() + ", userWalletAddress : " + userWalletAddress.toString() + ", sign : " + sign.toString());


    RetrofitManager_k02.getApiService().auth_token(accessKey, userID, userPhone, userWalletAddress, sign).compose(RxHelper.observableIO2Main(a)).subscribe(new BaseObserver<K01_Token>(a)
    {
      @Override
      public void onSuccess(BaseInfo<K01_Token> baseInfo)
      {
        a.hideLoading();
        Log.d("T是4", "1");

        if (baseInfo.getData() != null)
        {
          token = baseInfo.getData().getToken();
          ShareUtils.putString(a, "k01_token", token);
          //显示游戏币
          a.ShowCoinAndGameMoney();

          Log.d("T是5", "1="+token);

        }
      }

      @Override
      public void onFailure(int code, String errorMsg)
      {
        a.hideLoading();
        a.showShortToast(errorMsg);
        Log.d("T是5", "6="+code);
        if (code == 2011)
        {
          //已经登录完
          token = ShareUtils.getString(a, "k01_token", "");
          Log.d("token获得200", token);
        }
        else
        {
          a.finish();
        }
      }
    });
  }
  /**
   * 退出登录
   */
  public void logout(boolean is_login)
  {
    a.showLoading(a.getResources().getString(R.string.requesting));
    Log.d("T是000", "11");

    RetrofitManager_k02.getApiService()
      .logout(ShareUtils.getString(a, "k01_token", ""))
      .compose(RxHelper.observableIO2Main(a)).subscribe(new BaseObserver(a)
    {
      @Override
      public void onSuccess(BaseInfo baseInfo)
      {
        a.hideLoading();
        ShareUtils.putString(a, "k01_token", null);
        Log.d("T是00", "1");
        Log.d("T是0", "" + is_login);
        if (is_login == true)
        {
          //获得token
          auth_token();
        }
        else if (is_login == false)
        {
          a.finish();
        }
      }

      @Override
      public void onFailure(int code, String errorMsg)
      {
        a.hideLoading();
        a.showShortToast(errorMsg);
        ShareUtils.putString(a, "k01_token", null);
        Log.d("T是22", "1");
        Log.d("T是2", "" + is_login);
        if (is_login == true)
        {
          //获得token
          auth_token();
        }
        else if (is_login == false)
        {
          a.finish();
        }
      }
    });
  }

  /**
   * 游戏币转硬币
   */
  public void GameMoneyToCoin()
  {
    a.showLoading(a.getResources().getString(R.string.requesting));


    String tmp_i_coin = a.k01_page2_spinner_coin_val;

    int i_coin = Integer.valueOf(tmp_i_coin).intValue();
    int i_game_money = i_coin * 4000;
    String tmp_game_money = String.valueOf(i_game_money);
    a.request_coin = a.k01_page2_spinner_coin_val;
    a.request_game_money = tmp_game_money;

    Log.d(TAG, "Game Request(GameMoneyToCoin) -- token : " + token.toString() + ", gameMoney : " + a.request_game_money.toString() + ", coin : " + a.request_coin.toString());

    RetrofitManager_k02.getApiService().GameMoneyToCoin(token, tmp_game_money, tmp_i_coin).compose(RxHelper.observableIO2Main(a)).subscribe(new BaseObserver<K01_GameMoneyToCoin>(a)
    {
      @Override
      public void onSuccess(BaseInfo<K01_GameMoneyToCoin> baseInfo)
      {
        a.hideLoading();
        if (baseInfo.getData() != null)
        {
          //删除列表,重新请求列表记录
          //adapter.addData(baseInfo.getData());
          a.s02_api_torocus.swapMoney("IN", baseInfo.getData().getLogNumber(), a.request_game_money);
          a.is_k01_btn_gamemoney_to_coin = false;

          a.k01_gamemoney_value.setText(baseInfo.getData().getGameMoney());
          a.request_game_money = "";
          refresh();
        }
      }

      @Override
      public void onFailure(int code, String errorMsg)
      {
        a.is_k01_btn_gamemoney_to_coin = false;
        a.hideLoading();
        a.showShortToast(errorMsg);
      }
    });
  }

  /**
   * 重新获得登录token
   */
  public void refresh()
  {
    a.showLoading(a.getResources().getString(R.string.requesting));

    RetrofitManager_k02.getApiService().refresh(token).compose(RxHelper.observableIO2Main(a)).subscribe(new BaseObserver<K01_Token>(a)
    {
      @Override
      public void onSuccess(BaseInfo<K01_Token> baseInfo)
      {
        a.hideLoading();
        if (baseInfo.getData() != null)
        {
          token = baseInfo.getData().getToken();
          ShareUtils.putString(a, "k01_token", token);
          a.ShowCoinAndGameMoney();
        }
      }

      @Override
      public void onFailure(int code, String errorMsg)
      {
        a.hideLoading();
        a.showShortToast(errorMsg);
      }
    });
  }

  /**
   * 硬币转游戏币
   */
  public void CoinToGameMoney()
  {
    a.showLoading(a.getResources().getString(R.string.requesting));


    String tmp_coin = a.k01_page2_spinner_game_money_val;

    int tmp_i_coin = Integer.valueOf(tmp_coin).intValue();
    int i_game_money = tmp_i_coin * 4000;
    String tmp_game_money = String.valueOf(i_game_money);
    a.request_game_money = tmp_game_money;
    a.request_coin = a.k01_page2_spinner_game_money_val;

    Log.d(TAG, "Game Request(CoinToGameMoney) -- token : " + token.toString() + ", coin : " + tmp_coin.toString() + ", gameMoney : " + tmp_game_money.toString());

    RetrofitManager_k02.getApiService().CoinToGameMoney(token, tmp_coin, tmp_game_money).compose(RxHelper.observableIO2Main(a)).subscribe(new BaseObserver<K01_CoinToGameMoney>(a)
    {
      @Override
      public void onSuccess(BaseInfo<K01_CoinToGameMoney> baseInfo)
      {
        a.hideLoading();
        if (baseInfo.getData() != null)
        {
          s02_api_torocus.swapMoney("OUT", baseInfo.getData().getLogNumber(), a.request_coin);
          a.is_k01_btn_coin_to_gamemoney = false;

          a.k01_gamemoney_value.setText(baseInfo.getData().getGameMoney());
          a.request_game_money = "";
          refresh();
        }
      }

      @Override
      public void onFailure(int code, String errorMsg)
      {
        a.is_k01_btn_coin_to_gamemoney = false;
        a.hideLoading();
        a.showShortToast(errorMsg);
      }
    });
  }

  /**
   * 用户信息
   */
  public void user_info()
  {
    a.showLoading(a.getResources().getString(R.string.requesting));

    Log.d(TAG, "Game Request(user_info) -- token : " + token.toString() );

    RetrofitManager_k02.getApiService().user_info(token).compose(RxHelper.observableIO2Main(a)).subscribe(new BaseObserver<K01_UserInfo>(a)
    {
      @Override
      public void onSuccess(BaseInfo<K01_UserInfo> baseInfo)
      {
        a.hideLoading();
        if (baseInfo.getData() != null)
        {
          a.k01_gamemoney_value.setText(baseInfo.getData().getGameMoney());

          if (baseInfo.getData().getGameStatus().equals("NONE"))
          {
            a.is_run_game = false;
            a.k01_page1_game_state1.setText(a.getResources().getString(R.string.k01_open_game));
            a.k01_page1_game_state1.setTextColor(android.graphics.Color.WHITE);
          }
          else //PJS if (baseInfo.getData().getGameStatus().equals("play"))
          {
            a.is_run_game = true;
            a.k01_page1_game_state1.setText(a.getResources().getString(R.string.k01_in_game));
            a.k01_page1_game_state1.setTextColor(android.graphics.Color.RED);
          }

        }
      }

      @Override
      public void onFailure(int code, String errorMsg)
      {
        a.hideLoading();
        a.showShortToast(errorMsg);
      }
    });
  }

  /**
   * 游戏日志
   */
  public void gameLog()
  {
    a.showLoading(a.getResources().getString(R.string.requesting));

    String count = "10";

    Log.d(TAG, "Game Request(gameLog) -- token : " + token.toString() + ", count : " + count.toString());

    RetrofitManager_k02.getApiService().gameLog(token, count).compose(RxHelper.observableIO2Main(a)).subscribe(new BaseObserver<List<K01_gameLog>>(a)
    {
      @Override
      public void onSuccess(BaseInfo<List<K01_gameLog>> baseInfo)
      {
        a.hideLoading();
        if (baseInfo.getData() != null)
        {
          a.mAdapterPage3RV1.addData(baseInfo.getData());
        }
      }

      @Override
      public void onFailure(int code, String errorMsg)
      {
        a.hideLoading();
        a.showShortToast(errorMsg);
      }
    });
  }

  /**
   * 更改日志
   */
  public void changeLog()
  {
    a.showLoading(a.getResources().getString(R.string.requesting));

    String logNumber = "10";
    RetrofitManager_k02.getApiService().changeLog(token, logNumber).compose(RxHelper.observableIO2Main(a)).subscribe(new BaseObserver<K01_changeLog>(a)
    {
      @Override
      public void onSuccess(BaseInfo<K01_changeLog> baseInfo)
      {
        a.hideLoading();
        if (baseInfo.getData() != null)
        {


        }
      }

      @Override
      public void onFailure(int code, String errorMsg)
      {
        a.hideLoading();
        a.showShortToast(errorMsg);
      }
    });
  }


  /**
   * 用户信息
   */
  public void installURL()
  {
    //a.showLoading(a.getResources().getString(R.string.requesting));

    Log.d(TAG, "installURL -- token : " + token.toString() );

    RetrofitManager_k02.getApiService().installURL(token).compose(RxHelper.observableIO2Main(a)).subscribe(new BaseObserver<K01_installURL>(a)
    {
      @Override
      public void onSuccess(BaseInfo<K01_installURL> baseInfo)
      {
//        a.hideLoading();
        if (baseInfo.getData() != null)
        {
          String sURL = baseInfo.getData().getInstallURL();
          ShareUtils.putString(a, "k01_installURL", sURL);
          Log.d(TAG, "installURL -- sURL : " + sURL.toString() );
        }
      }

      @Override
      public void onFailure(int code, String errorMsg)
      {
        //a.hideLoading();
        //a.showShortToast(errorMsg);
        int a = 10;
      }
    });
  }

}
