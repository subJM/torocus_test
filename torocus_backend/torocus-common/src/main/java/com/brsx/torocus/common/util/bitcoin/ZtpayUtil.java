package com.brsx.torocus.common.util.bitcoin;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.common.cache.SysConfigCache;
import com.brsx.torocus.common.constant.BitCoinConstant;
import com.brsx.torocus.common.enums.SysConfigEnum;
import com.brsx.torocus.common.util.bitcoin.tool.HttpReques;
import com.brsx.torocus.common.util.bitcoin.tool.MD5Util;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;


public class ZtpayUtil {


    public static String Appid = "ztpaybuxht5t5qgmdv";
    public static String AppSecret = "2pyBizOoIPua9VZk5YOeY0vAi5rc91NZ";
    public static String Url = "https://sapi.ztpay.org/api/v2";
    public static Logger logger = LoggerFactory.getLogger(ZtpayUtil.class);

    public static void main(String[] args) {

        //创建地址
        //String address=get_address(BitCoinConstant.BIT_TOROCUSERC20);
        //System.out.println(address);
        //查询余额
        //String balance=get_balance("ETH","0xb649ff60bef19778cccb85d10932b0d571ea24d7");
        //System.out.println(balance);

        //推荐
        //动态获取eth和usdt_erc20的矿工费
        //提高转账效率快速到账
        //String get_eth_gasprice=get_eth_gasprice();
        //System.out.println(get_eth_gasprice);


        //转账
        //String data=transfer("USDT_OMNI","13Ckst3JP2jUAukXnd35SWGXf3Qk1zNpZs","1E6Ba7zJZxUoTU78FHJSnypSNZu7yT4npq","0.01");
        //System.out.println(data);

        //获取行情
        String market=market();
        System.out.println(market);

        //效验地址
        //String check_address=check_address("USDT_OMNI","1E6Ba7zJZxUoTU78FHJSnypSNZu7yT4npq");
        //System.out.println(check_address);

        //交易日志
        //String transaction_logs=transaction_logs("USDT_OMNI","13Ckst3JP2jUAukXnd35SWGXf3Qk1zNpZs","1E6Ba7zJZxUoTU78FHJSnypSNZu7yT4npq");
        //System.out.println(transaction_logs);


        //交易详情
        //String transaction_detail=transaction_detail("USDT_OMNI","cc3057b0d2a4b5a300616f00ff7d4c198e497aec8e17690e94fb786cf24dc35b","0");
        //System.out.println(transaction_detail);

        //获取eos余额
        //String eos_get_balance=eos_get_balance("eos","huobideposit");
        //System.out.println(eos_get_balance);

        //获取eos账户信息
        //String eos_account_name=eos_get_account("eos","huobideposit");
        //System.out.println(eos_account_name);


    	// JSONObject object = new JSONObject();
    	// object.put("appid", "ztpaybuxht5t5qgmdv");
    	// object.put("hash", "0x56a88b24366250fb49d2765ae199fb677894ac8c40ef320a98a8a6fde1aba805");
    	// object.put("from", "0xf97eeb2389f975df13920e1c8093a0f5389d3d1b");
    	// object.put("to", "0x1fc92319d3b65a9d999c23f72a64dcf717f94b5e");
    	// object.put("memo", null);
    	// object.put("amount", "1400000.00");
    	// object.put("fee_amount", "0.00481767");
    	// object.put("add_time", "2021-03-11 10:10:03");
    	// object.put("type", "1");
    	// object.put("state", "1");
    	// object.put("data", "");
    	
    	// System.out.println(generateSignature(jsonObjToMap(object), AppSecret));

    }

    public static Map<String, String> jsonObjToMap(JSONObject obj){
    	Set<String> kSet = obj.keySet();
    	Map<String, String> map = new HashMap<String,String>(obj.size());
    	for (String key : kSet) {
    		if (obj.get(key) != null) {
    			map.put(key, obj.getString(key));
			}
			
		}
    	
    	return map;
    }


