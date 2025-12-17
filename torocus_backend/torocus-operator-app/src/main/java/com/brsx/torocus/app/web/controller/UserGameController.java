package com.brsx.torocus.app.web.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.app.web.BaseController;
import com.brsx.torocus.common.cache.SysConfigCache;
import com.brsx.torocus.common.constant.CommonConstants;
import com.brsx.torocus.common.enums.ResponseCode;
import com.brsx.torocus.common.enums.SysConfigEnum;
import com.brsx.torocus.common.enums.UserGameLogEnum;
import com.brsx.torocus.common.resource.WebSocketResource;
import com.brsx.torocus.common.response.ResultMsg;
import com.brsx.torocus.common.util.I18nMessageUtil;
import com.brsx.torocus.common.util.ImChatMsgUtil;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.dto.OutGameOglBillDto;
import com.brsx.torocus.dto.UserFriendDto;
import com.brsx.torocus.dto.UserGameLogDto;
import com.brsx.torocus.mapper.UserGameDepositCfgMapper;
import com.brsx.torocus.mapper.UserOutGameLogMapper;
import com.brsx.torocus.model.*;
import com.brsx.torocus.service.*;
import com.brsx.torocus.task.LinkMsgTask;
import io.swagger.annotations.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.socket.WebSocketSession;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;

@Api(tags = "用户游戏相关api")
@RestController
@RequestMapping("user/game")
public class UserGameController extends BaseController {

    @Autowired
    private IUserGameLogService userGameLogService;

    @Autowired
    private IUserFriendService userFriendService;

    @Autowired
    private IPrivateMsgService privateMsgService;
    @Autowired
    private IOutGameOglBillService outGameOglBillService;
    @Autowired
    private IUserWalletService userWalletService;
    @Autowired
    private UserGameDepositCfgMapper userGameDepositCfgMapper;
    @Autowired
    private IUserGameService userGameService;
    @Autowired
    private ISysUserRebateLogService sysUserRebateLogService;
    @Autowired
    private ThreadPoolTaskScheduler threadPoolTaskScheduler;


