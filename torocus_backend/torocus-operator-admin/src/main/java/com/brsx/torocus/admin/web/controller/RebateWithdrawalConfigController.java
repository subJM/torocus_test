package com.brsx.torocus.admin.web.controller;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.admin.web.BaseController;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.model.SysConfig;
import com.brsx.torocus.service.ISysConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Api(value = "출금 수수료 리베이트 설정", tags = "출금 수수료 리베이트 설정")
@Controller
@RequestMapping("admin/rebate/withdrawal")
public class RebateWithdrawalConfigController extends BaseController {

    private static final String KEY_ENABLED = "rebate.withdrawal.enabled";
    private static final String KEY_RATES = "rebate.withdrawal.rates"; // {"store":50,"distributor":30,"hq":20}
    private static final String KEY_MIN_MARGIN = "rebate.withdrawal.minMargin"; // optional

    @Autowired
    private ISysConfigService sysConfigService;

    @ApiOperation(value = "Ping", httpMethod = "GET")
    @ResponseBody
    @GetMapping("ping")
    public Object ping() {
        return MsgUtil.success("OK");
    }

    @ApiOperation(value = "설정 조회", httpMethod = "GET")
    @ResponseBody
    @GetMapping("config")
    public Object getConfig() {
        try {
            Map<String, Object> map = new HashMap<>();
            List<SysConfig> list = sysConfigService.getByMap(map);
            String enabled = null;
            String rates = null;
            String minMargin = null;
            for (SysConfig c : list) {
                if (KEY_ENABLED.equals(c.getKey())) {
                    enabled = c.getVal();
                } else if (KEY_RATES.equals(c.getKey())) {
                    rates = c.getVal();
                } else if (KEY_MIN_MARGIN.equals(c.getKey())) {
                    minMargin = c.getVal();
                }
            }
            JSONObject result = new JSONObject();
            result.put("enabled", enabled);
            result.put("rates", rates);
            result.put("minMargin", minMargin);
            return MsgUtil.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return MsgUtil.failure();
        }
    }

    @ApiOperation(value = "설정 저장", httpMethod = "POST")
    @ResponseBody
    @PostMapping("config")
    public Object saveConfig(@RequestBody JSONObject body) {
        try {
            String enabled = body.getString("enabled");
            String rates = body.getString("rates");
            String minMargin = body.getString("minMargin");

            // 간단한 검증: rates는 JSON이어야 하며 3키 포함
            if (rates != null) {
                JSONObject r = JSONObject.parseObject(rates);
                int sum = 0;
                if (r.containsKey("store")) sum += r.getIntValue("store");
                if (r.containsKey("distributor")) sum += r.getIntValue("distributor");
                if (r.containsKey("hq")) sum += r.getIntValue("hq");
                if (sum != 100) {
                    return MsgUtil.failure("rates sum must be 100");
                }
            }

            upsert(KEY_ENABLED, enabled, "출금 리베이트 활성화");
            if (rates != null) upsert(KEY_RATES, rates, "출금 리베이트 비율");
            if (minMargin != null) upsert(KEY_MIN_MARGIN, minMargin, "출금 리베이트 최소 차익");
            return MsgUtil.success();
        } catch (Exception e) {
            e.printStackTrace();
            return MsgUtil.failure();
        }
    }

    private void upsert(String key, String val, String name) {
        Map<String, Object> m = new HashMap<>();
        m.put("key", key);
        List<SysConfig> list = sysConfigService.getByMap(m);
        if (list == null || list.isEmpty()) {
            SysConfig c = new SysConfig();
            c.setKey(key);
            c.setName(name);
            c.setVal(val);
            sysConfigService.create(c);
        } else {
            SysConfig c = list.get(0);
            c.setVal(val);
            sysConfigService.update(c);
        }
    }
}


