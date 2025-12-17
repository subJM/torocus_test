package com.brsx.torocus.admin.web.controller;

import cn.hutool.json.JSONUtil;
import com.brsx.torocus.admin.config.UdunProperties;
import com.brsx.torocus.common.constant.BitCoinConstant;
import com.brsx.torocus.model.UserWalletBittsLog;
import com.brsx.torocus.model.UserWalletNts;
import com.brsx.torocus.service.IUserWalletBittsLogService;
import com.brsx.torocus.service.IUserWalletService;
import com.udun.sdk.domain.Trade;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/cback")
public class CallBackController {
    Logger log = LoggerFactory.getLogger(CallBackController.class);
    @Autowired
    UdunProperties udunProperties;
    @Autowired
    private IUserWalletService userWalletService;

    @Autowired
    private IUserWalletBittsLogService logService;


    /**
     * 处理优盾网关回调信息，包括充币和提币
     *
     * @param timestamp 时间戳
     * @param nonce     随机数
     * @param body      消息内容
     * @param sign      签名
     * @return 返回参数
     */
    @PostMapping("/notify")
    public String tradeCallbacktst(@RequestParam("timestamp") String timestamp,
                                @RequestParam("nonce") String nonce,
                                @RequestParam("body") String body,
                                @RequestParam("sign") String sign) {
        log.error("回调处理  timestamp:{},nonce:{},sign:{},body:{}", timestamp, nonce, sign, body);
        Trade trade = null;
        try{
             trade = JSONUtil.toBean(body, Trade.class);
        }catch (Exception e){
            e.printStackTrace();
        }
        if (trade.getTradeType() == 1) {
            log.info("充币回调处理:");
            UserWalletNts userWallet = new UserWalletNts();
            log.info("trade.getMainCoinType()>>>> "+trade.getMainCoinType());
//            if(true){
            if(BitCoinConstant.UDUN_TOROCUS_TRC20 == Integer.parseInt(trade.getMainCoinType())){//TRX代币-TRC20
                userWallet.setBitTorocusTrc20Addr(trade.getAddress());
                userWallet = userWalletService.selectByAddr(userWallet);//根据地址查询

                BigDecimal newtrc20 =userWallet.getBitTorocusTrc20().add(trade.getAmount().divide(new BigDecimal("1000000000000000000")));
                userWallet.setBitTorocusTrc20(newtrc20);
                userWalletService.updateusdtrc20price(userWallet);//修改钱包金额
//                log.info("TRX代币-TRC20 充币回调处理成功  地址【"+trade.getAddress()+"】");
                UserWalletBittsLog logs = new UserWalletBittsLog();
                logs.setInoutType("1");
                logs.setFromUid(userWallet.getUid());
                logs.setToUid(userWallet.getUid());
                logs.setBitName(BitCoinConstant.BIT_TOROCUS_TRC20);
                logs.setToAddr(trade.getAddress());
                logs.setBitAmount(trade.getAmount().divide(new BigDecimal("1000000000000000000")));
                logs.setServiceAmount(BigDecimal.ZERO);
                logs.setStatus("success");
                logs.setHash("UDDUN_IN_HASH");
                logs.setCreated(new Date());
                logs.setModifyed(new Date());
                logs.setServiceAmount(BigDecimal.ZERO);
                logs.setGjstatus("success");
                logService.saveEntity(logs);

            }else if(BitCoinConstant.BSC == Integer.parseInt(trade.getMainCoinType())){//bsc 链的 TRX
                userWallet.setBitEthAddr(trade.getAddress());
                userWallet = userWalletService.selectByAddr(userWallet);//根据地址查询

                BigDecimal newtrc20 =userWallet.getBitTorocusErc20().add(trade.getAmount().divide(new BigDecimal("1000000000000000000")));
                userWallet.setBitTorocusErc20(newtrc20);
                userWalletService.updateusdtrc20price(userWallet);//修改钱包金额
//                log.info("TRX代币-TRC20 充币回调处理成功  地址【"+trade.getAddress()+"】");
                UserWalletBittsLog logs = new UserWalletBittsLog();
                logs.setInoutType("1");
                logs.setFromUid(userWallet.getUid());
                logs.setToUid(userWallet.getUid());
                logs.setBitName(BitCoinConstant.BIT_TOROCUS_ERC20);
                logs.setToAddr(trade.getAddress());
                logs.setBitAmount(trade.getAmount().divide(new BigDecimal("1000000000000000000")));
                logs.setServiceAmount(BigDecimal.ZERO);
                logs.setStatus("success");
                logs.setHash("UDDUN_IN_HASH");
                logs.setCreated(new Date());
                logs.setModifyed(new Date());
                logs.setServiceAmount(BigDecimal.ZERO);
                logs.setGjstatus("success");
                logService.saveEntity(logs);
            }else {
                log.error("不支持该类型货币"+ trade.getMainCoinType() +"  地址【"+trade.getAddress()+"】 金额："+trade.getAmount());
            }

        } else if (trade.getTradeType() == 2) {
            log.info("提币回调处理");
            if (trade.getStatus() == 1) {
                log.info("审核通过");
                //TODO
            } else if (trade.getStatus() == 2) {
                log.info("审核不通过["+trade.toString()+"]");
                //TODO

            } else if (trade.getStatus() == 3) {
                log.info("提币已到账");
                //TODO
            }
        }
        return "success";
    }

    public void tradeCallback() {
            System.out.println("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~sdfsfsdfsfdfsfsfsf");
    }

    @GetMapping("/admintest")
    public String tradeCallback(@RequestParam("date") String date) {

        List<UserWalletNts> userWallet = userWalletService.selectUserWaltforIdfw(date);
        System.out.println(userWallet.toString());
//        return  userWallet.toString();
        /** **/
        for(UserWalletNts list : userWallet){
//            System.out.println(list.getUid());
//            System.out.println(list.getBitTorocusTrc20Addr());
           if(update(list)==0){
               System.out.println("生成失败！  数据》》》》》》"+list.toString());
           }
        }

        System.out.println("地址生成结束~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~！！！！");

        return  "success";


    }
    private int update(UserWalletNts userWallet){
        // TODO: 주소 생성 로직은 새로운 AddressGeneratorService로 대체 예정
        // 현재는 주소 생성 기능이 비활성화됨 (UdunPay 제거됨)
        log.warn("주소 생성 기능이 비활성화되었습니다. AddressGeneratorService를 사용하세요.");
        return 0;
    }
}
