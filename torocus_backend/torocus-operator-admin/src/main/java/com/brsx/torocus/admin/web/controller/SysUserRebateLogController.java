package com.brsx.torocus.admin.web.controller;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.admin.web.BaseController;
import com.brsx.torocus.common.util.I18nMessageUtil;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.dto.SysUserRebateLogDto;
import com.brsx.torocus.service.ISysUserRebateLogService;
import com.brsx.torocus.service.ISysUserService;
import com.github.pagehelper.PageInfo;
import io.swagger.annotations.*;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * 代理分成流水
 *
 * @author A porter
 * @email A porter
 * @date 2020-10-23 14:41:47
 */
@Api(tags = "代理分成流水管理")
@Controller
@RequestMapping("sysUserRebateLog")
public class SysUserRebateLogController extends BaseController {
    private Logger logger = LoggerFactory.getLogger(this.getClass());
    @Autowired
    private ISysUserRebateLogService sysUserRebateLogService;
    @Autowired
    private ISysUserService sysUserService;

    /**
     * @return
     * @author yl
     * @date 2020/10/30 0030 9:49
     * @Description //TODO 代理分成流水列表查询
     */
    @ApiOperation(value = "代理分成流水列表查询", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = SysUserRebateLogDto.class)
    })
    @ResponseBody
    @GetMapping("page")
    public Object page(@ApiParam(name = "pageNo", value = "页数 默认1") @RequestParam(required = false, defaultValue = "1") int pageNo,
                       @ApiParam(name = "pageSize", value = "每页数量 默认10") @RequestParam(required = false, defaultValue = "10") int pageSize,
                       @ApiParam(name = "phone", value = "手机号") @RequestParam(required = false) String phone,
                       @RequestParam String gameType) {

        try {
            if (pageNo <= 0) {
                pageNo = 1;
            }
            if (pageSize <= 0) {
                pageSize = 10;
            }
            Map<String, Object> uMap = this.getCurrentUserPc();
            if (uMap.isEmpty()) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg(""));
            }
            Integer type = (Integer) uMap.get("type");
            Map<String, Object> pMap = new HashMap<>();
            if (type == 1) {
                pMap.put("type", "pl");
                pMap.put("userId", "-1");
            } else if (type == 2) {
                pMap.put("type", "d1");
                pMap.put("userId", uMap.get("userId"));
            } else if (type == 3) {
                pMap.put("type", "d2");
                pMap.put("userId", uMap.get("userId"));
            }
            if (StringUtils.isNotBlank(phone)) {
                pMap.put("phone", phone.substring(1));
            }
            pMap.put("pageNo", pageNo);
            pMap.put("pageSize", pageSize);
            List<SysUserRebateLogDto> list;
            if ("1".equals(gameType)) {
                list = sysUserRebateLogService.getRebInGameBill(pMap);
            } else {
                list = sysUserRebateLogService.getRebOutGameBill(pMap);
            }
            if (!CollectionUtils.isEmpty(list)) {
                for (SysUserRebateLogDto userBank : list) {
                    String phone1 = userBank.getPhone();
                    if (null != phone1) {
                        String format = new DecimalFormat("00000000000").format(Long.parseLong(phone1));
                        userBank.setPhone(format);
                    }
                }
            }
            PageInfo<SysUserRebateLogDto> page = new PageInfo<>(list);
            JSONObject result = new JSONObject();
            result.put("total", page.getTotal());
            result.put("pageSize", page.getPageSize());
            result.put("totalPage", page.getPages());
            result.put("list", page.getList());
            return MsgUtil.success(result);
        } catch (Exception e) {
            logger.error(">>>>>>>>>>>>>>代理分成流水列表查询>>>>>>>>>>>>>", e);
//            e.printStackTrace();
        }
        return MsgUtil.failure();
    }

}
