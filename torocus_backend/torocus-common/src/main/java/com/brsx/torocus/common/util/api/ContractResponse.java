package com.brsx.torocus.common.util.api;

import com.google.gson.annotations.SerializedName;

/**
 * @Author: harry
 * @Date: 2021/10/10 20:46
 * @Description:
 */
public class ContractResponse {
  @SerializedName("parameter") public Parameter parameter;
  @SerializedName("type") public String type;

  public class Parameter{
    @SerializedName("value") public Value value;
    @SerializedName("type_url") public String typeUrl;
  }

}
