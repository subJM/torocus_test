package com.brsx.torocus.admin.web.controller;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.admin.web.BaseController;
import com.brsx.torocus.common.enums.ResponseCode;
import com.brsx.torocus.common.response.ResultMsg;
import com.brsx.torocus.common.util.I18nMessageUtil;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.mapper.SysUserMapper;
import com.brsx.torocus.model.SysUser;
import com.brsx.torocus.model.SysUserWithdrawLog;
import com.brsx.torocus.model.User;
import com.brsx.torocus.model.UserWallet;
import com.brsx.torocus.service.IAddressGeneratorService;
import com.brsx.torocus.service.IAddressMigrationService;
import com.brsx.torocus.service.ISysUserService;
import com.brsx.torocus.service.ISysUserWithdrawLogService;
import com.brsx.torocus.service.IUserService;
import com.brsx.torocus.service.IUserWalletService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.util.StringUtil;
import io.swagger.annotations.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * 用户钱包表
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
@Api(value = "用户钱包表", tags = "用户钱包表")
@Controller
@RequestMapping("userWallet")
public class UserWalletController extends BaseController {

    private static final Logger logger = LoggerFactory.getLogger(UserWalletController.class);

    @Autowired
    private IUserWalletService userWalletService;

    @Autowired
    private ISysUserService sysUserService;

    @Autowired
    private IUserService userService;

    @Autowired
    private ISysUserWithdrawLogService sysUserWithdrawLogService;

    @Autowired(required = false)
    private IAddressGeneratorService addressGeneratorService;

    @Autowired(required = false)
    private IAddressMigrationService addressMigrationService;



