package com.torocus23.network;


import com.torocus23.im.model.AttributesBean;
import com.torocus23.im.model.CheckPrivateRedpackageBean;
import com.torocus23.im.model.CheckRedpackageBean;
import com.torocus23.im.model.GroupApplyBean;
import com.torocus23.im.model.GroupBean;
import com.torocus23.im.model.GroupDetailsBean;
import com.torocus23.im.model.MessageInfo;
import com.torocus23.im.model.MsgGameBean;
import com.torocus23.im.model.MyGameBean;
import com.torocus23.im.model.OddsBean;
import com.torocus23.im.model.RequstCreateGroupBean;
import com.torocus23.im.model.SendGroupRedPackets;
import com.torocus23.im.model.SendGroupRedPacketsBean;
import com.torocus23.im.model.SendPrivateRedPacketsBean;
import com.torocus23.im.model.WithdrawalAllocationBean;
import com.torocus23.model.ApplyBean;
import com.torocus23.model.AssetsBean;
import com.torocus23.model.BannerBean;
import com.torocus23.model.BaseInfo;
import com.torocus23.model.BillBean;
import com.torocus23.model.BitBean;
import com.torocus23.model.Contact;
import com.torocus23.model.DepositBean;
import com.torocus23.model.EarningsBean;
import com.torocus23.model.FriendBean;
import com.torocus23.model.GameListBean;
import com.torocus23.model.GameMatchResultBean;
import com.torocus23.model.GameReslutBean;
import com.torocus23.model.GameResultBean;
import com.torocus23.model.K01_swapLogs;
import com.torocus23.model.K01_swapMoney;
import com.torocus23.model.NoticeBean;
import com.torocus23.model.RandomMatchBean;
import com.torocus23.model.RequstModifyUserBean;
import com.torocus23.model.RequstRandomMatchBean;
import com.torocus23.model.RequstRegisterBean;
import com.torocus23.model.RequstResultBean;
import com.torocus23.model.SearchBean;
import com.torocus23.model.TelPhoneBean;
import com.torocus23.model.UserBean;
import com.torocus23.model.VersionBean;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import io.reactivex.Observable;
import okhttp3.MultipartBody;
import retrofit2.http.Body;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Query;
import retrofit2.http.QueryMap;

public interface ApiService {

    //获取版本号
    @GET("sysConfig/sys/config/run/info")
    Observable<BaseInfo<VersionBean>> getVersion();

    //注册
    @POST("app/userReg/register")
    io.reactivex.Observable<BaseInfo<String>> register(@Body RequstRegisterBean requstRegisterBean);

    //账号密码登录
    @POST("app/user/login")
    @FormUrlEncoded
    io.reactivex.Observable<BaseInfo<UserBean>> accountLogin(@Field("account") String account, @Field("password") String password, @Field("type") int type);

    //验证码登录
    @POST("app/user/loginBySms")
    @FormUrlEncoded
    io.reactivex.Observable<BaseInfo<UserBean>> codeLogin(@Field("account") String account, @Field("smsCode") String smsCode, @Field("type") int type);

    //忘记密码
    @POST("app/userReg/forgotpwd")
    io.reactivex.Observable<BaseInfo<String>> forget(@Body RequstRegisterBean requstRegisterBean);

    //修改登录密码
    @POST("system/modify/cypher")
    @FormUrlEncoded
    io.reactivex.Observable<BaseInfo<Object>> modifyPw(@Field("oldPwd") String oldPwd, @Field("newPwd") String newPwd,@Header("sessionId") String sessionId);

    //发送短信
    @GET("app/sms/sendMsg")
    io.reactivex.Observable<BaseInfo<Object>> sendMsg(@Query("phoneNum") String phoneNum,@Query("areaCode") String areaCode);

    //이메일 인증코드 발송
    @GET("app/sms/sendEmailCode")
    io.reactivex.Observable<BaseInfo<String>> sendEmailCode(@Query("email") String email);

