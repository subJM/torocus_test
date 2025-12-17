package com.brsx.torocus.common.util.api;

public class TransactionResult{
  public String txId;
  public Boolean state;
  
  public TransactionResult(String txId,Boolean state){
    this.txId = txId;
    this.state = state;
  }
  
  public String toString(){
    return String.format("{txId:%s,state:%b}",txId,state);
  }
}