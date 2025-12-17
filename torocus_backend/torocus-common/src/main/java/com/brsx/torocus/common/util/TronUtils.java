package com.brsx.torocus.common.util;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.primitives.Bytes;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.web3j.abi.FunctionEncoder;
import org.web3j.abi.datatypes.Address;
import org.web3j.abi.datatypes.Type;
import org.web3j.crypto.Hash;
import org.web3j.utils.Numeric;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class TronUtils {
	static int ADDRESS_SIZE = 21;
	private static byte addressPreFixByte = (byte) 0x41; // 41 + address (byte) 0xa0; //a0 + address

	public static String toHexAddress(String tAddress) throws Exception {
		return ByteArray.toHexString(decodeFromBase58Check(tAddress));
	}

	public static String toHexAddressEncode(String hex){
		byte[] input = Numeric.hexStringToByteArray(hex);
		byte[] hash0 = Hash.sha256(input);
		byte[] hash1 = Hash.sha256(hash0);
		byte[] checksum = Arrays.copyOfRange(hash1,0,4);
		byte[] output = Bytes.concat(input,checksum);
		return Base58.encode(output);
	}


	private static byte[] decodeFromBase58Check(String addressBase58) throws Exception {
		if (StringUtils.isEmpty(addressBase58)) {
			return null;
		}
		byte[] address = decode58Check(addressBase58);
		if (!addressValid(address)) {
			return null;
		}
		return address;
	}

	private static byte[] decode58Check(String input) throws Exception {
		byte[] decodeCheck = Base58.decode(input);
		if (decodeCheck.length <= 4) {
			return null;
		}
		byte[] decodeData = new byte[decodeCheck.length - 4];
		System.arraycopy(decodeCheck, 0, decodeData, 0, decodeData.length);
		byte[] hash0 = Sha256Hash.hash(true, decodeData);
		byte[] hash1 = Sha256Hash.hash(true, hash0);
		if (hash1[0] == decodeCheck[decodeData.length] && hash1[1] == decodeCheck[decodeData.length + 1]
				&& hash1[2] == decodeCheck[decodeData.length + 2] && hash1[3] == decodeCheck[decodeData.length + 3]) {
			return decodeData;
		}
		return null;
	}

	private static boolean addressValid(byte[] address) {
		if (ArrayUtils.isEmpty(address)) {
			return false;
		}
		if (address.length != ADDRESS_SIZE) {
			return false;
		}
		byte preFixbyte = address[0];
		return preFixbyte == getAddressPreFixByte();
		// Other rule;
	}

	private static byte getAddressPreFixByte() {
		return addressPreFixByte;
	}

	public static String TRX_PRC = "https://api.trongrid.io";
	public static BigDecimal balanceOf(String address) throws Exception {
		String contract = "TNmtt9SBLsHmzAUvdwsbnH2aK4Gbnocagy";
		String url = TRX_PRC +"/wallet/triggerconstantcontract";
		JSONObject param = new JSONObject();
		param.put("owner_address", TronUtils.toHexAddress(address));
		param.put("contract_address", TronUtils.toHexAddress(contract));
		param.put("function_selector", "balanceOf(address)");
		List<Type> inputParameters = new ArrayList<>();
		inputParameters.add(new Address(TronUtils.toHexAddress(address).substring(2)));
		param.put("parameter", FunctionEncoder.encodeConstructor(inputParameters));
		String result = HttpClientUtils.postJson(url, param.toJSONString());
		if (StringUtils.isNotEmpty(result)) {
			JSONObject obj = JSONObject.parseObject(result);
			JSONArray results = obj.getJSONArray("constant_result");
			if (results != null && results.size() > 0) {
				BigInteger amount = new BigInteger(results.getString(0), 16);
				System.out.println(amount);
				return new BigDecimal(amount).divide(new BigDecimal(18), 6, RoundingMode.FLOOR);
			}
		}
		return BigDecimal.ZERO;
	}

	public static void main(String[] args) throws Exception {
		System.out.println(balanceOf("TEKG31gYD7SB55L7A29epX8d43pHCojNVX"));
	}
	public static void main1(String args[]) throws Exception {
		String address = "private key: 1e4230cfaf3378ded33c3c22dbb44f5d89ec3244350e800ecdd110e82e84d07bnpublic key: c6afa638385edebc6eba414fcb945b50b8d5b3204ca83ce29a0caf66afb8363c54d210db94d49b046acc1484686b7113508856e5f2e988eeb5f4312b125a6e21naddress: TQRPA8Thjq5BcNeuuX5KY3GMChgv2PjxgSn";
//		Credential c = Credential.create();                    //创建新账号
//		System.out.println(c.getPrivateKey());     //显示私钥
//		System.out.println(c.getPublicKey());       //显示公钥
//		System.out.println(c.getAddress());            //显示地址
		TronKit kit = new TronKit(
				TronApi.testNet(),                                       //接入主链
				Credential.fromPrivateKey("5955ea237713e2e7161937e8233c7777c7d37de4fc3f1d26174f70fe5ebd3ae")              //使用指定私钥
		);

		String to = "TJQwG3eMRk1paSAJzEnNTLjk2i8YNu2wXv";                 //转账目标地址
		BigInteger value = new BigInteger("1315300");                     //转账Trc20代币数量
		String contractAddress = "TR7NHqjeKQxGTCi8q8ZY4pL8otSzgjLj6t";    //USDT-TRC20代币合约的部署地址
		Trc20 usdt = kit.trc20(contractAddress);                          //创建Trc20代币合约实例
		TransactionUsdtResult ret = usdt.transfer(to,value);                  //转账Trc20代币
		System.out.printf("tx id: %s\n",ret.txId);                        //显示转账交易ID
		System.out.printf("tx state: %b\n",ret.result);                    //显示转账交易结果
//		String addr = "TDN3QY85Jft3RwgyatjRNmrwRmwkn8qwqx";            //要查询的Tron地址

//		long balance = kit.getTrxBalance(addr);                        //查询Trx余额，单位：SUN
//		System.out.printf("balance: %d\n",balance);                    //显示余额

//		Trc20 usdt = kit.trc20("TR7NHqjeKQxGTCi8q8ZY4pL8otSzgjLj6t");        //创建USDT-TRC20代币合约实例
//		BigInteger balance = usdt.balanceOf("TDN3QY85Jft3RwgyatjRNmrwRmwkn8qwqx");  //查询Trc20代币余额
//		System.out.printf("balance: %d\n",balance);

//		TronApi api = TronApi.testNet();                 //与上面等效
//		Account account = api.getAccount("TDN3QY85Jft3RwgyatjRNmrwRmwkn8qwqx");  //查询账户信息
//		System.out.printf("balance: %d",account.balance/1000000);             //显示账户余额
//		System.out.println(toHexAddress("TKehgMqWNnANCdL5zq8fcLXXUFvXgR38fu"));
//		System.out.println(toHexAddress("TKehgMqWNnANCdL5zq8fcLXXUFvXgR38fu").equals("416a314b1dbcd1527b97ebe7353d479cc2c4dab7d5"));
//		414c488a9061587ecf9bdd654c1ba1123371e7f732
	}

}