    //退出登录
    @GET("app/user/logout")
    io.reactivex.Observable<BaseInfo<Object>> logout(@Header("sessionId")String sessionId);

    //上传图片
    @POST("pub/file/upload")
    @Multipart
    io.reactivex. Observable<BaseInfo<String>> uploadFile(@Part() MultipartBody.Part file, @QueryMap HashMap<String, String> map , @Header("sessionId") String sessionId);

    //上传语音文件
    @POST("pub/file/upload/voice")
    @Multipart
    io.reactivex. Observable<BaseInfo<String>> uploadVoiceFile(@Part() MultipartBody.Part file , @Header("sessionId") String sessionId);

    //修改个人信息（头像、昵称、性别）
    @POST("user/updateInfo")
    io.reactivex.Observable<BaseInfo<String>> modifyPersonalInfo(@Body RequstModifyUserBean requstModifyUserBean, @Header("sessionId")String sessionId);

    //获取用户信息
    @GET("user/me")
    io.reactivex.Observable<BaseInfo<UserBean>> getUserInfo(@Header("sessionId")String sessionId);

    //添加好友搜索
    @GET("userAddressBook/searchNewFriend")
    io.reactivex.Observable<BaseInfo<FriendBean>> searchNewFriend(@Query("idAndPhone")String idAndPhone, @Header("sessionId")String sessionId);

    //添加好友
    @POST("userAddressBook/addFriend")
    @FormUrlEncoded
    io.reactivex.Observable<BaseInfo<Object>> addFriend(@Field("searchId")String searchId,
                                                        @Field("note")String note,
                                                        @Field("applyRemark")String applyRemark,
                                                        @Header("sessionId")String sessionId);

    //通讯录列表
    @GET("userAddressBook/friendPage")
    io.reactivex.Observable<BaseInfo<List<Contact>>> getFriendList(@Header("sessionId")String sessionId);

    //获取好友申请列表
    @GET("userAddressBook/applyLog")
    io.reactivex.Observable<BaseInfo<List<ApplyBean>>> getApplyList(@Header("sessionId") String sessionId);

    //获取群列表
    @GET("userAddressBook/groupPage")
    io.reactivex.Observable<BaseInfo<List<GroupBean>>> getGroupList(@Header("sessionId") String sessionId);

    //处理好友申请
    @POST("userAddressBook/handle/addApply")
    @FormUrlEncoded
    io.reactivex.Observable<BaseInfo<Object>> addApply(@Field("fid") String fid, @Field("state") Integer state,
                                                       @Header("sessionId") String sessionId);

    //获取好友申请数量
    @GET("userAddressBook/applynum")
    io.reactivex.Observable<BaseInfo<String>> getAddNum(@Header("sessionId") String sessionId);

    //搜索已添加的好友和群
    @GET("/userAddressBook/searchOldFriend")
    io.reactivex.Observable<BaseInfo<List<SearchBean>>> searchOld(@Query("noteAndNickname")String noteAndNickname, @Header("sessionId") String sessionId);

    //好友信息
    @GET("/userAddressBook/detail")
    io.reactivex.Observable<BaseInfo<FriendBean>> getFriendInfo(@Query("fid")String fid,@Header("sessionId") String sessionId);

    //拉取聊天会话的聊天记录
    @POST("app/private/unPush/pull/detail")
    @FormUrlEncoded
    io.reactivex.Observable<BaseInfo<MessageInfo>> pullSingleChatDetails(@Field("startIndex")int startIndex,
                                                                         @Field("pageSize")int pageSize,
                                                                         @Field("suid")String suid,
                                                                         @Header("sessionId") String sessionId);

    //获取群信息
    @GET("/app/group/view")
    io.reactivex.Observable<BaseInfo<GroupDetailsBean>> getGroupInfo(@Query("id")Long gid, @Header("sessionId") String sessionId);


    //拉取群聊天会话的聊天记录
    @POST("app/group/unPush/pull/detail")
    @FormUrlEncoded
    io.reactivex.Observable<BaseInfo<MessageInfo>> pullGroupChatDetails(@Field("startIndex")int startIndex,
                                                                        @Field("pageSize")int pageSize,
                                                                        @Field("gid")String gid,
                                                                        @Header("sessionId") String sessionId);