    //数组签名
    public static String generateSignature(final Map<String, String> data, String key){
        Set<String> keySet = data.keySet();
        String[] keyArray = keySet.toArray(new String[keySet.size()]);
        Arrays.sort(keyArray);
        StringBuilder sb = new StringBuilder();
        for (String k : keyArray) {
            if(k=="sign" || data.get(k).trim()=="0"){
                continue;
            }
            if(data.get(k).trim().length() > 0) // 参数值为空，则不参与签名
                sb.append(k).append("=").append(data.get(k).trim()).append("&");
        }
        sb.append("key=").append(key);
        return MD5Util.encrypt(sb.toString()).toUpperCase();
        //return sb.toString();
    }
    //创建地址
    public static String get_address(String name){
        Map<String, String> mapParams = new HashMap<String, String>();
        mapParams.put("appid", Appid);
        mapParams.put("method", "get_address");
        mapParams.put("name", name);
        String sign=generateSignature(mapParams,AppSecret);
        mapParams.put("sign", sign);
        String data= HttpReques.sendPost(Url,mapParams);
        logger.info(">>>>>>>>ZtpayUtil get_address>>>>>:" + data);
        return data;
    }
    //查询余额
    public static String get_balance(String name,String address){
        Map<String, String> mapParams = new HashMap<String, String>();
        mapParams.put("appid", Appid);
        mapParams.put("method", "get_balance");
        mapParams.put("name", name);
        mapParams.put("address", address);
        String sign=generateSignature(mapParams,AppSecret);
        mapParams.put("sign", sign);
        String data= HttpReques.sendPost(Url,mapParams);
        logger.info(">>>>>>>>ZtpayUtil get_balance>>>>>:" + data);
        return data;
    }
    //推荐
    //动态获取eth和usdt_erc20的矿工费
    //提高转账效率快速到账
    public static String get_eth_gasprice() {
        Map<String, String> mapParams = new HashMap<String, String>();
        mapParams.put("appid", Appid);
        mapParams.put("method", "get_eth_gasprice");
        String sign=generateSignature(mapParams,AppSecret);
        mapParams.put("sign", sign);
        String data= HttpReques.sendPost(Url,mapParams);
        logger.info(">>>>>>>>ZtpayUtil get_eth_gasprice>>>>>:" + data);
        return data;

    }

    //转账
    public static String transfer(String name,String from,String to,String amount){

        Map<String, String> mapParams = new HashMap<String, String>();
        mapParams.put("appid", Appid);
        mapParams.put("method", "transfer");
        mapParams.put("name", name);
        mapParams.put("from", from);
        mapParams.put("to", to);
        mapParams.put("amount", amount);
        //mapParams.put("gas", 70000);//eth建议30000和erc20建议70000设置矿工费专用
        //mapParams.put("gasprice", 40);//eth和erc20设置矿工费专用 可以用get_eth_gasprice方法动态获取
        //mapParams.put("change_address", change_address);//btc币种打开此参数，找零地址
        //mapParams.put("fee_address", fee_address);//usdt_omni币种打开此参数,转账时可以指定手续费地址
        //mapParams.put("fee_amount", fee_amount);//指定矿工费数量.此字段仅支持：BTC ，USDT_omni，VDS，XRP，BCH，LTC
        //mapParams.put("memo", memo);//EOS和XRP币种打开此参数专用 转账备注标签
        String sign=generateSignature(mapParams,AppSecret);
        mapParams.put("sign", sign);
        String data= HttpReques.sendPost(Url,mapParams);
        logger.info(">>>>>>>>ZtpayUtil transfer>>>>>:" + data);
        return data;

    }
    
