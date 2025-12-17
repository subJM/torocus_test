package com.torocus23.model;

import java.text.DecimalFormat;

public class K01_UserInfo
{
  private String gameStatus;
  private String gameMoney;


  public String getGameStatus()
  {
    return gameStatus;
  }

  public void setGameStatus(String gameStatus)
  {
    this.gameStatus = gameStatus;
  }

  public String getGameMoney()
  {
    DecimalFormat decimalFormat = new DecimalFormat("#,###");
    gameMoney = decimalFormat.format(Double.parseDouble(gameMoney.toString().replaceAll(",","")));

    return gameMoney;
  }

  public void setGameMoney(String gameMoney)
  {
    this.gameMoney = gameMoney;
  }
}
