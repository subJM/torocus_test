package com.brsx.torocus.common.util;

import com.blockchain.tools.eth.contract.template.ERC20Contract;
import com.blockchain.tools.eth.contract.util.model.SendModel;
import com.blockchain.tools.eth.contract.util.model.SendResultModel;
import com.blockchain.tools.eth.helper.EthHelper;
import com.brsx.torocus.common.constant.BitCoinConstant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.http.HttpService;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;

/**
 * BSC提现工具类
 */
public class BscUPayUtils {

    private Logger logger = LoggerFactory.getLogger(BscUPayUtils.class);

    /**
     * 处理金额问题
     * @param price
     * @return
     */
    public static BigDecimal toPrice(BigInteger price){
        //除18位小数
        return new BigDecimal(price).divide(new BigDecimal(Math.pow(10,18))).setScale(6, RoundingMode.HALF_UP);
    }

    /**
     * 发送金额处理
     * @param price
     * @return
     */
    public static BigDecimal sendPrice(BigInteger price){
        //除18位小数
        return new BigDecimal(price).multiply(new BigDecimal(Math.pow(10,18))).setScale(6, RoundingMode.HALF_UP);
    }

    /**
     * 获取中心账户的手续费是否足够
     * @return
     */
    public static BigInteger coreAddressBalance(){
        try{
            Web3j web3j = Web3j.build(new HttpService(BitCoinConstant.RPC)); // 链的RPC地址
            EthHelper ethHelper = EthHelper.builder(web3j);
            BigInteger balance = ethHelper.balanceOf(BitCoinConstant.coreAddress);
            return balance;
        }catch (Exception e){
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 获取区块链上的余额
     * @param address
     * @return
     */
    public static BigInteger balance(String address){
        try{
            Web3j web3j = Web3j.build(new HttpService(BitCoinConstant.RPC)); // 链的RPC地址
            ERC20Contract erc20Contract = ERC20Contract.builder(web3j, BitCoinConstant.contractAddress);
            // 查询余额
            BigInteger balance = erc20Contract.balanceOf(address);
            return balance;
        }catch (Exception e){
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 发起转账----从中心账户直接转入到账方
     * @param toAddress
     * @param amount
     * @return
     */
    public static String transferFrom(String toAddress, BigInteger amount){
        try {
            Web3j web3j = Web3j.build(new HttpService(BitCoinConstant.RPC)); // 链的RPC地址
            ERC20Contract erc20Contract = ERC20Contract.builder(web3j, BitCoinConstant.contractAddress);
            // 调用转账
            SendResultModel sendResultModel = erc20Contract.transfer(
//                    fromAddress, // 转账付款人
                    toAddress, // 转账接收人
                    sendPrice(amount).toBigInteger(), // 转账金额
                    SendModel.builder()
                            .setSenderAddress(BitCoinConstant.coreAddress) // 调用者的地址
                            .setPrivateKey(BitCoinConstant.corePrivateKey)//
//                            .setValue(new BigInteger("1000000000000000")) // 主链币数量，如果想用默认值 可以直接传null，或者不传这个参数
//                            .setGasPrice(new BigInteger("10000")) // gasPrice，如果想用默认值 可以直接传null，或者不传这个参数
                            .setGasLimit(new BigInteger("800000")) // gasLimit，如果想用默认值 可以直接传null，或者不传这个参数
            );
            return sendResultModel.getEthSendTransaction().getTransactionHash(); // 发送交易后的结果
//			sendResultModel.getEthGetTransactionReceipt(); // 交易成功上链后的结果
        }catch (Exception e){
            e.printStackTrace();
        }
        return null;
    }

    public static void main(String[] args) {
//        System.out.println(toPrice(new BigInteger("1000000000")));
        BigDecimal balance = toPrice(BscUPayUtils.coreAddressBalance());
        System.out.println(balance);
        System.out.println(balance.compareTo(new BigDecimal(0.05)) < 0);
    }
}
