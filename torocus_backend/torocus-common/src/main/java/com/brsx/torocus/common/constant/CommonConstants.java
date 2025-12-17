package com.brsx.torocus.common.constant;

public class CommonConstants {
	
	/**
     * 操作来源=====app
     */
    public static final String OP_FROM_APP = "app";
    /**
     * 操作来源=====admin
     */
    public static final String OP_FROM_ADMIN = "admin";

    /**
     * 统一sessionid标识名称
     **/
    public static final String GLOBAL_SESSION_ID = "sessionId";

    /**
     * 语言
     */
    public static final String GLOBAL_LANGUAGE = "globle-language";

    /**
     * 好友添加申请
     **/
    public static final Integer APPLY_FOR_FRIEND = 0;
    /**
     * 群添加申请
     **/
    public static final Integer APPLY_FOR_GROUP = 1;
    /**
     * 群邀请申请
     **/
    public static final String APPLY_FOR_USER = "GROUPASK";


    /**
     * 申请状态待处理(好友添加,群添加,群邀请)
     **/
    public static final int APPLY_FOR_STATUS_0 = 0;
    /**
     * 申请状态通过(好友添加,群添加,群邀请)
     **/
    public static final int APPLY_FOR_STATUS_1 = 1;
    /**
     * 申请状态拒绝(好友添加,群添加,群邀请)
     **/
    public static final int APPLY_FOR_STATUS_2 = 2;

    /**
     * 好友申请备注
     **/
    public static final String APPLY_FOR_REMARK_FRIEND = "请求添加好友";
    /**
     * 群申请备注
     **/
    public static final String APPLY_FOR_REMARK_GROUPJOIN = "请求添加入群";


    /**
     * 消息类型(文本)
     **/
    public static final String MESSAGE_TYPE_TEXT = "text";
    /**
     * 消息类型(图片)
     **/
    public static final String MESSAGE_TYPE_IMAGE = "image";
    /**
     * 消息类型(文件)
     **/
    public static final String MESSAGE_TYPE_FILE = "file";
    /**
     * 消息类型(发红包)
     **/
    public static final String MESSAGE_TYPE_SEND_REDPACKETS = "sd_redpackets";
    /**
     * 消息类型(领红包)
     **/
    public static final String MESSAGE_TYPE_RECIVE_REDPACKETS = "rc_redpackets";
    /**
     * 消息类型(游戏邀请)
     **/
    public static final String MESSAGE_TYPE_RECIVE_GAME = "game";
    /**
     * 消息类型(名片)
     **/
    public static final String MESSAGE_TYPE_CARD = "card";
    /**
     * 消息类型(好友申请)
     **/
    public static final String MESSAGE_TYPE_ADD_FRIEND = "add_friend";
    /**
     * 消息类型(好友添加成功)
     **/
    public static final String MESSAGE_TYPE_ADD_FRIEND_SUCCESS = "add_success";
    /**
     * 消息类型(重复登录)
     **/
    public static final String MESSAGE_TYPE_REPEAT_LOGIN = "repeat_login";
    /**
     * 消息类型(不存在好友关系)
     **/
    public static final String MESSAGE_TYPE_NOT_FRIENDS = "not_friends";
    /**
     * 消息类型(不存在的群)
     **/
    public static final String MESSAGE_TYPE_NOT_EXISTS_GROUPS = "not_exists_groups";
    /**
     * 消息类型(不存在的群成员)
     **/
    public static final String MESSAGE_TYPE_NOT_EXISTS_GROUPS_MEMBERS = "not_exists_groups_members";
    /**
     * 消息类型(处于黑名单)
     **/
    public static final String MESSAGE_TYPE_AT_BLACKLIST = "at_blacklist";

    /**
     * websocket消息类型  --pong
     **/
    public static final String WEB_SOCKET_MSG_TYPE_PONG = "PONG";
    /**
     * websocket消息类型  --客服消息
     **/
    public static final String WEB_SOCKET_MSG_TYPE_CUSTOMER_MSG = "CUSTOMER_MSG";
    /**
     * websocket消息类型  --群消息
     **/
    public static final String WEB_SOCKET_MSG_TYPE_GROUP = "GROUP";
    /**
     * websocket消息类型  --个人消息
     **/
    public static final String WEB_SOCKET_MSG_TYPE_PRIVATE = "PRIVATE";
    /**
     * websocket消息类型  --链接消息
     **/
    public static final String WEB_SOCKET_MSG_TYPE_LINK = "LINK";
    /**
     * websocket消息类型  --随机游戏分数变化
     **/
    public static final String WEB_SOCKET_MSG_TYPE_RD_GAME_SCORE_CHANGE = "RD_GAME_SCORE_CHANGE";

    /**
     * 群聊红包详情类型(领取)
     **/
    public static final String GROUP_REDPACKETS_TYPE_RECEIVE = "receive";
    /**
     * 群聊红包详情类型(退回)
     **/
    public static final String GROUP_REDPACKETS_TYPE_RETURN = "return";

