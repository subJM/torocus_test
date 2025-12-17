package com.brsx.torocus.admin.web.controller;

import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.admin.web.BaseController;
import com.brsx.torocus.common.enums.ResponseCode;
import com.brsx.torocus.common.response.ResultMsg;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.dto.ExportUserDto;
import com.brsx.torocus.dto.UserLoginLogDto;
import com.brsx.torocus.dto.UserWalletDto;
import com.brsx.torocus.model.User;
import com.brsx.torocus.model.UserWalletLog;
import com.brsx.torocus.service.*;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import io.swagger.annotations.*;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.text.DecimalFormat;
import java.util.*;

/**
 * 用户管理
 *
 * @author yl
 * @email A porter
 * @date 2020-07-30 18:00:04
 */
@Api(value = "用户管理", tags = "用户管理")
@Controller
@RequestMapping("admin/user")
public class UserController extends BaseController {
    private final Logger logger = LoggerFactory.getLogger(UserController.class);
    @Autowired
    private IUserService userService;
    @Autowired
    private IUserWalletLogService userWalletLogService;
    @Autowired
    private IUserFriendService userFriendService;
    @Autowired
    private IGroupMembersService groupMembersService;
    @Autowired
    private UserLoginLogService userLoginLogService;
    @Autowired
    private IUserWalletService userWalletService;

