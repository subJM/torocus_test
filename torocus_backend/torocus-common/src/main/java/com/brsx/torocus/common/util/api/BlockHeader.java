package com.brsx.torocus.common.util.api;

import com.google.gson.annotations.SerializedName;

import java.math.BigInteger;

/**
 * @Author: harry
 * @Date: 2021/10/10 21:46
 * @Description:
 */
public class BlockHeader{
  @SerializedName("raw_data") public RawData rawData;
  @SerializedName("witness_signature") public RawData witnessSignature;

  public class RawData {
    @SerializedName("number") public BigInteger number;
    @SerializedName("txTrieRoot") public String txTrieRoot;
    @SerializedName("witness_address") public String witnessAddress;
    @SerializedName("parentHash") public String parentHash;
    @SerializedName("version") public Integer version;
  }
}



