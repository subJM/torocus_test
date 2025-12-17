package com.torocus23.util;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;

import com.torocus23.base.MyApplication;

public class K01_Tools
{
  /**
   * 返回整数值的 字符串
   * @param tmp_coin "20.2" or "10"
   * @return
   */
  public static String int_money(String tmp_coin)
  {
    if (tmp_coin.lastIndexOf(".") == -1)
    {
      return tmp_coin;
    }
    else
    {
      String CoinValue = tmp_coin.substring(0, tmp_coin.lastIndexOf("."));
      return CoinValue;
    }
  }

  /**
   * 检查包是否存在
   *
   * @param packname
   * @return
   */
  public static boolean checkPackInfo(String packname)
  {
    PackageInfo packageInfo = null;
    try
    {
      packageInfo = MyApplication.getMyApplication().getPackageManager().getPackageInfo(packname, 0);
    } catch (PackageManager.NameNotFoundException e)
    {
      e.printStackTrace();
    }
    return packageInfo != null;
  }

}
