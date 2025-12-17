package com.brsx.torocus.app.dingshiqi.trx;

import com.brsx.torocus.common.util.AES;
import com.brsx.torocus.model.UserWallet;
import com.brsx.torocus.service.IUserWalletService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.tron.trident.core.ApiWrapper;
import org.tron.trident.core.contract.Contract;
import org.tron.trident.core.contract.Trc20Contract;
import org.tron.trident.utils.Convert;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

//@Component
@Slf4j
public class TrxTask {
//    https://tronscan.org/#/contract/TNmtt9SBLsHmzAUvdwsbnH2aK4Gbnocagy/code
    @Resource
    IUserWalletService walletService;
    private static String contract = "TNmtt9SBLsHmzAUvdwsbnH2aK4Gbnocagy";
    @Resource
    TronWrapperUtils wrapperUtils;
    @Scheduled(cron = "0 0/18 * * * ?")
    public void tokenTask() {
        int pageNo = 1;
        int pageSize = 50;
        ApiWrapper wrapper = wrapperUtils.randomWrapper();
        trxTask(pageNo, pageSize,wrapper);
        wrapper.close();
    }

    private void trxTask(int pageNo, int pageSize,ApiWrapper wrapper) {
        Map<String, Object> pMap = new HashMap<String, Object>();
        pMap.put("pageNo", pageNo - 1);
        pMap.put("pageSize", pageSize);
        List<UserWallet> list = walletService.getByMapTask(pMap);
        List<UserWallet> updateList = new ArrayList<>();
        if (!list.isEmpty()) {
            for (UserWallet wallet : list) {
                wallet = updateWallet(wallet,wrapper);
                updateList.add(wallet);
            }
            if (!updateList.isEmpty()) {
                for (UserWallet wallet : updateList) {
                    walletService.update(wallet);
                }
            }
            trxTask(((pageNo - 1) + pageSize), pageSize,wrapper);
        }

    }

    private UserWallet updateWallet(UserWallet wallet,ApiWrapper wrapper) {
        BigInteger balance = balanceOf(wallet.getBitTorocusTrc20Addr(), contract,wrapper);
        System.out.println(wallet.getBitTorocusTrc20Addr()+"余额："+balance);
        wallet.setBitTorocusTrc20(new BigDecimal(balance));
        return wallet;
    }

    public BigInteger balanceOf(String address, String contractAddress,ApiWrapper wrapper) {
        try {
            Thread.sleep(300);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        BigInteger balance = BigInteger.ZERO;
        //根据合约地址获取封装好的合约
        Contract contract = wrapper.getContract(contractAddress);
        //创建一个TRC20合约对象
        Trc20Contract token = new Trc20Contract(contract, address, wrapper);
        balance = token.balanceOf(address);
        return balance.divide(new BigInteger("1000000000000000000"));//100000 000000000000000000
    }

    public static String transferTrc(String fromAddress, String toAddress, String amount, String contractAddress, String privateKey) {
        ApiWrapper wrapper = ApiWrapper.ofNile(privateKey);
        String ret = "";
        try {
            //根据合约地址获取封装好的合约
            Contract contract = wrapper.getContract(contractAddress);
            //创建一个TRC20合约对象
            Trc20Contract token = new Trc20Contract(contract, fromAddress, wrapper);

            //获取想要转移的数量
            BigInteger sunAmountValue = Convert.toSun(amount, Convert.Unit.TRX).toBigInteger();
            //设置最大手续费
            long maxTrx = Convert.toSun("17", Convert.Unit.TRX).longValue();
            ret = token.transfer(toAddress, sunAmountValue.longValue(), 0, "", maxTrx);
            log.info("哈希：" + ret);
        } catch (Exception e) {
            log.info("转移失败:{}", e.getMessage());
        } finally {
            wrapper.close();
        }
        return ret;
    }
}