    //创建群聊
    @POST("app/group/create")
    io.reactivex.Observable<BaseInfo<String>> createGroup(@Body RequstCreateGroupBean requstCreateGroupBean, @Header("sessionId") String sessionId);

    //修改好友备注
    @POST("userFriend/store")
    @FormUrlEncoded
    io.reactivex.Observable<BaseInfo<Object>> modifyFriendNote(@Field("fid")String fid,@Field("note")String note, @Header("sessionId") String sessionId);

    //删除好友
    @POST("userAddressBook/remove/friend")
    @FormUrlEncoded
    io.reactivex.Observable<BaseInfo<Object>> deleteFriend(@Field("fid")String id, @Header("sessionId") String sessionId);

    //修改群的名称
    @POST("app/group/update/name")
    @FormUrlEncoded
    io.reactivex.Observable<BaseInfo<Object>> updateGroupName(@Field("gId")String gId,@Field("groupName")String groupName, @Header("sessionId") String sessionId);

    //修改本群的昵称
    @POST("app/group/update/member/name")
    @FormUrlEncoded
    io.reactivex.Observable<BaseInfo<Object>> updateMemberName(@Field("gId")String gId,@Field("memberName")String memberName, @Header("sessionId") String sessionId);

    //踢人
    @POST("app/group/remove/member")
    @FormUrlEncoded
    io.reactivex.Observable<BaseInfo<Object>> removeMembers(@Field("gId")String gId,@Field("uids")ArrayList<String> uids, @Header("sessionId") String sessionId);


    //退群
    @POST("app/group/exit")
    @FormUrlEncoded
    io.reactivex.Observable<BaseInfo<Object>> exit(@Field("gId")String gId, @Header("sessionId") String sessionId);

    //设置群声音
    @POST("app/group/set/mute")
    @FormUrlEncoded
    io.reactivex.Observable<BaseInfo<Object>> setGroupMute(@Field("gId")String gId,@Field("mute")int mute, @Header("sessionId") String sessionId);

    //设置群声音
    @POST("app/group/odds/detail")
    @FormUrlEncoded
    io.reactivex.Observable<BaseInfo<OddsBean>> getOdds(@Field("gId")String gId, @Header("sessionId") String sessionId);

    //群投诉
    @POST("app/groupComplain/create")
    @FormUrlEncoded
    io.reactivex.Observable<BaseInfo<Object>> complanin(@Field("gId")String gId,@Field("content")String content,@Field("imgUrl")String imgUrl, @Header("sessionId") String sessionId);

    //群属性修改
    @POST("app/group/set/attr")
    io.reactivex.Observable<BaseInfo<Object>> setGroupAttr(@Body AttributesBean attributesBean, @Header("sessionId") String sessionId);

    //转让群主
    @POST("app/group/transfer")
    @FormUrlEncoded
    io.reactivex.Observable<BaseInfo<Object>> transfer(@Field("gId")String gId,@Field("uid")String uid, @Header("sessionId") String sessionId);

    //添加和取消管理员
    @POST("app/group/set/manager")
    @FormUrlEncoded
    io.reactivex.Observable<BaseInfo<Object>> setManager(@Field("gId")String gId, @Field("uids") ArrayList<String> uids,
                                                       @Field("managerFlag")int managerFlag,
                                                       @Header("sessionId") String sessionId);
    //添加群成员
    @POST("app/group/add/member")
    @FormUrlEncoded
    io.reactivex.Observable<BaseInfo<Object>> addMembers(@Field("gId")String gId, @Field("uids") ArrayList<String> uids,
                                                         @Header("sessionId") String sessionId);

    //我的账单
    @GET("user/bill")
    io.reactivex.Observable<BaseInfo<BillBean>> getBill(@Query("pageNo")int pageNo,@Query("pageSize")int pageSize, @Header("sessionId") String sessionId);

