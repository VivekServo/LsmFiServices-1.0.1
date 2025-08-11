package com.LsmFiServices.Utility;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import javax.xml.soap.SOAPMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;

@Service
public class commonUtility {

	private static final Logger logger = LoggerFactory.getLogger(commonUtility.class);

	public static boolean isZero(String value) {
		if (value == null || value.isEmpty()) {
			return true;
		} else {
			double number = Double.parseDouble(value);
			return number == 0.0;
		}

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
				logger.info("commonUtility.soapMessageToString()->" + OperationUtillity.traceException(e));
			} finally {
				if (baos != null) {
					try {
						baos.close();
					} catch (Exception e) {
						logger.info("commonUtility.soapMessageToString().Exception\n"
								+ OperationUtillity.traceException(e));
					}
				}
			}
		}
		return result;

	}

	public static String dateFormat() {
		Calendar now = Calendar.getInstance();

		int date = now.get(Calendar.DATE);
		int month = now.get(Calendar.MONTH) + 1;
		int year = now.get(Calendar.YEAR);

		String formatyyyymmdd = String.format("%d-%02d-%02d", year, month, date);
		String formatddmmyyyy = String.format("%d-%02d-%02d", date, month, year);

		String newtrannum = formatyyyymmdd + "" + now.get(Calendar.HOUR_OF_DAY) + "" + now.get(Calendar.MINUTE) + ""
				+ now.get(Calendar.SECOND) + "" + now.get(Calendar.MILLISECOND);

		String sysdateandtime = formatyyyymmdd + "T" + now.get(Calendar.HOUR_OF_DAY) + ":" + now.get(Calendar.MINUTE)
				+ ":" + now.get(Calendar.SECOND) + "." + now.get(Calendar.MILLISECOND);

		return sysdateandtime;
	}

	public static String dateFormatdate() {
		Calendar now = Calendar.getInstance();

		int date = now.get(Calendar.DATE);
		int month = now.get(Calendar.MONTH) + 1;
		int year = now.get(Calendar.YEAR);

		String formatyyyymmdd = String.format("%d-%02d-%02d", year, month, date);
		String formatddmmyyyy = String.format("%d-%02d-%02d", date, month, year);

		String newtrannum = formatyyyymmdd + "" + now.get(Calendar.HOUR_OF_DAY) + "" + now.get(Calendar.MINUTE) + ""
				+ now.get(Calendar.SECOND) + "" + now.get(Calendar.MILLISECOND);

		String sysdate = formatyyyymmdd;

		return sysdate;
	}

	public static String createRequestUUID() {

		String requestId;
		Calendar now = Calendar.getInstance();
		int date = now.get(Calendar.DATE);
		int month = now.get(Calendar.MONTH) + 1;
		int year = now.get(Calendar.YEAR);

		String formatyyyymmdd = String.format("%d-%02d-%02d", year, month, date);
		String formatddmmyyyy = String.format("%d%02d%02d", date, month, year);

		requestId = "CLS_" + formatddmmyyyy + "" + now.get(Calendar.HOUR_OF_DAY) + "" + now.get(Calendar.MINUTE) + ""
				+ now.get(Calendar.SECOND) + "" + now.get(Calendar.MILLISECOND);

		return requestId;
	}

	public static String sysTimeWithT() {
		LocalTime now = LocalTime.now();
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("'T'HH:mm:ss.SSS");
		return now.format(formatter);
	}

	public static String millionString(String inputValue) {
		Double d = 0d;

		if (inputValue != "" && inputValue != null) {
			d = Double.parseDouble(inputValue);
		}

		Double value = d * 1000000;
		DecimalFormat df = new DecimalFormat("0.###");
		String a = df.format(value);

		return a;
	}

	public static String rotateDate(String value) {

		String formatedVal = "";
		if (value != null) {
			if (!value.equals("") && !value.equals("null")) {
				if (value.contains("-")) {
					String[] obj = value.split("-");
					formatedVal = obj[2] + "-" + obj[1] + "-" + obj[0];
				}
			}
		}
		return formatedVal;

	}

	// dd-MM-yyyy
	public static String customDateFormat() {
		String customFormatedDate = "";
		LocalDate date = LocalDate.now();
		DateTimeFormatter formater = DateTimeFormatter.ofPattern("dd-MM-yyyy");
		customFormatedDate = date.format(formater);
		return customFormatedDate; // dd-MM-yyyy
	}

	// for manipulating DB date to custom format
	public static String customDateInDDMMYYYY(String input) {
		if (input == null || input.isEmpty()) {
			return "";
		}
		DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
		DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
		LocalDate date = LocalDate.parse(input, inputFormatter);
		return date.format(outputFormatter);

	}

	// for manipulating DB date to custom format
	public static String dateBySlashSeperated(String datefromDB) {
		String slashSaperatedDate = "";
		if (datefromDB != null && datefromDB != "") {
			String[] rawDate = datefromDB.split("-");
			slashSaperatedDate = rawDate[2] + "/" + rawDate[1] + "/" + rawDate[0];
			System.out.println(slashSaperatedDate);
		}
		return slashSaperatedDate;
	}

	public static String getFIServiceLink() {
		String serviceLink = "";
		try (Connection con = DBConnect.getConnection();
				PreparedStatement statement = con.prepareStatement(Queries.PROVIDER_URL_QUERY);) {
			statement.setString(1, "FI_WebService_31_07_2024");
			try (ResultSet rs = statement.executeQuery();) {
				if (rs.next()) {
					serviceLink = OperationUtillity.NullReplace(rs.getString("CONFIGURATION_VALUE"));
				}
			}
		} catch (Exception ex) {
			logger.info("commonUtility.getFIServiceLink()\n" + OperationUtillity.traceException(ex));
		}
		return serviceLink;
	}
	
	public static String getResponseFromMW(String encryptedData,String endPointUrl) throws Exception {
		logger.info("commonUtility.getResponseFromMW() --> IN Encrypted Requestpacket ["+ encryptedData+"]" + "[endpoint url]---->"+ endPointUrl);
		StringBuilder response = new StringBuilder();
		
		URL url = new URL(endPointUrl);
		HttpURLConnection conn = (HttpURLConnection) url.openConnection();
		conn.setRequestMethod("POST");
		conn.setConnectTimeout(30000);
		conn.setRequestProperty("Content-Type","application/json");
//		conn.setRequestProperty("apikey","M33HVxq7E7fYwwQjxaGqnhjz2Xjf4GvwBWwm4BwygXk6r6Te");
//		conn.setRequestProperty("apikey","8kmETdGtjgZa8mn1nNuNVrHB41X8Z4Wdqmb9F1U5oR4wZ9Lw");
		conn.setRequestProperty("apikey","tw1MqZLuxcTpAbtBL7fsLcqSvch4gAUrfH4crnj4cXfXZkiS");
		conn.setUseCaches(false);
		conn.setDoOutput(true);
		
		try(OutputStreamWriter wr = new OutputStreamWriter(conn.getOutputStream())) {
			logger.info("commonUtility.sendEncryptedRequest() --> before Write ");
			wr.write(encryptedData);
		}
		logger.info("commonUtility.sendEncryptedRequest() --> before RespCode ");
		int RespCode = conn.getResponseCode();
		logger.info("commonUtility.sendEncryptedRequest() --> After RespCode "+RespCode);
		
		if(RespCode == HttpURLConnection.HTTP_OK) {
			try(BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
				String inputLine ;
				
				while((inputLine = in.readLine()) != null) {
					response.append(inputLine);
				}
				logger.info("commonUtility.sendEncryptedRequest() --> if Final response ");	
			}
		} else {
			try(BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
				String inputLine ;
				
				while((inputLine = in.readLine()) != null) {
					response.append(inputLine);
				}
				logger.info("commonUtility.sendEncryptedRequest() --> ELSE Final response ");	
			}
		}
		return response.toString();
	}
	
	public  static Map<String,String> getFIServiceLinksMiddleware() {
		HashMap<String,String> linksMap = new HashMap<String,String>();
		try (Connection con = DBConnect.getConnection();
				PreparedStatement statement = con.prepareStatement(
						"SELECT CONFIGURATION_PARAM,CONFIGURATION_VALUE FROM ICOS_CONFIGURATION WHERE CONFIGURATION_PARAM IN ('FI_HACLI_Inq_accountEnquiryURL','LSM_FI_APIKEY','LSM_FI_Cookie') ");) {
			try (ResultSet rs = statement.executeQuery();) {
				while (rs.next()) {
					linksMap.put(rs.getString("CONFIGURATION_PARAM"),rs.getString("CONFIGURATION_VALUE"));
				}
			}
		} catch (Exception ex) {
			logger.info("commonUtility.getFIServiceLink().Exception->" + OperationUtillity.traceException(ex));
		}
		return linksMap;
	}

	public static String getCustid(String pinstid, Connection con) {
		String custId = null;

		String custIdQuery = ReadPropertyFIle.getInstance().getPropConst().getProperty("cifId");
		try (PreparedStatement statement = con.prepareStatement(custIdQuery);) {
			statement.setString(1, pinstid);
			ResultSet rs = statement.executeQuery();
			while (rs.next()) {
				custId = OperationUtillity.NullReplace(rs.getString("ANSWER"));
			}

			if (statement != null) {
				statement.close();
			}

			if (rs != null) {
				rs.close();
			}
		} catch (Exception ex) {
			logger.info("commonUtility.getCustid()\n" + OperationUtillity.traceException(ex));
		}
		return custId;
	}

	public static String changedDateFormat(String inputDate) {
		String outputDate = "";
		Date date = null;
		try {
			SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd");
			date = inputFormat.parse(inputDate);
			SimpleDateFormat outputFormat = new SimpleDateFormat("dd-MM-yyyy");
			outputDate = outputFormat.format(date);
		} catch (ParseException e) {
			logger.info("commonUtility.changedDateFormat()\n" + OperationUtillity.traceException(e));
		}
		return outputDate;
	}

	public static String removeSpecialCharacters(String input) {
		if (input != null) {
			input = input.replaceAll("[^a-zA-Z0-9& ]", " ");
		}
		return input;
	}

	public static String replaceAnd(String input) {
		if (input != null) {
			input = input.replace("&", "&amp;");
		}
		return input;
	}

	public static String getStatus(String response) {
		String hostTransaction = "";
		String status = "";
		try {
			if (response.contains("<HostTransaction>")) {
				hostTransaction = response.substring(
						response.indexOf("<HostTransaction>") + "<HostTransaction>".length(),
						response.indexOf("</HostTransaction>"));
				if (hostTransaction.contains("<Status>")) {
					status = hostTransaction.substring(hostTransaction.indexOf("<Status>") + "<Status>".length(),
							hostTransaction.indexOf("</Status>"));
				}
			}
		} catch (Exception e) {
			logger.error("commonUtility.getStatus() {}", OperationUtillity.traceException(e));
		}
		return status.trim();
	}

	public static String getRequestUUID(String pinstid, String reqType) {
		String requestUuid = "";
		try (Connection con = DBConnect.getConnection();
				PreparedStatement statement = con.prepareStatement(
						"SELECT REQUEST_UUID FROM LSM_FI_EXECUTION_DETAILS WHERE PINSTID= ? AND REQUEST_TYPE = ?");) {
			statement.setString(1, pinstid);
			statement.setString(2, reqType);
			try (ResultSet rs = statement.executeQuery();) {
				if (rs.next()) {
					requestUuid = rs.getString("REQUEST_UUID");
				}
			}
		} catch (Exception ex) {
			logger.info("commonUtility.getRequestUUID().Exception->" + OperationUtillity.traceException(ex));
		}
		return requestUuid;
	}

	public static String getRequestUUID_1(String pinstid, String serviceName, String facility) {
		String requestUuid = "";
		try (Connection con = DBConnect.getConnection();
				PreparedStatement statement = con.prepareStatement(
						"SELECT REQUEST_UUID FROM LSM_FI_EXECUTION_DETAILS WHERE PINSTID= ? AND SERVICE_NAME = ? AND FACILITY = ? ");) {
			statement.setString(1, pinstid);
			statement.setString(2, serviceName);
			statement.setString(3, facility);
			try (ResultSet rs = statement.executeQuery();) {
				if (rs.next()) {
					requestUuid = rs.getString("REQUEST_UUID");
				}
			}
		} catch (Exception ex) {
			logger.info("commonUtility.getRequestUUID().Exception->" + OperationUtillity.traceException(ex));
		}
		return requestUuid;
	}

	public static String getRequestUUID_Account(String pinstid, String accountNo) {
		String requestUuid = "";
		try (Connection con = DBConnect.getConnection();
				PreparedStatement statement = con.prepareStatement(
						"SELECT REQUEST_UUID FROM LSM_FI_EXECUTION_DETAILS WHERE PINSTID= ? AND ACCOUNT_NUMBER  = ?");) {
			statement.setString(1, pinstid);
			statement.setString(2, accountNo);
			try (ResultSet rs = statement.executeQuery();) {
				if (rs.next()) {
					requestUuid = rs.getString("REQUEST_UUID");
				}
			}
		} catch (Exception ex) {
			logger.info("commonUtility.getRequestUUID().Exception->" + OperationUtillity.traceException(ex));
		}
		return requestUuid;
	}
	
	public static String checkStatusOfServiceForRerun(String pinstid) {
		String requestUuid = "";
		try (Connection con = DBConnect.getConnection();
				PreparedStatement statement = con.prepareStatement(
						"SELECT REQUEST_UUID FROM LSM_FI_EXECUTION_DETAILS WHERE PINSTID= ? AND ACCOUNT_NUMBER  = ?");) {
			statement.setString(1, pinstid);
			try (ResultSet rs = statement.executeQuery();) {
				if (rs.next()) {
					requestUuid = rs.getString("REQUEST_UUID");
				}
			}
		} catch (Exception ex) {
			logger.info("commonUtility.getRequestUUID().Exception->" + OperationUtillity.traceException(ex));
		}
		return requestUuid;
	}
	
	public Boolean getStatusForService(String pinstid, String requestType) {

		Boolean resp = false;
		String table_name = "";
		
		if(pinstid.contains("CGT")) {
			table_name ="CGTMSE_SERVICE_REQ_RES";
		} else {  
			table_name = "LSM_FI_EXECUTION_DETAILS";
		}

		try (Connection con = DBConnect.getConnection()) {
			try (PreparedStatement statement = con.prepareStatement(
					"select  STATUS from "+table_name+" where PINSTID = ? and REQUESTTYPE = ? and UPPER(STATUS)  != ? ");) {
				statement.setString(1, pinstid);
				statement.setString(2, requestType);
				statement.setString(3, "SUCCESS");
				try (ResultSet rs = statement.executeQuery();) {
					if (rs.next()) {
						resp = true;
					} else {
						resp = false;
					}
				}
			}
			logger.info("commonUtility.getStatusForService().Return Reponse : pinstid [" + pinstid + "] requestType ["+ requestType + "] [exe status flag[" + resp);
		} catch (Exception e) {
			logger.info("commonUtility.getStatusForService()" + OperationUtillity.traceException(pinstid, e));
		}
		return resp;
	}
	
	public  String getFIServiceLinkservices(String param) {
		String serviceLink = "";
		try (Connection con = DBConnect.getConnection();
				PreparedStatement statement = con.prepareStatement(
						"SELECT CONFIGURATION_VALUE FROM ICOS_CONFIGURATION WHERE CONFIGURATION_PARAM= ? ");) {
			statement.setString(1, param);
			try (ResultSet rs = statement.executeQuery();) {
				if (rs.next()) {
					serviceLink = rs.getString("CONFIGURATION_VALUE");
				}
			}
		} catch (Exception ex) {
			logger.info("commonUtility.getFIServiceLink().Exception->" + OperationUtillity.traceException(ex));
		}
		return serviceLink;
	}
	
	//changed on 10-7-25 amit
	public static String getResponseFromMW(String encryptedData,String endPointUrl,String APIKEY,String Cookie) throws Exception {
		logger.info("commonUtility.getResponseFromMW() --> IN Encrypted Requestpacket ["+ encryptedData+"]" + "[endpoint url]---->"+ endPointUrl);
		StringBuilder response = new StringBuilder();
		
		URL url = new URL(endPointUrl);
		HttpURLConnection conn = (HttpURLConnection) url.openConnection();
		conn.setRequestMethod("POST");
		conn.setConnectTimeout(30000);
		conn.setRequestProperty("Content-Type","application/json");
//		conn.setRequestProperty("apikey","M33HVxq7E7fYwwQjxaGqnhjz2Xjf4GvwBWwm4BwygXk6r6Te");
		conn.setRequestProperty("apikey",APIKEY);
		conn.setRequestProperty("Cookie",Cookie);
		conn.setUseCaches(false);
		conn.setDoOutput(true);
		
		try(OutputStreamWriter wr = new OutputStreamWriter(conn.getOutputStream())) {
			logger.info("commonUtility.sendEncryptedRequest() --> before Write ");
			wr.write(encryptedData);
		}
		logger.info("commonUtility.sendEncryptedRequest() --> before RespCode ");
		int RespCode = conn.getResponseCode();
		logger.info("commonUtility.sendEncryptedRequest() --> After RespCode "+RespCode);
		
		if(RespCode == HttpURLConnection.HTTP_OK) {
			try(BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
				String inputLine ;
				
				while((inputLine = in.readLine()) != null) {
					response.append(inputLine);
				}
				logger.info("commonUtility.sendEncryptedRequest() --> if Final response ");	
			}
		} else {
			try(BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
				String inputLine ;
				
				while((inputLine = in.readLine()) != null) {
					response.append(inputLine);
				}
				logger.info("commonUtility.sendEncryptedRequest() --> ELSE Final response ");	
			}
		}
		return response.toString();
	}
	
	public Map<String, String> convertFinalResponseToPojo(String pinstId, String lodgeCollateralResponsePacket,
			String Status,JsonNode root,String reqType ) throws JsonProcessingException, SQLException {
		Map<String, String> RspnsPckt = new WeakHashMap<>();
		String message="";
		try {
			logger.info("commonUtility.convertFinalResponseToPojo()",reqType);
			if (!(Status.equalsIgnoreCase("Success"))) {
                message = root.path("FIXML").path("Body").path("Error").path("FIBusinessException").path("ErrorDetail").path("ErrorDesc").asText();
                RspnsPckt.put("ErrorDesc", message);
			} else {
				RspnsPckt.put("ErrorDesc", Status);
			}
			logger.info("commonUtility.convertFinalResponseToPojo().message "+reqType+" message :"+message);
		} catch (Exception e) {
			logger.info("commonUtility.convertFinalResponseToPojo()",OperationUtillity.traceException(pinstId, e));
		}
		return RspnsPckt;
	}
	
	public static Map<String, String> convertLSMfiResptoPojo(String pinstId, String lodgeCollateralResponsePacket,
			String Status,JsonNode root,String reqType ) throws JsonProcessingException, SQLException {
		Map<String, String> RspnsPckt = new WeakHashMap<>();
		String message = "",errorDesc = "";
		int counter =0;
		try {
			if (!(Status.equalsIgnoreCase("Success"))) {
				logger.info("\ncommonUtility.convertLodgeCollateralResToPojo()",reqType);
					JsonNode errorArray = root.path("FIXML").path("Body").path("Error").path("FIBusinessException").path("ErrorDetail");
					
					if (errorArray.isArray()) {
			            for (JsonNode error : errorArray) {
			            	++counter ;
			                 errorDesc =   errorDesc + " " + counter + error.path("ErrorDesc").asText();
			            }
			            RspnsPckt.put("ErrorDesc", errorDesc);
			        } else {
			        	message = root.path("FIXML").path("Body").path("Error")
							    .path("FIBusinessException").path("ErrorDetail").path("ErrorDesc").asText();
			        	RspnsPckt.put("ErrorDesc", message);
			        }
			} else {
				logger.info("commonUtility.convertLSMfiResptoPojo() inside else of failure");
				message = root.path("FIXML").path("Body").path("executeFinacleScriptResponse")
					    .path("executeFinacleScript_CustomData").path("message").asText();
				RspnsPckt.put("ErrorDesc", message);
		        
			}
			
			logger.info("commonUtility.convertLSMfiResptoPojo().RspnsPckt :: "+RspnsPckt+"reqtype => "+ reqType);
		} catch (Exception e) {
			logger.info("commonUtility.convertLSMfiResptoPojo()",OperationUtillity.traceException(pinstId, e));
		}
		return RspnsPckt;
	}

	public static boolean checkStatusOfIndividualServiceFlagForCGT(String requestType, String pinstid) {

		boolean flag = true;
		try (Connection con = DBConnect.getConnection()) {
			String lsmNumberQuery = "SELECT STATUS FROM CGTMSE_SERVICE_REQ_RES WHERE PINSTID = ? AND REQUESTTYPE = ? ORDER BY DATETIME DESC FETCH FIRST ROW ONLY";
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
