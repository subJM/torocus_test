package com.brsx.torocus.admin.schedulers;

import com.brsx.torocus.common.util.RedisUtils;
import com.brsx.torocus.common.util.TronUtils;
import com.brsx.torocus.service.IHotWalletService;
import com.brsx.torocus.service.IUserWalletService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import scanning.chain.model.TransactionModel;
import scanning.chain.model.tron.TronBlockHeaderModel;
import scanning.chain.model.tron.TronContractModel;
import scanning.chain.model.tron.TronTransactionModel;
import scanning.chain.model.tron.TronValueModel;
import scanning.monitor.TronMonitorEvent;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;

@Component
public class EventTrx implements TronMonitorEvent {

    private static final Logger logger = LoggerFactory.getLogger(EventTrx.class);

    @Resource
    RedisUtils redisUtils;
    @Resource
    IUserWalletService userWalletService;
    @Resource
    IHotWalletService hotWalletService;

    private volatile String tronHotWalletAddress;

    private static EventTrx eventTrx;

    @PostConstruct
    public void init(){
        eventTrx = this;
        eventTrx.redisUtils = this.redisUtils;
        eventTrx.userWalletService = this.userWalletService;
        eventTrx.hotWalletService = this.hotWalletService;
    }

    @Override
    public void call(TransactionModel transactionModel) {

        try {
            TronTransactionModel tronTransactionModel = transactionModel.getTronTransactionModel();
            TronBlockHeaderModel tronBlockHeaderModel = transactionModel.getTronTransactionModel().getTronBlockHeaderModel();
            List<TronContractModel> list = tronTransactionModel.getRawData().getContract();
            if (null == tronTransactionModel || null == tronBlockHeaderModel || null == tronTransactionModel.getRet() || !tronTransactionModel.getRet().get(0).getContractRet().equals("SUCCESS")) {
                return;
            }
            BigInteger blockNumber = tronBlockHeaderModel.getTronRawDataModel().getNumber();
            System.out.println("--->>>>>"+blockNumber);
            eventTrx.redisUtils.set(BitCoinConstant.EVC_TRX_TRON, blockNumber+"");
//            logger.info("USDTEvent scanning, chainType: {}, beginBlockNumber: {}", "TRON", blockNumber);
            String hash = transactionModel.getTronTransactionModel().getTxID();
            String hotWalletAddress = getTronHotWalletAddress();
            for (TronContractModel tronContractModel : list) {
                String from, to, value;
//                log.info("----------------------------扫描USDT 入金任务-------------------------------------");
                String template = "TRC20 evc 扫描到了, hash: {0}, 转账方地址:{1}, 接收方地址: {2}, 转账金额: {3}";
                template = template.replace("{0}", hash);
                TronValueModel tronValueModel = tronContractModel.getParameter().getValue();
                System.out.println("TNmtt9SBLsHmzAUvdwsbnH2aK4Gbnocagy合约地址："+tronValueModel.getContractAddress());
                // evc 入金
                if (null != tronValueModel.getContractAddress() && tronValueModel.getContractAddress().toUpperCase(Locale.ROOT).equals(BitCoinConstant.TRX_EVC_CONTRACT_ADDRESS_HEX.toUpperCase(Locale.ROOT))) {
                    String data = tronValueModel.getData();
                    if (data.length() > 136) {
                        from = "41" + data.substring(32, 72);
                        to = data.substring(94, 136);
                        value = data.substring(data.length() - 64);
                    } else {
                        from = tronValueModel.getOwnerAddress();
                        to = "41" + data.substring(32, 72);
                        value = data.substring(data.length() - 64);
                    }
                    BigDecimal amount = new BigDecimal(new BigInteger(value, 16));
                    String fromAddress = TronUtils.toHexAddressEncode(from);
                    String toAddress = TronUtils.toHexAddressEncode(to);

                    if (StringUtils.isNotBlank(hotWalletAddress) && !hotWalletAddress.equalsIgnoreCase(toAddress)) {
                        continue;
                    }

                    template = template.replace("{1}", fromAddress);
                    template = template.replace("{2}", toAddress);
                    template = template.replace("{3}", toPrice(amount.toBigInteger()) + "");
                    // 调用本地业务逻辑
                    eventTrx.userWalletService.updateTrcWallet(hash, from, to, amount, blockNumber);
                    System.out.println(template);
                }
            }
        }catch (Exception e){
            e.printStackTrace();
        }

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

    private String getTronHotWalletAddress() {
        if (eventTrx.hotWalletService == null) {
            return null;
        }
        if (StringUtils.isBlank(eventTrx.tronHotWalletAddress)) {
            synchronized (EventTrx.class) {
                if (StringUtils.isBlank(eventTrx.tronHotWalletAddress)) {
                    String addr = eventTrx.hotWalletService.getHotWalletAddress("USDT_TRC20");
                    if (StringUtils.isBlank(addr)) {
                        addr = eventTrx.hotWalletService.getHotWalletAddress("TRX");
                    }
                    eventTrx.tronHotWalletAddress = addr;
                    logger.info("Configured TRON Hot Wallet address: {}", addr);
                }
            }
        }
        return eventTrx.tronHotWalletAddress;
    }
}
