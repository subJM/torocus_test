package com.brsx.torocus.admin.web.controller;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.admin.web.BaseController;
import com.brsx.torocus.common.enums.ResponseCode;
import com.brsx.torocus.common.enums.SysUserEnum;
import com.brsx.torocus.common.response.ResultMsg;
import com.brsx.torocus.common.util.AES;
import com.brsx.torocus.common.util.DateUtils;
import com.brsx.torocus.common.util.I18nMessageUtil;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.dto.SysUserDto;
import com.brsx.torocus.model.SysUser;
import com.brsx.torocus.model.SysUserApply;
import com.brsx.torocus.model.User;
import com.brsx.torocus.service.ISysUserApplyService;
import com.brsx.torocus.service.ISysUserService;
import com.brsx.torocus.service.IUserService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.util.StringUtil;
import io.swagger.annotations.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;


/**
 * 管理员管理
 *
 * @author yl
 * @email A porter
 * @date 2020-07-30 18:00:04
 */
@Api(tags = "管理员管理")
@Controller
@RequestMapping("admin/sysUser")
public class SysUserController extends BaseController {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Autowired
    private ISysUserService sysUserService;
    @Autowired
    private IUserService userService;
    @Autowired
    private ISysUserApplyService sysUserApplyService;

    /**
     * @return
     * @author yl
     * @date 2020/10/26 0026 16:42
     * @Description //TODO 首页
     */
    @ApiOperation(value = "首页", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @ResponseBody
    @GetMapping("getInfo")
    public Object getInfo() {
        try {
            Long userId = this.getCurrentUserIdPc();
            if (null == userId) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg("timeout"));
            }
            return MsgUtil.success(sysUserService.getInfo(userId));
        } catch (Exception e) {
            logger.error(">>>>>>>>>>>>>>>>首页信息>>>>>>>>>>>>>>", e);
        }
        return MsgUtil.failure();
    }

    /**
     * @return
     * @author yl
     * @date 2020/10/30 0030 17:54
     * @Description //TODO 首页顶部数据
     */
    @ApiOperation(value = "首页顶部数据", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @ResponseBody
    @GetMapping("getData")
    public Object getData() {
        try {
            Map<String, Object> uMap = this.getCurrentUserPc();
            if (uMap == null || uMap.isEmpty()) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg("timeout"));
            }
            Map<String, Object> pMap = new HashMap<>();
            Integer type = (Integer) uMap.get("type");
            if (type == 1) {
                Map<String, Object> data = sysUserService.getData();
                pMap.put("all", new DecimalFormat(",##0.000000").format(data.get("allNum")));
                pMap.put("admin", new DecimalFormat(",##0.000000").format(data.get("admin")));
                pMap.put("one", new DecimalFormat(",##0.000000").format(data.get("one")));
                pMap.put("two", new DecimalFormat(",##0.000000").format(data.get("two")));
                pMap.put("userNum", new DecimalFormat(",##0.000000").format(data.get("userNum")));
                pMap.put("rebateRate", "10");
                pMap.put("date", DateUtils.getCurrentDate());
            }
            return MsgUtil.success(pMap);
        } catch (Exception e) {
            logger.error(">>>>>>>>>>>>>>>>首页顶部数据>>>>>>>>>>>>>>", e);
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }

    /**
     * @return
     * @author yl
     * @date 2020/10/26 0026 10:39
     * @Description //TODO 管理员列表
     */
    @ApiOperation(value = "管理员列表查询", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = SysUser.class)
    })
    @ResponseBody
    @GetMapping("SysPage")
    public Object page(@ApiParam(name = "pageNo", value = "页数 默认1") @RequestParam(required = false, defaultValue = "1") int pageNo,
                       @ApiParam(name = "pageSize", value = "每页数量 默认10") @RequestParam(required = false, defaultValue = "10") int pageSize,
                       @ApiParam(name = "accountAndNickName", value = "账号/用户名") @RequestParam(required = false) String accountAndNickName) {

        List<SysUser> list;
        try {
            if (pageNo <= 0) {
                pageNo = 1;
            }
            if (pageSize <= 0) {
                pageSize = 10;
            }
            Map<String, Object> pMap = new HashMap<String, Object>();
            pMap.put("accountAndNickName", accountAndNickName);
            pMap.put("status", SysUserEnum.STATUS_PASS.code());
            pMap.put("isDelete", SysUserEnum.DELETE_NO.code());
            PageHelper.startPage(pageNo, pageSize);
            list = sysUserService.getSysUserByMap(pMap);
            for (SysUser sys : list) {
                if (sys.getType() == 1) {
                    sys.setTypeName("행정관");
                }
            }
            PageInfo<SysUser> page = new PageInfo<SysUser>(list);
            JSONObject result = new JSONObject();
            result.put("total", page.getTotal());
            result.put("pageSize", page.getPageSize());
            result.put("totalPage", page.getPages());
            result.put("list", page.getList());
            return MsgUtil.success(result);
        } catch (Exception e) {
            logger.error(">>>>>>>>>>>>>>>>管理员列表>>>>>>>>>>>>>>", e);
        }
        return MsgUtil.failure();
    }

    /**
     * @author: yl
     * @Description: 代理管理（平台）
     * @Date: 2020/7/30 0030 15:24
     */
    @ApiOperation(value = "代理管理（平台）", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = SysUserDto.class)
    })
    @ResponseBody
    @GetMapping("page")
    public Object page(@ApiParam(name = "pageNo", value = "页数 默认1") @RequestParam(required = false, defaultValue = "1") int pageNo,
                       @ApiParam(name = "pageSize", value = "每页数量 默认10") @RequestParam(required = false, defaultValue = "10") int pageSize,
                       @ApiParam(name = "type", value = "账号类型：1 管理员 2 一级代理") @RequestParam(required = false) String type,
                       @ApiParam(name = "nickName", value = "用户名") @RequestParam(required = false) String nickName) {
        try {
            if (pageNo <= 0) {
                pageNo = 1;
            }
            if (pageSize <= 0) {
                pageSize = 10;
            }
            Long userId = this.getCurrentUserIdPc();
            Map<String, Object> map = this.getCurrentUserPc();
            if (null == userId) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg("timeout"));
            }
            Map<String, Object> pMap = new HashMap<String, Object>();
            pMap.put("type", map.get("type"));
            pMap.put("nickName", nickName);
            pMap.put("userId", userId);
            pMap.put("isDelete", SysUserEnum.DELETE_NO.code());
            pMap.put("pageNo", pageNo);
            pMap.put("pageSize", pageSize);
            List<SysUserDto> list = sysUserService.getByAccountAndNickName(pMap);
            if (!CollectionUtils.isEmpty(list)) {
                for (SysUserDto sysUserDto : list) {
                    String phone = sysUserDto.getPhone();
                    String format = new DecimalFormat("00000000000").format(Long.parseLong(phone.replace("-","")));
                    sysUserDto.setPhone(format);
                    if (sysUserDto.getDayIncome() != null) {
                        sysUserDto.setDayIncome(new DecimalFormat(",##0.000000").format(new BigDecimal(sysUserDto.getDayIncome())));
                    }
                    if (sysUserDto.getTotalMoney() != null) {
                        sysUserDto.setTotalMoney(new DecimalFormat(",##0.000000").format(new BigDecimal(sysUserDto.getTotalMoney())));
                    }
                }
            }
            PageInfo<SysUserDto> page = new PageInfo<>(list);
            JSONObject result = new JSONObject();
            result.put("total", page.getTotal());
            result.put("pageSize", page.getPageSize());
            result.put("totalPage", page.getPages());
            result.put("list", page.getList());
            return MsgUtil.success(result);
        } catch (Exception e) {
            logger.error(">>>>>>>>>>>>>>>>代理员管理（平台）>>>>>>>>>>>>>>", e);
        }
        return MsgUtil.failure();
    }

    /**
     * @return
     * @author yl
     * @date 2020/10/28 0028 11:07
     * @Description //TODO 用户管理（管理员or二级代理）
     */
    @ApiOperation(value = "用户管理（管理员or二级代理）", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = SysUserDto.class)
    })
    @ResponseBody
    @GetMapping("userPage")
    public Object userPage(@ApiParam(name = "pageNo", value = "页数 默认1") @RequestParam(required = false, defaultValue = "1") int pageNo,
                           @ApiParam(name = "pageSize", value = "每页数量 默认10") @RequestParam(required = false, defaultValue = "10") int pageSize,
                           @ApiParam(name = "agentPage", value = "用户名") @RequestParam(required = false) String nickName) {
        try {
            if (pageNo <= 0) {
                pageNo = 1;
            }
            if (pageSize <= 0) {
                pageSize = 10;
            }
            Long userId = this.getCurrentUserIdPc();
            Map<String, Object> user = this.getCurrentUserPc();
            Integer type = (Integer) user.get("type");
            Map<String, Object> pMap = new HashMap<String, Object>();
            pMap.put("type", type);
            pMap.put("nickName", nickName);
            pMap.put("isDelete", SysUserEnum.DELETE_NO.code());
            pMap.put("status", SysUserEnum.STATUS_PASS.code());
            List<SysUserDto> list;
            PageHelper.startPage(pageNo, pageSize);
            if (type == 3) {
                list = sysUserService.getUserInfo(userId, nickName, type.toString());
            } else {
                list = sysUserService.getAllUserInfo(pMap);
            }
            if (!CollectionUtils.isEmpty(list)) {
                for (SysUserDto sysUserDto : list) {
                    String phone = sysUserDto.getPhone();
                    if (null != phone) {
                        String format = new DecimalFormat("00000000000").format(Long.parseLong(phone));
                        sysUserDto.setPhone(format);
                    }
                    if (sysUserDto.getDayIncome() != null) {
                        sysUserDto.setDayIncome(new DecimalFormat(",##0.000000").format(new BigDecimal(sysUserDto.getDayIncome())));
                    }
                    if (sysUserDto.getTotalMoney() != null) {
                        sysUserDto.setTotalMoney(new DecimalFormat(",##0.000000").format(new BigDecimal(sysUserDto.getTotalMoney())));
                    }
                }
            }
            PageInfo<SysUserDto> page = new PageInfo<SysUserDto>(list);
            JSONObject result = new JSONObject();
            result.put("total", page.getTotal());
            result.put("pageSize", page.getPageSize());
            result.put("totalPage", page.getPages());
            result.put("list", page.getList());
            return MsgUtil.success(result);
        } catch (Exception e) {
            logger.error(">>>>>>>>>>>>>>>>用户管理（管理员or二级代理）>>>>>>>>>>>>>>", e);
        }
        return MsgUtil.failure();
    }

    /**
     * @return
     * @author yl
     * @date 2020/11/2 0002 14:38
     * @Description //TODO 代理审核列表
     */
    @ApiOperation(value = "代理审核列表", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = SysUserApply.class)
    })
    @ResponseBody
    @GetMapping("agentPage")
    public Object getAgentApply(@ApiParam(name = "pageNo", value = "页数 默认1") @RequestParam(required = false, defaultValue = "1") int pageNo,
                                @ApiParam(name = "pageSize", value = "每页数量 默认10") @RequestParam(required = false, defaultValue = "10") int pageSize,
                                @ApiParam(name = "nickName", value = "用户名") @RequestParam(required = false) String nickName) {
        try {
            if (pageNo <= 0) {
                pageNo = 1;
            }
            if (pageSize <= 0) {
                pageSize = 10;
            }
            Long userId = this.getCurrentUserIdPc();
            if (null == userId) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg("timeout"));
            }
            Map<String, Object> pMap = new HashMap<String, Object>();
            pMap.put("nickName", nickName);
            PageHelper.startPage(pageNo, pageSize);
            List<SysUserApply> list = sysUserService.getApplyByName(pMap);
            PageInfo<SysUserApply> page = new PageInfo<SysUserApply>(list);
            JSONObject result = new JSONObject();
            result.put("total", page.getTotal());
            result.put("pageSize", page.getPageSize());
            result.put("totalPage", page.getPages());
            result.put("list", page.getList());
            return MsgUtil.success(result);

        } catch (Exception e) {
            logger.error(">>>>>>>>>>>>>>>>代理审核列表>>>>>>>>>>>>>>", e);
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }

    /**
     * @return
     * @author yl
     * @date 2020/10/26 0026 11:14
     * @Description //TODO 新增或者修改管理员
     */
    @ApiOperation(value = "新增或者修改管理员 修改时主键ID必填", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @ResponseBody
    @PostMapping("store")
    public Object add(@ApiParam(name = "json格式传参", value = "{\"id\":\"4542424\",\"account\":\"service\",\"nickName\":\"张三\"}", required = true) @RequestBody Map<String, Object> params) {

        try {
            Date now = new Date();
            Integer id = (Integer) params.get("id");
            String account = (String) params.get("account");
            String nickName = (String) params.get("nickName");
            String encryptPwd = AES.encrypt("123456");
            SysUser sysUser = new SysUser();
            sysUser.setAccount(account);
            sysUser.setNickName(nickName);
            sysUser.setPassword(encryptPwd);
            sysUser.setType(1);
            sysUser.setRebateRate(new BigDecimal("0.10"));
            sysUser.setStatus(SysUserEnum.STATUS_PASS.code());
            sysUser.setIsDelete(SysUserEnum.DELETE_NO.code());
            if (null == id) {
                sysUser.setCreated(now);
                sysUserService.create(sysUser);
            } else {
                sysUser.setId(Long.valueOf(id));
                sysUser.setModifyed(now);
                sysUserService.update(sysUser);
            }
            return MsgUtil.success();
        } catch (Exception e) {
            logger.error(">>>>>>>>>>>>>>>>新增或者修改管理员>>>>>>>>>>>>>>", e);
        }
        return MsgUtil.failure();
    }

    /**
     * @return
     * @author yl
     * @date 2020/10/28 0028 9:41
     * @Description //TODO 修改用户分红比例
     */
    @ApiOperation(value = "修改用户分红比例", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @ResponseBody
    @PostMapping("updateUser")
    public Object updateUser(@ApiParam(name = "json格式传参", value = "{\"id\":\"4542424\",\"rebateRate\":\"0.01\"}", required = true) @RequestBody Map<String, Object> params) {
        try {
            Date now = new Date();
            Long userId = this.getCurrentUserIdPc();
            if (null == userId) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg("timeout"));
            }
            User user = userService.getById(params.get("id").toString());
            //Double rebateRate = (Double) params.get("rebateRate");
            Object rataObj = params.get("rebateRate");

            BigDecimal paramRate = new BigDecimal(rataObj == null ? "0" : rataObj.toString());
            BigDecimal maxLimit = new BigDecimal("0.1");

            SysUser modify = sysUserService.getById(userId.toString());
            BigDecimal rate = modify.getRebateRate();
            if (paramRate.compareTo(maxLimit) > 0 || rate.compareTo(paramRate) < 0) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg("paramCheckFail"));
            }
            user.setRebateRate(paramRate);
            user.setModifyed(now);
            return MsgUtil.success(userService.update(user));
        } catch (Exception e) {
            logger.error(">>>>>>>>>>>>>>>>修改用户分红比例>>>>>>>>>>>>>>", e);
        }
        return MsgUtil.failure();
    }

    /**
     * @author: yl
     * @Description: 新增或者修改一级代理
     * @Date: 2020/7/30 0030 15:52
     */
    @ApiOperation(value = "新增或者修改代理 ", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @ResponseBody
    @PostMapping("addOrUpdate")
    public Object store(@RequestBody SysUser sysUser) {
        Date now = new Date();
        try {
            Long userId = this.getCurrentUserIdPc();
            if (null == userId) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg("timeout"));
            }
            SysUser modify = sysUserService.getById(userId.toString());
            BigDecimal rate = modify.getRebateRate();
            if (sysUser.getRebateRate().doubleValue() > 0.10 || rate.compareTo(sysUser.getRebateRate()) < 0) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg("paramCheckFail"));
            }
            sysUser.setAccount(sysUser.getPhone());
            sysUser.setPassword(AES.encrypt("123456"));
            sysUser.setAgencyId(userId);
            sysUser.setIsDelete(SysUserEnum.DELETE_NO.code());
            sysUser.setPhone(sysUser.getPhone());
            sysUser.setNickName(sysUser.getNickName());
            SysUserApply sysUserApply = null;
            if (sysUser.getType() == 3) {
                sysUserApply = new SysUserApply();
                sysUserApply.setApplyType(sysUser.getType());
                sysUserApply.setApplyPhone(sysUser.getPhone());
                sysUserApply.setApplyNickname(sysUser.getNickName());
                sysUserApply.setOperator(userId.toString());
                sysUserApply.setOperatorName(modify.getNickName());
                sysUserApply.setRebateRate(sysUser.getRebateRate());
                sysUser.setInviteCode(generateInviteCode());
            }
            //新增
            if (null == sysUser.getId()) {
                if (sysUserService.getByPhone(sysUser.getPhone()) > 0) {
                    return MsgUtil.failure(I18nMessageUtil.getI18nMsg("error10017"));
                }
                if (sysUser.getType() == 3) {
                    sysUser.setStatus(SysUserEnum.STATUS_WAIT.code());
                } else {
                    sysUser.setStatus(SysUserEnum.STATUS_PASS.code());
                }
                sysUser.setCreated(now);
                sysUserService.create(sysUser);
                if (sysUserApply != null) {
                    sysUserApply.setStatus(SysUserEnum.STATUS_WAIT.code());
                    sysUserApply.setSysUserId(sysUser.getId());
                    sysUserApply.setGmtCreate(now);
                    sysUserApplyService.create(sysUserApply);
                }
            } else {
                //修改
                sysUser.setModifyed(now);
                sysUserService.update(sysUser);
            }
            return MsgUtil.success();
        } catch (Exception e) {
            logger.error(">>>>>>>>>>>>>>>>新增或者修改代理>>>>>>>>>>>>>>", e);
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }

    /**
     * @return
     * @author yl
     * @date 2020/11/16 0016 15:48
     * @Description //TODO 修改代理的电话和姓名
     */
    @ApiOperation(value = "修改代理的电话和姓名 ", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @ResponseBody
    @PostMapping("updateAgent")
    public Object updateAgent(@RequestBody SysUser sysUser) {
        try {
            SysUser modify = sysUserService.getById(sysUser.getId().toString());
            if (!sysUser.getPhone().equals(modify.getPhone())) {
                if (sysUserService.getByPhone(sysUser.getPhone()) > 0) {
                    return MsgUtil.failure(I18nMessageUtil.getI18nMsg("error10017"));
                }
            }
            modify.setPhone(sysUser.getPhone());
            modify.setAccount(sysUser.getPhone());
            modify.setNickName(sysUser.getNickName());
            modify.setModifyed(new Date());
            int update = sysUserService.update(modify);
            if (update > 0) {
                return MsgUtil.success();
            }
        } catch (Exception e) {
            logger.error(">>>>>>>>>>>>>>>>修改代理的电话和姓名失败>>>>>>>>>>>>>>", e);
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }

    /**
     * @return
     * @author yl
     * @date 2020/11/2 0002 17:38
     * @Description //TODO 重新提交
     */
    @ApiOperation(value = "重新提交", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @ResponseBody
    @PostMapping("resubmit")
    public Object resubmit(@ApiParam(name = "id", value = "id") @RequestParam String id) {
        try {
            int i = sysUserService.resubmit(id);
            if (i > 0) {
                return MsgUtil.success();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }

    /**
     * @return
     * @author yl
     * @date 2020/11/2 0002 11:31
     * @Description //TODO 获取二级代理列表
     */
    @ApiOperation(value = "获取二级代理列表", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = SysUserDto.class)
    })
    @ResponseBody
    @GetMapping("getTwoAgent")
    public Object getTwoAgentList(@ApiParam(name = "pageNo", value = "页数 默认1") @RequestParam(required = false, defaultValue = "1") int pageNo,
                                  @ApiParam(name = "pageSize", value = "每页数量 默认10") @RequestParam(required = false, defaultValue = "10") int pageSize,
                                  @ApiParam(name = "id", value = "用户id") @RequestParam String id) {
        try {
            if (pageNo <= 0) {
                pageNo = 1;
            }
            if (pageSize <= 0) {
                pageSize = 10;
            }
            PageHelper.startPage(pageNo, pageSize);
            List<SysUserDto> list = sysUserService.getTwoAgentList(Long.valueOf(id));
            if (!CollectionUtils.isEmpty(list)) {
                for (SysUserDto sysUserDto : list) {
                    String phone = sysUserDto.getPhone();
                    if (null != phone) {
                        String format = new DecimalFormat("00000000000").format(Long.parseLong(phone));
                        sysUserDto.setPhone(format);
                    }
                    if (sysUserDto.getDayIncome() != null) {
                        sysUserDto.setDayIncome(new DecimalFormat(",##0.000000").format(new BigDecimal(sysUserDto.getDayIncome())));
                    }
                    if (sysUserDto.getTotalMoney() != null) {
                        sysUserDto.setTotalMoney(new DecimalFormat(",##0.000000").format(new BigDecimal(sysUserDto.getTotalMoney())));
                    }
                }
            }
            PageInfo<SysUserDto> page = new PageInfo<SysUserDto>(list);
            JSONObject result = new JSONObject();
            result.put("total", page.getTotal());
            result.put("pageSize", page.getPageSize());
            result.put("totalPage", page.getPages());
            result.put("list", page.getList());
            return MsgUtil.success(result);
        } catch (Exception e) {
            logger.error(">>>>>>>>>>>>>>>>获取二级代理列表>>>>>>>>>>>>>>", e);
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }

    /**
     * @return
     * @author yl
     * @date 2020/11/6 0006 16:00
     * @Description //TODO 获取二级下面的用户列表
     */
    @ApiOperation(value = "获取二级下面的用户列表", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = SysUserDto.class)
    })
    @ResponseBody
    @GetMapping("getUserList")
    public Object getUserList(@ApiParam(name = "pageNo", value = "页数 默认1") @RequestParam(required = false, defaultValue = "1") int pageNo,
                              @ApiParam(name = "pageSize", value = "每页数量 默认10") @RequestParam(required = false, defaultValue = "10") int pageSize,
                              @ApiParam(name = "id", value = "用户id") @RequestParam String id) {
        try {
            if (pageNo <= 0) {
                pageNo = 1;
            }
            if (pageSize <= 0) {
                pageSize = 10;
            }
            PageHelper.startPage(pageNo, pageSize);
            List<SysUserDto> list = sysUserService.getUserInfo(Long.valueOf(id), null, "3");
            if (!CollectionUtils.isEmpty(list)) {
                for (SysUserDto sysUserDto : list) {
                    String phone = sysUserDto.getPhone();
                    if (null != phone) {
                        String format = new DecimalFormat("00000000000").format(Long.parseLong(phone));
                        sysUserDto.setPhone(format);
                    }
                    if (sysUserDto.getDayIncome() != null) {
                        sysUserDto.setDayIncome(new DecimalFormat(",##0.000000").format(new BigDecimal(sysUserDto.getDayIncome())));
                    }
                    if (sysUserDto.getTotalMoney() != null) {
                        sysUserDto.setTotalMoney(new DecimalFormat(",##0.000000").format(new BigDecimal(sysUserDto.getTotalMoney())));
                    }
                }
            }
            PageInfo<SysUserDto> page = new PageInfo<SysUserDto>(list);
            JSONObject result = new JSONObject();
            result.put("total", page.getTotal());
            result.put("pageSize", page.getPageSize());
            result.put("totalPage", page.getPages());
            result.put("list", page.getList());
            return MsgUtil.success(result);
        } catch (Exception e) {
            logger.error(">>>>>>>>>>>>>>>>获取用户代理列表>>>>>>>>>>>>>>", e);
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }


    /**
     * @return
     * @author yl
     * @date 2020/11/2 0002 11:57
     * @Description //TODO 修改代理用户状态
     */
    @ApiOperation(value = "修改代理用户状态", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @ResponseBody
    @PostMapping("updateStatus")
    public Object updateStatus(@ApiParam(name = "id", value = "记录id") @RequestParam String id,
                               @ApiParam(name = "status", value = "状态：0禁用 1 正常(通过)  2 待审核  3驳回") @RequestParam String status,
                               @ApiParam(name = "module", value = "1 修改一级代理状态 2修改二级代理状态 ") @RequestParam String module) {
        try {
            int i = 0;
            Long userId = this.getCurrentUserIdPc();
            if (null == userId) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg("timeout"));
            }
            if ("1".equals(module)) {
                SysUser sysUser = sysUserService.getById(id);
                sysUser.setStatus(Integer.valueOf(status));
                sysUser.setModifyed(new Date());
                i = sysUserService.update(sysUser);
            } else if ("2".equals(module)) {
                i = sysUserApplyService.updateUserStatus(id, userId.toString(), status);
            }
            if (i > 0) {
                return MsgUtil.success();
            }
        } catch (Exception e) {
            logger.error(">>>>>>>>>>>>>>>>修改代理用户状态>>>>>>>>>>>>>>", e);
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }

    /**
     * @author: yl
     * @Description: 删除管理员
     * @Date: 2020/7/30 0030 15:56
     */
    @ApiOperation(value = "删除管理员", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @ResponseBody
    @PostMapping("remove")
    public Object remove
    (@ApiParam(name = "id", value = "主键ID ", required = true) @RequestParam(required = true) String id) {

        try {
            if (StringUtil.isEmpty(id)) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg("select_more_than_one"));
            }
            int i = sysUserService.delete(id);
            if (i > 0) {
                return MsgUtil.success();
            }
        } catch (Exception e) {
            logger.error(">>>>>>>>>>>>>>>>删除管理员>>>>>>>>>>>>>>", e);
        }

        return MsgUtil.failure();
    }


    /**
     * @author: yl
     * @Description: 重置密码
     * @Date: 2020/7/30 0030 16:04
     */
    @ApiOperation(value = "重置密码", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @ResponseBody
    @PostMapping("resetPassword")
    public Object view(@ApiParam(name = "id", value = "用户ID", required = true) @RequestParam String id) {

        try {
            if (StringUtil.isEmpty(id)) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg("select_more_than_one"));
            }
            SysUser sysUser = new SysUser();
            sysUser.setId(Long.valueOf(id));
            String encryptPwd = AES.encrypt("123456");
            sysUser.setPassword(encryptPwd);
            sysUser.setModifyed(new Date());
            int i = sysUserService.update(sysUser);
            if (i > 0) {
                return MsgUtil.success();
            }
        } catch (Exception e) {
            logger.error(">>>>>>>>>>>>>>>>重置密码>>>>>>>>>>>>>>", e);
        }
        return MsgUtil.failure();
    }

    /**
     * @return
     * @author yl
     * @date 2020/10/28 0028 14:49
     * @Description //TODO 通过原密码修改密码
     */
    @ApiOperation(value = "通过原密码修改密码", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @ResponseBody
    @RequestMapping(value = "modify/cypher", method = RequestMethod.POST)
    public Object modifyPwd(@ApiParam(name = "oldPwd", value = "旧密码", required = true) @RequestParam String oldPwd,
                            @ApiParam(name = "newPwd", value = "新密码", required = true) @RequestParam String newPwd) {
        try {
            Long uid = this.getCurrentUserIdPc();
            if (null == uid) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg("timeout"));
            }
            SysUser sysUser = sysUserService.getById(uid.toString());
            String aesPassword = null;
            if (!"".equals(oldPwd)) {
                aesPassword = AES.encrypt(oldPwd);
            }
            if (!aesPassword.equals(sysUser.getPassword())) {
                return MsgUtil.failure(ResponseCode.ERROR10004);
            }
            if (!"".equals(newPwd)) {
                boolean pwdIsOk = Pattern.compile("(?![0-9]+$)(?![a-zA-Z]+$)[0-9A-Za-z]{6,8}").matcher(newPwd).matches();
                if (!pwdIsOk) {
                    return MsgUtil.failure(I18nMessageUtil.getI18nMsg("pwdFormatWrong"));
                } else {
                    sysUser.setPassword(AES.encrypt(newPwd));
                    sysUser.setModifyed(new Date());
                    sysUserService.update(sysUser);
                    return MsgUtil.success();
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }

    /**
     * 生成邀请码
     *
     * @return
     */
    public String generateInviteCode() {
        StringBuilder sb = new StringBuilder(5);
        SysUser sysUser = null;
        do {
            sb.delete(0, sb.length());
            for (int x = 0; x < 5; x++) {
                int i = (int) Math.round(Math.random() * 25);
                int j = (int) 'A' + i;
                char c = (char) j;
                sb.append(c);
            }
            sysUser = sysUserService.getByInviteCode(sb.toString());
        } while (sysUser != null);
        return sb.toString();
    }
}
