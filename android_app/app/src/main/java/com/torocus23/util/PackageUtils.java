package com.torocus23.util;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.text.TextUtils;
import android.util.Log;

import com.google.zxing.decoding.CaptureActivityHandler;

import java.util.List;

/**
 * Created by lj on 2019/5/21.
 * Describe:
 **/
public class PackageUtils
{

  /**
   * 获取版本名称
   *
   * @param context 上下文
   * @return 版本名称
   */

  private static final String TAG = PackageUtils.class.getSimpleName();

  public static String getVersionName(Context context)
  {

    //获取包管理器
    PackageManager pm = context.getPackageManager();
    //获取包信息
    try
    {
      PackageInfo packageInfo = pm.getPackageInfo(context.getPackageName(), 0);
      //返回版本号
      return packageInfo.versionName;
    } catch (PackageManager.NameNotFoundException e)
    {
      e.printStackTrace();
    }

    return null;

  }

  /**
   * 获取版本号
   *
   * @param context 上下文
   * @return 版本号
   */
  public static int getVersionCode(Context context)
  {

    //获取包管理器
    PackageManager pm = context.getPackageManager();
    //获取包信息
    try
    {
      PackageInfo packageInfo = pm.getPackageInfo(context.getPackageName(), 0);
      //返回版本号
      return packageInfo.versionCode;
    } catch (PackageManager.NameNotFoundException e)
    {
      e.printStackTrace();
    }

    return 0;

  }

  /**
   * 获取App的名称
   *
   * @param context 上下文
   * @return 名称
   */
  public static String getAppName(Context context)
  {
    PackageManager pm = context.getPackageManager();
    //获取包信息
    try
    {
      PackageInfo packageInfo = pm.getPackageInfo(context.getPackageName(), 0);
      //获取应用 信息
      ApplicationInfo applicationInfo = packageInfo.applicationInfo;
      //获取albelRes
      int labelRes = applicationInfo.labelRes;
      //返回App的名称
      return context.getResources().getString(labelRes);
    } catch (PackageManager.NameNotFoundException e)
    {
      e.printStackTrace();
    }

    return null;
  }


  public static Intent getAppOpenIntentByPackageName(Context context, String packageName)
  {
    //Activity完整名
    String mainAct = null;
    //根据包名寻找
    PackageManager pkgMag = context.getPackageManager();
    Intent intent = new Intent(Intent.ACTION_MAIN);
    intent.addCategory(Intent.CATEGORY_LAUNCHER);
    intent.setFlags(Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED | Intent.FLAG_ACTIVITY_NEW_TASK);

    List<ResolveInfo> list = pkgMag.queryIntentActivities(intent, PackageManager.GET_ACTIVITIES);
    for (int i = 0; i < list.size(); i++)
    {
      ResolveInfo info = list.get(i);
      if (info.activityInfo.packageName.equals(packageName))
      {
        mainAct = info.activityInfo.name;
        break;
      }
    }
    if (TextUtils.isEmpty(mainAct))
    {
      return null;
    }
    intent.setComponent(new ComponentName(packageName, mainAct));
    return intent;
  }

  public static Context getPackageContext(Context context, String packageName)
  {
    Context pkgContext = null;
    if (context.getPackageName().equals(packageName))
    {
      pkgContext = context;
    }
    else
    {
      // 创建第三方应用的上下文环境
      try
      {
        pkgContext = context.createPackageContext(packageName, Context.CONTEXT_IGNORE_SECURITY | Context.CONTEXT_INCLUDE_CODE);
      } catch (PackageManager.NameNotFoundException e)
      {
        e.printStackTrace();
      }
    }
    return pkgContext;
  }

  public static boolean openPackage(Context context, String packageName)
  {
    Context pkgContext = getPackageContext(context, packageName);
    Intent intent = getAppOpenIntentByPackageName(context, packageName);
    if (pkgContext != null && intent != null)
    {
      pkgContext.startActivity(intent);
      return true;
    }
    return false;
  }

  public static boolean openPackageSlot(Context context, String packageName)
  {
    Context pkgContext = getPackageContext(context, packageName);
    Intent intent = getAppOpenIntentByPackageName(context, packageName);
    if (pkgContext != null && intent != null)
    {

      String strID = ShareUtils.getString(context, "userId", "");

      Log.d(TAG, "userID : " + strID.toString());
      Log.d(TAG, "platform : " + "torocus");

      intent.putExtra("userID", strID.toString());
      intent.putExtra("platform", "torocus");

      String getStr = intent.getStringExtra("userID");
      Log.d(TAG, "getStringExtra : " + getStr.toString());

      pkgContext.startActivity(intent);
      return true;
    }
    return false;
  }
}