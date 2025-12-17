package com.brsx.torocus.common.util.api;

import com.google.gson.annotations.SerializedName;

/**
 * @Author: harry
 * @Date: 2021/10/10 19:47
 * @Description:
 */
public class TransactionResponse {

  @SerializedName("blockID")
  public String blockID;

//  @SerializedName("block_header")
//  public BlockHeader blockHeader;

  @SerializedName("transactions")
  public Transactions[] transactions;


}
