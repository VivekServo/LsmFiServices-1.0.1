package com.svt.FIMWPojo;

public class ExecuteFinacleScriptResponse {
	
	private String ExecuteFinacleScriptOutputVO;
    private CustomData executeFinacleScript_CustomData;
    
	public String getExecuteFinacleScriptOutputVO() {
		return ExecuteFinacleScriptOutputVO;
	}
	public void setExecuteFinacleScriptOutputVO(String executeFinacleScriptOutputVO) {
		ExecuteFinacleScriptOutputVO = executeFinacleScriptOutputVO;
	}
	public CustomData getExecuteFinacleScript_CustomData() {
		return executeFinacleScript_CustomData;
	}
	public void setExecuteFinacleScript_CustomData(CustomData executeFinacleScript_CustomData) {
		this.executeFinacleScript_CustomData = executeFinacleScript_CustomData;
	}
	@Override
	public String toString() {
		return "ExecuteFinacleScriptResponse [ExecuteFinacleScriptOutputVO=" + ExecuteFinacleScriptOutputVO
				+ ", executeFinacleScript_CustomData=" + executeFinacleScript_CustomData + "]";
	}

}