    /**
     * 发送游戏邀请
     *
     * @return
     */
    @ApiOperation(value = "发送游戏邀请", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @PostMapping("invite")
    public Object sendGameInvite(@ApiParam(name = "gameName", value = "游戏名称", required = true) @RequestParam String gameName,
                                 @ApiParam(name = "recipientId", value = "接收人id", required = true) @RequestParam String recipientId) {
        try {
            Long senderId = this.getCurrentUserIdApp();
            Map<String, Object> pMap = new HashMap<String, Object>();
            pMap.put("uid", recipientId);
            pMap.put("fid", senderId);
            List<UserFriendDto> userFriendDtoList = userFriendService.getByUidAndFid(pMap);
            WebSocketSession rpSession;
            JSONObject bigData = new JSONObject();
            bigData.put("type", CommonConstants.WEB_SOCKET_MSG_TYPE_PRIVATE);
            JSONObject data = new JSONObject();
            PrivateMsg privateMsg = new PrivateMsg();
            if (userFriendDtoList.size() > 0) {
                privateMsg.setUid(senderId);
                privateMsg.setRuid(Long.valueOf(recipientId));
                privateMsg.setCreated(new Date());
                privateMsg.setType(CommonConstants.MESSAGE_TYPE_RECIVE_GAME);
                privateMsg.setIsPush(CommonConstants.MESSAGE_PUSH_STATUS_FAIL);
                privateMsg.setContent("{\"depositAmount\":1000,\"gameName\":\"" + gameName + "\"}");
                Map<String, Object> rMap = privateMsgService.createGameMsg(privateMsg);
                if (rMap != null) {
                    Long msgId = (Long) rMap.get("msgId");
                    Long gameLogId = (Long) rMap.get("gameLogId");
                    BigDecimal depositAmount = (BigDecimal) rMap.get("depositAmount");
                    Integer gameStatus = (Integer) rMap.get("gameStatus");
                    Long interval = (Long) rMap.get("interval");
                    data.put("msgId", msgId);
                    data.put("msgType", privateMsg.getType());
                    data.put("gameLogId", gameLogId);
                    data.put("created", privateMsg.getCreated());
                    data.put("depositAmount", depositAmount);
                    data.put("gameStatus", gameStatus);
                    data.put("gameName", gameName);
                    data.put("uid", senderId);
                    data.put("ruid", recipientId);
                    data.put("interval", interval);
                    rpSession = WebSocketResource.getSessionApp(recipientId);
                } else {
                    return MsgUtil.failure("网络异常,请稍后重试");
                }
            } else {
                String notFriendsTip = (String) SysConfigCache.getVal(SysConfigEnum.NOT_FRIENDS_TIP.code());
                privateMsg.setContent(notFriendsTip != null ? notFriendsTip : "你还不是他（她）朋友。请先发送朋友验证请求，对方验证通过后，才能聊天。");
                privateMsg.setUid(Long.valueOf(recipientId));
                privateMsg.setRuid(senderId);
                privateMsg.setIsPush(CommonConstants.MESSAGE_PUSH_STATUS_FAIL);
                privateMsg.setCreated(new Date());
                privateMsg.setType(CommonConstants.MESSAGE_TYPE_NOT_FRIENDS);
                privateMsgService.create(privateMsg);
                rpSession = WebSocketResource.getSessionApp(senderId.toString());
                data.put("senderId", recipientId);
                data.put("recipientId", senderId);
                data.put("msgId", privateMsg.getId());
                data.put("msgType", privateMsg.getType());
                data.put("msg", privateMsg.getContent());
                data.put("created", privateMsg.getCreated());
            }
            if (rpSession != null) {
                try {
                    WebSocketResource.sendMessage(rpSession, ImChatMsgUtil.linkMessage(data));
                    bigData.put("data", data);
                    Calendar c = Calendar.getInstance();
                    c.add(Calendar.SECOND, 5);
                    threadPoolTaskScheduler.schedule(new LinkMsgTask(privateMsg.getId(), bigData, 1, I18nMessageUtil.getLocale()), c.getTime());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
/*
            if(rpSession != null) {
                try {
                    WebSocketResource.sendMessage(rpSession, ImChatMsgUtil.privateMessage(data));
                    //更新推送状态
                    PrivateMsg modify = new PrivateMsg();
                    modify.setId(privateMsg.getId());
                    modify.setIsPush(CommonConstants.MESSAGE_PUSH_STATUS_SUCCESS);
                    modify.setModifyed(new Date());
                    privateMsgService.update(modify);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
*/
            return MsgUtil.success(data);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }

    /**
     * 确认是否游戏
     *
     * @param gameLogId
     * @return
     */
    @ApiOperation(value = "确认是否游戏", notes = "确认是否游戏", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @RequestMapping(value = "confirm", method = RequestMethod.POST)
    public Object sendMessage(@ApiParam(name = "gameLogId", value = "游戏记录id", required = true) @RequestParam String gameLogId,
                              @ApiParam(name = "status", value = "1同意2拒绝", required = true) @RequestParam Integer status) {
        try {
            UserGameLog userGameLog = userGameLogService.getObjById(gameLogId);
            UserGameLog modify = new UserGameLog();
            modify.setId(userGameLog.getId());
            modify.setStartUid(userGameLog.getStartUid());
            modify.setRecUid(userGameLog.getRecUid());
            //押金
            BigDecimal depositAmount = userGameLog.getDepositAmount();
            modify.setDepositAmount(userGameLog.getDepositAmount());
            if (status == 1) {
                UserWallet recUserWallet = userWalletService.getUserWalletByUid(userGameLog.getRecUid());
                if (recUserWallet.getGameBalance().compareTo(depositAmount) < 0) {
                    return MsgUtil.failure("钱包余额不足,扣减押金失败");
                }
                UserWallet startUserWallet = userWalletService.getUserWalletByUid(userGameLog.getStartUid());
                if (startUserWallet.getGameBalance().compareTo(depositAmount) < 0) {
                    return MsgUtil.failure("游戏发起人钱包余额不足,扣减押金失败");
                }
                //同意
                modify.setStatus(Integer.valueOf(UserGameLogEnum.STATUS_1.code()));
                Calendar c = Calendar.getInstance();
                modify.setStartTime(c.getTime());
                c.add(Calendar.MINUTE, 10);
                modify.setEndTime(c.getTime());
                return userGameLogService.modifyGameLogObjAndWalletById(modify);
            } else {
                //拒绝
                modify.setStatus(Integer.valueOf(UserGameLogEnum.STATUS_2.code()));
                userGameLogService.modify(modify);
                return MsgUtil.success();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }

    /**
     * 游戏列表
     *
     * @return
     */
    @ApiOperation(value = "内部游戏列表", notes = "游戏列表", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @RequestMapping(value = "gameList", method = RequestMethod.GET)
    public Object gameList(@ApiParam(name = "gameLogId", value = "游戏记录id", required = false) @RequestParam String gameName) {
        try {
            Map<String, Object> map = new HashMap<String, Object>();
            Long userId = getCurrentUserIdApp();
            map.put("uid", userId);
            if (StringUtils.isNotBlank(gameName)) {
                map.put("gameName", gameName);
            }
            List<UserGameLogDto> userGameLogList = userGameLogService.getObjByUserId(map);
            return MsgUtil.success(userGameLogList);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }

    /**
     * @Description: //TODO
     * @param:
     * @return:
     * @author: yl
     * @date: 2020/12/4 0004 17:44
     */
    @ApiOperation(value = "外部游戏列表", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @RequestMapping(value = "outGameList", method = RequestMethod.GET)
    public Object outGameList(@ApiParam(name = "gameName", value = "游戏名称", required = false) @RequestParam(required = false) String gameName) {
        try {
            Map<String, Object> map = new HashMap<String, Object>();
            Long userId = getCurrentUserIdApp();
            map.put("uid", userId);
            if (StringUtils.isNotBlank(gameName)) {
                map.put("gameName", gameName);
            }

            OutGameOglBillDto outGameOglBillDto = new OutGameOglBillDto();
            outGameOglBillDto.setGameName("sanguo");
            outGameOglBillDto.setId(165468l);
            outGameOglBillDto.setStatus(1);
            outGameOglBillDto.setDepositAmount(new BigDecimal("6876.636"));
            outGameOglBillDto.setStartUid(10l);
            outGameOglBillDto.setEndTime(new Date());
            outGameOglBillDto.setWinAmount(new BigDecimal("99845.363"));
            outGameOglBillDto.setStartTime(new Date());
            List<OutGameOglBillDto> list = new ArrayList<>();
            list.add(outGameOglBillDto);
            return MsgUtil.success(list);
//            return MsgUtil.success(outGameOglBillService.getOutGame(map));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }
    /**
     * 等待加入的游戏列表
     * @return

     @ApiOperation(value = "等待加入的游戏列表", notes = "等待加入的游戏列表", httpMethod = "GET")
     @ApiResponses({
     @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
     })
     @RequestMapping(value = "gameWaitList",method = RequestMethod.GET)
     public Object gameWaitList() {
     try {
     Long userId = getCurrentUserIdApp();
     List<UserGameLog> userGameLogList = userGameLogService.getWaitObjByUserId(userId);
     List<UserGameLog> userGameLogDtoList = new ArrayList<>();
     for (UserGameLog userGameLog :userGameLogList){
     UserGameLogDto userGameLogDto = new UserGameLogDto();
     BeanUtils.copyProperties(userGameLog,userGameLogDto);
     if(userGameLog.getStartUid().longValue() == userId.longValue()){
     userGameLogDto.setSelfCreate(1);
     }
     userGameLogDtoList.add(userGameLogDto);
     }
     return MsgUtil.success(userGameLogDtoList);
     } catch (Exception e) {
     e.printStackTrace();
     }
     return MsgUtil.failure();
     }*/


    /**
     * 提交游戏时间
     *
     * @param gameLogId
     * @return
     */
    @ApiOperation(value = "提交游戏时间", notes = "提交游戏时间", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @RequestMapping(value = "submit", method = RequestMethod.POST)
    public Object submitGame(@ApiParam(name = "gameLogId", value = "游戏记录id", required = true) @RequestParam String gameLogId,
                             @ApiParam(name = "gameScore", value = "游戏分数", required = true) @RequestParam Integer gameScore) {

        try {
            //用户id
            Long userId = getCurrentUserIdApp();
            UserGameLog userGameLog = userGameLogService.getObjById(gameLogId);
            Long startUid = userGameLog.getStartUid();
            Long recUid = userGameLog.getRecUid();
            Integer startUidScore = userGameLog.getStartUidScore();
            Integer recUidScore = userGameLog.getRecUidScore();
            UserGameLog modify = new UserGameLog();
            modify.setId(userGameLog.getId());
            modify.setStartUid(userGameLog.getStartUid());
            modify.setRecUid(userGameLog.getRecUid());
            modify.setStatus(userGameLog.getStatus());
            modify.setDepositAmount(userGameLog.getDepositAmount());
            if (startUid.longValue() == userId.longValue()) {
                //当前用户是游戏发起人
                modify.setStartUidScore(gameScore);
                if (recUidScore != null) {
                    if (gameScore.compareTo(recUidScore) > 0) {
                        modify.setWinUid(userId);
                        modify.setLossUid(recUid);
                    } else if (gameScore.compareTo(recUidScore) < 0) {
                        modify.setWinUid(recUid);
                        modify.setLossUid(userId);
                    }
                    modify.setStatus(Integer.valueOf(UserGameLogEnum.STATUS_3.code()));
                }
            } else {
                modify.setRecUidScore(gameScore);
                if (startUidScore != null) {
                    if (gameScore.compareTo(startUidScore) > 0) {
                        modify.setWinUid(userId);
                        modify.setLossUid(startUid);
                    } else if (gameScore.compareTo(startUidScore) < 0) {
                        modify.setWinUid(startUid);
                        modify.setLossUid(userId);
                    }
                    modify.setStatus(Integer.valueOf(UserGameLogEnum.STATUS_3.code()));
                }
            }

            userGameLogService.finishGameLogObjAndWalletById(modify);

            return MsgUtil.success();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }

    /**
     * 获取游戏记录详情
     *
     * @return
     */
    @ApiOperation(value = "获取游戏记录详情", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @GetMapping("detail")
    public Object gameLogDetail(@ApiParam(name = "gameLogId", value = "游戏记录id", required = true) @RequestParam String gameLogId) {
        try {
            Date now = new Date();
            Long userId = this.getCurrentUserIdApp();
            UserGameLog userGameLog = userGameLogService.getObjById(gameLogId);
            if (userGameLog.getStatus().toString().equals(UserGameLogEnum.STATUS_99.code())) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg("gameover"));
            }
            if (now.after(userGameLog.getExpTime())
                    && userGameLog.getStatus().toString().equals(UserGameLogEnum.STATUS_0.code())) {
                UserGameLog gameLogModify = new UserGameLog();
                gameLogModify.setId(userGameLog.getId());
                gameLogModify.setStatus(Integer.valueOf(UserGameLogEnum.STATUS_99.code()));
                gameLogModify.setModified(now);
                userGameLogService.modify(gameLogModify);
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg("gameover"));
            }
            if (userGameLog.getStatus().toString().equals(UserGameLogEnum.STATUS_3.code())) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg("gameover"));
            }
            if (userGameLog != null) {
                if ((userGameLog.getStartUid().longValue() == userId.longValue() && userGameLog.getStartUidScore() != null) ||
                        (userGameLog.getRecUid().longValue() == userId.longValue() && userGameLog.getRecUidScore() != null)) {
                    return MsgUtil.failure(I18nMessageUtil.getI18nMsg("readySettle"));
                }
                return MsgUtil.success(userGameLog);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }


    @ApiOperation(value = "游戏押金配置列表", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @GetMapping("deposit/cfg")
    public Object depositCfg() {
        try {
            Map<String, Object> map = new HashMap<String, Object>();
            List<UserGameDepositCfg> list = userGameDepositCfgMapper.selectByMap(map);

            JSONObject result = new JSONObject();

            String serviceRate = SysConfigCache.getVal(SysConfigEnum.GAME_SERVICE_RATE.code()).toString();

            result.put("serviceRate", serviceRate);

            JSONArray listCfg = new JSONArray();
            result.put("listCfg", listCfg);
            for (UserGameDepositCfg cfg : list) {
                JSONObject cfgObj = new JSONObject();
                BigDecimal deposit = cfg.getDeposit();
                cfgObj.put("deposit", deposit.toPlainString());
                BigDecimal totalDeposit = deposit.multiply(BigDecimal.valueOf(2));
                BigDecimal ifWin = totalDeposit.subtract(totalDeposit.multiply(new BigDecimal(serviceRate)));
                cfgObj.put("ifWin", ifWin);

                listCfg.add(cfgObj);
            }

            return MsgUtil.success(result);
        } catch (Exception e) {
            return MsgUtil.failure();
        }
    }


    @ApiOperation(value = "随机游戏匹配", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @PostMapping("random/match")
    public Object randomGameMatch(@RequestBody Map<String, String> map) {
        try {

            String gameName = map.get("gameName");
            String deposit = map.get("deposit");

            if (StringUtils.isBlank(gameName) || StringUtils.isBlank(deposit)) {
                return MsgUtil.failure(ResponseCode.PPWD_NULL);
            }
            Long startUid = this.getCurrentUserIdApp();
            map.put("startUid", startUid.toString());

            return userGameService.randomGameMatch(map);
        } catch (Exception e) {
            return MsgUtil.failure();
        }
    }

    @ApiOperation(value = "随机游戏开始通知", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @GetMapping("random/start")
    public Object randomStart(@RequestParam String gameLogId) {
        try {
            UserGameLog gameLog = userGameLogService.getObjById(gameLogId);
            Long startUid = gameLog.getStartUid();

            WebSocketSession webSocketSession = WebSocketResource.getSessionApp(startUid.toString());

            List<String> diceList = Arrays.asList("W", "L", "W", "L", "L", "L", "L", "L", "W", "L");

            Collections.shuffle(diceList);

            String diceStr = diceList.get(0);

            JSONObject content = new JSONObject();

            content.put("result", diceStr);
            content.put("gameLogId", gameLogId);

            content.put("starScore", 0);
            content.put("recScore", 0);

            //WebSocketResource.sendMessage(webSocketSession, ImChatMsgUtil.rdGameScoreChangeMessage(content));

            return MsgUtil.success(content);
        } catch (Exception e) {
            return MsgUtil.failure();
        }
    }

    @ApiOperation(value = "随机游戏结果", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @PostMapping("random/result")
    public Object randomGameResult(@RequestBody Map<String, String> map) {
        try {
            String gameLogId = map.get("gameLogId");
            String gameScore = map.get("gameScore");
            String recScore = map.get("recScore");

            if (StringUtils.isBlank(gameLogId) || StringUtils.isBlank(gameScore) || StringUtils.isBlank(recScore)) {
                return MsgUtil.failure(ResponseCode.PPWD_NULL);
            }

            return userGameService.randomGameResult(map);
        } catch (Exception e) {
            return MsgUtil.failure();
        }
    }


    @Autowired
    private IUserWalletBittsLogService logService;
    @RequestMapping(value = "sguo", method = RequestMethod.GET)
    public Object outGameSguo(@ApiParam(name = "inoutType", value = "游戏类型", required = false) @RequestParam(required = false) Integer inoutType) {
        Map<String, Object> map = new HashMap<String, Object>();
        Long userId = getCurrentUserIdApp();
        map.put("uid", userId);
        map.put("inoutType", inoutType);
        List<UserWalletBittsLog> list =  logService.getListByMap(map);
        List<UserWalletBittsLogSguo> listRs = new ArrayList<>();
        for(UserWalletBittsLog ss : list){
            UserWalletBittsLogSguo sguo = new UserWalletBittsLogSguo();
            sguo.setCreated(ss.getCreated());
            sguo.setBitAmount(ss.getBitAmount());
            if(ss.getStatus().equals("success")){
                sguo.setStatus(1);
            }else {
                sguo.setStatus(0);
            }
            listRs.add(sguo);
        }
        return MsgUtil.success(listRs);
    }


    @ApiOperation(value = "石头剪刀布小游戏", httpMethod = "POST")
    @ApiResponses({@ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)})
    @PostMapping("finger/guessing")
    public Object fingerGuessing(@RequestBody UserGameLog userGameLog) {
        try {
            Long startUid = this.getCurrentUserIdApp();
            userGameLog.setStartUid(startUid);
            return userGameService.fingerGuessing(userGameLog);
        } catch (Exception e) {
            return MsgUtil.failure();
        }
    }
}