    /**
     * @author: yl
     * @Description: 用户列表查询
     * @Date: 2020/7/30 0030 14:24
     */
    @ApiOperation(value = "用户列表查询", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = User.class)
    })
    @ResponseBody
    @GetMapping("page")
    public Object page(@ApiParam(name = "pageNo", value = "页数 默认1") @RequestParam(required = false, defaultValue = "1") int pageNo,
                       @ApiParam(name = "pageSize", value = "每页数量 默认10") @RequestParam(required = false, defaultValue = "10") int pageSize,
                       @ApiParam(name = "idAndPhoneAndNickName", value = "ID/手机号/昵称") @RequestParam(required = false) String idAndPhoneAndNickName,
                       @ApiParam(name = "virtualAddress", value = "区块链地址") @RequestParam(required = false) String virtualAddress,
                       @RequestParam(required = false) String bitstatus) {
        try {
            if (pageNo <= 0) {
                pageNo = 1;
            }
            if (pageSize <= 0) {
                pageSize = 10;
            }

            Map<String, Object> pMap = new HashMap<String, Object>();
            if (StringUtils.isNotBlank(idAndPhoneAndNickName)) {
                pMap.put("idAndPhoneAndNickName", idAndPhoneAndNickName.substring(1));
            }
            pMap.put("virtualAddress", virtualAddress);
            pMap.put("bitstatus", bitstatus);
            PageHelper.startPage(pageNo, pageSize);
            List<UserWalletDto> list = userService.getByIdAndPhoneAndNickName(pMap);
            PageInfo<UserWalletDto> page = new PageInfo<UserWalletDto>(list);
            JSONObject result = new JSONObject();
            result.put("total", page.getTotal());
            result.put("pageSize", page.getPageSize());
            result.put("totalPage", page.getPages());
            result.put("list", page.getList());
            result.put("amount", userWalletService.getWalletSum());
            return MsgUtil.success(result);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }

    /**
     * @author: yl
     * @Description: 查看流水
     * @Date: 2020/7/30 0030 14:33
     */
    @ApiOperation(value = "查看流水", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = UserWalletLog.class)
    })
    @ResponseBody
    @GetMapping("viewFlow")
    public Object page(@ApiParam(name = "pageNo", value = "页数 默认1") @RequestParam(required = false, defaultValue = "1") int pageNo,
                       @ApiParam(name = "pageSize", value = "每页数量 默认10") @RequestParam(required = false, defaultValue = "10") int pageSize,
                       @ApiParam(name = "userId", value = "用户ID") @RequestParam(required = true) Long userId) {
        try {
            if (pageNo <= 0) {
                pageNo = 1;
            }
            if (pageSize <= 0) {
                pageSize = 10;
            }
            Map<String, Object> pMap = new HashMap<>();
            pMap.put("uid", userId);
            PageHelper.startPage(pageNo, pageSize);
            List<UserWalletLog> list = userWalletLogService.getByMap(pMap);
            PageInfo<UserWalletLog> page = new PageInfo<UserWalletLog>(list);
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
     * @Description: 删除用户
     * @Date: 2020/7/30 0030 14:46
     */
    @ApiOperation(value = "删除用户", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @ResponseBody
    @PostMapping("remove")
    public Object remove(@ApiParam(name = "id", value = "用户ID", required = true) @RequestParam() Long id) {
        try {
            User user = new User();
            user.setId(id);
            user.setIsDelete(1);
            user.setModifyed(new Date());
            userService.update(user);//删除用户
            userFriendService.delete(id.toString());//删除好友关系
            Map<String, Object> pMap = new HashMap<String, Object>();
            pMap.put("uid", id);
            groupMembersService.deleteMemberByUidAndGid(pMap);//退群
            userWalletLogService.deleteByMap(pMap);//删除个人钱包流水
            return MsgUtil.success();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }


    /**
     * @author: yl
     * @Description: 保存或者修改
     * @Date: 2020/8/4 0004 15:00
     */
    @ApiOperation(value = "保存或者修改 修改时主键ID必填", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @ResponseBody
    @PostMapping("store")
    public Object store(@RequestBody User user) {

        try {
            //TODO 具体业务自行补充
            if (null == user.getId()) {
                userService.create(user);
            } else {
                userService.update(user);
            }
            return MsgUtil.success();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }

    /**
     * //TODO 用户状态修改
     *
     * @param userId     用户id
     * @param bitStatus  禁止提币 1是允许提币,2是禁止提币
     * @param userStatus 用户状态 0禁用 1 启用
     * @return java.lang.Object
     * @author yl
     * @date 2021/4/25 0025 17:39
     */
    @ResponseBody
    @GetMapping("bitstatus/change")
    public Object bitStatusChange(@RequestParam() Long userId,
                                  @RequestParam(required = false) String bitStatus,
                                  @RequestParam(required = false) Integer userStatus) {
        try {
            User user = userService.getById(userId.toString());
            if (user == null) {
                return MsgUtil.failure(ResponseCode.DATA_NOT_EXISTS);
            }
            User userModify = new User();
            userModify.setId(user.getId());
            userModify.setModifyed(new Date());
            if (StringUtils.isNotBlank(bitStatus)) {
                userModify.setBitstatus(bitStatus);
            }
            if (null != userStatus) {
                userModify.setStatus(userStatus);
            }
            userService.update(userModify);
            return MsgUtil.success();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }

    /**
     * //TODO 一键禁止、开启提币
     *
     * @param bitStatus 1是允许提币,2是禁止提币
     * @return java.lang.Object
     * @author yl
     * @date 2021/4/27 0027 10:53
     */
    @ResponseBody
    @PostMapping("operation")
    public Object allProhibit(@RequestParam String bitStatus) {
        try {
            return MsgUtil.success(userService.updateBitStatus(bitStatus));
        } catch (Exception e) {
            e.printStackTrace();
            logger.error(">>>>>>>>>一键操作失败>>>>>>>>>>>", e);
        }
        return MsgUtil.failure();
    }
    
    /**
     * 一键启用,禁用
     * @param status 1启用  2 禁用
     * @return
     */
    @ResponseBody
    @PostMapping("allstatuschange")
    public Object allStatusChange(@RequestParam String status){
    	try {
    		if (!status.equals("1") && !status.equals("0") ) {
				return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL);
			}
    		int result = userService.updateStatus(Integer.valueOf(status));
            return MsgUtil.success();
        } catch (Exception e) {
            e.printStackTrace();
            logger.error(">>>>>>>>>一键启用,禁用失败>>>>>>>>>>>", e);
        }
        return MsgUtil.failure();
    }

    /**
     * @return
     * @author yl
     * @date 2020/9/28 0028 10:50
     * @Description //TODO 用户列表导出
     */
    @ApiOperation(value = "export", notes = "用户列表导出", httpMethod = "GET")
    @GetMapping("export")
    public void export(@ApiParam(name = "idAndPhoneAndNickName", value = "ID/手机号/昵称") @RequestParam(required = false) String idAndPhoneAndNickName,
                       @ApiParam(name = "virtualAddress", value = "区块链地址") @RequestParam(required = false) String virtualAddress,
                       HttpServletResponse response) {
        try {
            Map<String, Object> pMap = new HashMap<String, Object>();
            pMap.put("idAndPhoneAndNickName", idAndPhoneAndNickName);
            pMap.put("virtualAddress", virtualAddress);
            List<ExportUserDto> list = userService.exportUser(pMap);
            String filename = "用户列表";
            // 这里注意 有同学反应使用swagger 会导致各种问题，请直接用浏览器或者用postman
            response.setContentType("application/vnd.ms-excel");
            response.setCharacterEncoding("utf-8");
            // 这里URLEncoder.encode可以防止中文乱码 当然和easyexcel没有关系
            String fileName = URLEncoder.encode(filename, "UTF-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
            EasyExcel.write(response.getOutputStream(), ExportUserDto.class).sheet("用户列表").doWrite(list);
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

    /**
     * @return
     * @author yl
     * @date 2020/9/28 0028 12:17
     * @Description //TODO VIP日志
     */
    @ApiOperation(value = "userLog", notes = "会员登录日志", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = UserLoginLogDto.class)
    })
    @ResponseBody
    @GetMapping("userLog")
    public Object userLog(@ApiParam(name = "pageNo", value = "页数 默认1") @RequestParam(required = false, defaultValue = "1") int pageNo,
                          @ApiParam(name = "pageSize", value = "每页数量 默认10") @RequestParam(required = false, defaultValue = "10") int pageSize,
                          @ApiParam(name = "phone", value = "手机号") @RequestParam(required = false) String phone) {
        try {
            if (pageNo <= 0) {
                pageNo = 1;
            }
            if (pageSize <= 0) {
                pageSize = 10;
            }

            List<UserLoginLogDto> loginLogDto = new ArrayList<>();
            List<Long> list = new ArrayList();
            if (StringUtils.isNotBlank(phone)) {
                List<User> userList = userService.getAllByPhone(phone.substring(1));
                if (CollectionUtils.isEmpty(userList)) {
                    return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL);
                }
                for (User user : userList) {
                    list.add(user.getId());
                }
                PageHelper.startPage(pageNo, pageSize);
                loginLogDto = userLoginLogService.getByPhone(list);

            } else {
                PageHelper.startPage(pageNo, pageSize);
                loginLogDto = userLoginLogService.getByPh();
            }
            if (!CollectionUtils.isEmpty(loginLogDto)) {
                for (UserLoginLogDto userLoginLogDto : loginLogDto) {
                    String phone1 = userLoginLogDto.getPhone();
                    if (null != phone1) {
                        String format = new DecimalFormat("00000000000").format(Long.parseLong(phone1));
                        userLoginLogDto.setPhone(format);
                    }
                }
            }
            PageInfo<UserLoginLogDto> page = new PageInfo<UserLoginLogDto>(loginLogDto);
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
     * 提币设置
     *
     * @param amountLimits
     * @return
     */
    @ResponseBody
    @GetMapping("out/torocus/limits")
    public Object outTorocusLimits(@RequestParam String userId,
                                   @RequestParam String amountLimits) {
        try {
            User modifyUser = new User();
            modifyUser.setId(Long.valueOf(userId));
            modifyUser.setTorocusOutLimits(new BigDecimal(amountLimits));
            modifyUser.setModifyed(new Date());
            userService.update(modifyUser);
            return MsgUtil.success();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }
}