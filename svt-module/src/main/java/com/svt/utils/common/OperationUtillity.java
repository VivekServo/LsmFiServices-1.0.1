package com.svt.utils.common;

import java.io.ByteArrayOutputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import javax.xml.soap.SOAPMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;
import com.svt.utils.dataConnectivity.dbConnection;

@Repository
public class OperationUtillity {

	private static final Logger logger = LoggerFactory.getLogger(OperationUtillity.class);

	public static String customDateFormat(String inputDate) {
		String outputDate = "";
		SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd");
		SimpleDateFormat outputFormat = new SimpleDateFormat("dd-MM-yyyy");
		if (!NullReplace(inputDate).equals("")) {
			try {
				Date date = inputFormat.parse(inputDate);
				outputDate = outputFormat.format(date);
			} catch (ParseException e) {
				logger.info("OperationUtillity.customDateFormat()" + traceException(inputDate, e));
			}
		}
		return outputDate;
	}

	public String getuserName(String pinstid) throws SQLException {
		String username = null;

		try (Connection con = dbConnection.getConnection();
				 PreparedStatement statement = con.prepareStatement("select LOCKEDBYNAME,LOCKEDBYID from srv_ru_execution where PROCESSINSTANCEID = ? and LOCKEDBYNAME != 'System'")) {
				statement.setString(1, pinstid);
				ResultSet rs = statement.executeQuery();
				while (rs.next()) {
					username = rs.getString("LOCKEDBYNAME");
				}
		} catch (Exception e) {
			logger.info("OperationUtillity.getuserName().Exception\n" + OperationUtillity.traceException(pinstid, e));
		}
		return username;
	}

	// common for All
	public static Map<String, String> API_RequestResponse_Insert(String request, String account_Opening_Response,
			String req_type, String PINSTID, Map<String, String> API_REQ_RES_map, String requestUUID,String EncryptedReq,String EncryptedRes)
			throws SQLException {

		Map<String, String> EXTData = new HashMap<>();

		try (Connection con = dbConnection.getConnection();
				 PreparedStatement statement = con.prepareStatement("INSERT INTO LSM_SERVICE_REQ_RES (PINSTID,REQUEST_MESSAGE,RESPONSE_MESSSAGE,REQUESTTYPE,STATUS,DATETIME,RECORDID,MESSAGE,ENCRYPTED_REQ,ENCRYPTED_RES,CUSTID) VALUES (?,?,?,?,?,SYSDATE,AUTO_INCREMENT_RECORDID.nextval,?,?,?,?)")) {
				statement.setString(1, NullReplace(PINSTID));
				statement.setString(2, NullReplace(request));
				statement.setString(3, NullReplace(account_Opening_Response));
				statement.setString(4, NullReplace(req_type));
				statement.setString(5, NullReplace(API_REQ_RES_map.get("Status")));
				statement.setString(6, NullReplace(API_REQ_RES_map.get("ErrorDesc")));
				statement.setString(7, NullReplace(EncryptedReq));
				statement.setString(8, NullReplace(EncryptedRes));
				statement.setString(9, NullReplace(API_REQ_RES_map.get("fdrNo")));   //added for fdr no in CUSTID
				int int_count = statement.executeUpdate();
			logger.info("OperationUtillity.API_RequestResponse_Insert().int_count [" + int_count +"]");
		} catch (Exception e) {
			logger.info("OperationUtillity.API_RequestResponse_Insert()" + OperationUtillity.traceException(PINSTID, e));
		} 
		return EXTData;
	}

	public static Map<String, String> insertFiReqResMonitoring(String request, String account_Opening_Response,
			String req_type, String PINSTID, Map<String, String> API_REQ_RES_map, String requestUUID,String encryptedReq,String encryptedRes)
			throws SQLException {

		Map<String, String> EXTData = new HashMap<>();

		try (Connection con = dbConnection.getConnection();
				 PreparedStatement statement = con.prepareStatement("INSERT INTO MONT_SERVICE_REQ_RES (PINSTID, REQUEST_MESSAGE, RESPONSE_MESSSAGE, REQUESTTYPE, STATUS, DATETIME, RECORDID, MESSAGE,ENCRYPTED_REQ,ENCRYPTED_RES,CUSTID) VALUES (?,?,?,?,?,SYSDATE, AUTO_INCREMENT_RECORDID.nextval,?,?,?,?)")) {
				statement.setString(1, NullReplace(PINSTID));
				statement.setString(2, NullReplace(request));
				statement.setString(3, NullReplace(account_Opening_Response));
				statement.setString(4, NullReplace(req_type));
				statement.setString(5, NullReplace(API_REQ_RES_map.get("Status")));
				statement.setString(6, NullReplace(API_REQ_RES_map.get("ErrorDesc")));
				statement.setString(7, encryptedReq);
				statement.setString(8, encryptedRes);
				statement.setString(9, NullReplace(API_REQ_RES_map.get("fdrNo")));   //added for fdr no in CUSTID
				int int_count = statement.executeUpdate();
				logger.info("OperationUtillity.insertFiReqResMonitoring().int_count [" + int_count +"]");
		} catch (Exception e) {
			logger.info("OperationUtillity.insertFiReqResMonitoring().exception "+ OperationUtillity.traceException(PINSTID, e));
		} 
		return EXTData;
	}

