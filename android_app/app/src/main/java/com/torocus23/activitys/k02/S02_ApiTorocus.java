package com.torocus23.activitys.k02;

import android.content.Context;
import android.util.Log;

import com.torocus23.R;
import com.torocus23.activitys.K02_SuddarMainActivity;
import com.torocus23.dialog.LoadingView;
import com.torocus23.model.BaseInfo;
import com.torocus23.model.K01_swapLogs;
import com.torocus23.model.K01_swapMoney;
import com.torocus23.model.UserBean;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.ShareUtils;
import com.torocus23.util.ToastUtils;

import java.util.List;

public class S02_ApiTorocus
{
  private K02_SuddarMainActivity a;
  private Context c;

  public S02_ApiTorocus(K02_SuddarMainActivity _activity, Context _context)
  {
    this.a = _activity;
    this.c = _context;
  }

  /**
   * 硬币转游戏币，游戏币转硬币
   * OUT 就是 amount 代表 兑出的 torocus 游戏资产
   * IN  amount 代表  你兑进 的 slot 游戏币
   */
  public void swapMoney(String type, String logNumber, String request_amount)
  {
    a.showLoading(a.getResources().getString(R.string.requesting));
    RetrofitManager.getApiService().swapMoney(a.gsn, request_amount, type, "4000", logNumber, ShareUtils.getString(a, "sessionId", "")).compose(RxHelper.observableIO2Main(a)).subscribe(new BaseObserver<K01_swapMoney>(a)
    {
      @Override
      public void onSuccess(BaseInfo<K01_swapMoney> baseInfo)
      {
        a.hideLoading();
        if (baseInfo.getData() != null)
        {
          String tmp_coin1 = baseInfo.getData().getCoinBalance();
          if (tmp_coin1.lastIndexOf(".") == -1)
          {
            a.k01_coin_value.setText(tmp_coin1);
          }
          else
          {
            String CoinValue = tmp_coin1.substring(0, tmp_coin1.lastIndexOf("."));
            a.k01_coin_value.setText(CoinValue);
          }
          swapLogs();
          a.request_coin = "";
        }
      }

      @Override
      public void onFailure(int code, String errorMsg)
      {
        a.hideLoading();
        Log.d("COIN是3", "出错了" + errorMsg);
        a.showShortToast(errorMsg);

      }
    });
  }

  public void swapLogs()
  {
    a.showLoading(a.getResources().getString(R.string.loading));

    RetrofitManager.getApiService().swapLogs(a.gsn, ShareUtils.getString(a, "sessionId", "")).compose(RxHelper.observableIO2Main(a)).subscribe(new BaseObserver<List<K01_swapLogs>>(a)
    {
      @Override
      public void onSuccess(BaseInfo<List<K01_swapLogs>> baseInfo)
      {
        a.hideLoading();
        if (baseInfo.getData() != null)
        {
          Log.d("API", baseInfo.getData().toString());
          a.mAdapterPage2RV1.addData(baseInfo.getData());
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
   * 获取用户信息
   */
  public void K01_UserInfo()
  {
    LoadingView loadingView = new LoadingView(a);
    loadingView.setMessage(a.getResources().getString(R.string.loading));
    RetrofitManager.getApiService().getUserInfo(ShareUtils.getString(a, "sessionId", "")).compose(RxHelper.observableIO2Main(a)).subscribe(new BaseObserver<UserBean>(a)
    {
      @Override
      public void onSuccess(BaseInfo<UserBean> baseInfo)
      {
        if (baseInfo.getData() != null)
        {
          String tmp_coin1 = baseInfo.getData().getGameBalance();
          if (tmp_coin1.lastIndexOf(".") == -1)
          {
            a.k01_coin_value.setText(tmp_coin1);
          }
          else
          {
            String CoinValue = tmp_coin1.substring(0, tmp_coin1.lastIndexOf("."));
            a.k01_coin_value.setText(CoinValue);
          }
        }
        loadingView.hide();
      }

      @Override
      public void onFailure(int code, String errorMsg)
      {
        loadingView.hide();
        ToastUtils.showShortToast(a, errorMsg);
      }
    });
  }

}
