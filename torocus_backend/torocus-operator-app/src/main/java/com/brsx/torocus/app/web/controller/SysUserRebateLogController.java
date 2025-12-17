package com.brsx.torocus.app.web.controller;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.app.web.BaseController;
import com.brsx.torocus.common.enums.RebateLogEnum;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.dto.SysUserRebateLogDto;
import com.brsx.torocus.model.SysUserRebateLog;
import com.brsx.torocus.service.ISysUserRebateLogService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;


/**
 * 代理分成流水
 *
 * @author A porter
 * @email A porter
 * @date 2020-10-23 14:41:47
 */
@Api(value = "代理分成流水", tags = "代理分成流水")
@Controller
@RequestMapping("app/rebate")
public class SysUserRebateLogController extends BaseController {

    @Autowired
    private ISysUserRebateLogService sysUserRebateLogService;


    /**
     * 列表查询
     */
    @ApiOperation(value = "列表查询", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = SysUserRebateLogDto.class)
    })
    @ResponseBody
    @GetMapping("page")
    public Object page(@ApiParam(name = "pageNo", value = "页数 默认1") @RequestParam(required = false, defaultValue = "1") int pageNo,
                       @ApiParam(name = "pageSize", value = "每页数量 默认10") @RequestParam(required = false, defaultValue = "10") int pageSize) {


        try {
            if (pageNo <= 0) {
                pageNo = 1;
            }
            if (pageSize <= 0) {
                pageSize = 10;
            }
            Long userId = this.getCurrentUserIdApp();
            Map<String, Object> map = new HashMap<String, Object>();
            map.put("type", RebateLogEnum.TYPE_USER.code());
            map.put("rcId", userId);
            map.put("sortDesc", "true");
            PageHelper.startPage(pageNo, pageSize);
            List<SysUserRebateLog> list = sysUserRebateLogService.getByMap(map);
            PageInfo<SysUserRebateLog> page = new PageInfo<SysUserRebateLog>(list);
            
            BigDecimal totalAmount = BigDecimal.ZERO;
            //查询总收益
            List<SysUserRebateLog> noPageList = sysUserRebateLogService.getByMap(map);
            for (SysUserRebateLog rebateLog : noPageList) {
            	BigDecimal rcAmount = rebateLog.getRcAmount() == null ? BigDecimal.ZERO : rebateLog.getRcAmount();
				totalAmount = totalAmount.add(rcAmount);
			}
            
            JSONObject result = new JSONObject();
            result.put("total", page.getTotal());
            result.put("pageSize", page.getPageSize());
            result.put("totalPage", page.getPages());
            result.put("list", page.getList());
            result.put("totalAmount", totalAmount.toPlainString());
            return MsgUtil.success(result);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }


    


}
