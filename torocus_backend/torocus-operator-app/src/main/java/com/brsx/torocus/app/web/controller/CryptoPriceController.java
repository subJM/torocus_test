package com.brsx.torocus.app.web.controller;

import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.service.CryptoPriceService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Map;

@Api(tags = "암호화폐 가격 API")
@RestController
@RequestMapping("crypto")
public class CryptoPriceController {
    
    @Resource
    private CryptoPriceService cryptoPriceService;
    
    /**
     * 실시간 암호화폐 가격 조회
     * Response: 
     * {
     *   "bitcoin": {"usd": 45000.0, "usd_24h_change": 2.5},
     *   "ethereum": {"usd": 3500.0, "usd_24h_change": -1.2},
     *   ...
     * }
     */
    @ApiOperation(value = "실시간 암호화폐 가격 조회", httpMethod = "GET")
    @ResponseBody
    @GetMapping("prices")
    public Object getPrices() {
        Map<String, Map<String, Double>> prices = cryptoPriceService.getCryptoPrices();
        return MsgUtil.success(prices);
    }
    
    /**
     * 가격 정보 강제 업데이트
     */
    @ApiOperation(value = "가격 정보 강제 업데이트", httpMethod = "POST")
    @ResponseBody
    @GetMapping("update")
    public Object updatePrices() {
        cryptoPriceService.updatePrices();
        return MsgUtil.success("가격 정보가 업데이트되었습니다");
    }
    
    /**
     * 차트 데이터 조회
     * @param coinId 코인 ID (bitcoin, ethereum, tether, tron, binancecoin, solana)
     * @param days 일수 (1, 7, 30, 90, 365)
     */
    @ApiOperation(value = "차트 데이터 조회", httpMethod = "GET")
    @ResponseBody
    @GetMapping("chart/{coinId}/{days}")
    public Object getChartData(@PathVariable String coinId, @PathVariable String days) {
        String chartData = cryptoPriceService.getChartData(coinId, days);
        return chartData;
    }
}

