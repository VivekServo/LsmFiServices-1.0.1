package com.svt.FIMWPojo;

public class RequestMessageKey {
	
	private String RequestUUID;
	private String ServiceRequestId;
	private String ChannelId;
	
	public String getRequestUUID() {
		return RequestUUID;
	}
	public void setRequestUUID(String requestUUID) {
		RequestUUID = requestUUID;
	}
	public String getServiceRequestId() {
		return ServiceRequestId;
	}
	public void setServiceRequestId(String serviceRequestId) {
		ServiceRequestId = serviceRequestId;
	}
	public String getChannelId() {
		return ChannelId;
	}
	public void setChannelId(String channelId) {
		ChannelId = channelId;
	}
	@Override
	public String toString() {
		return "RequestMessageKey [RequestUUID=" + RequestUUID + ", ServiceRequestId=" + ServiceRequestId
				+ ", ChannelId=" + ChannelId + "]";
	}

}
