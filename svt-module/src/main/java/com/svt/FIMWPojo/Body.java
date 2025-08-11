package com.svt.FIMWPojo;

public class Body {
	
	private ExecuteServiceResponse executeServiceResponse;

	public ExecuteServiceResponse getExecuteServiceResponse() {
		return executeServiceResponse;
	}

	public void setExecuteServiceResponse(ExecuteServiceResponse executeServiceResponse) {
		this.executeServiceResponse = executeServiceResponse;
	}

	@Override
	public String toString() {
		return "BodyContent [executeServiceResponse=" + executeServiceResponse + "]";
	}

}
