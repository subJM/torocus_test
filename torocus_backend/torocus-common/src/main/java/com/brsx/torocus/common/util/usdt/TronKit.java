package com.brsx.torocus.common.util.usdt;

import com.brsx.torocus.common.util.api.Account;
import com.brsx.torocus.common.util.api.TransactionResult;
import com.brsx.torocus.common.util.api.TransferTransaction;

public class TronKit{
  protected TronApi api;
  protected Credential credential;
  protected String defaultAddress;

  public TronKit(TronApi api,Credential credential){
    this.api = api;
    this.credential = credential;
    this.defaultAddress = credential.getAddress().base58;
  }
  
  public String getDefaultAddress(){
    return this.defaultAddress;
  }
  
  public TransactionResult sendTrx(String to, long amount) throws Exception{
    TransferTransaction tx = api.createTransaction(to,amount,defaultAddress);
    String signature = credential.sign(tx.txId);
    tx.signature = new String[]{signature};
    boolean state = api.broadcastTransaction(tx);
    return new TransactionResult(tx.txId,state);
  }
  
  public long getTrxBalance(String address) throws Exception{
    Account account = api.getAccount(address);
    return account.balance;
  }
  
  public Trc20 trc20(String contractAddress){
    return new Trc20(api,credential,contractAddress);
  }

}