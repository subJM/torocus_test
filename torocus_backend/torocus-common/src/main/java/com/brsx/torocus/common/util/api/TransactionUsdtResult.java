package com.brsx.torocus.common.util.api;

public class TransactionUsdtResult {
  public String txId;
  public Boolean result;

  public TransactionUsdtResult(String txId, Boolean result) {
    this.txId = txId;
    this.result = result;
  }
  
  public String toString() {
    return String.format("{txId:%s,result:%b}", txId, result);
  }
}