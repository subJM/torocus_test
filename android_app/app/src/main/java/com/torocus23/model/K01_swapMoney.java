package com.torocus23.model;

import java.text.DecimalFormat;

public class K01_swapMoney
{
  String coinBalance;

  public String getCoinBalance()
  {

    DecimalFormat decimalFormat = new DecimalFormat("#,###");
    coinBalance = decimalFormat.format(Double.parseDouble(coinBalance.toString().replaceAll(",","")));

    return coinBalance;
  }

  public void setCoinBalance(String coinBalance)
  {
    this.coinBalance = coinBalance;
  }
}
