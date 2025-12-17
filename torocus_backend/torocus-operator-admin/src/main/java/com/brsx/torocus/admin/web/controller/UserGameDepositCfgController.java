package com.brsx.torocus.admin.web.controller;

import com.brsx.torocus.admin.web.BaseController;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.model.UserGameDepositCfg;
import com.brsx.torocus.service.IUserGameDepositCfgService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;

/**
 * @ClassName: UserGameDepositCfgController
 * @Author: yl
 * @CreateTime: 2021/4/27 0027 11:32
 * @Description: //TODO 游戏押金配置
 * @Version: 1.0
 */
@RestController
@RequestMapping("admin/userGame/deposit/cfg")
public class UserGameDepositCfgController extends BaseController {
    private final Logger logger = LoggerFactory.getLogger(UserGameDepositCfgController.class);
    @Autowired
    private IUserGameDepositCfgService userGameDepositCfgService;

    /**
     * //TODO 配置列表
     *
     * @param
     * @return java.lang.Object
     * @author yl
     * @date 2021/4/27 0027 11:44
     */
    @GetMapping("list")
    public Object cfgList() {
        try {
            return MsgUtil.success(userGameDepositCfgService.getByMap(new HashMap<>()));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }

    /**
     * //TODO 新增或者修改游戏配置
     *
     * @param id
     * @param deposit 金额
     * @return java.lang.Object
     * @author yl
     * @date 2021/4/27 0027 11:45
     */
    @PostMapping("addOrUpdate")
    public Object addOrUpdate(@RequestParam(required = false) Long id, @RequestParam String deposit) {
        try {
            UserGameDepositCfg userGameDepositCfg = new UserGameDepositCfg();
            if (null != id) {
                userGameDepositCfg.setId(id);
                userGameDepositCfg.setDeposit(new BigDecimal(deposit));
                userGameDepositCfgService.update(userGameDepositCfg);
            } else {
                userGameDepositCfg.setDeposit(new BigDecimal(deposit));
                userGameDepositCfgService.create(userGameDepositCfg);
            }
            return MsgUtil.success();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }

    /**
     * //TODO 删除
     *
     * @param id
     * @return java.lang.Object
     * @author yl
     * @date 2021/4/27 0027 11:49
     */
    @PostMapping("delete")
    public Object delete(@RequestParam Long id) {
        try {
            return MsgUtil.success(userGameDepositCfgService.delete(id));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }

}
