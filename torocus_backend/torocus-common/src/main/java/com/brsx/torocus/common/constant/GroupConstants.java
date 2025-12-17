package com.brsx.torocus.common.constant;

/**
 * 群属性
 * @author Administrator
 *
 */
public class GroupConstants {
	

	/**平台福利群**/
	public static final String GROUP_TYPE_WELFARE = "WELFARE";
	/**平台禁抢群**/
	public static final String GROUP_TYPE_NOROB = "NOROB";
	/**平台红包群**/
	public static final String GROUP_TYPE_REDPACKET = "REDPACKET";
	/**平台无免死群**/
	public static final String GROUP_TYPE_NODEATH = "NODEATH";
	/**自建群**/
	public static final String GROUP_TYPE_PRIVATE = "PRIVATE";
	
	
	
	/**群红包状态(待领取)**/
	public static final String GROUP_REDPACKET_STATE_WAIT = "wait";
	/**群红包状态(部分领取)**/
	public static final String GROUP_REDPACKET_STATE_PARTRECEIVE = "partreceive";
	/**群红包状态(全部领取)**/
	public static final String GROUP_REDPACKET_STATE_ALLRECEIVE = "allreceive";
	/**群红包状态(已失效)**/
	public static final String GROUP_REDPACKET_STATE_EXPIRE = "expire";

	
	/**消息类型(文本)**/
	public static final String GROUP_MESSAGE_TYPE_TEXT = "text";
	/**消息类型(图片)**/
	public static final String GROUP_MESSAGE_TYPE_IMAGE = "image";
	/**消息类型(文件)**/
	public static final String GROUP_MESSAGE_TYPE_FILE = "file";
	/**消息类型(发红包)**/
	public static final String GROUP_MESSAGE_TYPE_SEND_REDPACKETS = "sd_redpackets";
	/**消息类型(领红包)**/
	public static final String GROUP_MESSAGE_TYPE_RECIVE_REDPACKETS = "rc_redpackets";
	/**消息类型(名片)**/
	public static final String GROUP_MESSAGE_TYPE_CARD = "card";
	/**消息类型(@@@消息)**/
	public static final String GROUP_MESSAGE_TYPE_TIP = "tip";
	/**消息类型(通知)**/
	public static final String GROUP_MESSAGE_TYPE_NOTICE = "notice";
	/**消息类型(中奖通知)**/
	public static final String GROUP_MESSAGE_TYPE_DISPLAY = "display";
	
	

	/**群红包奖励规则类型--特殊金额**/
	public static final String GROUP_REDPACKET_REWARD_RULE_TYPE_SPECIALAMOUNT = "specialamount";
	/**群红包奖励规则类型--中累数奖励**/
	public static final String GROUP_REDPACKET_REWARD_RULE_TYPE_THUNDER = "thunder";
	
	
	
	/**群红包类型-手气红包**/
	public static final String GROUP_REDPACKET_TYPE_LUCK = "luck";
	/**群红包类型-普通红包**/
	public static final String GROUP_REDPACKET_TYPE_ORDINARY = "ordinary";
	/**群红包类型-其他红包**/
	public static final String GROUP_REDPACKET_TYPE_THUNDER = "thunder";
	
	
	
	/**群红包明细状态-待结算**/
	public static final String GROUP_REDPACKET_DETAIL_STATUS_WAIT = "wait";
	/**群红包明细状态-成功**/
	public static final String GROUP_REDPACKET_DETAIL_STATUS_SUCCESS = "success";
	/**群红包明细状态-失败**/
	public static final String GROUP_REDPACKET_DETAIL_STATUS_FAIL = "fail";
	
	
	
	/**群红包明细动作-领取**/
	public static final String GROUP_REDPACKET_DETAIL_STATUS_RECEIVE = "receive";
	/**群红包明细动作-退回**/
	public static final String GROUP_REDPACKET_DETAIL_STATUS_RETURN = "return";
	

	
	/**群红包是否领取-已领取**/
	public static final Integer GROUP_REDPACKET_RECEIVE_STATUS_YES = 1;
	/**群红包是否领取-未领取**/
	public static final Integer GROUP_REDPACKET_RECEIVE_STATUS_NO = 0;
	
	
}
