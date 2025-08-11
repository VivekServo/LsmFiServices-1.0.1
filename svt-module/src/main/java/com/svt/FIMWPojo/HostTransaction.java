package com.svt.FIMWPojo;

public class HostTransaction {
	
	private String Id;
	private String Status;
	
	public String getId() {
		return Id;
	}
	public void setId(String id) {
		Id = id;
	}
	public String getStatus() {
		return Status;
	}
	public void setStatus(String status) {
		Status = status;
	}
	@Override
	public String toString() {
		return "HostTransaction [Id=" + Id + ", Status=" + Status + "]";
	}

}
