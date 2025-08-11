package com.LsmFiServices.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import com.LsmFiServices.Utility.DBConnect;
import com.LsmFiServices.Utility.OperationUtillity;

@Component
public class ReRunDao {

	private static final Logger logger = LoggerFactory.getLogger(ReRunDao.class);

	public List<String> getRerunServiceList(String pinstId) throws SQLException {
		logger.info("Entering into ReRunDao.getRerunServiceList for --> [" + pinstId + "]");

		List<String> list = new ArrayList<>();

		try (Connection con = DBConnect.getConnection()) {
			try (PreparedStatement pstSvt = con
					.prepareStatement("SELECT SERVICE_NAME FROM lsm_fi_execution_details WHERE PINSTID = ? \r\n"
							+ "AND SERVICE_NAME NOT IN ('CRM_SERVICE','FEE RECOVERY','LEI_URCC_NUMBER_ENQUIRY','LEI NUMBER','URCC NUMBER','LEI VERIFICATION','URCC VERIFICATION','LODGE COLLATERAL','LODGE COLLATERAL LINKAGE','SVT INQUIRY','SVT DELINK','SVT WITHDRAWAL') AND RETRIGGER = 'true' ORDER BY REQUEST_UUID,SER_SEQ_ID ");) {

				pstSvt.setString(1, pinstId);

				try (ResultSet rsSvt = pstSvt.executeQuery()) {
					while (rsSvt.next()) {
						String element = rsSvt.getString("SERVICE_NAME");
						if (!(list.contains(element))) {
							if (!(list.contains("LODGE COLLATERAL") || list.contains("LODGE COLLATERAL LINKAGE")
									|| (list.contains("SVT INQUIRY") || list.contains("SVT DELINK")
											|| list.contains("SVT WITHDRAWAL")))) {
								list.add(rsSvt.getString("SERVICE_NAME"));
							}
						}
					}
				}
			}

			logger.info("Exiting from ReRunDao.getRerunServiceList for --> [" + pinstId + "] ListOfRerunServiceList [ "
					+ list + " ]");
		} catch (Exception e) {
			logger.info("Exception.ReRunDao.getRerunServiceList"
					+ OperationUtillity.traceException("PINSTID " + pinstId, e));
		}
		return list;

	}

	public List<String> getRerunServiceList1(String pinstId) throws SQLException {
		logger.info("Entering into ReRunDao.getRerunServiceList1 for --> [" + pinstId + "]");
		int count = 0;
		List<String> list = new ArrayList<>();

		try (Connection con = DBConnect.getConnection()) {
			try (PreparedStatement pstSvt = con
					.prepareStatement("SELECT COUNT(1) AS CNT FROM lsm_fi_execution_details WHERE PINSTID = ? \r\n"
							+ "AND SERVICE_NAME <> 'CRM_SERVICE' AND RETRIGGER = 'true' ORDER BY REQUEST_UUID,SER_SEQ_ID ");) {
				pstSvt.setString(1, pinstId);

				try (ResultSet rsSvt = pstSvt.executeQuery()) {
					while (rsSvt.next()) {
						count = rsSvt.getInt("CNT");
					}
				}
			}

			if (count == 0) {
				try (PreparedStatement pstSvt = con
						.prepareStatement("SELECT SERVICE_NAME FROM lsm_fi_execution_details WHERE PINSTID = ? \r\n"
								+ "AND SERVICE_NAME NOT IN ('CRM_SERVICE','FEE RECOVERY','LEI_URCC_NUMBER_ENQUIRY','LEI NUMBER','URCC NUMBER','LEI VERIFICATION','URCC VERIFICATION','LODGE COLLATERAL','LODGE COLLATERAL LINKAGE','SVT INQUIRY','SVT DELINK','SVT WITHDRAWAL') AND RETRIGGER IS NULL ORDER BY REQUEST_UUID,SER_SEQ_ID FETCH FIRST 1 ROWS ONLY ");) {
					pstSvt.setString(1, pinstId);

					try (ResultSet rsSvt = pstSvt.executeQuery()) {
						while (rsSvt.next()) {
							String element = rsSvt.getString("SERVICE_NAME");
							if (!(list.contains(element))) {
								list.add(rsSvt.getString("SERVICE_NAME"));
							}
						}
					}
				}
			}

			logger.info("Exiting from ReRunDao.getRerunServiceList1 for --> [" + pinstId
					+ "] ListOfRerunServiceList1 [ " + list + " ]");
		} catch (Exception e) {
			logger.info("Exception.ReRunDao.getRerunServiceList1 "
					+ OperationUtillity.traceException("PINSTID " + pinstId, e));
		}
		return list;

	}

