package com.torocus23.model;

public class K01_changeLog
{
  public int logNumber;
  public String logType;
  public int coin;
  public int gameMoney;
  public int beforeMoney;
  public int afterMoney;

  public int getLogNumber() {
    return logNumber;
  }

  public void setLogNumber(int logNumber) {
    this.logNumber = logNumber;
  }

  public String getLogType() {
    return logType;
  }

  public void setLogType(String logType) {
    this.logType = logType;
  }

  public int getCoin() {
    return coin;
  }

  public void setCoin(int coin) {
    this.coin = coin;
  }

  public int getGameMoney() {
    return gameMoney;
  }

  public void setGameMoney(int gameMoney) {
    this.gameMoney = gameMoney;
  }

  public int getBeforeMoney() {
    return beforeMoney;
  }

  public void setBeforeMoney(int beforeMoney) {
    this.beforeMoney = beforeMoney;
  }

  public int getAfterMoney() {
    return afterMoney;
  }

  public void setAfterMoney(int afterMoney) {
    this.afterMoney = afterMoney;
  }
}
