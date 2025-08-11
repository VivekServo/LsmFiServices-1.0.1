package com.LsmFiServices.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;
import com.LsmFiServices.Utility.DBConnect;
import com.LsmFiServices.Utility.OperationUtillity;

@Repository
public class FeeRecoveryCGTDao {

	private static final Logger logger = LoggerFactory.getLogger(FeeRecoveryCGTDao.class);

	public Map<String, String> getfeeRecoveryCGTData(String pinstid, String feeID) throws SQLException {
		logger.info("Entered into feeRecoveryCGTDao [" + pinstid + "] FEE_ID [" + feeID + "]");
		Map<String, String> feeRecDaoMap = new ConcurrentHashMap<>();
		String fetchFeeDataQuery = "SELECT * FROM CGTMSE_RM_DATA WHERE PINSTID = ? ";
		try (Connection con = DBConnect.getConnection();
				PreparedStatement pst = con.prepareStatement(fetchFeeDataQuery);) {
			pst.setString(1, pinstid);
			try (ResultSet rs = pst.executeQuery();) {
				while (rs.next()) {
				feeRecDaoMap.put("Fee_Type", rs.getString("FEE_TYPE"));
				feeRecDaoMap.put("Fee_Amount", rs.getString("NEFT_AMOUNT"));
				feeRecDaoMap.put("Account_Number", rs.getString("ACCOUNT_NUMBER"));
				feeRecDaoMap.put("LSM_Number", pinstid);
				feeRecDaoMap.put("Remark", rs.getString("REMARKS"));
				}
			}
		}
		logger.info("Exiting from feeRecoveryCGTDao [" + pinstid + "] FEE_ID [" + feeID + "] Final Fee_Data_Map ["+feeRecDaoMap+"]");
		return feeRecDaoMap;
	}
	
	public static String getRequestUUIDFeeRecoveryFromDB(String pinstid, String facility) {
		String requestUUID = "";
		try (Connection con = DBConnect.getConnection();
				PreparedStatement pst = con.prepareStatement(
						"SELECT REQUEST FROM CGTMSE_SERVICE_REQ_RES WHERE PINSTID = ? AND  SERVICE_NAME = ? AND FACILITY = ? AND STATUS != 'SUCCESS'");) {
			pst.setString(1, pinstid);
			pst.setString(2, "FEE RECOVERY");
			pst.setString(3, facility);
			try (ResultSet rs = pst.executeQuery()) {
				if (rs.next()) {
					requestUUID = getRequestUUIDFeeRecovery(OperationUtillity.NullReplace(rs.getString("REQUEST")));
				}
			}
		} catch (SQLException e) {
			logger.error("FeeRecoveryCGTDao.getfeeRecoveryCGTData() :: {}"+ OperationUtillity.traceException(e));
		}
		return requestUUID;
	}
	
	public static String getRequestUUIDFeeRecovery(String request) {
		String requestUUID = "";
		try {
			if (request != "" && request.contains("<RequestUUID>")) {
				requestUUID = request.substring(request.indexOf("<RequestUUID>") + "<RequestUUID>".length(),request.indexOf("</RequestUUID>"));
				logger.info("FeeRecoveryCGTDao.getRequestUUIDFeeRecovery() :: requestUUID --- >" + requestUUID);
			}
		} catch (Exception e) {
			logger.error("FeeRecoveryCGTDao.getRequestUUIDFeeRecovery() :: ", OperationUtillity.traceException(e));
		}
		return requestUUID;
	}
	
	public static String fetchAcctSolidCGTfromLsmRmSignedApiInfo(String pinstid, String accountNo) {
		String solId = "";
		try (Connection con = DBConnect.getConnection();) {
			try (PreparedStatement pst = con
					.prepareStatement("SELECT DISTINCT(SOL_ID) FROM lsm_rm_signed_api_info where pinstid= ? AND FIELD_VALUE =? AND SOL_ID IS NOT NULL")) {
				pst.setString(1, pinstid);
				pst.setString(2, accountNo);
				ResultSet rs = pst.executeQuery();
				if (rs.next()) {
					solId = NullReplace(rs.getString("SOL_ID"));
				}
			}
		} catch (Exception exe) {
			logger.info("Exception.OperationUtillity.fetchAcctSolidfromLsmRmSignedApiInfo(): "+ OperationUtillity.traceException(exe));
		}
		return solId;
	}
	
	public static String NullReplace(String value) {
		try {
			if (value == "null" || value == null) {
				value = "";
			}
		} catch (Exception ex) {
			value = "0";
			ex.printStackTrace();
			System.out.println("NullReplace Error " + ex);
		}
		return value;
	}

}