    //群申请
    @GET("userApplyLog/group/apply/page")
    io.reactivex.Observable<BaseInfo<GroupApplyBean>> getGroupApply(@Query("groupId")String groupId,@Query("pageNo")int pageNo, @Query("pageSize")int pageSize, @Header("sessionId") String sessionId);

    //处理群申请
    @POST("userApplyLog/deal/with/group")
    @FormUrlEncoded
    io.reactivex.Observable<BaseInfo<Object>> dealWith(@Field("groupId")String groupId, @Field("uid") String uid,
                                                         @Field("status") int status,
                                                         @Header("sessionId") String sessionId);

    //用户投诉
    @POST("user/complaint")
    @FormUrlEncoded
    io.reactivex.Observable<BaseInfo<Object>> complaint(@Field("content")String groupId,@Header("sessionId") String sessionId);

    //发单聊红包
    @POST("redPackets/send/private")
    io.reactivex.Observable<BaseInfo<SendGroupRedPackets>> sendPrivateRedPackets(@Body SendPrivateRedPacketsBean sendPrivateRedPacketsBean, @Header("sessionId") String sessionId);

    //发群聊红包
    @POST("redPackets/send/group")
    io.reactivex.Observable<BaseInfo<SendGroupRedPackets>> sendGroupRedPackets(@Body SendGroupRedPacketsBean sendGroupRedPacketsBean, @Header("sessionId") String sessionId);

    //设置和修改支付密码
    @POST("system/modify/pay/cypher")
    @FormUrlEncoded
    io.reactivex.Observable<BaseInfo<Object>> setPayPassword(@Field("oldPwd")String oldPwd,@Field("newPwd")String newPwd,@Header("sessionId") String sessionId);

    //校验密码
    @GET("user/pay/checkppwd")
    io.reactivex.Observable<BaseInfo<Object>>checkPwd(@Query("payPwd")String payPwd,@Header("sessionId") String sessionId);


    //查看群红包详情
    @GET("redPackets/receive/detail")
    io.reactivex.Observable<BaseInfo<CheckRedpackageBean>> checkRedEnvelopeDetail(@Query("msgType") String msgType,@Query("redPacketsId") String id, @Header("sessionId") String sessionId);

    //查看单聊红包详情
    @GET("redPackets/receive/detail")
    io.reactivex.Observable<BaseInfo<CheckPrivateRedpackageBean>> checkPrivateRedEnvelopeDetail(@Query("msgType") String msgType, @Query("redPacketsId") String id, @Header("sessionId") String sessionId);


    //领取单聊红包
    @POST("redPackets/receive/private")
    @FormUrlEncoded
    io.reactivex.Observable<BaseInfo<Object>> getPrivateRedEnvelope(@Field("redPacketId")String redPacketId,@Header("sessionId") String sessionId);

    //领取群聊红包
    @POST("redPackets/group/rob")
    @FormUrlEncoded
    io.reactivex.Observable<BaseInfo<Object>> getGroupRedEnvelope(@Field("groupId")String groupId,@Field("redPacketId")String redPacketId,@Header("sessionId") String sessionId);

    //资产详情
    @GET("userWallet/info")
    io.reactivex.Observable<BaseInfo<AssetsBean>> getWalletInfo(@Header("sessionId") String sessionId);

    //提币
    @POST("userWallet/bit/transfer")
    @FormUrlEncoded
    io.reactivex.Observable<BaseInfo<Object>> bitTransfer(@Field("bitName")String bitName,
                                                          @Field("paypwd")String paypwd,
                                                          @Field("amount")String amount,
                                                          @Field("addr")String addr,
                                                          @Field("remark")String remark,
                                                        @Header("sessionId") String sessionId);
    //划转
    @POST("userWallet/bit/tsfer")
    @FormUrlEncoded
    io.reactivex.Observable<BaseInfo<Object>> bitTransferAmount(@Field("bitName")String bitName,
                                                          @Field("paypwd")String paypwd,
                                                          @Field("amount")String amount,
                                                          @Field("addr")String addr,
                                                          @Field("remark")String remark,
                                                          @Header("sessionId") String sessionId);
    //获取提币配置
    @GET("userWallet/bit/transfer/limit")
    io.reactivex.Observable<BaseInfo<WithdrawalAllocationBean>> getWithdrawalAllocation(@Header("sessionId") String sessionId);