	public static Object insrtLtstRcrdForMonitoringSrvic(String request, String accOpeningRes, String reqType,
			String pinstId, Map<String, String> apiReqRes, String requestUuid, Connection con) throws SQLException {

		String insrtQuery = "INSERT INTO MONT_SERVICE_LTST_REQ_RES "
				+ "(PINSTID, REQUEST_MESSAGE, RESPONSE_MESSSAGE, REQUESTTYPE, STATUS, DATETIME, RECORDID, MESSAGE) "
				+ "VALUES (?,?,?,?,?,SYSDATE, AUTO_INCREMENT_RECORDID.nextval,?)";
		String deleteQuery = "DELETE FROM MONT_SERVICE_LTST_REQ_RES WHERE PINSTID=? AND REQUESTTYPE=?";

		if (con == null) {
			return "connection not established";
		} else {
//				con.setAutoCommit(false);

			try (PreparedStatement pstmt = con.prepareStatement(deleteQuery)) {
				pstmt.setString(1, pinstId);
				pstmt.setString(2, reqType);
				pstmt.executeUpdate();
			} catch (Exception e) {
				logger.info("\nOperationUtillity.insrtLtstRcrdForLsmSrvic().deleteQuery : "
						+ OperationUtillity.traceException(pinstId, e));
			}

			try (PreparedStatement statement = con.prepareStatement(insrtQuery)) {
				statement.setString(1, NullReplace(pinstId));
				statement.setString(2, NullReplace(request));
				statement.setString(3, NullReplace(accOpeningRes));
				statement.setString(4, NullReplace(reqType));
				statement.setString(5, NullReplace(apiReqRes.get("Status")));
				statement.setString(6, NullReplace(apiReqRes.get("ErrorDesc")));
				int intCount = statement.executeUpdate();

				if (intCount > 0) {
//						con.commit();
					return "" + intCount + " row inserted for " + request + "";
				}

			} catch (Exception e) {
//					con.rollback();
				e.printStackTrace();
				logger.info("\nOperationUtillity.insrtLtstRcrdForLsmSrvic().insrtQuery : "
						+ OperationUtillity.traceException(pinstId, e));
			}
		}
		return "";
	}

	public static String soapMessageToString(SOAPMessage message) {

		String result = null;
		if (message != null) {
			ByteArrayOutputStream baos = null;
			try {
				baos = new ByteArrayOutputStream();
				message.writeTo(baos);
				result = baos.toString();
			} catch (Exception e) {
				logger.info("soapMessageToString closing connection Error " + traceException(e));
			} finally {
				if (baos != null) {
					try {
						baos.close();
					} catch (Exception e) {
						logger.info("soapMessageToString closing connection Error " + traceException(e));
						System.out.println("soapMessageToString closing connection Error ");
					}
				}
			}
		}
		System.out.println("OperationUtillity.soapMessageToString()");
		return result;
	}

