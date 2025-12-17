package com.brsx.torocus.admin.web.controller;

import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.admin.web.BaseController;
import com.brsx.torocus.common.response.ResultMsg;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.dto.ExportWalletBittsLogDto;
import com.brsx.torocus.model.UserWalletBittsLog;
import com.brsx.torocus.service.IUserWalletService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import io.swagger.annotations.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.text.DecimalFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * lizx
 * 用户钱包比特币转账日志
 */
@Api(value = "比特币转账日志", tags = "比特币转账日志")
@Controller
@RequestMapping("admin/userWalletBittsLog")
public class UserWalletBittsLogController extends BaseController {

    @Autowired
    private IUserWalletService userWalletService;

    /**
     * 列表查询
     */
    @ApiOperation(value = "交易记录列表查询", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = UserWalletBittsLog.class)
    })
    @ResponseBody
    @GetMapping("page")
    public Object page(@ApiParam(name = "pageNo", value = "页数 默认1") @RequestParam(required = false, defaultValue = "1") int pageNo,
                       @ApiParam(name = "pageSize", value = "每页数量 默认10") @RequestParam(required = false, defaultValue = "10") int pageSize,
                       @ApiParam(name = "phone", value = "电话") @RequestParam(required = false) String phone,
                       @ApiParam(name = "bitName", value = "币种") @RequestParam(required = false) String bitName,
                       @ApiParam(name = "startTime", value = "开始时间") @RequestParam(required = false) String startTime,
                       @ApiParam(name = "endTime", value = "结束时间") @RequestParam(required = false) String endTime,
                       @ApiParam(name = "addr", value = "地址") @RequestParam(required = false) String addr) {
        try {

            if (pageNo <= 0) {
                pageNo = 1;
            }
            if (pageSize <= 0) {
                pageSize = 10;
            }
            Date startDate = null;
            Date endDate = null;
            if (!StringUtils.isBlank(startTime)) {
                startDate = new Date(new Long(startTime));
            }
            if (!StringUtils.isBlank(endTime)) {
                endDate = new Date(new Long(endTime));
            }

            HashMap<String, Object> pMap = new HashMap<>();
            if (StringUtils.isNotBlank(phone)) {
                pMap.put("phone", phone.substring(1));
            }
            pMap.put("bitName", bitName);
            pMap.put("startTime", startDate);
            pMap.put("endTime", endDate);
            pMap.put("addr", addr);
            PageHelper.startPage(pageNo, pageSize);
            List<UserWalletBittsLog> logList = userWalletService.selectWalletBittsLogByMap(pMap);
            if (!CollectionUtils.isEmpty(logList)) {
                for (UserWalletBittsLog userWalletBittsLog : logList) {
                    Long phone1 = userWalletBittsLog.getPhone();
                    if (null != phone1) {
                        String format = new DecimalFormat("00000000000").format(phone1);
                        userWalletBittsLog.setPhoneStr(format);
                    }
                    BigDecimal bitAmount = userWalletBittsLog.getBitAmount();
                    userWalletBittsLog.setAmount(new DecimalFormat(",##0.000000").format(bitAmount));
                }
            }
            PageInfo<UserWalletBittsLog> page = new PageInfo<UserWalletBittsLog>(logList);
            JSONObject result = new JSONObject();
            result.put("total", page.getTotal());
            result.put("pageSize", page.getPageSize());
            result.put("totalPage", page.getPages());
            result.put("list", page.getList());
            return MsgUtil.success(result);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return MsgUtil.failure();
    }

    /**
     * 列表查询
     */
    @ApiOperation(value = "交易记录导出", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @GetMapping("export")
    public void export(@ApiParam(name = "phone", value = "电话") @RequestParam(required = false) Long phone,
                       @ApiParam(name = "bitName", value = "币种") @RequestParam(required = false) String bitName,
                       @ApiParam(name = "startTime", value = "开始时间") @RequestParam(required = false) String startTime,
                       @ApiParam(name = "endTime", value = "结束时间") @RequestParam(required = false) String endTime,
                       @ApiParam(name = "addr", value = "地址") @RequestParam(required = false) String addr,
                       HttpServletResponse response) {
        try {
            Map<String, Object> pMap = new HashMap<String, Object>();
            Date startDate = null;
            Date endDate = null;
            if (!StringUtils.isBlank(startTime)) {
                startDate = new Date(new Long(startTime));
            }
            if (!StringUtils.isBlank(endTime)) {
                endDate = new Date(new Long(endTime));
            }
            pMap.put("phone", phone);
            pMap.put("bitName", bitName);
            pMap.put("startTime", startDate);
            pMap.put("endTime", endDate);
            pMap.put("addr", addr);
            List<ExportWalletBittsLogDto> logList = userWalletService.selectExportWalletBittsLog(pMap);
            String filename = "交易记录";
            // 这里注意 有同学反应使用swagger 会导致各种问题，请直接用浏览器或者用postman
            response.setContentType("application/vnd.ms-excel");
            response.setCharacterEncoding("utf-8");
            // 这里URLEncoder.encode可以防止中文乱码 当然和easyexcel没有关系
            String fileName = URLEncoder.encode(filename, "UTF-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
            EasyExcel.write(response.getOutputStream(), ExportWalletBittsLogDto.class).sheet("交易记录").doWrite(logList);
        } catch (Exception e) {
            response.reset();
            response.setContentType("application/json");
            response.setCharacterEncoding("utf-8");
            try {
                response.getOutputStream().write(JSONObject.toJSONString(MsgUtil.failure("下载文件失败")).getBytes("utf-8"));
            } catch (Exception e1) {
                e1.printStackTrace();
            }
        }
    }
}