    //获取提币配置
    @GET("userWallet/bit/transfer/limitnew")
    io.reactivex.Observable<BaseInfo<WithdrawalAllocationBean>> getWithdrawalAllocationNew(@Header("sessionId") String sessionId);

    //聊天发送游戏
    @POST("user/game/invite")
    @FormUrlEncoded
    io.reactivex.Observable<BaseInfo<MsgGameBean>> invateGame(@Field("gameName")String bitName,
                                                              @Field("recipientId")String amount,
                                                              @Header("sessionId") String sessionId);

    //是否加入游戏
    @POST("user/game/confirm")
    @FormUrlEncoded
    io.reactivex.Observable<BaseInfo<MsgGameBean>> isJionGame(@Field("gameLogId")String gameLogId,@Field("status") int status,@Header("sessionId") String sessionId);

    //查看游戏状态
    @GET("user/game/detail")
    io.reactivex.Observable<BaseInfo<MsgGameBean>> checkGameStatus(@Query("gameLogId")String gameLogId,@Header("sessionId") String sessionId);

//    //游戏列表
//    @GET("user/game/gameWaitList")
//    io.reactivex.Observable<BaseInfo<List<GameListBean>>> getGameList(@Header("sessionId") String sessionId);

    //游戏列表
    @GET("user/game/gameList")
    io.reactivex.Observable<BaseInfo<List<GameListBean>>> getGameList(@Header("sessionId") String sessionId,@Query("gameName")String gameName);


    //提交游戏分数
    @POST("user/game/submit")
    @FormUrlEncoded
    io.reactivex.Observable<BaseInfo<Object>> submitScore(@Field("gameLogId")String gameLogId,
                                                              @Field("gameScore")String gameScore,
                                                              @Header("sessionId") String sessionId);

    //提币明细
    @GET("userWallet/bit/log")
    io.reactivex.Observable<BaseInfo<BitBean>> getBit(@Query("bitName")String bitName, @Query("pageNo")int pageNo, @Query("pageSize")int pageSize, @Header("sessionId") String sessionId);

    //游戏对战记录
    @GET("user/game/gameList")
    io.reactivex.Observable<BaseInfo<List<MyGameBean>>> getGameRecord(@Query("gameName")String gameName,@Header("sessionId") String sessionId);

    //外部游戏对战记录
    @GET("user/game/outGameList")
    io.reactivex.Observable<BaseInfo<List<MyGameBean>>> getOutGameRecord(@Header("sessionId") String sessionId);

    //三国游戏记录
    @GET("user/game/sguo")
    io.reactivex.Observable<BaseInfo<List<MyGameBean>>> getSguoRecord(@Query("inoutType")String inoutType,@Header("sessionId") String sessionId);

    //slot游戏记录
    @POST("/app/slot/alogs")
    @FormUrlEncoded
    io.reactivex.Observable<BaseInfo<List<MyGameBean>>> getSlotRecord(@Field("gsn")String gameSn,@Header("sessionId") String sessionId);

    //删除单聊记录
    @POST("app/remove/private/msg")
    @FormUrlEncoded
    io.reactivex.Observable<BaseInfo<Object>> deletePrivateMsg(@Field("friendId")String friendId,@Header("sessionId") String sessionId);

    //删除群聊记录
    @POST("app/remove/group/msg")
    @FormUrlEncoded
    io.reactivex.Observable<BaseInfo<Object>> deleteGroupMsg(@Field("groupId")String groupId,@Header("sessionId") String sessionId);

    //手机联系人
    @POST("userAddressBook/phoneBookAddrMatch")
    @FormUrlEncoded
    io.reactivex.Observable<BaseInfo<List<TelPhoneBean>>> phoneBookAddrMatch(@Field("phones")String phones, @Header("sessionId") String sessionId);

