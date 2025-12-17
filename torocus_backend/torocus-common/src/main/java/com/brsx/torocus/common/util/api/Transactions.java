package com.brsx.torocus.common.util.api;

import com.google.gson.annotations.SerializedName;

public class Transactions {
  @SerializedName("ret") public Ret[] ret;
  @SerializedName("txID") public String txId;
  @SerializedName("raw_data") public RawData rawData;
  @SerializedName("raw_data_hex") public String rawDataHex;
  @SerializedName("signature") public String[] signature;

  public class Ret{
    @SerializedName("contractRet") public String contractRet;
  }

  public class RawData{
    @SerializedName("contract") public ContractResponse[] contract;
    @SerializedName("ref_block_bytes") public String refBlockBytes;
    @SerializedName("ref_block_hash") public String refBlockHash;
    @SerializedName("expiration") public long expiration;
    @SerializedName("timestamp") public long timestamp;
    @SerializedName("fee_limit") public long feeLimit;
  }

}