package com.brsx.torocus.common.enums;

public enum ResponseCode {

	////////////公共编码

	PARAM_ILLEGAL("100", "paramCheckFail"),
	DATA_EXISTS("101", "dataExist"),
	DATA_NOT_EXISTS("102", "dataNotExist"),
	PARAM_REPEAT("104", "paramRepeat"),
	TIMEOUT("401", "timeout"),
	SUCCESS("200", "success"),
	ERROR("500", "sysEx"),
	INS_BALANCE("801", "ins_balance"),
	SYS_USER_UNREG_GAME("802", "sys_user_unreg_game"),
	PPWD_WRONG("804", "ppwd_wrong"),
	PPWD_NULL("810", "ppwd_null"),
	GROUP_DEL("811", "group_del"),
	NO_GROUP_MEMBER("812", "no_group_member"),
	TRY_AGAIN_LATER("813", "try_again_later"),
	SMS_VERIFICATION_REPEAT("1000", "sms_verification_repeat"),
	SMS_VERIFICATION_ERROR("1001", "sms_verification_error"),
	SMS_VERIFICATION_EXPIRE("1002", "sms_verification_expire"),
	SMS_VERIFICATION_USED("1003", "sms_verification_used"),
	//内部业务编码
	ERROR10001("10001", "error10001"),
	ERROR10002("10002", "error10002"),
	ERROR10004("10004", "error10004"),
	ERROR10005("10005", "error10005"),
	ERROR10007("10007", "error10007"),
	ERROR10008("10008", "error10008"),
	ERROR10010("10010", "error10010"),
	ERROR10011("10011", "error10011"),
	ERROR10017("10017", "error10017"),
	ERROR10018("10018", "error10018"),
	ERROR10019("10019", "error10019"),
	ERROR10020("10020", "error10020"),

	INVITE_CODE_EORR("10020","invite_code_eorr"),
	TOROCUS_OUT_OF_LIMITS("10021","torocus_out_of_limits"),

	ACCOUNT_LOCKED("30001", "account_locked"),
	ACCOUNT_LOGIN_SUCCESS("30003", "account_login_success"),
	
	BIT_NO_ALLOW("40001","bit_no_allow"),
	
	BIT_DAY_LIMT_DAY_NOTALLOW("40002","bit_day_limt_notallow"),
	
	///////////开放api相关编码///////////
	OUT_API_ERROR("100000","out_api_error"),//网络连接超时
	OUT_PARAM_ERROR("100001","out_param_error"),//参数错误
	OUT_PARAM_NULL_ERROR("100002","out_param_null_error"),//必要参数为空
	OUT_DATA_NOT_EXISTS_ERROR("100003","out_data_not_exists_error"),//数据不存在
	///////////开放api相关编码///////////
	;

	/**
	 * 编码
	 **/
	private final String code;

	/**
	 * 描述(国际化key)
	 **/
	private final String value;

	ResponseCode(final String code, final String desc) {
		this.code = code;
		this.value = desc;
	}

	public String code() {
		return this.code;
	}

	public String value() {
		return this.value;
	}

	public static String getVal(final String code) {
		ResponseCode[] enums = values();
		for (ResponseCode responseCode : enums) {
			if (responseCode.code().equals(code)) {
				return responseCode.value();
			}
		}
		return null;
	}
}
