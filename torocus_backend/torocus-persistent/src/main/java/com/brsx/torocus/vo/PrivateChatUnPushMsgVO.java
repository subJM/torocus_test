package com.brsx.torocus.vo;

import java.util.Date;
import java.util.List;

public class PrivateChatUnPushMsgVO {

	private Long suid;

	private Long uid;

	private Integer isPush;

	private int startIndex;

	private int pageSize;

	private String[] msgType;

	private List<Long> logIds;

	private String msgSearch;

	private Date timeNode;

	public Long getSuid() {
		return suid;
	}

	public void setSuid(Long suid) {
		this.suid = suid;
	}

	public Long getUid() {
		return uid;
	}

	public void setUid(Long uid) {
		this.uid = uid;
	}

	public Integer getIsPush() {
		return isPush;
	}

	public void setIsPush(Integer isPush) {
		this.isPush = isPush;
	}

	public int getStartIndex() {
		return startIndex;
	}

	public void setStartIndex(int startIndex) {
		this.startIndex = startIndex;
	}

	public int getPageSize() {
		return pageSize;
	}

	public void setPageSize(int pageSize) {
		this.pageSize = pageSize;
	}

	public String[] getMsgType() {
		return msgType;
	}

	public void setMsgType(String[] msgType) {
		this.msgType = msgType;
	}

	public List<Long> getLogIds() {
		return logIds;
	}

	public void setLogIds(List<Long> logIds) {
		this.logIds = logIds;
	}

	public String getMsgSearch() {
		return msgSearch;
	}

	public void setMsgSearch(String msgSearch) {
		this.msgSearch = msgSearch;
	}

	public Date getTimeNode() {
		return timeNode;
	}

	public void setTimeNode(Date timeNode) {
		this.timeNode = timeNode;
	}
}
