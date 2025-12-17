package com.brsx.torocus.admin.web.controller;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.admin.web.BaseController;
import com.brsx.torocus.common.response.ResultMsg;
import com.brsx.torocus.common.util.I18nMessageUtil;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.model.RedPacketsPrivate;
import com.brsx.torocus.model.RedPacketsPrivateRecord;
import com.brsx.torocus.service.IRedPacketsPrivateService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.util.StringUtil;
import io.swagger.annotations.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * 好友红包
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
@Api(value = "好友红包", tags = "好友红包")
@Controller
@RequestMapping("redPacketsPrivate")
public class RedPacketsPrivateController extends BaseController {

    @Autowired
    private IRedPacketsPrivateService redPacketsPrivateService;


    /**
     * 列表查询
     */
    @ApiOperation(value = "列表查询", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = RedPacketsPrivate.class)
    })
    @ResponseBody
    @GetMapping("page")
    public Object page(@ApiParam(name = "pageNo", value = "页数 默认1") @RequestParam(required = false, defaultValue = "1") int pageNo,
                       @ApiParam(name = "pageSize", value = "每页数量 默认10") @RequestParam(required = false, defaultValue = "10") int pageSize) {

        List<RedPacketsPrivate> list = new ArrayList<RedPacketsPrivate>();
        try {
            if (pageNo <= 0) {
                pageNo = 1;
            }
            if (pageSize <= 0) {
                pageSize = 10;
            }

            Map<String, Object> pMap = new HashMap<String, Object>();
            PageHelper.startPage(pageNo, pageSize);
            list = redPacketsPrivateService.getByMap(pMap);
            PageInfo<RedPacketsPrivate> page = new PageInfo<RedPacketsPrivate>(list);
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
     * 全部数据查询
     */
    @ApiOperation(value = "全部数据查询", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = RedPacketsPrivate.class)
    })
    @ResponseBody
    @GetMapping("all")
    public Object page() {

        List<RedPacketsPrivate> list = new ArrayList<RedPacketsPrivate>();
        try {

            list = redPacketsPrivateService.getByMap(new HashMap<>());

        } catch (Exception e) {
            e.printStackTrace();
        }

        return MsgUtil.success(list);
    }

    /**
     * 详情
     */
    @ApiOperation(value = "详情", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = RedPacketsPrivate.class)
    })
    @ResponseBody
    @GetMapping("view")
    public Object view(@ApiParam(name = "id", value = "主键ID", required = true) @RequestParam String id) {

        try {
            RedPacketsPrivate redPacketsPrivate = redPacketsPrivateService.getById(id);
            return MsgUtil.success(redPacketsPrivate);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return MsgUtil.failure();
    }


    /**
     * 保存或者修改
     */
    @ApiOperation(value = "保存或者修改 修改时主键ID必填", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @ResponseBody
    @PostMapping("store")
    public Object store(@RequestBody RedPacketsPrivate redPacketsPrivate) {

        try {
            //TODO 具体业务自行补充
            if (null == redPacketsPrivate.getId()) {
                redPacketsPrivateService.create(redPacketsPrivate);
            } else {
                redPacketsPrivateService.update(redPacketsPrivate);
            }

            return MsgUtil.success();
        } catch (Exception e) {
            e.printStackTrace();
        }


        return MsgUtil.failure();
    }


    /**
     * 删除 多个用逗号分隔
     */
    @ApiOperation(value = "删除 多个用逗号分隔", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @ResponseBody
    @PostMapping("remove")
    public Object remove(@ApiParam(name = "id", value = "主键ID 多个用逗号分隔", required = true) @RequestParam String id) {

        try {
            if (StringUtil.isEmpty(id)) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg("select_more_than_one"));
            }
            String[] ids = id.split(",");
            for (String sid : ids) {
                redPacketsPrivateService.delete(sid);
                //TODO 其他业务数据自行补充
            }

            return MsgUtil.success();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return MsgUtil.failure();
    }

    /**
     * 私人红包记录列表
     */
    @ApiOperation(value = "私人红包记录列表", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = RedPacketsPrivate.class)
    })
    @ResponseBody
    @GetMapping("privateRecord")
    public Object privateRecord(@ApiParam(name = "pageNo", value = "页数 默认1") @RequestParam(required = false, defaultValue = "1") int pageNo,
                                @ApiParam(name = "pageSize", value = "每页数量 默认10") @RequestParam(required = false, defaultValue = "10") int pageSize,
                                @ApiParam(name = "phoneNum", value = "手机号码") @RequestParam(required = false) String phoneNum) {

        try {
            if (pageNo <= 0) {
                pageNo = 1;
            }
            if (pageSize <= 0) {
                pageSize = 10;
            }

            Map<String, Object> pMap = new HashMap<String, Object>();
            if (StringUtils.isNotBlank(phoneNum)) {
                pMap.put("phoneNum", phoneNum.substring(1));
            }
            PageHelper.startPage(pageNo, pageSize);
            List<RedPacketsPrivateRecord> list = redPacketsPrivateService.getPrivateRecord(pMap);
            if (!CollectionUtils.isEmpty(list)) {
                for (RedPacketsPrivateRecord record : list) {
                    String uPhone = record.getuPhone();
                    String ruPhone = record.getRuPhone();
                    if (null != uPhone) {
                        String format = new DecimalFormat("00000000000").format(Long.parseLong(uPhone));
                        record.setuPhone(format);
                    }
                    if (null != ruPhone) {
                        String format = new DecimalFormat("00000000000").format(Long.parseLong(ruPhone));
                        record.setRuPhone(format);
                    }
                    String amount = record.getAmount();
                    record.setAmount(new DecimalFormat(",##0.000000").format(new BigDecimal(amount)));
                }
            }
            PageInfo<RedPacketsPrivateRecord> page = new PageInfo<RedPacketsPrivateRecord>(list);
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
}
