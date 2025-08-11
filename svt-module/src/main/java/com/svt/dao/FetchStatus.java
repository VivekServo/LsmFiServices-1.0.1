package com.svt.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;
import com.svt.service.SvtUnlinkService;
import com.svt.utils.common.OperationUtillity;
import com.svt.utils.dataConnectivity.dbConnection;

@Repository
public class FetchStatus {

	private static final Logger logger = LoggerFactory.getLogger(SvtUnlinkService.class);

	PreparedStatement statement = null;
	ResultSet rs = null;

	public Boolean getStatusForService(String pinstid, String requestType,String processName) {
		Boolean resp = false;
		String table_name = "",lsql = "";
		
		if("Monitoring".equalsIgnoreCase(processName)) {
			table_name = "MON_FI_EXECUTION_DETAILS";
			//resp = checkStatusOfIndividualServiceFlag(pinstid,requestType);
		} else if("Limit_Setup".equalsIgnoreCase(processName)){  
			table_name = "LSM_FI_EXECUTION_DETAILS";
		}
			 lsql = "select  STATUS from "+table_name+" where PINSTID = ? and REQUEST_TYPE = ? and UPPER(STATUS)  != ? ";
		
		try (Connection con = dbConnection.getConnection()) {
			
			statement = con.prepareStatement(lsql);
			statement.setString(1, pinstid);
			statement.setString(2, requestType);
			statement.setString(3, "SUCCESS");

			rs = statement.executeQuery();
			if (rs.next()) {
				resp = true;
			} else {
				resp = false;
			}
		
			logger.info("FetchStatus.getStatusForService().Return Reponse : pinstid ["+pinstid+"] requestType ["+requestType+"] [exe status flag[" + resp);
		} catch (Exception e) {
			logger.info("FetchStatus.getStatusForService()" + OperationUtillity.traceException(pinstid, e));
		}
		
		return resp;
	}
	
	public  boolean checkStatusOfIndividualServiceFlag(String requestType, String pinstid) {

		boolean flag = true;
		try (Connection con = dbConnection.getConnection()) {
			String lsmNumberQuery = "SELECT STATUS FROM MONT_SERVICE_REQ_RES WHERE PINSTID = ? AND REQUESTTYPE = ? ORDER BY DATETIME DESC FETCH FIRST ROW ONLY";
			try (PreparedStatement stmt = con.prepareStatement(lsmNumberQuery)) {
				stmt.setString(1, pinstid);
				stmt.setString(2, requestType);
				try (ResultSet rs = stmt.executeQuery()) {
					if (rs.next()) {
						if ("SUCCESS".equalsIgnoreCase(OperationUtillity.NullReplace(rs.getString("STATUS")))) {
							flag = false;
						}
					}
				}
			}
		} catch (Exception ex) {
			logger.error(OperationUtillity.traceException(ex));
		}
		return flag;
	}
}
