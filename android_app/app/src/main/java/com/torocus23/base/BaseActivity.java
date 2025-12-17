package com.torocus23.base;

import android.app.ActivityManager;
import android.content.ComponentName;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.text.TextUtils;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.torocus23.R;
import com.torocus23.dialog.LoadingView;
import com.torocus23.im.event.IMMsgEvent;
import com.torocus23.util.LanguageUtil;
import com.torocus23.util.ShareUtils;
import com.torocus23.util.StatusBarUtils;
import com.torocus23.util.ToastUtils;
import com.torocus23.webscoket.WebSocketClient;

import org.greenrobot.eventbus.EventBus;

import java.util.List;


/**
 * BaseActivity基类
 */
public abstract class BaseActivity extends AppCompatActivity
{

  private LoadingView loadingView;
  public Context mContext;

  public final int STATUSBAR_COLOR = 1;
  public final int STATUSBAR_IMG = 2;

  /**
   * 此方法先于 onCreate()方法执行
   *
   * @param newBase
   */
  @Override
  protected void attachBaseContext(Context newBase)
  {
    //获取我们存储的语言环境 比如 "en_US","zh_CN","ko_KR"
    String language = ShareUtils.getString(newBase, "language", "en_US");
    /**
     * attach对应语言环境下的context
     */
    super.attachBaseContext(LanguageUtil.attachBaseContext(newBase, language));
  }

  @Override
  protected void onCreate(@Nullable Bundle savedInstanceState)
  {
    super.onCreate(savedInstanceState);
    int layoutId = bindLayout();
    if (layoutId != 0) {
      setContentView(layoutId);
      // ViewBinding을 사용하는 경우 각 Activity에서 직접 처리
    }
    mContext = this;
    initData();
  }

  /**
   * 添加ContentView
   */
  public abstract int bindLayout();

  /**
   * 加载基础数据
   */
  public abstract void initData();


  /**
   * 沉浸式状态栏/状态栏设置背景图片/自定义渐变式状态栏
   */

  public void setStatusBar(int type)
  {
    switch (type)
    {
      case STATUSBAR_COLOR:
        //清单文件中要设置主题为NoActionBar
        //在布局文件中设置的第一个view的背景图片则为当前状态栏背景图片
        StatusBarUtils.with(this).setColor(getResources().getColor(R.color.white));
        //设置状态栏字体颜色
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
        {
          getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);//实现状态栏图标和文字颜色为暗色
        }
        break;
      case STATUSBAR_IMG:
        //状态栏设置背景图片
        StatusBarUtils.with(this).init();
        break;
    }
  }

  /**
   * 初始化进度条
   *
   * @param msg 进度条提示信息
   */
  public void showLoading(String msg)
  {
    if (loadingView == null)
    {
      loadingView = new LoadingView(this);
    }
    loadingView.setMessage(msg);
    loadingView.show();
  }

  /**
   * 关闭进度条
   */
  public void hideLoading()
  {
    if (loadingView != null && loadingView.isShowing())
    {
      loadingView.dismiss();
    }
  }

  /**
   * toast弹框显示时间短一点
   *
   * @param msg
   */
  public void showShortToast(String msg)
  {
    ToastUtils.showShortToast(this, msg + "");
  }

  /**
   * toast弹框显示时间长一点
   *
   * @param msg
   */
  public void showLongToast(int msg)
  {
    ToastUtils.showLongToast(this, msg + "");
  }


  @Override
  protected void onResume()
  {
    super.onResume();
    if (!TextUtils.isEmpty(ShareUtils.getString(this, "sessionId", "")))
    {
      //app切换到前台在websocket从新连接
      if (!isApplicationBroughtToBackground())
      {
        WebSocketClient.getInstance(this).start();
        EventBus.getDefault().post(new IMMsgEvent());
      }
    }
  }

  @Override
  protected void onPause()
  {
    super.onPause();
    if (!TextUtils.isEmpty(ShareUtils.getString(this, "sessionId", "")))
    {

      //如果为true，则表示屏幕“亮”了，否则屏幕“暗”了。
      PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
      boolean isScreenOn = pm.isScreenOn();

      //app切换到后台，websocket关掉，切换到前台在从新连接
      if (isApplicationBroughtToBackground() || !isScreenOn)
      {
        WebSocketClient.getInstance(this).close();
      }
    }
  }

  /**
   * 判断当前应用程序处于前台还是后台
   *
   * @return
   */
  private boolean isApplicationBroughtToBackground()
  {
    ActivityManager am = (ActivityManager) this.getSystemService(Context.ACTIVITY_SERVICE);
    List<ActivityManager.RunningTaskInfo> tasks = am.getRunningTasks(1);
    if (!tasks.isEmpty())
    {
      ComponentName topActivity = tasks.get(0).topActivity;
      if (!topActivity.getPackageName().equals(this.getPackageName()))
      {
        return true;
      }
    }
    return false;
  }

  @Override
  protected void onStop()
  {
    super.onStop();
  }

  @Override
  protected void onDestroy()
  {
    super.onDestroy();
    if (loadingView != null && loadingView.isShowing())
    {
      loadingView.dismiss();
    }
  }


  @Override
  public boolean moveTaskToBack(boolean nonRoot)
  {
    return super.moveTaskToBack(true);

  }
}