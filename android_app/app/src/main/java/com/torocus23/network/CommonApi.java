package com.torocus23.network;

import android.content.Context;

import com.torocus23.R;
import com.torocus23.activitys.K01_SlotMainActivity;
import com.torocus23.dialog.LoadingView;
import com.torocus23.event.MyfragmentEvent;
import com.torocus23.model.BaseInfo;
import com.torocus23.model.UserBean;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;
import com.torocus23.util.ToastUtils;

import org.greenrobot.eventbus.EventBus;

/**
 * 多处都要调用的接口
 */
public class CommonApi
{
  /**
   * 获取用户信息
   *
   * @param mContext
   * @param from
   */
  public static void getUserInfo(Context mContext, String from)
  {
    LoadingView loadingView = new LoadingView(mContext);
    loadingView.setMessage(mContext.getResources().getString(R.string.loading));
    RetrofitManager.getApiService().getUserInfo(ShareUtils.getString(mContext, "sessionId", "")).compose(RxHelper.observableIO2Main(mContext)).subscribe(new BaseObserver<UserBean>(mContext)
    {
      @Override
      public void onSuccess(BaseInfo<UserBean> baseInfo)
      {
        if (baseInfo.getData() != null)
        {
          ShareUtils.putString(mContext, "headimgurl", baseInfo.getData().getHeadimgurl());
          ShareUtils.putString(mContext, "nickname", baseInfo.getData().getNickName());

          if ("MyFragment".equals(from))
          {
            EventBus.getDefault().post(new MyfragmentEvent(baseInfo.getData()));
          }
        }
        loadingView.hide();
      }

      @Override
      public void onFailure(int code, String errorMsg)
      {
        loadingView.hide();
        if (code == 401)
        {
          LogoutUtils.logout(mContext);
        }
        else
        {
          // 抑制空响应或瞬时错误时的提示，避免"End of input"等体验问题
          // ToastUtils.showShortToast(mContext, errorMsg);
        }
      }
    });
  }

  /**
   * 发送短信
   *
   * @param mContext
   * @param phone
   */
  public static void sendMsg(Context mContext, String phone)
  {
    LoadingView loadingView = new LoadingView(mContext);
    loadingView.setMessage(mContext.getResources().getString(R.string.requesting));
    RetrofitManager.getApiService().sendMsg(phone, "82").compose(RxHelper.observableIO2Main(mContext)).subscribe(new BaseObserver<Object>(mContext)
    {
      @Override
      public void onSuccess(BaseInfo<Object> baseInfo)
      {
        loadingView.hide();
      }

      @Override
      public void onFailure(int code, String errorMsg)
      {
        ToastUtils.showShortToast(mContext, errorMsg);
      }
    });
  }


}