    /**消息类型(发红包)**/
    public static final String GROUP_MESSAGE_TYPE_SEND_REDPACKETS = "sd_redpackets";
    /**
     * 单聊红包状态(待领取)
     **/
    public static final String PRIVATE_REDPACKETS_STATE_WAIT = "wait";
    /**
     * 单聊红包状态(已领取)
     **/
    public static final String PRIVATE_REDPACKETS_STATE_RECEIVE = "receive";
    /**
     * 单聊红包状态(已过期)
     **/
    public static final String PRIVATE_REDPACKETS_STATE_EXPIRE = "expire";

    /**
     * 群聊红包状态(待领取)
     **/
    public static final String GROUP_REDPACKETS_STATE_WAIT = "wait";
    /**
     * 群聊红包状态(部分领取)
     **/
    public static final String GROUP_REDPACKETS_STATE_PARTRECEIVE = "partreceive";
    /**
     * 群聊红包状态(全部领取)
     **/
    public static final String GROUP_REDPACKETS_STATE_ALLRECEIVE = "allreceive";
    /**
     * 群聊红包状态(已过期)
     **/
    public static final String GROUP_REDPACKETS_STATE_EXPIRE = "expire";

    /**
     * APP向客服推送消息
     **/
    public static final String MSG_APP_TO_CUSTOMER = "USER";
    /**
     * 客服向APP发送消息
     **/
    public static final String MSG_CUSTOMER_TO_APP = "CUSTOMER";
    /**群红包是否领取-已领取**/
    public static final Integer GROUP_REDPACKET_RECEIVE_STATUS_YES = 1;
    /**群红包是否领取-未领取**/
    public static final Integer GROUP_REDPACKET_RECEIVE_STATUS_NO = 0;

    /**
     * 消息推送状态(成功)
     **/
    public static final int MESSAGE_PUSH_STATUS_SUCCESS = 1;
    /**
     * 消息推送状态(失败)
     **/
    public static final int MESSAGE_PUSH_STATUS_FAIL = 0;
    /**
     * 用户类型(客服)
     **/
    public static final String USER_TYPE_SERVICE = "service";
    /**
     * 用户类型(平台总账号)
     **/
    public static final String USER_TYPE_PLATFORM = "platform";
    /**
     * 用户类型(平台群主)
     **/
    public static final String USER_TYPE_PLATFORM_GOWNER = "platform_gowner";
    /**
     * 用户类型(平台账号)
     **/
    public static final String USER_TYPE_PLATFORM_PLAYER = "platform_player";
    /**
     * 用户类型(普通用户)
     **/
    public static final String USER_TYPE_PLAYER = "common";

    /**
     * 群红包领取详情状态(待结算)
     **/
    public static final String RED_PACKETS_GROUP_DETAIL_WAIT = "wait";
    /**
     * 群红包领取详情状态(成功)
     **/
    public static final String RED_PACKETS_GROUP_DETAIL_SUCCESS = "success";
    /**
     * 群红包领取详情状态(失败)
     **/
    public static final String RED_PACKETS_GROUP_DETAIL_FAIL = "fail";

    /**
     * 平台版本号
     **/
    public static final String PLATFORM_VERSION = "1.0";



    /**
     * 用户登录状态_成功
     **/
    public static final int USER_LOGIN_STATUS_SUCCESS = 1;
    /**
     * 用户登录状态_失败
     **/
    public static final int USER_LOGIN_STATUS_FAILD = 0;








    /**
     * 群红包类型(普通红包)
     **/
    public static final String RED_PACKET_ORDINARY = "ordinary";
    /**
     * 群红包类型(手气红包)
     **/
    public static final String RED_PACKET_LUCK = "luck";
    /**
     * 群红包类型(雷值红包)
     **/
    public static final String RED_PACKET_THUNDER = "thunder";

    /**
     * 个人红包key的前缀
     **/
    public static final String PRIVATE_RED_PACKET_KEY = "private_red_packet_key_";
    /**
     * 群红包key的前缀
     **/
    public static final String GROUP_RED_PACKET_KEY = "group_red_packet_key_";
    /**
     * 发红包开启
     **/
    public static final String RED_PACKET_ON = "1";
    /**
     * 发红包关闭
     **/
    public static final String RED_PACKET_OFF = "0";

    /**
     * 聊天页面
     **/
    public static final String JUMP_PAGE_IM = "com.torocus.im.activitys.ConversationActivity";
    /**
     * 转出转入通知
     **/
    public static final String JUMP_PAGE_NOTICE = "com.torocus.activitys.WithdrawCoinActivity";
    /**
     * 首页
     **/
    public static final String JUMP_PAGE_INDEX = "com.torocus.activitys.MainActivity";
}
