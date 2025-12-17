package com.brsx.torocus.admin.web.controller;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.admin.web.BaseController;
import com.brsx.torocus.common.response.ResultMsg;
import com.brsx.torocus.common.util.I18nMessageUtil;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.dto.RedPacketsGroupDetailDto;
import com.brsx.torocus.dto.RedPacketsGroupDto;
import com.brsx.torocus.model.RedPacketsGroup;
import com.brsx.torocus.model.RedPacketsGroupDetail;
import com.brsx.torocus.service.IRedPacketsGroupDetailService;
import com.brsx.torocus.service.IRedPacketsGroupService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.util.StringUtil;
import io.swagger.annotations.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * 群红包
 *
 * @author yl
 * @date 2020-07-30 18:00:04
 */
@Api(value = "红包流水", tags = "红包流水")
@Controller
@RequestMapping("admin/redPacketsGroup")
public class RedPacketsGroupController extends BaseController {

    @Autowired
    private IRedPacketsGroupService redPacketsGroupService;
    @Autowired
    private IRedPacketsGroupDetailService redPacketsGroupDetailService;

    /**
     * @author: yl
     * @Description: 红包列表查询
     * @Date: 2020/8/3 0003 15:41
     */
    @ApiOperation(value = "红包列表查询", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = RedPacketsGroupDto.class)
    })
    @ResponseBody
    @GetMapping("page")
    public Object page(@ApiParam(name = "pageNo", value = "页数 默认1") @RequestParam(required = false, defaultValue = "1") int pageNo,
                       @ApiParam(name = "pageSize", value = "每页数量 默认10") @RequestParam(required = false, defaultValue = "10") int pageSize,
                       @ApiParam(name = "idAndNickName", value = "红包ID/群昵称") @RequestParam(required = false) String idAndNickName) {
        try {
            if (pageNo <= 0) {
                pageNo = 1;
            }
            if (pageSize <= 0) {
                pageSize = 10;
            }
            RedPacketsGroupDto redPacketsGroupDto;
            Map<String, Object> pMap = new HashMap<String, Object>();
            pMap.put("idAndNickName", idAndNickName);
            PageHelper.startPage(pageNo, pageSize);
            List<RedPacketsGroupDto> redPacketsGroupList = redPacketsGroupService.getByIdAndNickName(pMap);//群红包列
            if (null != redPacketsGroupList && redPacketsGroupList.size() > 0) {
                for (RedPacketsGroupDto group : redPacketsGroupList) {
                    redPacketsGroupDto = new RedPacketsGroupDto();
                    redPacketsGroupDto.setId(group.getId());
                    redPacketsGroupDto.setName(group.getName());
                    redPacketsGroupDto.setAmount(group.getAmount());
                    redPacketsGroupDto.setType(group.getType());
                    redPacketsGroupDto.setStatus(group.getStatus());
                    List<RedPacketsGroupDetail> byRedPacketsGroupId = redPacketsGroupDetailService.getByRedPacketsGroupId(group.getId());//群红包详情判断是否中雷
                    for (RedPacketsGroupDetail detail : byRedPacketsGroupId) {
                        if (detail.getIsStepOnThunder() == 1) {
                            redPacketsGroupDto.setIsStepOnThunder(detail.getIsStepOnThunder());
                            break;
                        }
                    }
                }
            }
            PageInfo<RedPacketsGroupDto> page = new PageInfo<RedPacketsGroupDto>(redPacketsGroupList);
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
     * @author: yl
     * @Description: 红包领取详情
     * @Date: 2020/8/3 0003 15:43
     */
    @ApiOperation(value = "红包领取详情", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = RedPacketsGroupDetailDto.class)
    })
    @ResponseBody
    @GetMapping("all")
    public Object page(@ApiParam(name = "id", value = "红包ID") @RequestParam(required = true) Long id) {

        List<RedPacketsGroupDetailDto> list = new ArrayList<RedPacketsGroupDetailDto>();
        try {
            list = redPacketsGroupDetailService.getByRedId(id);
            if (null != list && list.size() > 0) {
                return MsgUtil.success(list);
            }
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
            @ApiResponse(code = 200, message = "请求成功", response = RedPacketsGroup.class)
    })
    @ResponseBody
    @GetMapping("view")
    public Object view(@ApiParam(name = "id", value = "主键ID", required = true) @RequestParam String id) {

        try {
            RedPacketsGroup redPacketsGroup = redPacketsGroupService.getById(id);
            return MsgUtil.success(redPacketsGroup);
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
    public Object store(@RequestBody RedPacketsGroup redPacketsGroup) {

        try {
            //TODO 具体业务自行补充
            if (null == redPacketsGroup.getId()) {
                redPacketsGroupService.create(redPacketsGroup);
            } else {
                redPacketsGroupService.update(redPacketsGroup);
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
                redPacketsGroupService.delete(sid);
                //TODO 其他业务数据自行补充
            }

            return MsgUtil.success();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return MsgUtil.failure();
    }


}
