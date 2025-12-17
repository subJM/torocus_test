package com.brsx.torocus.common.util;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.common.util.api.*;
import com.brsx.torocus.common.util.usdt.Address;
import com.brsx.torocus.common.util.usdt.NodeClient;
import org.apache.commons.lang3.StringUtils;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;

public class TronApi{
  private NodeClient fullNode;
  private NodeClient solidityNode;
  private NodeClient eventNode;
  public static String tronUrl ="https://api.trongrid.io";

  public TronApi(String fullNodeUrl,String solidityNodeUrl,String eventNodeUrl){
    fullNode = new NodeClient(fullNodeUrl);
    solidityNode = new NodeClient(solidityNodeUrl);
    eventNode = new NodeClient(eventNodeUrl);
  }

  public TronApi(NodeClient fullNode, NodeClient solidityNode, NodeClient eventNode){
    this.fullNode = fullNode;
    this.solidityNode = solidityNode;
    this.eventNode = eventNode;
  }

  public TronApi(String url){
    this(url,url,url);
  }

  public TronApi(NodeClient client){
    this(client, client, client);
  }

  public static TronApi mainNet(String apikey){
    NodeClient client = NodeClient.mainNet(apikey);
    return new TronApi(client);
  }

  public static TronApi testNet(){
    NodeClient client = NodeClient.testNet();
    return new TronApi(client);
  }

  /**
   * 创建一笔转账 TRX 的 Transaction.
   * @param to 转账转入地址, Base58check 格式或 HEX 格式
   * @param amount 转账金额, 单位为 SUN
   * @param owner 转账转出地址, Base58check 格式或 HEX 格式
   * @return
   * @throws Exception
   */
  public TransferTransaction createTransaction(String to, long amount, String owner) throws Exception{
    CreateTransactionRequest req = new CreateTransactionRequest(
            Address.decode(to), amount,Address.decode(owner));
    return fullNode.post(TransferTransaction.class,"wallet/createtransaction",req);
  }

  /**
   * 链上余额查询
   * @param address
   * @return
   * @throws Exception
   */
  public Account getAccount(String address) throws Exception{
    AccountRequest req = new AccountRequest(Address.decode(address));
    return fullNode.post(Account.class,"wallet/getaccount",req);
  }

  /**
   * 广播签名后的交易
   * @param tx 交易 ID, 即交易哈希, HEX 格式
   * @return
   * @throws Exception
   */
  public boolean broadcastTransaction(Object tx) throws Exception{
    ApiResult ret = fullNode.post(ApiResult.class,"wallet/broadcasttransaction",tx);
    return ret.result;
  }

  /**
   * 调用合约的常量函数, 需要函数类型为 view 或 pure
   * @param contractAddress
   * @param functionSelector
   * @param parameter
   * @param ownerAddress
   * @return
   * @throws Exception
   */
  public TriggerContractResponse triggerConstantContract(String contractAddress,String functionSelector,String parameter,String ownerAddress) throws Exception{
    TriggerContractRequest req = new TriggerContractRequest(
            Address.decode(contractAddress),functionSelector,parameter,Address.decode(ownerAddress));
    return fullNode.post(TriggerContractResponse.class,"wallet/triggerconstantcontract",req);
  }

  /**
   * 调用智能合约，返回 TransactionExtention, 需要签名后广播.
   * @param contractAddress 发起合约调用的账户地址, Base58check 格式或 HEX 格式
   * @param functionSelector 所调用的函数
   * @param parameter parameter的编码需要根据合约的ABI规则进行，规则比较复杂， 用户可以利用ethers库进行编码，具体可以参考指南中智能合约篇参数编码和解码文档。
   * @param ownerAddress  发起合约调用的账户地址
   * fee_limit 最大消耗的 TRX 数量, 以 SUN 为单位
   * call_value 本次调用往合约转账的 TRX 数量, 以 SUN 为单位
   * @return
   * @throws Exception
   */
  public TriggerContractResponse triggerSmartContract(String contractAddress, String functionSelector, String parameter, String ownerAddress) throws Exception{
    TriggerContractRequest req = new TriggerContractRequest(
            Address.decode(contractAddress),functionSelector,parameter,Address.decode(ownerAddress));
    return fullNode.post(TriggerContractResponse.class,"wallet/triggersmartcontract",req);
  }

  /**
   * 查询最新区块交易详情 ---不常用
   * @param contractAddress
   * @param since
   * @return
   * @throws Exception
   */
  public ContractEvent[] getContractEvents(String contractAddress,long since) throws Exception{
    String api = String.format("event/contract/%s",contractAddress);
    Map params = new HashMap<String,String>();
    params.put("since",Long.toString(since));
    params.put("sort","block_timestamp");
    params.put("size","200");
    return eventNode.get(ContractEvent[].class,api,params);
  }

  /**
   * 获取特定区块的所有交易 Info 信息
   * @param num  区块高度
   * @return
   */
  private ApiResult getTransactionInfoByBlockNum(BigInteger num) throws Exception {
    String url = "/wallet/gettransactioninfobyblocknum";
    Map<String, Object> map = new HashMap<>();
    map.put("num", num);
    ApiResult ret = fullNode.post(ApiResult.class,"wallet/gettransactioninfobyblocknum",map);
    return ret;
  }

  /**
   * 查询最新区块
   *
   * @return
   */
  public BigInteger getNowBlock() throws Exception {
    Map<String,Object> map = new HashMap();
    JSONObject jsonObject1 =fullNode.post("walletsolidity/getnowblock",map);
    return jsonObject1.getJSONObject("block_header").getJSONObject("raw_data").getBigInteger("number");
  }

  /**
   * 根据区块高度查交易内容
   * @return
   * @throws Exception
   */
  public TransactionResponse getBlockByNum(BigInteger num) throws Exception{
    Map<String,Object> map = new HashMap();
    map.put("num",num);
    TransactionResponse str =fullNode.post(TransactionResponse.class,"walletsolidity/getblockbynum",map);
    return str;
  }

  /**
   * 返回交易状态
   */
  public boolean transactionStatus(String hash) throws Exception {
    JSONObject parseObject = getTransactionById(hash);
    if (StringUtils.isEmpty(parseObject.toJSONString())) {
      return false;
    }
    String contractRet = parseObject.getJSONArray("ret").getJSONObject(0).getString("contractRet");
    return "SUCCESS".equals(contractRet);
  }

  /**
   * 通过HASH获取交易信息
   *
   * @param hash
   * @return
   */
  public JSONObject getTransactionById(String hash) throws Exception {
    String url = tronUrl + "/walletsolidity/gettransactionbyid";
    Map<String, Object> map = new HashMap<>();
    map.put("value", hash);
    JSONObject response = fullNode.post("walletsolidity/gettransactionbyid",map);
    return response;
  }

  /**
   * 查询最新的若干个区块
   * @param num 查询区块的个数
   * @return
   */
  public JSONObject getblockbylatestnum(Integer num) throws Exception {
    String url = "/walletsolidity/getblockbylatestnum";
    Map<String, Object> map = new HashMap<>();
    map.put("num", num);
    JSONObject response = fullNode.post(url,map);
    return response;
  }

}