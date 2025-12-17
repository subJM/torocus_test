package com.brsx.torocus.admin.schedulers;

import com.brsx.torocus.common.util.RedisUtils;
import com.brsx.torocus.service.IUserWalletService;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import scanning.MagicianBlockchainScan;
import scanning.biz.thread.EventThreadPool;
import scanning.commons.config.rpcinit.impl.EthRpcInit;
import scanning.commons.config.rpcinit.impl.TronRpcInit;

import java.math.BigInteger;

/**
 * BSC扫块任务执行
 */
@Component
public class StartBscInit implements CommandLineRunner {
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private IUserWalletService userWalletService;

    @Override
    public void run(String... args) throws Exception {
        // 初始化线程池，核心线程数必须 >= 扫块的任务数量 + 重试策略的数量
        EventThreadPool.init(3);

        //BSC 开启一个扫块任务，如果你想扫描多个链，那么直接拷贝这段代码，并修改配置即可
//        BigInteger bscBlockNumber = userWalletService.bscBlockNumber();
//        BigInteger bscBlockNumber = userWalletService.bscBlockNumber();
//        if (ObjectUtils.isEmpty(bscBlockNumber))bscBlockNumber = BigInteger.valueOf(41000020);
        MagicianBlockchainScan.create()
                .setRpcUrl(
                        EthRpcInit.create()
                                .addRpcUrl(BitCoinConstant.BSC_20_RPC)
                ) // 节点的RPC地址
                .setScanPeriod(8000) // 间隔多久，扫描下一个区块
                .setBeginBlockNumber(BigInteger.valueOf(4321654)) // 从哪个块高开始扫描
                .addEthMonitorEvent(new EventBsc()) // 添加 监听事件
                .start();

        System.out.println("(♥◠‿◠)ﾉﾞ  TRX 63857776 EVC第1个 合约区块   ლ(´ڡ`ლ)ﾞ ");
        //TRX 63664857 EVC第1个 合约区块
        BigInteger usdtBlockNumber = new BigInteger((null == redisUtils.get(BitCoinConstant.EVC_TRX_TRON) ? 64127229 : redisUtils.get(BitCoinConstant.EVC_TRX_TRON)) + "");
        MagicianBlockchainScan.create()
                .setRpcUrl(
                        // 跟ETH的区别一，这里需要用TronRpcInit
                        TronRpcInit.create()
                                .addRpcUrl(BitCoinConstant.TRX_PRC + "/wallet")
                )
                .setScanPeriod(8000) // 间隔多久，扫描下一个区块
                .setBeginBlockNumber(new BigInteger("64127230")) // 从哪个块高开始扫描
                .addTronMonitorEvent(new EventTrx()) // 跟ETH的区别二，添加监听器需要用 addTronMonitorEvent
                .start();


    }
}
