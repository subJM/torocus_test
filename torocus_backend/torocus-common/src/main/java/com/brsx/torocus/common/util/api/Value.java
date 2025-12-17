package com.brsx.torocus.common.util.api;

import com.google.gson.annotations.SerializedName;

import java.math.BigInteger;

/**
 * @Author: harry
 * @Date: 2021/10/10 20:58
 * @Description:
 */
public class Value {
  @SerializedName("amount") public BigInteger amount;
  @SerializedName("data") public String data;
  @SerializedName("owner_address") public String ownerAddress;
  @SerializedName("to_address") public String toAddress;
  @SerializedName("contract_address") public String contractAddress;
}