    //归集转账
    public static String transferWhenGJ(String name,String from,String to,String amount){

        Map<String, String> mapParams = new HashMap<String, String>();
        mapParams.put("appid", Appid);
        mapParams.put("method", "transfer");
        mapParams.put("name", name);
        mapParams.put("from", from);
        mapParams.put("to", to);
        mapParams.put("amount", amount);
        //mapParams.put("gas", 70000);//eth建议30000和erc20建议70000设置矿工费专用
        //mapParams.put("gasprice", 40);//eth和erc20设置矿工费专用 可以用get_eth_gasprice方法动态获取
        //mapParams.put("change_address", change_address);//btc币种打开此参数，找零地址
        //mapParams.put("fee_address", fee_address);//usdt_omni币种打开此参数,转账时可以指定手续费地址
        //mapParams.put("fee_amount", fee_amount);//指定矿工费数量.此字段仅支持：BTC ，USDT_omni，VDS，XRP，BCH，LTC
        //mapParams.put("memo", memo);//EOS和XRP币种打开此参数专用 转账备注标签
        
    	if (BitCoinConstant.BIT_TOROCUS_ERC20.equals(name)
    	   ||"USDT_ERC20".equals(name)
    	   ||"ETH".equals(name)) {
    		//获取以太坊Gas价格
        	String gasResult = ZtpayUtil.get_eth_gasprice();
        	JSONObject gasObj = JSONObject.parseObject(gasResult);
        	/**
        	 *  afeLow 表示打包速度较慢；
    			standard 表示打包速度正常；
    			fast 表示打包速度较快；
    			fastest 很快能被打包；(建议)
        	 */
        	String gasPrice = gasObj.getJSONObject("data").getString("fastest");
        	String gas = "30000";
        	if (BitCoinConstant.BIT_TOROCUS_TRC20.equals(name)||
        			"USDT_ERC20".equals(name) || "USDT_TRC20".equals(name)) {
        		gas = SysConfigCache.getVal(SysConfigEnum.BIT_GAS_ERC20.code()).toString();
        	}else {
        		gas = SysConfigCache.getVal(SysConfigEnum.BIT_GAS_ETH.code()).toString();
			}
        	mapParams.put("gasPrice", gasPrice);
        	mapParams.put("gas", gas);
		}           
     
        
        String sign=generateSignature(mapParams,AppSecret);
        mapParams.put("sign", sign);
        String data= HttpReques.sendPost(Url,mapParams);
        logger.info(">>>>>>>>ZtpayUtil transferWhenGJ>>>>>:" + data);
        return data;

    }
    
    
    //获取行情
    public static String market(){
        Map<String, String> mapParams = new HashMap<String, String>();
        mapParams.put("appid", Appid);
        mapParams.put("method", "market");
        String sign=generateSignature(mapParams,AppSecret);
        mapParams.put("sign", sign);
        String data= HttpReques.sendPost(Url,mapParams);
        logger.info(">>>>>>>>ZtpayUtil market>>>>>:" + data);
        return data;
    }
    //效验地址
    public static String check_address(String name,String address){
        Map<String, String> mapParams = new HashMap<String, String>();
        mapParams.put("appid", Appid);
        mapParams.put("method", "check_address");
        mapParams.put("name", name);
        mapParams.put("address", address);
        String sign=generateSignature(mapParams,AppSecret);
        mapParams.put("sign", sign);
        String data= HttpReques.sendPost(Url,mapParams);

        return data;
    }
    //交易日志
    public static String transaction_logs(String name,String from,String to){

        Map<String, String> mapParams = new HashMap<String, String>();
        mapParams.put("appid", Appid);
        mapParams.put("method", "transaction_logs");
        mapParams.put("name", name);
        mapParams.put("from", from);
        mapParams.put("to", to);
        //mapParams.put("transaction_page", "");//交易日志获取的页码，默认为1
        //mapParams.put("transaction_pagesize", "");//设置获取交易日志每页请求的数量，最大100条
        //mapParams.put("transaction_type", "");//0-全部 1-转入 2-转出
        String sign=generateSignature(mapParams,AppSecret);
        mapParams.put("sign", sign);
        String data= HttpReques.sendPost(Url,mapParams);

        return data;

    }
    //交易详情
    public static String transaction_detail(String name,String hash,String tr_native){

        Map<String, String> mapParams = new HashMap<String, String>();
        mapParams.put("appid", Appid);
        mapParams.put("method", "transaction_detail");
        mapParams.put("name", name);
        mapParams.put("hash", hash);//交易hash或者txid值
        mapParams.put("tr_native", tr_native);//0-原生 1-平台已过滤

        String sign=generateSignature(mapParams,AppSecret);
        mapParams.put("sign", sign);
        String data= HttpReques.sendPost(Url,mapParams);

        return data;

    }
    //获取eos余额
    public static String eos_get_balance(String name,String eos_account_name){
        Map<String, String> mapParams = new HashMap<String, String>();
        mapParams.put("appid", Appid);
        mapParams.put("method", "eos_get_balance");
        mapParams.put("name", name);
        mapParams.put("eos_account_name", eos_account_name);
        String sign=generateSignature(mapParams,AppSecret);
        mapParams.put("sign", sign);
        String data= HttpReques.sendPost(Url,mapParams);

        return data;
    }
    //获取eos账户信息
    public static String eos_get_account(String name,String eos_account_name){
        Map<String, String> mapParams = new HashMap<String, String>();
        mapParams.put("appid", Appid);
        mapParams.put("method", "eos_get_account");
        mapParams.put("name", name);
        mapParams.put("eos_account_name", eos_account_name);
        String sign=generateSignature(mapParams,AppSecret);
        mapParams.put("sign", sign);
        String data= HttpReques.sendPost(Url,mapParams);

        return data;
    }



}