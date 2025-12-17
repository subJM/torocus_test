package com.torocus23.model;

public class K01_swapLogs
{
  //   "Id": 1  ,
  //     "userId": 1  , //用户ID
  //     "gameSn": "2022033117138888" , //游戏SN
  //     "gmtType": "IN",  //游戏币转Torocus游戏资产，Torocus游戏资产转游戏币(IN,OUT)
  //     "coinBalance 改了": 8881  , //兑换后Torocus游戏资产余额
  //     "coinAmount": 1  , //变动的Torocus游戏资产
  //     "gameAmount": 100,   //变动的游戏币
  //     "coinForward": 100,   //变动前的Torocus游戏币
  //     "createtime":  "2022-5-13 15:48:06" //兑换时间

  int id;
  int userId;
  String gameSn;
  String gmtType;
  float coinForward;
  float coinBalance;
  float coinAmount;
  float gameAmount;
  String createtime;
  String logNumber;

  public int getId()
  {
    return id;
  }

  public void setId(int id)
  {
    this.id = id;
  }

  public int getUserId()
  {
    return userId;
  }

  public void setUserId(int userId)
  {
    this.userId = userId;
  }

  public String getGameSn()
  {
    return gameSn;
  }

  public void setGameSn(String gameSn)
  {
    this.gameSn = gameSn;
  }

  public String getGmtType()
  {
    return gmtType;
  }

  public void setGmtType(String gmtType)
  {
    this.gmtType = gmtType;
  }

  public float getCoinForward()
  {
    return coinForward;
  }

  public void setCoinForward(float coinForward)
  {
    this.coinForward = coinForward;
  }

  public float getCoinBalance()
  {
    return coinBalance;
  }

  public void setCoinBalance(float coinBalance)
  {
    this.coinBalance = coinBalance;
  }

  public float getCoinAmount()
  {
    return coinAmount;
  }

  public void setCoinAmount(float coinAmount)
  {
    this.coinAmount = coinAmount;
  }

  public float getGameAmount()
  {
    return gameAmount;
  }

  public void setGameAmount(float gameAmount)
  {
    this.gameAmount = gameAmount;
  }

  public String getCreatetime()
  {
    return createtime;
  }

  public void setCreatetime(String createtime)
  {
    this.createtime = createtime;
  }

  public String getLogNumber()
  {
    return logNumber;
  }

  public void setLogNumber(String logNumber)
  {
    this.logNumber = logNumber;
  }
}