    //获取游戏banner
    @GET("app/advert/getAdvertMedia")
    io.reactivex.Observable<BaseInfo<List<BannerBean>>> getBanner(@Header("sessionId") String sessionId,@Query("type") String type);

    //游戏押金选项接口
    @GET("user/game/deposit/cfg")
    io.reactivex.Observable<BaseInfo<DepositBean>> getDeposit(@Header("sessionId") String sessionId);

    //游戏随机匹配
    @POST("user/game/random/match")
    io.reactivex.Observable<BaseInfo<RandomMatchBean>> gameRandomMatch(@Body RequstRandomMatchBean requstRandomMatchBean, @Header("sessionId") String sessionId);

    //猜拳,飞镖游戏随机匹配
    @POST("user/game/finger/guessing")
    io.reactivex.Observable<BaseInfo<GameMatchResultBean>> gameFingerGuessing(@Body RequstRandomMatchBean requstRandomMatchBean, @Header("sessionId") String sessionId);

    //游戏随机结果
    @POST("user/game/random/result")
    io.reactivex.Observable<BaseInfo<GameReslutBean>> randomResult(@Body RequstResultBean requstResultBean,
                                                                   @Header("sessionId") String sessionId);

    //开始游戏
    @GET("user/game/random/start")
    io.reactivex.Observable<BaseInfo<GameResultBean>> startGame(@Query("gameLogId")String gameLogId, @Header("sessionId") String sessionId);

    //我的收益
    @GET("user/proceeds/log")
    io.reactivex.Observable<BaseInfo<EarningsBean>> rebate(@Query("pageNo")int pageNo, @Query("pageSize")int pageSize, @Header("sessionId") String sessionId);

    //torocus互转
    @POST("userWallet/amount/swap")
    @FormUrlEncoded
    io.reactivex.Observable<BaseInfo<Object>> transfrTro(@Field("amount")String amount,@Field("type")int type, @Header("sessionId") String sessionId);

    //资产划转记录
    @GET("user/amount/swap/log")
    io.reactivex.Observable<BaseInfo<EarningsBean>> getTransfrTroList(@Query("pageNo")int pageNo, @Query("pageSize")int pageSize, @Header("sessionId") String sessionId);

    //授权登录
    @POST("user/out/login/free/preauth/check")
    @FormUrlEncoded
    io.reactivex.Observable<BaseInfo<Object>> authLogin(@Field("gsn")String gsn,
                                                               @Field("timestamp")String timestamp,
                                                               @Field("sign")String sign,
                                                               @Header("sessionId") String sessionId);
    //公告
    @GET("app/sysNotice/read")
    io.reactivex.Observable<BaseInfo<NoticeBean>> getNotice(@Header("sessionId") String sessionId);

    //===========================================K01=======================================
    //兑换接口
    @POST("app/slot/swap")
    @FormUrlEncoded
    io.reactivex.Observable<BaseInfo<K01_swapMoney>> swapMoney(@Field("gsn")String gsn,
                                                               @Field("amount")String amount,
                                                               @Field("type")String type,
                                                               @Field("rate")String rate,
                                                               @Field("logNumber")String LogNumber,
                                                               @Header("sessionId") String sessionId);

    //兑换日志
    @POST("app/slot/logs")
    @FormUrlEncoded
    io.reactivex.Observable<BaseInfo<List<K01_swapLogs>>> swapLogs(
      @Field("gsn")String gsn,
      @Header("sessionId") String sessionId);

    //获取用户信息
    @GET("user/me")
    io.reactivex.Observable<BaseInfo<UserBean>> K01_UserInfo(@Header("sessionId")String sessionId);

    // 上传设备推送令牌
    @POST("app/user/device/token")
    @FormUrlEncoded
    io.reactivex.Observable<BaseInfo<Object>> uploadDeviceToken(@Field("deviceToken") String deviceToken, @Field("platform") String platform);
}