    /**
     * 列表查询
     */
    @ApiOperation(value="列表查询", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200,message = "请求成功",response = UserWallet.class)
    })
    @ResponseBody
    @GetMapping("page")
    public Object page(@ApiParam(name = "pageNo",value = "页数 默认1") @RequestParam(required = false,defaultValue = "1") int pageNo,
                       @ApiParam(name = "pageSize",value = "每页数量 默认10") @RequestParam(required = false,defaultValue = "10") int pageSize) {

        List<UserWallet> list = new ArrayList<UserWallet>();
        try {
            if (pageNo <= 0) {
                pageNo = 1;
            }
            if (pageSize <= 0) {
                pageSize = 10;
            }

            Map<String, Object> pMap = new HashMap<String, Object>();

            PageHelper.startPage(pageNo, pageSize);
            list = userWalletService.getByMap(pMap);
            PageInfo<UserWallet> page = new PageInfo<UserWallet>(list);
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
    @ApiOperation(value="全部数据查询", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200,message = "请求成功",response = UserWallet.class)
    })
    @ResponseBody
    @GetMapping("all")
    public Object page() {

        List<UserWallet> list = new ArrayList<UserWallet>();
        try {

            list = userWalletService.getByMap(new HashMap<>());

        } catch (Exception e) {
            e.printStackTrace();
        }

        return MsgUtil.success(list);
    }

    /**
     * 详情
     */
    @ApiOperation(value="详情", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200,message = "请求成功",response = UserWallet.class)
    })
    @ResponseBody
    @GetMapping("view")
    public Object view(@ApiParam(name = "id", value = "主键ID",required = true) @RequestParam String id){

        try {
            UserWallet userWallet = userWalletService.getById(id);
            return MsgUtil.success(userWallet);
        }catch (Exception e){
            e.printStackTrace();
        }

        return MsgUtil.failure();
    }


    /**
     * 保存或者修改
     */
    @ApiOperation(value="保存或者修改 修改时主键ID必填", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200,message = "请求成功",response = ResultMsg.class)
    })
    @ResponseBody
    @PostMapping("store")
    public Object store(@RequestBody UserWallet userWallet){

        try {
            //TODO 具体业务自行补充
            if (null == userWallet.getId()) {
                userWalletService.create(userWallet);
            } else {
                userWalletService.update(userWallet);
            }

            return MsgUtil.success();
        }catch (Exception e){
            e.printStackTrace();
        }


        return MsgUtil.failure();
    }


    /**
     * 删除 多个用逗号分隔
     */
    @ApiOperation(value="删除 多个用逗号分隔", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200,message = "请求成功",response = ResultMsg.class)
    })
    @ResponseBody
    @PostMapping("remove")
    public Object remove(@ApiParam(name = "id", value = "主键ID 多个用逗号分隔",required = true) @RequestParam String id) {

        try {
            if(StringUtil.isEmpty(id)){
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg("select_more_than_one"));
            }
            String[] ids = id.split(",");
            for(String sid : ids){
                    userWalletService.delete(sid);
                //TODO 其他业务数据自行补充
            }

            return MsgUtil.success();
        }catch (Exception e){
            e.printStackTrace();
        }

        return MsgUtil.failure();
    }


    /**
     * 提现
     */
    @ApiOperation(value="提现", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200,message = "请求成功",response = ResultMsg.class)
    })
    @ResponseBody
    @PostMapping("withdrawCash")
    public Object withdrawCash(@RequestParam(required = false) String amount) {

        try {
            Long userId = this.getCurrentUserIdPc();
            SysUser sysUser = sysUserService.getById(userId.toString());
            String phone = sysUser.getPhone();
            if(phone == null){
                //没有绑定手机号
                return MsgUtil.failure(ResponseCode.SYS_USER_UNREG_GAME);
            }
            if(phone.startsWith("0")){
                phone = phone.substring(1);
            }
            User user = userService.getByPhone(phone);
            if(user == null){
                //用户没有注册torocus游戏
                return MsgUtil.failure(ResponseCode.SYS_USER_UNREG_GAME);
            }
            return userWalletService.startWithdrawCash(userId,user.getId(),amount);
        }catch (Exception e){
            e.printStackTrace();
        }

        return MsgUtil.failure();
    }

    /**
     * 提现
     */
    @ApiOperation(value="提现记录", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200,message = "请求成功",response = ResultMsg.class)
    })
    @ResponseBody
    @GetMapping("withdrawCash/page")
    public Object withdrawCashPage(@ApiParam(name = "pageNo",value = "页数 默认1") @RequestParam(required = false,defaultValue = "1") int pageNo,
                                   @ApiParam(name = "pageSize",value = "每页数量 默认10") @RequestParam(required = false,defaultValue = "10") int pageSize) {

        List<SysUserWithdrawLog> list = new ArrayList<>();
        try {
            if (pageNo <= 0) {
                pageNo = 1;
            }
            if (pageSize <= 0) {
                pageSize = 10;
            }

            Long userId = this.getCurrentUserIdPc();
            Map<String, Object> pMap = new HashMap<String, Object>();
            pMap.put("uid", userId);
            pMap.put("status", 1);
            PageHelper.startPage(pageNo, pageSize);
            list = sysUserWithdrawLogService.getByMap(pMap);
            PageInfo<SysUserWithdrawLog> page = new PageInfo<>(list);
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
     * 기존 유저 주소 마이그레이션 (관리자용)
     * Hot Wallet 공유 주소를 개별 주소로 마이그레이션
     * 
     * @param limit 한 번에 처리할 최대 유저 수 (null이면 모든 유저, 기본값: 100)
     * @return 마이그레이션된 유저 수
     */
    @ApiOperation(value="기존 유저 주소 마이그레이션", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @ResponseBody
    @PostMapping("migrate/addresses")
    public Object migrateUserAddresses(@ApiParam(name = "limit", value = "처리할 최대 유저 수 (기본값: 100)") 
                                       @RequestParam(required = false, defaultValue = "100") Integer limit) {
        try {
            if (addressGeneratorService == null) {
                return MsgUtil.failure("주소 생성 서비스가 설정되지 않았습니다");
            }
            
            if (limit != null && limit <= 0) {
                return MsgUtil.failure("limit은 1 이상이어야 합니다");
            }
            
            int migratedCount = addressGeneratorService.migrateExistingUserAddresses(limit);
            
            JSONObject result = new JSONObject();
            result.put("migratedCount", migratedCount);
            result.put("limit", limit);
            
            return MsgUtil.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            logger.error("==========유저 주소 마이그레이션 실패===========", e);
            return MsgUtil.failure("마이그레이션 실패: " + e.getMessage());
        }
    }

    /**
     * 가짜 주소 마이그레이션 (관리자용)
     * 가짜 주소를 감지하고 실제 메인넷 주소로 교체
     * 
     * @param limit 처리할 최대 레코드 수 (null이면 전체 처리, 기본값: 1000)
     * @return 마이그레이션 결과
     */
    @ApiOperation(value="가짜 주소 마이그레이션", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @ResponseBody
    @PostMapping("migrate/fake-addresses")
    public Object migrateFakeAddresses(@ApiParam(name = "limit", value = "처리할 최대 레코드 수 (기본값: 1000)") 
                                       @RequestParam(required = false, defaultValue = "1000") Integer limit) {
        try {
            if (addressMigrationService == null) {
                return MsgUtil.failure("주소 마이그레이션 서비스가 설정되지 않았습니다");
            }
            
            if (limit != null && limit <= 0) {
                return MsgUtil.failure("limit은 1 이상이어야 합니다");
            }
            
            logger.info("가짜 주소 마이그레이션 시작 - limit: {}", limit);
            IAddressMigrationService.MigrationResult result = addressMigrationService.migrateFakeAddressesToReal(limit);
            
            JSONObject response = new JSONObject();
            response.put("totalProcessed", result.getTotalProcessed());
            response.put("fakeAddressesFound", result.getFakeAddressesFound());
            response.put("addressesRegenerated", result.getAddressesRegenerated());
            response.put("failures", result.getFailures());
            
            logger.info("가짜 주소 마이그레이션 완료 - 처리: {}, 가짜 주소: {}, 재생성: {}, 실패: {}", 
                result.getTotalProcessed(), result.getFakeAddressesFound(), 
                result.getAddressesRegenerated(), result.getFailures());
            
            return MsgUtil.success(response);
        } catch (Exception e) {
            e.printStackTrace();
            logger.error("==========가짜 주소 마이그레이션 실패===========", e);
            return MsgUtil.failure("마이그레이션 실패: " + e.getMessage());
        }
    }

}
