package com.brsx.torocus.admin.config;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.model.SysConfig;
import com.brsx.torocus.service.ISysConfigService;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class WithdrawalRebateConfigSeeder {

    private static final String KEY_ENABLED = "rebate.withdrawal.enabled";
    private static final String KEY_RATES = "rebate.withdrawal.rates"; // {"store":50,"distributor":30,"hq":20}
    private static final String KEY_MIN_MARGIN = "rebate.withdrawal.minMargin"; // optional

    @Resource
    private ISysConfigService sysConfigService;

    @PostConstruct
    public void seedDefaults() {
        upsertIfMissing(KEY_ENABLED, "true", "출금 리베이트 활성화");
        JSONObject rates = new JSONObject();
        rates.put("store", 50);
        rates.put("distributor", 30);
        rates.put("hq", 20);
        upsertIfMissing(KEY_RATES, rates.toJSONString(), "출금 리베이트 비율");
        upsertIfMissing(KEY_MIN_MARGIN, "0", "출금 리베이트 최소 차익");
    }

    private void upsertIfMissing(String key, String val, String name) {
        Map<String, Object> m = new HashMap<>();
        m.put("key", key);
        List<SysConfig> list = sysConfigService.getByMap(m);
        if (list == null || list.isEmpty()) {
            SysConfig c = new SysConfig();
            c.setKey(key);
            c.setName(name);
            c.setVal(val);
            sysConfigService.create(c);
        }
    }
}


