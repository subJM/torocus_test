package com.torocus23.activitys;

import android.content.Intent;
import android.text.TextUtils;

import com.torocus23.R;
import com.torocus23.base.BaseActivity;
import com.torocus23.event.CancelUpdateEvent;
import com.torocus23.model.BaseInfo;
import com.torocus23.model.VersionBean;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.PackageUtils;
import com.torocus23.util.ShareUtils;
import com.torocus23.util.UpdateAppManager;
import com.torocus23.util.VersionUtils;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

public class StartActivity extends BaseActivity
{

  String authData;

  @Override
  public int bindLayout()
  {
    return R.layout.activity_start;
  }

  @Override
  public void initData()
  {
    EventBus.getDefault().register(this);
    if (!this.isTaskRoot())
    {
      Intent mainIntent = getIntent();
      String action = mainIntent.getAction();
      if (mainIntent.hasCategory(Intent.CATEGORY_LAUNCHER) && Intent.ACTION_MAIN.equals(action))
      {
        finish();
        return;
      }
    }
    setStatusBar(STATUSBAR_IMG);
    authData = getIntent().getDataString();
    if (!TextUtils.isEmpty(authData))
    {
      if (!TextUtils.isEmpty(ShareUtils.getString(this, "sessionId", "")))
      {
        Intent intent = new Intent(this, AuthActivity.class);
        intent.putExtra("authData", authData);
        startActivity(intent);
        finish();
      }
      else
      {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.putExtra("authData", authData);
        startActivity(intent);
        finish();
      }
    }
    else
    {
      check();
     // goPage();
    }
  }

  /**
   * 检查版本
   */
  private void check()
  {
    showLoading(getResources().getString(R.string.requesting));
    RetrofitManager.getApiService().getVersion().compose(RxHelper.observableIO2Main(this)).subscribe(new BaseObserver<VersionBean>(this)
    {
      @Override
      public void onSuccess(BaseInfo<VersionBean> baseInfo)
      {
        hideLoading();
        if (baseInfo.getData() != null)
        {
          VersionBean data = baseInfo.getData();
          
          // 버전 정보가 없거나 빈 경우 자동으로 진행
          if (data == null || TextUtils.isEmpty(data.getVersion()))
          {
            goPage();
            return;
          }

          // Semantic Versioning 비교 사용
          String currentVersion = PackageUtils.getVersionName(StartActivity.this);
          String serverVersion = VersionUtils.normalizeVersion(data.getVersion());
          
          android.util.Log.d("StartActivity", "Version Check - Current: " + currentVersion + ", Server: " + serverVersion);
          
          if (VersionUtils.isUpdateNeeded(currentVersion, serverVersion)) {
            android.util.Log.d("StartActivity", "Update needed: " + currentVersion + " -> " + serverVersion);
            UpdateAppManager updateAppManager = new UpdateAppManager(StartActivity.this);
            updateAppManager.getUpdateMsg(data.isIsForced(), data.getUpdateContent(), data.getDownloadUrl());
          } else if (VersionUtils.isEqual(currentVersion, serverVersion)) {
            android.util.Log.d("StartActivity", "Version is up to date: " + currentVersion);
            goPage();
          } else {
            // 현재 버전이 서버 버전보다 높은 경우 (개발 중일 수 있음)
            android.util.Log.d("StartActivity", "Current version is newer or equal, proceeding...");
            goPage();
          }

        }
        else
        {
          // 데이터가 없는 경우 자동으로 진행
          goPage();
        }

      }

      @Override
      public void onFailure(int code, String errorMsg)
      {
        hideLoading();
        showShortToast(errorMsg);
        // 在版本检查失败时也继续进入页面，避免卡在启动页
        goPage();
      }

    });
  }

  private void goPage()
  {
    if (!TextUtils.isEmpty(ShareUtils.getString(this, "sessionId", "")))
    {
      if (!TextUtils.isEmpty(ShareUtils.getString(this, "nickname", "")))
      {
        startActivity(new Intent(this, MainActivity.class));
      }
      else
      {
        startActivity(new Intent(this, PerfectPersonalInfoActivity.class));
      }
    }
    else
    {
      startActivity(new Intent(this, LoginActivity.class));
    }
    finish();
  }

  @Subscribe(threadMode = ThreadMode.MAIN)
  public void back(CancelUpdateEvent event)
  {
    goPage();
  }


  @Override
  protected void onDestroy()
  {
    super.onDestroy();
    EventBus.getDefault().unregister(this);
  }


}
