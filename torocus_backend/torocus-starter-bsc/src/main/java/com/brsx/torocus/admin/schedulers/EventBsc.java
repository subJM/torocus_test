package com.brsx.torocus.admin.schedulers;


import com.brsx.torocus.common.util.RedisCache;
import com.brsx.torocus.service.IHotWalletService;
import com.brsx.torocus.service.IUserWalletService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.web3j.abi.TypeDecoder;
import org.web3j.abi.datatypes.Address;
import org.web3j.abi.datatypes.generated.Uint256;
import scanning.chain.model.TransactionModel;
import scanning.monitor.EthMonitorEvent;
import scanning.monitor.filter.EthMonitorFilter;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;

@Component
public class EventBsc implements EthMonitorEvent {

//    @Resource
//    private UserWalletBlockService userWalletBlockService;
    @Resource
    private IUserWalletService walletService;
    private static EventBsc eventBsc;

    @Resource
    private RedisCache redisCache;

    @Resource
    private IHotWalletService hotWalletService;

    private volatile String bscHotWalletAddress;

    @PostConstruct
    public void init() {
        eventBsc = this;
    }

    @Override
    public EthMonitorFilter ethMonitorFilter() {
        return EthMonitorFilter.builder()
//                .setFromAddress("0x131231249813d334C58f2757037F68E2963C4crc") // 筛选 fromAddress 发送的交易
                .setToAddress(BitCoinConstant.BSC_USDT_CONTRACT_ADDRESS); // 筛选 toAddress 或 合约地址 收到的交易
//                .setMinValue(BigInteger.valueOf(0)); // 筛选发送的主链币数量 >= minValue 的交易
//                .setMaxValue(BigInteger.valueOf(10)) // 筛选发送的主链币数量 <= maxValue 的交易
//                .setInputDataFilter( // 根据inputData筛选
//                        InputDataFilter.builder()
//                                .setFunctionCode(ERC20.TRANSFER.getFunctionCode()) // 函数签名（被调用的合约内的某方法）, 支持任意函数，这里的枚举只是一部分标准的合约函数
//                                .setTypeReferences( // 此方法的参数列表（仅类型）
//                                        new TypeReference<Address>(){},
//                                        new TypeReference<Uint256>(){}
//                                )
//                                .setValue("0x552115849813d334C58f2757037F68E2963C4c5e", null)// 筛选第几个参数 = 什么值
//                );
    }

    @Override
    public void call(TransactionModel transactionModel) {
//        log.info("----------------------------扫描BSCUSDTEvent 入金任务-------------------------------------");
        String inputDate = transactionModel.getEthTransactionModel().getTransactionObject().getInput();

        String to = inputDate.substring(10, 74);
        String value = inputDate.substring(74);

        try {
            Method refMethod = TypeDecoder.class.getDeclaredMethod("decode", String.class, int.class, Class.class);
            refMethod.setAccessible(true);

            Address address = (Address) refMethod.invoke(null, to, 0, Address.class);

            Uint256 amount = (Uint256) refMethod.invoke(null, value, 0, Uint256.class);

            String template = "BSCUSDTEvent 扫描到了, hash: {0}, 转账方地址:{1}, 接收方地址: {2}, 转账金额: {3}";
            String hash = transactionModel.getEthTransactionModel().getTransactionObject().getHash();
            String from = transactionModel.getEthTransactionModel().getTransactionObject().getFrom();
            String toAddress = address.toString();

            String hotWalletAddress = getBscHotWalletAddress();
            if (StringUtils.isNotBlank(hotWalletAddress) && !hotWalletAddress.equalsIgnoreCase(toAddress)) {
                return;
            }

            BigDecimal amountValue = toPrice(amount.getValue());
            BigInteger blockNumber = transactionModel.getEthTransactionModel().getTransactionObject().getBlockNumber();
//            log.info("EthMonitorEvent scanning, chainType: {}, beginBlockNumber: {}", "BSC", blockNumber);
            eventBsc.redisCache.setCacheObject(BitCoinConstant.USDT_BSC, blockNumber);
            template = template.replace("{0}", hash);
            template = template.replace("{1}", from);
            template = template.replace("{2}", toAddress);
            template = template.replace("{3}", amountValue + "");

            // 调用本地业务逻辑
//            eventBsc.userWalletBlockService.updateBscWallet(BitCoinConstant.USDT_BSC, hash, from, toAddress, amountValue, blockNumber);
            // 调用本地业务逻辑
            eventBsc.walletService.updateBscWallet(hash, from, toAddress, amountValue, blockNumber);

//            System.out.println(template);

        } catch (NoSuchMethodException e) {
            e.printStackTrace();
        } catch (InvocationTargetException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }

    }

    private String getBscHotWalletAddress() {
        if (eventBsc.hotWalletService == null) {
            return null;
        }
        if (StringUtils.isBlank(eventBsc.bscHotWalletAddress)) {
            synchronized (EventBsc.class) {
                if (StringUtils.isBlank(eventBsc.bscHotWalletAddress)) {
                    String addr = eventBsc.hotWalletService.getHotWalletAddress("USDT_BEP20");
                    if (StringUtils.isBlank(addr)) {
                        addr = eventBsc.hotWalletService.getHotWalletAddress("BNB");
                    }
                    eventBsc.bscHotWalletAddress = addr;
                }
            }
        }
        return eventBsc.bscHotWalletAddress;
    }

    /**
     * 处理金额问题
     * @param price
     * @return
     */
    public BigDecimal toPrice(BigInteger price){
        //除18位小数
        return new BigDecimal(price).divide(new BigDecimal(Math.pow(10,18))).setScale(6, RoundingMode.HALF_UP);
    }
}
