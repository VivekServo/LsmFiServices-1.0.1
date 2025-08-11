package com.svt.FIMWPojo;

public class ExecuteServiceResponse {
	
	private ExecuteServiceReturn executeServiceReturn;

	public ExecuteServiceReturn getExecuteServiceReturn() {
		return executeServiceReturn;
	}

	public void setExecuteServiceReturn(ExecuteServiceReturn executeServiceReturn) {
		this.executeServiceReturn = executeServiceReturn;
	}

	@Override
	public String toString() {
		return "ExecuteServiceResponse [executeServiceReturn=" + executeServiceReturn + "]";
	}
	
}
