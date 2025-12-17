package com.brsx.torocus.admin.web.controller;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.admin.web.BaseController;
import com.brsx.torocus.common.constant.BitCoinConstant;
import com.brsx.torocus.common.util.DateUtils;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.model.UserWalletBittsLog;
import com.brsx.torocus.service.IUserWalletBittsLogService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("admin/bit/trans")
public class AdminBitTransferController extends BaseController {

    private final static Logger logger = LoggerFactory.getLogger(AdminBitTransferController.class);

    @Autowired
    private IUserWalletBittsLogService userWalletBittsLogService;


    /**
     * 统计数据
     *
     * @return
     */
    @RequestMapping(value = "census", method = RequestMethod.GET)
    @ApiOperation(value = "census", notes = "统计数据", httpMethod = "GET")
    public Object getOutPage() {
        try {
            Map<String, BigDecimal> map = userWalletBittsLogService.getPlatInAndOutData();
            return MsgUtil.success(map);
        } catch (Exception e) {
            logger.info("-->>>>>>>>>>>>>>>>>>>>>>>>>错误>>>>>>>>>>>>>>>>>>>>>>>>>>>" + e);
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }


    /**
     * 提币记录
     *
     * @param pageSize
     * @param pageNo
     * @return
     */
    @RequestMapping(value = "out/page", method = RequestMethod.GET)
    @ApiOperation(value = "out/page", notes = "钱包日志列表", httpMethod = "GET")
    public Object getOutPage(@RequestParam(required = false, defaultValue = "1") Integer pageNo,
                             @RequestParam(required = false, defaultValue = "10") Integer pageSize,
                             @RequestParam(required = false) String phone,
                             @RequestParam(required = false) String addr,
                             @RequestParam(required = false) Integer bitCode,
                             @RequestParam(required = false) Long startTime,
                             @RequestParam(required = false) Long endTime) {


        List<UserWalletBittsLog> userWalletBittsLogList;
        try {
            if (pageNo <= 0) {
                pageNo = 1;
            }
            if (pageSize <= 0) {
                pageSize = 10;
            }

            Map<String, Object> pMap = new HashMap<>();
            pMap.put("inoutType", 2);
            if (StringUtils.isNotBlank(phone)) {
                pMap.put("phone", phone);
            }
            if (StringUtils.isNotBlank(addr)) {
                pMap.put("fromAddr", addr);
            }
            if (bitCode != null) {
                String bitName = null;
                // 4개 코인만 지원: USDT_TRC20, TRX, CNM, BNB
                switch (bitCode) {
                    case 1:
                        bitName = BitCoinConstant.BIT_TOROCUS_TRC20; // USDT_TRC20
                        break;
                    case 2:
                        bitName = BitCoinConstant.BIT_TRX; // TRX
                        break;
                    case 3:
                        bitName = BitCoinConstant.BIT_CNM; // CNM
                        break;
                    case 4:
                        bitName = BitCoinConstant.BIT_BSC; // BNB
                        break;
                    default:
                        logger.warn("지원하지 않는 코인 코드: {}", bitCode);
                        break;
                }
                if (bitName != null) {
                    pMap.put("bitName", bitName);
                }
            }
            if (startTime != null) {
                Date date = new Date(startTime);
                String startTimeStr = DateUtils.toString(date, "yyyy-MM-dd");
                pMap.put("startTime", startTimeStr.concat(" 00:00:00"));
            }
            if (endTime != null) {
                Date date = new Date(endTime);
                String endTimeStr = DateUtils.toString(date, "yyyy-MM-dd");
                pMap.put("endTime", endTimeStr.concat(" 23:59:59"));
            }
            PageHelper.startPage(pageNo, pageSize);
            userWalletBittsLogList = userWalletBittsLogService.getListByMap(pMap);

            PageInfo<UserWalletBittsLog> page = new PageInfo<>(userWalletBittsLogList);
            JSONObject result = new JSONObject();
            result.put("total", page.getTotal());
            result.put("pageSize", page.getPageSize());
            result.put("totalPage", page.getPages());
            result.put("list", page.getList());
            return MsgUtil.success(result);
        } catch (Exception e) {
            logger.error(">>>>>>>>>>>>>>>>>>>>>>>>>提币记录页面报错啦>>>>>>>>>>>>>>", e);
        }
        return MsgUtil.failure();
    }


    /**
     * 审批
     *
     * @param logId
     * @param code
     * @return
     */
    @RequestMapping(value = "handle", method = RequestMethod.POST)
    @ApiOperation(value = "handle", notes = "审批", httpMethod = "POST")
    public Object handle(@RequestParam Long logId,
                         @RequestParam Integer code) {
        try {
            Long adminId = getCurrentUserIdPc(); // 현재 관리자 ID 가져오기
            logger.info("출금审批 요청 - logId: {}, code: {}, adminId: {}", logId, code, adminId);
            return userWalletBittsLogService.handleTransfer(logId, code, adminId);
        } catch (Exception e) {
            logger.error("출금审批 오류 - logId: {}, code: {}", logId, code, e);
        }
        return MsgUtil.failure();
    }


    /**
     * 交易记录
     *
     * @param pageSize
     * @param pageNo
     * @return
     */
    @RequestMapping(value = "swap/page", method = RequestMethod.GET)
    @ApiOperation(value = "swap/page", notes = "钱包日志列表", httpMethod = "GET")
    public Object getSwapPage(@RequestParam(required = false, defaultValue = "1") Integer pageNo,
                              @RequestParam(required = false, defaultValue = "10") Integer pageSize,
                              @RequestParam(required = false) String phone,
                              @RequestParam(required = false) String fromAddr,
                              @RequestParam(required = false) String toAddr,
                              @RequestParam(required = false) Integer bitCode,
                              @RequestParam(required = false) Long startTime,
                              @RequestParam(required = false) Long endTime) {


        List<UserWalletBittsLog> userWalletBittsLogList;
        try {
            if (pageNo <= 0) {
                pageNo = 1;
            }
            if (pageSize <= 0) {
                pageSize = 10;
            }

            Map<String, Object> pMap = new HashMap<>();
            pMap.put("status", BitCoinConstant.STATUS_SUCCESS);
            if (StringUtils.isNotBlank(phone)) {
                pMap.put("phone", phone);
            }
            if (StringUtils.isNotBlank(fromAddr)) {
                pMap.put("fromAddr", fromAddr);
            }
            if (StringUtils.isNotBlank(toAddr)) {
                pMap.put("toAddr", toAddr);
            }
            if (bitCode != null) {
                String bitName = null;
                // 4개 코인만 지원: USDT_TRC20, TRX, CNM, BNB
                switch (bitCode) {
                    case 1:
                        bitName = BitCoinConstant.BIT_TOROCUS_TRC20; // USDT_TRC20
                        break;
                    case 2:
                        bitName = BitCoinConstant.BIT_TRX; // TRX
                        break;
                    case 3:
                        bitName = BitCoinConstant.BIT_CNM; // CNM
                        break;
                    case 4:
                        bitName = BitCoinConstant.BIT_BSC; // BNB
                        break;
                    default:
                        logger.warn("지원하지 않는 코인 코드: {}", bitCode);
                        break;
                }
                if (bitName != null) {
                    pMap.put("bitName", bitName);
                }
            }
            if (startTime != null) {
                Date date = new Date(startTime);
                String startTimeStr = DateUtils.toString(date, "yyyy-MM-dd");
                pMap.put("startTime", startTimeStr.concat(" 00:00:00"));
            }
            if (endTime != null) {
                Date date = new Date(endTime);
                String endTimeStr = DateUtils.toString(date, "yyyy-MM-dd");
                pMap.put("endTime", endTimeStr.concat(" 23:59:59"));
            }
            PageHelper.startPage(pageNo, pageSize);
            userWalletBittsLogList = userWalletBittsLogService.getSwapListByMap(pMap);

            PageInfo<UserWalletBittsLog> page = new PageInfo<>(userWalletBittsLogList);
            JSONObject result = new JSONObject();
            result.put("total", page.getTotal());
            result.put("pageSize", page.getPageSize());
            result.put("totalPage", page.getPages());
            result.put("list", page.getList());
            return MsgUtil.success(result);
        } catch (Exception e) {
            logger.error(">>>>>>>>>>>>>>>>>>>>>>>>>交易记录页面报错啦>>>>>>>>>>>>>>", e);
        }
        return MsgUtil.failure();
    }


    /*
    @GetMapping("swap/page/export")
    @ApiOperation(value = "swap/page/export", notes = "交易列表导出", httpMethod = "GET")
    public Object swapPageExport(@RequestParam(required = false) String phone,
                                 @RequestParam(required = false) String fromAddr,
                                 @RequestParam(required = false) String toAddr,
                                 @RequestParam(required = false) Integer bitCode,
                                 @RequestParam(required = false) Long startTime,
                                 @RequestParam(required = false) Long endTime,
                                 HttpServletResponse response) {

        List<UserWalletBittsLog> userWalletBittsLogList;
        try {
            Map<String, Object> pMap = new HashMap<>();
            pMap.put("status", BitCoinConstant.STATUS_SUCCESS);
            if (StringUtils.isNotBlank(phone)) {
                pMap.put("phone", phone);
            }
            if (StringUtils.isNotBlank(fromAddr)) {
                pMap.put("fromAddr", fromAddr);
            }
            if (StringUtils.isNotBlank(toAddr)) {
                pMap.put("toAddr", toAddr);
            }
            if (bitCode != null) {
                String bitName = null;
                // 4개 코인만 지원: USDT_TRC20, TRX, CNM, BNB
                switch (bitCode) {
                    case 1:
                        bitName = BitCoinConstant.BIT_TOROCUS_TRC20; // USDT_TRC20
                        break;
                    case 2:
                        bitName = BitCoinConstant.BIT_TRX; // TRX
                        break;
                    case 3:
                        bitName = BitCoinConstant.BIT_CNM; // CNM
                        break;
                    case 4:
                        bitName = BitCoinConstant.BIT_BSC; // BNB
                        break;
                    default:
                        logger.warn("지원하지 않는 코인 코드: {}", bitCode);
                        break;
                }
                if (bitName != null) {
                    pMap.put("bitName", bitName);
                }
            }
            if (startTime != null) {
                Date date = new Date(startTime);
                String startTimeStr = DateUtils.toString(date, "yyyy-MM-dd");
                pMap.put("startTime", startTimeStr.concat(" 00:00:00"));
            }
            if (endTime != null) {
                Date date = new Date(endTime);
                String endTimeStr = DateUtils.toString(date, "yyyy-MM-dd");
                pMap.put("endTime", endTimeStr.concat(" 23:59:59"));
            }
            userWalletBittsLogList = userWalletBittsLogService.getSwapListByMap(pMap);
            if (!CollectionUtils.isEmpty(userWalletBittsLogList)) {
                for (UserWalletBittsLog userWalletBittsLogDto : userWalletBittsLogList) {
                    String inoutType = userWalletBittsLogDto.getInoutType();
                    switch (inoutType) {
                        case BitCoinConstant.OP_IN:
                            userWalletBittsLogDto.setInoutType("in");
                            break;
                        case BitCoinConstant.OP_OUT:
                            userWalletBittsLogDto.setInoutType("out");
                            break;
                    }
                }
            }
            String fileName = ExcelUtil.encodingFilename();
            response.setContentType("application/vnd.ms-excel");
            response.setCharacterEncoding("utf-8");
            fileName = URLEncoder.encode(fileName, "utf-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName);
            EasyExcel.write(response.getOutputStream(), UserBitTransferSwapDto.class).sheet("sheet1").doWrite(userWalletBittsLogList);
            return MsgUtil.success();
        } catch (Exception e) {
            e.printStackTrace();
            response.reset();
            response.setContentType("application/json");
            response.setCharacterEncoding("utf-8");
            Map<String, String> map = new HashMap<String, String>();
            map.put("status", "failure");
            map.put("message", "下载文件失败" + e.getMessage());
            return MsgUtil.failure(JSON.toJSONString(map));
        }
    }

    @GetMapping("out/page/export")
    @ApiOperation(value = "out/page/export", notes = "审批列表导出", httpMethod = "GET")
    public Object outPageExport(@RequestParam(required = false) String phone,
                                @RequestParam(required = false) String addr,
                                @RequestParam(required = false) Integer bitCode,
                                @RequestParam(required = false) Long startTime,
                                @RequestParam(required = false) Long endTime,
                                HttpServletResponse response) {

        List<UserWalletBittsLog> userWalletBittsLogList;
        try {
            Map<String, Object> pMap = new HashMap<>();
            pMap.put("inoutType", 2);
            if (StringUtils.isNotBlank(phone)) {
                pMap.put("phone", phone);
            }
            if (StringUtils.isNotBlank(addr)) {
                pMap.put("fromAddr", addr);
            }
            if (bitCode != null) {
                String bitName = null;
                // 4개 코인만 지원: USDT_TRC20, TRX, CNM, BNB
                switch (bitCode) {
                    case 1:
                        bitName = BitCoinConstant.BIT_TOROCUS_TRC20; // USDT_TRC20
                        break;
                    case 2:
                        bitName = BitCoinConstant.BIT_TRX; // TRX
                        break;
                    case 3:
                        bitName = BitCoinConstant.BIT_CNM; // CNM
                        break;
                    case 4:
                        bitName = BitCoinConstant.BIT_BSC; // BNB
                        break;
                    default:
                        logger.warn("지원하지 않는 코인 코드: {}", bitCode);
                        break;
                }
                if (bitName != null) {
                    pMap.put("bitName", bitName);
                }
            }
            if (startTime != null) {
                Date date = new Date(startTime);
                String startTimeStr = DateUtils.toString(date, "yyyy-MM-dd");
                pMap.put("startTime", startTimeStr.concat(" 00:00:00"));
            }
            if (endTime != null) {
                Date date = new Date(endTime);
                String endTimeStr = DateUtils.toString(date, "yyyy-MM-dd");
                pMap.put("endTime", endTimeStr.concat(" 23:59:59"));
            }
            userWalletBittsLogList = userWalletBittsLogService.getListByMap(pMap);
            String fileName = ExcelUtil.encodingFilename();
            response.setContentType("application/vnd.ms-excel");
            response.setCharacterEncoding("utf-8");
            fileName = URLEncoder.encode(fileName, "utf-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName);
            EasyExcel.write(response.getOutputStream(), UserBitTransferOutDto.class).sheet("sheet1").doWrite(userWalletBittsLogList);
            return MsgUtil.success();
        } catch (Exception e) {
            e.printStackTrace();
            response.reset();
            response.setContentType("application/json");
            response.setCharacterEncoding("utf-8");
            Map<String, String> map = new HashMap<String, String>();
            map.put("status", "failure");
            map.put("message", "下载文件失败" + e.getMessage());
            return MsgUtil.failure(JSON.toJSONString(map));
        }
    }
    */
}
