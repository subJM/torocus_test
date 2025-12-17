package com.torocus23.model;

public class K01_gameLog
{
//      "gamePayout": 0,
//      "beforeMoney": 0,
//      "afterMoney": 0,
//      "created": "2022-06-15 10:37:46"
//    },

  private int logNumber;
  private String gameName;
  private String gameType;
  private int gameBet;
  private int gamePayout;
  private int beforeMoney;
  private int afterMoney;
  private String created;

  public int getLogNumber()
  {
    return logNumber;
  }

  public void setLogNumber(int logNumber)
  {
    this.logNumber = logNumber;
  }

  public String getGameName()
  {
    return gameName;
  }

  public void setGameName(String gameName)
  {
    this.gameName = gameName;
  }

  public String getGameType()
  {
    return gameType;
  }

  public void setGameType(String gameType)
  {
    this.gameType = gameType;
  }

  public int getGameBet()
  {
    return gameBet;
  }

  public void setGameBet(int gameBet)
  {
    this.gameBet = gameBet;
  }

  public int getGamePayout()
  {
    return gamePayout;
  }

  public void setGamePayout(int gamePayout)
  {
    this.gamePayout = gamePayout;
  }

  public int getBeforeMoney()
  {
    return beforeMoney;
  }

  public void setBeforeMoney(int beforeMoney)
  {
    this.beforeMoney = beforeMoney;
  }

  public int getAfterMoney()
  {
    return afterMoney;
  }

  public void setAfterMoney(int afterMoney)
  {
    this.afterMoney = afterMoney;
  }

  public String getCreated()
  {
    return created;
  }

  public void setCreated(String created)
  {
    this.created = created;
  }
}