	public static int getFeeServiceSuccessCount1(String pinstid) {

		int feeSuccessCount = 0;
		try (Connection con = DBConnect.getConnection();
				PreparedStatement pst = con.prepareStatement(
						"SELECT COUNT (STATUS) AS FEE_SUCCESS_COUNT FROM LSM_SERVICE_REQ_RES WHERE PINSTID = ?  AND STATUS IN ('SUCCESS','FAILURE') AND REQUESTTYPE LIKE 'FEE RECOVERY SERVICE : Fee Type%' ");) {
			pst.setString(1, pinstid);
			try (ResultSet rs = pst.executeQuery()) {
				if (rs.next()) {
					feeSuccessCount = rs.getInt("FEE_SUCCESS_COUNT");
				}
			}
		} catch (Exception e) {
			logger.info("info logger  get message() Exception occurred while fetching Case Type: "
					+ OperationUtillity.traceException(e));
		}
		return feeSuccessCount;
	}
	
	public static int checkNonExecutedFeeRecovery(String pinstid) {

		int nullCount = 0;
		try (Connection con = DBConnect.getConnection();
				PreparedStatement pst = con.prepareStatement(
						"SELECT COUNT(*) AS NULL_FEE_COUNT FROM LSM_FI_EXECUTION_DETAILS WHERE PINSTID = ? AND SERVICE_NAME = 'FEE RECOVERY' AND STATUS IS NULL");) {
			pst.setString(1, pinstid);
			try (ResultSet rs = pst.executeQuery()) {
				if (rs.next()) {
					nullCount = rs.getInt("NULL_FEE_COUNT");
				}
			}
			logger.info("ReRunDao.checkNonExecutedFeeRecovery() nullCount for PINSTID " + pinstid + " : " + nullCount);
		} catch (Exception e) {
			logger.info("Exception in ReRunDao.checkNonExecutedFeeRecovery(): " + OperationUtillity.traceException(e));
		}
		return nullCount;
	}
	
	public static boolean checkFailedFeeRecovery(String pinstid) {

		boolean hasInsufficientBalanceFailure = false;
		try (Connection con = DBConnect.getConnection();
				PreparedStatement pst = con.prepareStatement(
						"SELECT PINSTID, REQUESTTYPE, STATUS, MESSAGE, DATETIME FROM (SELECT PINSTID,REQUESTTYPE,STATUS,MESSAGE,DATETIME,ROW_NUMBER() OVER (PARTITION BY REQUESTTYPE ORDER BY DATETIME DESC) AS rn FROM LSM_SERVICE_REQ_RES WHERE REQUESTTYPE LIKE 'FEE RECOVERY SERVICE : Fee Type%' AND PINSTID = ?) WHERE rn = 1");) {
			pst.setString(1, pinstid);
			try (ResultSet rs = pst.executeQuery()) {
				while (rs.next()) {
					String status = OperationUtillity.NullReplace(rs.getString("STATUS"));
					String message = OperationUtillity.NullReplace(rs.getString("MESSAGE"));

					if ("FAILURE".equalsIgnoreCase(status) && "Upload Transaction is Failed due to Insufficient Balance"
							.equalsIgnoreCase(message != null ? message.trim() : "")) {
						hasInsufficientBalanceFailure = true;
						break;
					}
				}
			}
			logger.info("ReRunDao.checkFailedFeeRecovery() hasInsufficientBalanceFailure for PINSTID " + pinstid + " : " + hasInsufficientBalanceFailure);
		} catch (Exception e) {
			logger.info("Exception in ReRunDao.checkFailedFeeRecovery(): " + OperationUtillity.traceException(e));
		}
		return hasInsufficientBalanceFailure;
	}

}