	public static Object insrtLtstRcrdForLsmSrvic(String request, String accOpeningRes, String reqType, String pinstId,
			Map<String, String> apiReqRes, String requestUuid, Connection con) throws SQLException {

		String insrtQuery = "INSERT INTO LSM_SERVICE_LATEST_REQ_RES "
				+ "(PINSTID, REQUEST_MESSAGE, RESPONSE_MESSSAGE, REQUESTTYPE, STATUS, DATETIME, RECORDID, MESSAGE) "
				+ "VALUES (?,?,?,?,?,SYSDATE, AUTO_INCREMENT_RECORDID.nextval,?)";
		String deleteQuery = "DELETE FROM LSM_SERVICE_LATEST_REQ_RES WHERE PINSTID=? AND REQUESTTYPE=?";

		if (con == null) {
			return "connection not established";
		} else {
//				con.setAutoCommit(false);
			try (PreparedStatement pstmt = con.prepareStatement(deleteQuery)) {
				pstmt.setString(1, pinstId);
				pstmt.setString(2, reqType);
				pstmt.executeUpdate();
			} catch (Exception e) {
				e.printStackTrace();
				logger.info("\nOperationUtillity.insrtLtstRcrdForLsmSrvic().deleteQuery : "
						+ OperationUtillity.traceException(pinstId, e));
			}

			try (PreparedStatement statement = con.prepareStatement(insrtQuery)) {
				statement.setString(1, NullReplace(pinstId));
				statement.setString(2, NullReplace(request));
				statement.setString(3, NullReplace(accOpeningRes));
				statement.setString(4, NullReplace(reqType));
				statement.setString(5, NullReplace(apiReqRes.get("Status")));

				if (NullReplace(reqType).contains("FEE RECOVERY")
						&& NullReplace(apiReqRes.get("Status")).equals("SUCCESS")) {
					statement.setString(6, NullReplace(apiReqRes.get("Response1")));
				} else if (NullReplace(reqType).contains("FEE RECOVERY")
						&& NullReplace(apiReqRes.get("Status")).equals("FAILED")) {
					statement.setString(6, NullReplace(apiReqRes.get("Response1")));
				} else {
					statement.setString(6, NullReplace(apiReqRes.get("ErrorDesc")));
				}
				int intCount = statement.executeUpdate();

				if (intCount > 0) {
//						con.commit();
					return "" + intCount + " row inserted for " + request + "";
				}

			} catch (Exception e) {
//					con.rollback();
				e.printStackTrace();
				logger.info("\nOperationUtillity.insrtLtstRcrdForLsmSrvic().insrtQuery : "
						+ OperationUtillity.traceException(pinstId, e));
			}
		}
		return "";
	}

	public static String NullReplace(String value) {
		try {
			if (value == "null" || value == null) {
				value = "";
			}
		} catch (Exception ex) {
			value = "0";
			ex.printStackTrace();
			System.out.println("NullReplace Error " + traceException(ex));
		}
		return value;
	}

	public static String traceException(Exception exception) {
		StringBuilder stackTrace = new StringBuilder();
		stackTrace.append(System.lineSeparator());
		stackTrace.append(System.lineSeparator() + "EXCEPTION :");
		stackTrace.append(System.lineSeparator() + "Message : " + exception.getMessage());
		StackTraceElement[] elementArr = exception.getStackTrace();
		
		for (StackTraceElement element : elementArr) {
			if (element.getClassName().startsWith("com.svt")) {
				stackTrace.append(System.lineSeparator()).append("Class: ").append(element.getClassName())
						.append(System.lineSeparator()).append("Method: ").append(element.getMethodName())
						.append(System.lineSeparator()).append("Line: ").append(element.getLineNumber())
						.append(System.lineSeparator());
				break;
			}
		}
//		stackTrace.append(System.lineSeparator());
		return stackTrace.toString();
	}

	public static String traceException(String pinstid, Exception exception) {
		StringBuilder stackTrace = new StringBuilder();
		stackTrace.append(System.lineSeparator());
		stackTrace.append(System.lineSeparator() + "EXCEPTION [PINSTID =" + pinstid + "]");
		stackTrace.append(System.lineSeparator() + "Message : " + exception.getMessage());
//		StackTraceElement[] elementArr = Thread.currentThread().getStackTrace();
		StackTraceElement[] elementArr = exception.getStackTrace();

		for (StackTraceElement element : elementArr) {
			if (element.getClassName().startsWith("com.svt")) {
				stackTrace.append(System.lineSeparator()).append("Class: ").append(element.getClassName())
						.append(System.lineSeparator()).append("Method: ").append(element.getMethodName())
						.append(System.lineSeparator()).append("Line: ").append(element.getLineNumber())
						.append(System.lineSeparator());
				break;
			}
		}
		return stackTrace.toString();
	}
	
	public static String getSystemDateFormat() {
		String customFormatedDate = "";
		LocalDate date = LocalDate.now();
		DateTimeFormatter formater = DateTimeFormatter.ofPattern("dd-MM-yyyy");
		customFormatedDate = date.format(formater);
		return customFormatedDate; // dd-MM-yyyy
	}
}
