package com.brsx.torocus.common.util.api;

import com.google.gson.annotations.SerializedName;

public class ApiResult{
  @SerializedName("result") 
  public Boolean result;

  @SerializedName("txid")
  public String txid;
}