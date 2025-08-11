package com.svt.service;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import com.svt.utils.common.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.svt.crypto.HybridEncrDecr;
import com.svt.dao.FetchStatus;
import com.svt.dao.SvtWithdrawalDao;
import com.svt.model.commonModel.InnerPojo;
import com.svt.model.commonModel.MainPojo;
import com.svt.model.commonModel.serviceDetails.ServiceDetails;
import com.svt.utils.common.CommonDataUtility;
import com.svt.utils.common.OperationUtillity;
import com.svt.utils.common.commonUtility;
import com.svt.utils.common.updateServiceDetails;
import com.svt.utils.common.xmlToMap;

@Service
public class SvtWithdrawalService {

	@Autowired
	SvtWithdrawalDao svtWithdrawalDao;

	@Autowired
	FetchStatus fetchStatus;

	@Autowired
	updateServiceDetails updtServiceDetails;
	
	@Autowired
	commonUtility common;
	
	@Autowired
	HybridEncrDecr hybrd;

	private static final Logger logger = LoggerFactory.getLogger(SvtWithdrawalService.class);

	public List<Object> svtWithdrawlImpl(String pinstid, String securityName, String subTypeSecurity, String typeOfSvt,
			String Product, String limitPrefix, String limitSuffix, String processName, String collateralId) {

		List<Object> svtvWithDrawalResults = new ArrayList<>();

		System.out
				.println("SvtWithdrawalService.svtWithdrawlImpl().pinstid" + pinstid + ", securityName" + securityName);

		if (subTypeSecurity.equals("ALL")) {
			ArrayList<MainPojo> subTypeSecurityList = svtWithdrawalDao.fetchwithdrawal(pinstid, processName);

			for (MainPojo withDrawalMainPj : subTypeSecurityList) {

				for (InnerPojo SvtSecurityDetailsInnerPojo : withDrawalMainPj.getInnerPojo()) {

					String requestUuid = commonUtility.createRequestUUID();
					String dateAndTime = commonUtility.dateFormat();

					withDrawalMainPj.setSubTypeSecurity(SvtSecurityDetailsInnerPojo.getSubTypeSecurity());
					withDrawalMainPj.setTypeOfSecurity(SvtSecurityDetailsInnerPojo.getTypeOfSecurity());
					withDrawalMainPj.setProduct(SvtSecurityDetailsInnerPojo.getProduct());
					withDrawalMainPj.setLimitPrefix(SvtSecurityDetailsInnerPojo.getLimitPrefix());
					withDrawalMainPj.setLimitSuffix(SvtSecurityDetailsInnerPojo.getLimitPrefix());
					withDrawalMainPj.setCollateralCode(
							CommonDataUtility.getCollateralCode(SvtSecurityDetailsInnerPojo.getTypeOfSecurity()));
					withDrawalMainPj.setCollateralId("");
					withDrawalMainPj.setRequestId(requestUuid);
					withDrawalMainPj.setDateAndTime(dateAndTime);

					// svtvWithDrawalResults.add(withDrawalCollateralId(pinstid, withDrawalMainPj,
					// processName,collateralId));

				}
			}
		} else {
			// for individual
			MainPojo withDrawalIndiPojo = svtWithdrawalDao.fetchIndividualProductDtls(pinstid, securityName,
					subTypeSecurity, typeOfSvt, Product, limitPrefix, limitSuffix, processName);
			for (InnerPojo SvtSecurityDetailsInnerPojo : withDrawalIndiPojo.getInnerPojo()) {

				String requestUuid = commonUtility.createRequestUUID();
				String dateAndTime = commonUtility.dateFormat();

				withDrawalIndiPojo.setSubTypeSecurity(SvtSecurityDetailsInnerPojo.getSubTypeSecurity());
				withDrawalIndiPojo.setTypeOfSecurity(SvtSecurityDetailsInnerPojo.getTypeOfSecurity());
				withDrawalIndiPojo.setProduct(SvtSecurityDetailsInnerPojo.getProduct());
				withDrawalIndiPojo.setLimitPrefix(SvtSecurityDetailsInnerPojo.getLimitPrefix());
				withDrawalIndiPojo.setLimitSuffix(SvtSecurityDetailsInnerPojo.getLimitPrefix());
				withDrawalIndiPojo.setCollateralCode(
						CommonDataUtility.getCollateralCode(SvtSecurityDetailsInnerPojo.getTypeOfSecurity()));
				withDrawalIndiPojo.setCollateralId("");
				withDrawalIndiPojo.setRequestId(requestUuid);
				withDrawalIndiPojo.setDateAndTime(dateAndTime);

				// svtvWithDrawalResults.add(withDrawalCollateralId(pinstid, withDrawalIndiPojo,
				// processName,collateralId));
			}
		}

		return svtvWithDrawalResults;
	}

//	public Map<String, String> convertwithDrawalResToPojo(String pinstid, String svtWithdrawalResMsg, String status)
//			throws JsonProcessingException, SQLException {
//
//		Map<String, String> svtWithdrawalResMap = new WeakHashMap<>();
//
//		if (!(status.equalsIgnoreCase("Success"))) {
//
//			JsonNode errorArray = null;
//			if(svtWithdrawalResMsg.contains("FISystemException")) {
//			     errorArray = root.path("FIXML").path("Body").path("Error").path("FISystemException").path("ErrorDetail");
//			} else {
//				 errorArray = root.path("FIXML").path("Body").path("Error").path("FIBusinessException").path("ErrorDetail");
//			}
//			
//			if (errorArray.isArray()) {
//	            for (JsonNode error : errorArray) {
//	            	++counter ;
//	                 errorDesc =   errorDesc + " " + counter + error.path("ErrorDesc").asText();
//	                 svtWithdrawalResMap.put("ErrorDesc", errorDesc);
//	                 logger.info("lodgeCollateralService.convertwithDrawalResToPojo() inside if "+requestType);
//	            }
//	        } else {
//	        	if(svtWithdrawalResMsg.contains("FISystemException")) {
//		        	message = root.path("FIXML").path("Body").path("Error")
//						    .path("FISystemException").path("ErrorDetail").path("ErrorDesc").asText();
//					} else {
//			        	message = root.path("FIXML").path("Body").path("Error")
//							    .path("FIBusinessException").path("ErrorDetail").path("ErrorDesc").asText();
//					}
//	        	svtWithdrawalResMap.put("ErrorDesc", message);
//	        }
//
//		} else {
//			svtWithdrawalResMap.putAll(xmlToMap.packetDataToMap(pinstid, svtWithdrawalResMsg));
//		}
//		return svtWithdrawalResMap;
//	}

	// for mainPojo
	public Map<String, String> withDrawalCollateralId(String pinstId, String processName, String facilityname,
			String collateralId, String secType, String secCode,Map<String,String> linksmap) {
		   String soapRequestPacket = "", requestParam = "",rqstType = "",cleanedpacket = "";

		Map<String, String> lodgeCollateralResponsePojoList = new HashMap();
		try {
			rqstType = "SVT WITHDRAWAL : " + facilityname + " : " + secType + " : " + collateralId;

			switch (secType) {
			case "BOOK DEBTS": // BD
				soapRequestPacket = createBookDebtRequestPacket(pinstId, secType, collateralId, secCode);
				logger.info("SvtWithdrawalService.BeforeCleaningPacket.BOOK DEBTS::::::" + soapRequestPacket);				
				cleanedpacket = hybrd.cleanJSON(soapRequestPacket);
				logger.info("SvtWithdrawalService.cleanedpacket.BOOK DEBTS::::::" + cleanedpacket);
				lodgeCollateralResponsePojoList.putAll(executeSoapMsgAndCreateRes(cleanedpacket, pinstId,
						collateralId, processName, rqstType, facilityname,linksmap));
				break;
			case "STOCK": // inv
				soapRequestPacket = createInventoryStockRequestPacket(pinstId, secType, collateralId, secCode);
				logger.info("SvtWithdrawalService.BeforeCleaningPacket.InventoryStock::::::" + soapRequestPacket);				
				cleanedpacket = hybrd.cleanJSON(soapRequestPacket);
				logger.info("SvtWithdrawalService.cleanedpacket.InventoryStock::::::" + cleanedpacket);
				lodgeCollateralResponsePojoList.putAll(executeSoapMsgAndCreateRes(cleanedpacket, pinstId,
						collateralId, processName, rqstType, facilityname,linksmap));
				break;
			case "MACHINERIES, ETC": // MAC
				soapRequestPacket = createMachineryRequestPacket(pinstId, secType, collateralId, secCode);
				logger.info("SvtWithdrawalService.BeforeCleaningPacket.MACHINERIES_ETC::::::" + soapRequestPacket);				
				cleanedpacket = hybrd.cleanJSON(soapRequestPacket);
				logger.info("SvtWithdrawalService.cleanedpacket.MACHINERIES_ETC::::::" + cleanedpacket);
				lodgeCollateralResponsePojoList.putAll(executeSoapMsgAndCreateRes(cleanedpacket, pinstId,
						collateralId, processName, rqstType, facilityname,linksmap));
				break;
			case "LIFE INSU. POLICIES/PLI": // LI

				soapRequestPacket = createLICRequestPacket(pinstId, secType, collateralId, secCode);
				logger.info("SvtWithdrawalService.BeforeCleaningPacket.LIC::::::" + soapRequestPacket);				
				cleanedpacket = hybrd.cleanJSON(soapRequestPacket);
				logger.info("SvtWithdrawalService.cleanedpacket.LIC::::::" + cleanedpacket);
				lodgeCollateralResponsePojoList.putAll(executeSoapMsgAndCreateRes(cleanedpacket, pinstId,
						collateralId, processName, rqstType, facilityname,linksmap));

				break;

			case "IMMOVABLE PROPERTY": // IMM
				soapRequestPacket = createIMMRequestPacket(pinstId, secType, collateralId, secCode);
				logger.info("SvtWithdrawalService.BeforeCleaningPacket.IMMOVABLE PROPERTY::::::" + soapRequestPacket);				
				cleanedpacket = hybrd.cleanJSON(soapRequestPacket);
				logger.info("SvtWithdrawalService.cleanedpacket.IMMOVABLE PROPERTY::::::" + cleanedpacket);
				lodgeCollateralResponsePojoList.putAll(executeSoapMsgAndCreateRes(cleanedpacket, pinstId,
						collateralId, processName, rqstType, facilityname,linksmap));
				break;
			case "MUTUAL FUNDS - UNITS": // MFU

				soapRequestPacket = createMutualFundsUnitRequestPacket(pinstId, secType, collateralId, secCode);
				logger.info("SvtWithdrawalService.BeforeCleaningPacket.MUTUAL FUNDS::::::" + soapRequestPacket);				
				cleanedpacket = hybrd.cleanJSON(soapRequestPacket);
				logger.info("SvtWithdrawalService.cleanedpacket.MUTUAL FUNDS::::::" + cleanedpacket);
				lodgeCollateralResponsePojoList.putAll(executeSoapMsgAndCreateRes(cleanedpacket, pinstId,
						collateralId, processName, rqstType, facilityname,linksmap));
				break;
			case "OTHERS": // Other/
				soapRequestPacket = createOthersRequestPacket(pinstId, secType, collateralId, secCode);
				logger.info("SvtWithdrawalService.BeforeCleaningPacket.OTHERS::::::" + soapRequestPacket);				
				cleanedpacket = hybrd.cleanJSON(soapRequestPacket);
				logger.info("SvtWithdrawalService.cleanedpacket.OTHERS::::::" + cleanedpacket);
				lodgeCollateralResponsePojoList.putAll(executeSoapMsgAndCreateRes(cleanedpacket, pinstId,
						collateralId, processName, rqstType, facilityname,linksmap));
				break;
			case "TRADEABLE SECURITIES": // TS
				soapRequestPacket = createTSRequestPacket(pinstId, secType, collateralId, secCode);
				logger.info("SvtWithdrawalService.BeforeCleaningPacket.TRADEABLE SECURITIES::::::" + soapRequestPacket);				
				cleanedpacket = hybrd.cleanJSON(soapRequestPacket);
				logger.info("SvtWithdrawalService.cleanedpacket.TRADEABLE SECURITIES::::::" + cleanedpacket);
				lodgeCollateralResponsePojoList.putAll(executeSoapMsgAndCreateRes(cleanedpacket, pinstId,
						collateralId, processName, rqstType, facilityname,linksmap));
				break;

			case "DEPOSITS": // FD
				soapRequestPacket = createFDRequestPacket(pinstId, secType, collateralId, secCode);
				logger.info("SvtWithdrawalService.BeforeCleaningPacket.DEPOSITS::::::" + soapRequestPacket);				
				cleanedpacket = hybrd.cleanJSON(soapRequestPacket);
				logger.info("SvtWithdrawalService.cleanedpacket.DEPOSITS::::::" + cleanedpacket);
				lodgeCollateralResponsePojoList.putAll(executeSoapMsgAndCreateRes(cleanedpacket, pinstId,
						collateralId, processName, rqstType, facilityname,linksmap));
				break;

			default:
				break;
			}

		} catch (Exception e) {
			e.printStackTrace();
			logger.info("SvtWithdrawalService.withDrawalCollateralId()" + OperationUtillity.traceException(pinstId, e));
			updtServiceDetails.updateInitialStatusInFiExecutionTable(new ServiceDetails(pinstId, rqstType,
					"SVT WITHDRAWAL", rqstType, "FAILED", cleanedpacket, "", e.getMessage(), false));
		}
		return lodgeCollateralResponsePojoList;
	}

	public Map<String, String> executeSoapMsgAndCreateRes(String soapRequestPacket, String pinstid, String collateralId,
			String processName, String rqstType, String facilityname ,Map<String,String> linksmap) throws Exception {
		Map<String, String> svtWithdrawalResMap = new HashMap<>();
		String Status = "";
		Boolean retriger = false;

		Boolean executeStatus = fetchStatus.getStatusForService(pinstid, rqstType, processName);
		logger.info("\n[SvtWithdrawalService.executeSoapMsgAndCreateRes()].[pinstid = " + pinstid + " ].[requestType ="
				+ rqstType + "[executeStatus =" + executeStatus);
		if (executeStatus) {
//			String svtWithdrawalResMsg = SOAPRequestUtility.soapResponse(soapRequestPacket);

			String EncryptedPacket = HybridEncrDecr.getEncryptedRequestPacket(soapRequestPacket);
		    String	lodgeWithdrawalResponsePacket = commonUtility.getResponseFromMW(EncryptedPacket,linksmap.get("FI_CMN_WithDrawColl"),linksmap.get("LSM_SVT_APIKEY"));
			logger.info("\n[SvtWithdrawalService.lodgeCollateralResponsePacket()].[Final Response Before Decrypt ] === "+ lodgeWithdrawalResponsePacket);
			String responsePacket = HybridEncrDecr.getDecryptedResponsePacket(lodgeWithdrawalResponsePacket);
			logger.info("\n[SvtWithdrawalService.getDecryptedResponsePacket()].[Final Response After Decrypt] === "+ responsePacket);
			
			try {
				
				ObjectMapper mapper = new ObjectMapper();
				JsonNode root = mapper.readTree(responsePacket);

				Status = root.path("FIXML").path("Header").path("ResponseHeader")
					    .path("HostTransaction").path("Status").asText();
				
				String message = root.path("SOAPMessage").path("Envelope").path("Body").path("executeServiceResponse")
					    .path("executeServiceReturn").path("FIXML").path("Body").path("executeFinacleScriptResponse")
					    .path("executeFinacleScript_CustomData").path("message").asText();
				
				svtWithdrawalResMap.putAll(convertLodgeCollateralResToPojo(pinstid, lodgeWithdrawalResponsePacket, Status,root, rqstType));
				svtWithdrawalResMap.put(rqstType, Status);
				svtWithdrawalResMap.put("REQUEST_TYPE", rqstType);

				
				if (!"SUCCESS".equalsIgnoreCase(Status)) {
					retriger = true;
				}

				updtServiceDetails.updateInitialStatusInFiExecutionTable(
						new ServiceDetails(pinstid, rqstType, "SVT WITHDRAWAL", rqstType, Status, soapRequestPacket,
								responsePacket, svtWithdrawalResMap.get("ErrorDesc"), retriger));

				if (processName.equalsIgnoreCase("Limit_Setup")) {
					OperationUtillity.API_RequestResponse_Insert(soapRequestPacket, responsePacket, rqstType,
							pinstid, svtWithdrawalResMap, "",EncryptedPacket,lodgeWithdrawalResponsePacket);
				} else if (processName.equalsIgnoreCase("Monitoring")) {
					OperationUtillity.insertFiReqResMonitoring(soapRequestPacket, responsePacket, rqstType,
							pinstid, svtWithdrawalResMap, "",EncryptedPacket,lodgeWithdrawalResponsePacket);
				}

			} catch (Exception e) {
				e.printStackTrace();
				logger.info("SvtWithdrawalService.executeSoapMsgAndCreateRes()"
						+ OperationUtillity.traceException(pinstid, e));
				updtServiceDetails.updateInitialStatusInFiExecutionTable(
						new ServiceDetails(pinstid, rqstType, "SVT WITHDRAWAL", rqstType, Status, soapRequestPacket,
								responsePacket, svtWithdrawalResMap.get("ErrorDesc"), retriger));
			}
		} else {
			svtWithdrawalResMap.put(rqstType, "SUCCESS");
		}
		svtWithdrawalResMap.put("WITHDRAWAL : " + facilityname + " : " + collateralId, Status);
		return svtWithdrawalResMap;
	}

	public String createBookDebtRequestPacket(String pinstId, String secType, String collateralId, String secCode) {

		String rqstPacket = "";
		ObjectMapper mapper = new ObjectMapper();
		ObjectNode root = mapper.createObjectNode();
		
		try {
			String requestUuid = commonUtility.createRequestUUID();
			String dateAndTime = commonUtility.dateFormat();

//			rqstPacket = "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:web=\"http://webservice.fiusb.ci.infosys.com\"><soapenv:Header/><soapenv:Body><web:executeService><arg_0_0><![CDATA[<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
//					+ "<FIXML xsi:schemaLocation=\"http://www.finacle.com/fixml executeFinacleScript.xsd\" xmlns=\"http://www.finacle.com/fixml\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\">\r\n"
//					+ "<Header>\r\n" + "<RequestHeader>\r\n" + "<MessageKey>\r\n" + "<RequestUUID>" + requestUuid
//					+ "</RequestUUID>\r\n" + "<ServiceRequestId>executeFinacleScript</ServiceRequestId>\r\n"
//					+ "<ServiceRequestVersion>10.2</ServiceRequestVersion>\r\n" + "<ChannelId>UAT</ChannelId>\r\n"
//					+ "</MessageKey>\r\n" + "<RequestMessageInfo>\r\n" + "<BankId>BM3</BankId>\r\n"
//					+ "<ArmCorrelationId>\r\n" + "</ArmCorrelationId>\r\n" + "<MessageDateTime>" + dateAndTime
//					+ "</MessageDateTime>\r\n" + "</RequestMessageInfo>\r\n" + "</RequestHeader>\r\n" + "</Header>\r\n"
//					+ "<Body>\r\n" + "<executeFinacleScriptRequest>\r\n" + "<ExecuteFinacleScriptInputVO>\r\n"
//					+ "<requestId>FI_CMN_WithDrawColl.scr</requestId>\r\n" + "</ExecuteFinacleScriptInputVO>\r\n"
//					+ "<executeFinacleScript_CustomData>\r\n" + "<CollateralId>" + collateralId + "</CollateralId>\r\n"
//					+ "<Coll_Code>" + secCode + "</Coll_Code>\r\n" + "<Remarks>" + pinstId + "</Remarks>\r\n"
//					+ "<ServiceCode>BOOKDEBT</ServiceCode>\r\n" + // BOOKDEBT
//					"</executeFinacleScript_CustomData>\r\n" + "</executeFinacleScriptRequest>\r\n" + "</Body>\r\n"
//					+ "</FIXML>\r\n" + "]]></arg_0_0></web:executeService></soapenv:Body></soapenv:Envelope>";
			
//			rqstPacket = "{" + 
//					"    \"MessageType\": \"1200\"," + 
//					"    \"ProcCode\": \"FI0445\"," + 
//					"    \"FIXML\": {" + 
//					"        \"Header\": {" + 
//					"            \"RequestHeader\": {" + 
//					"                \"MessageKey\": {" + 
//					"                    \"RequestUUID\": \""+ requestUuid+"\"," + 
//					"                    \"ServiceRequestId\": \"executeFinacleScript\"," + 
//					"                    \"ServiceRequestVersion\": \"10.2\"," + 
//					"                    \"ChannelId\": \"UAT\"" + 
//					"                }," + 
//					"                \"RequestMessageInfo\": {" + 
//					"                    \"BankId\": \"BM3\"," + 
//					"                    \"ArmCorrelationId\": {}," + 
//					"                    \"MessageDateTime\": \""+ dateAndTime+"\"" + 
//					"                }" + 
//					"            }" + 
//					"        }," + 
//					"        \"Body\": {" + 
//					"            \"executeFinacleScriptRequest\": {" + 
//					"                \"ExecuteFinacleScriptInputVO\": {" + 
//					"                    \"requestId\": \"FI_CMN_WithDrawColl.scr\"" + 
//					"                }," + 
//					"                \"executeFinacleScript_CustomData\": {" + 
//					"                    \"CollateralId\": \""+ collateralId +"\"," + 
//					"                    \"Coll_Code\": \""+ secCode +"\"," + 
//					"                    \"Remarks\": \""+ pinstId +"\"," + 
//					"                    \"ServiceCode\": \"BOOKDEBT\"" + 
//					"                }" + 
//					"            }" + 
//					"        }" + 
//					"    }" + 
//					"}";
			


			root.put("MessageType", "1200");
			root.put("ProcCode", "FI0445");

			// FIXML
			ObjectNode fixml = root.putObject("FIXML");

			// Header
			ObjectNode header = fixml.putObject("Header");
			ObjectNode requestHeader = header.putObject("RequestHeader");

			// MessageKey
			ObjectNode messageKey = requestHeader.putObject("MessageKey");
			messageKey.put("RequestUUID", requestUuid);
			messageKey.put("ServiceRequestId", "executeFinacleScript");
			messageKey.put("ServiceRequestVersion", "10.2");
			messageKey.put("ChannelId", "UAT");

			// RequestMessageInfo
			ObjectNode requestMessageInfo = requestHeader.putObject("RequestMessageInfo");
			requestMessageInfo.put("BankId", "BM3");
			requestMessageInfo.set("ArmCorrelationId", mapper.createObjectNode()); // empty object
			requestMessageInfo.put("MessageDateTime", dateAndTime);

			// Body
			ObjectNode body = fixml.putObject("Body");
			ObjectNode executeFinacleScriptRequest = body.putObject("executeFinacleScriptRequest");

			// ExecuteFinacleScriptInputVO
			ObjectNode inputVO = executeFinacleScriptRequest.putObject("ExecuteFinacleScriptInputVO");
			inputVO.put("requestId", "FI_CMN_WithDrawColl.scr");

			// executeFinacleScript_CustomData
			ObjectNode customData = executeFinacleScriptRequest.putObject("executeFinacleScript_CustomData");
			customData.put("CollateralId", collateralId);
			customData.put("Coll_Code", secCode);
			customData.put("Remarks", pinstId);
			customData.put("ServiceCode", "BOOKDEBT");

			// Convert to JSON string
			rqstPacket = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(root);


		} catch (Exception e) {
			e.printStackTrace();
			logger.info("lodgeCollateralService.createBookDebtRequestPacket()" + OperationUtillity.traceException(e));
		}
		return rqstPacket;
	}

	public String createInventoryStockRequestPacket(String pinstId, String secType, String collateralId,
			String secCode) {
		String rqstPacket = "";
		try {
			String requestUuid = commonUtility.createRequestUUID();
			String dateAndTime = commonUtility.dateFormat();

//			rqstPacket = "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:web=\"http://webservice.fiusb.ci.infosys.com\"><soapenv:Header/><soapenv:Body><web:executeService><arg_0_0><![CDATA[<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
//					+ "<FIXML xsi:schemaLocation=\"http://www.finacle.com/fixml executeFinacleScript.xsd\" xmlns=\"http://www.finacle.com/fixml\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\">\r\n"
//					+ "<Header>\r\n" + "<RequestHeader>\r\n" + "<MessageKey>\r\n" + "<RequestUUID>" + requestUuid
//					+ "</RequestUUID>\r\n" + "<ServiceRequestId>executeFinacleScript</ServiceRequestId>\r\n"
//					+ "<ServiceRequestVersion>10.2</ServiceRequestVersion>\r\n" + "<ChannelId>UAT</ChannelId>\r\n"
//					+ "</MessageKey>\r\n" + "<RequestMessageInfo>\r\n" + "<BankId>BM3</BankId>\r\n"
//					+ "<ArmCorrelationId>\r\n" + "</ArmCorrelationId>\r\n" + "<MessageDateTime>" + dateAndTime
//					+ "</MessageDateTime>\r\n" + "</RequestMessageInfo>\r\n" + "</RequestHeader>\r\n" + "</Header>\r\n"
//					+ "<Body>\r\n" + "<executeFinacleScriptRequest>\r\n" + "<ExecuteFinacleScriptInputVO>\r\n"
//					+ "<requestId>FI_CMN_WithDrawColl.scr</requestId>\r\n" + "</ExecuteFinacleScriptInputVO>\r\n"
//					+ "<executeFinacleScript_CustomData>\r\n" + "<CollateralId>" + collateralId + "</CollateralId>\r\n"
//					+ "<Coll_Code>" + secCode + "</Coll_Code>\r\n" + "<Remarks>" + pinstId + "</Remarks>\r\n"
//					+ "<ServiceCode>INVSTOCK</ServiceCode>\r\n" + // INVSTOCK
//					"</executeFinacleScript_CustomData>\r\n" + "</executeFinacleScriptRequest>\r\n" + "</Body>\r\n"
//					+ "</FIXML>\r\n" + "]]></arg_0_0></web:executeService></soapenv:Body></soapenv:Envelope>";
			
//			rqstPacket = "{" + 
//					"    \"MessageType\": \"1200\"," + 
//					"    \"ProcCode\": \"FI0445\"," + 
//					"    \"FIXML\": {" + 
//					"        \"Header\": {" + 
//					"            \"RequestHeader\": {" + 
//					"                \"MessageKey\": {" + 
//					"                    \"RequestUUID\": \""+ requestUuid+"\"," + 
//					"                    \"ServiceRequestId\": \"executeFinacleScript\"," + 
//					"                    \"ServiceRequestVersion\": \"10.2\"," + 
//					"                    \"ChannelId\": \"UAT\"" + 
//					"                }," + 
//					"                \"RequestMessageInfo\": {" + 
//					"                    \"BankId\": \"BM3\"," + 
//					"                    \"ArmCorrelationId\": {}," + 
//					"                    \"MessageDateTime\": \""+ dateAndTime+"\"" + 
//					"                }" + 
//					"            }" + 
//					"        }," + 
//					"        \"Body\": {" + 
//					"            \"executeFinacleScriptRequest\": {" + 
//					"                \"ExecuteFinacleScriptInputVO\": {" + 
//					"                    \"requestId\": \"FI_CMN_WithDrawColl.scr\"" + 
//					"                }," + 
//					"                \"executeFinacleScript_CustomData\": {" + 
//					"                    \"CollateralId\": \""+ collateralId +"\"," + 
//					"                    \"Coll_Code\": \"" + secCode +"\"," + 
//					"                    \"Remarks\": \""+ pinstId +"\"," + 
//					"                    \"ServiceCode\": \"INVSTOCK\"" + 
//					"                }" + 
//					"            }" + 
//					"        }" + 
//					"    }" + 
//					"}";
			
			ObjectMapper mapper = new ObjectMapper();
			ObjectNode root = mapper.createObjectNode();

			root.put("MessageType", "1200");
			root.put("ProcCode", "FI0445");

			// FIXML
			ObjectNode fixml = root.putObject("FIXML");

			// Header
			ObjectNode header = fixml.putObject("Header");
			ObjectNode requestHeader = header.putObject("RequestHeader");

			// MessageKey
			ObjectNode messageKey = requestHeader.putObject("MessageKey");
			messageKey.put("RequestUUID", requestUuid);
			messageKey.put("ServiceRequestId", "executeFinacleScript");
			messageKey.put("ServiceRequestVersion", "10.2");
			messageKey.put("ChannelId", "UAT");

			// RequestMessageInfo
			ObjectNode requestMessageInfo = requestHeader.putObject("RequestMessageInfo");
			requestMessageInfo.put("BankId", "BM3");
			requestMessageInfo.set("ArmCorrelationId", mapper.createObjectNode()); // empty object
			requestMessageInfo.put("MessageDateTime", dateAndTime);

			// Body
			ObjectNode body = fixml.putObject("Body");
			ObjectNode executeFinacleScriptRequest = body.putObject("executeFinacleScriptRequest");

			// ExecuteFinacleScriptInputVO
			ObjectNode inputVO = executeFinacleScriptRequest.putObject("ExecuteFinacleScriptInputVO");
			inputVO.put("requestId", "FI_CMN_WithDrawColl.scr");

			// executeFinacleScript_CustomData
			ObjectNode customData = executeFinacleScriptRequest.putObject("executeFinacleScript_CustomData");
			customData.put("CollateralId", collateralId);
			customData.put("Coll_Code", secCode);
			customData.put("Remarks", pinstId);
			customData.put("ServiceCode", "INVSTOCK");

			// Convert to JSON string
			rqstPacket = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(root);


		} catch (Exception e) {
			e.printStackTrace();
			logger.info(
					"lodgeCollateralService.createInventoryStockRequestPacket()" + OperationUtillity.traceException(e));
		}
		return rqstPacket;
	}

	public String createMachineryRequestPacket(String pinstId, String secType, String collateralId, String secCode) {

		String rqstPacket = "";
		ObjectMapper mapper = new ObjectMapper();
		ObjectNode root = mapper.createObjectNode();
		try {
			String requestUuid = commonUtility.createRequestUUID();
			String dateAndTime = commonUtility.dateFormat();

//			rqstPacket = "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:web=\"http://webservice.fiusb.ci.infosys.com\"><soapenv:Header/><soapenv:Body><web:executeService><arg_0_0><![CDATA[<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
//					+ "<FIXML xsi:schemaLocation=\"http://www.finacle.com/fixml executeFinacleScript.xsd\" xmlns=\"http://www.finacle.com/fixml\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\">\r\n"
//					+ "<Header>\r\n" + "<RequestHeader>\r\n" + "<MessageKey>\r\n" + "<RequestUUID>" + requestUuid
//					+ "</RequestUUID>\r\n" + "<ServiceRequestId>executeFinacleScript</ServiceRequestId>\r\n"
//					+ "<ServiceRequestVersion>10.2</ServiceRequestVersion>\r\n" + "<ChannelId>UAT</ChannelId>\r\n"
//					+ "</MessageKey>\r\n" + "<RequestMessageInfo>\r\n" + "<BankId>BM3</BankId>\r\n"
//					+ "<ArmCorrelationId>\r\n" + "</ArmCorrelationId>\r\n" + "<MessageDateTime>" + dateAndTime
//					+ "</MessageDateTime>\r\n" + "</RequestMessageInfo>\r\n" + "</RequestHeader>\r\n" + "</Header>\r\n"
//					+ "<Body>\r\n" + "<executeFinacleScriptRequest>\r\n" + "<ExecuteFinacleScriptInputVO>\r\n"
//					+ "<requestId>FI_CMN_WithDrawColl.scr</requestId>\r\n" + "</ExecuteFinacleScriptInputVO>\r\n"
//					+ "<executeFinacleScript_CustomData>\r\n" + "<CollateralId>" + collateralId + "</CollateralId>\r\n"
//					+ "<Coll_Code>" + secCode + "</Coll_Code>\r\n" + "<Remarks>" + pinstId + "</Remarks>\r\n"
//					+ "<ServiceCode>MACHINERY</ServiceCode>\r\n" + // MACHINERY
//					"</executeFinacleScript_CustomData>\r\n" + "</executeFinacleScriptRequest>\r\n" + "</Body>\r\n"
//					+ "</FIXML>\r\n" + "]]></arg_0_0></web:executeService></soapenv:Body></soapenv:Envelope>";
			
//			rqstPacket = "{" + 
//					"    \"MessageType\": \"1200\"," + 
//					"    \"ProcCode\": \"FI0445\"," + 
//					"    \"FIXML\": {" + 
//					"        \"Header\": {" + 
//					"            \"RequestHeader\": {" + 
//					"                \"MessageKey\": {" + 
//					"                    \"RequestUUID\": \""+ requestUuid+"\"," + 
//					"                    \"ServiceRequestId\": \"executeFinacleScript\"," + 
//					"                    \"ServiceRequestVersion\": \"10.2\"," + 
//					"                    \"ChannelId\": \"UAT\"" + 
//					"                }," + 
//					"                \"RequestMessageInfo\": {" + 
//					"                    \"BankId\": \"BM3\"," + 
//					"                    \"ArmCorrelationId\": {}," + 
//					"                    \"MessageDateTime\": \""+ dateAndTime+"\"" + 
//					"                }" + 
//					"            }" + 
//					"        }," + 
//					"        \"Body\": {" + 
//					"            \"executeFinacleScriptRequest\": {" + 
//					"                \"ExecuteFinacleScriptInputVO\": {" + 
//					"                    \"requestId\": \"FI_CMN_WithDrawColl.scr\"" + 
//					"                }," + 
//					"                \"executeFinacleScript_CustomData\": {" + 
//					"                    \"CollateralId\": \"" + collateralId + "\"," + 
//					"                    \"Coll_Code\": \"" + secCode +"\"," + 
//					"                    \"Remarks\": \""+ pinstId +"\"," + 
//					"                    \"ServiceCode\": \"MACHINERY\"" + 
//					"                }" + 
//					"            }" + 
//					"        }" + 
//					"    }" + 
//					"}";
			

			root.put("MessageType", "1200");
			root.put("ProcCode", "FI0445");

			// FIXML
			ObjectNode fixml = root.putObject("FIXML");

			// Header
			ObjectNode header = fixml.putObject("Header");
			ObjectNode requestHeader = header.putObject("RequestHeader");

			// MessageKey
			ObjectNode messageKey = requestHeader.putObject("MessageKey");
			messageKey.put("RequestUUID", requestUuid);
			messageKey.put("ServiceRequestId", "executeFinacleScript");
			messageKey.put("ServiceRequestVersion", "10.2");
			messageKey.put("ChannelId", "UAT");

			// RequestMessageInfo
			ObjectNode requestMessageInfo = requestHeader.putObject("RequestMessageInfo");
			requestMessageInfo.put("BankId", "BM3");
			requestMessageInfo.set("ArmCorrelationId", mapper.createObjectNode()); // empty object
			requestMessageInfo.put("MessageDateTime", dateAndTime);

			// Body
			ObjectNode body = fixml.putObject("Body");
			ObjectNode executeFinacleScriptRequest = body.putObject("executeFinacleScriptRequest");

			// ExecuteFinacleScriptInputVO
			ObjectNode inputVO = executeFinacleScriptRequest.putObject("ExecuteFinacleScriptInputVO");
			inputVO.put("requestId", "FI_CMN_WithDrawColl.scr");

			// executeFinacleScript_CustomData
			ObjectNode customData = executeFinacleScriptRequest.putObject("executeFinacleScript_CustomData");
			customData.put("CollateralId", collateralId);
			customData.put("Coll_Code", secCode);
			customData.put("Remarks", pinstId);
			customData.put("ServiceCode", "MACHINERY");

			// Convert to JSON string
			rqstPacket = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(root);


		} catch (Exception e) {
			e.printStackTrace();
			logger.info("lodgeCollateralService.createMachineryRequestPacket()" + OperationUtillity.traceException(e));
		}
		return rqstPacket;
	}

	public String createLICRequestPacket(String pinstId, String secType, String collateralId, String secCode) {

		String rqstPacket = "";
		ObjectMapper mapper = new ObjectMapper();
		ObjectNode root = mapper.createObjectNode();
		try {
			String requestUuid = commonUtility.createRequestUUID();
			String dateAndTime = commonUtility.dateFormat();

//			rqstPacket = "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:web=\"http://webservice.fiusb.ci.infosys.com\"><soapenv:Header/><soapenv:Body><web:executeService><arg_0_0><![CDATA[<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
//					+ "<FIXML xsi:schemaLocation=\"http://www.finacle.com/fixml executeFinacleScript.xsd\" xmlns=\"http://www.finacle.com/fixml\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\">\r\n"
//					+ "<Header>\r\n" + "<RequestHeader>\r\n" + "<MessageKey>\r\n" + "<RequestUUID>" + requestUuid
//					+ "</RequestUUID>\r\n" + "<ServiceRequestId>executeFinacleScript</ServiceRequestId>\r\n"
//					+ "<ServiceRequestVersion>10.2</ServiceRequestVersion>\r\n" + "<ChannelId>UAT</ChannelId>\r\n"
//					+ "</MessageKey>\r\n" + "<RequestMessageInfo>\r\n" + "<BankId>BM3</BankId>\r\n"
//					+ "<ArmCorrelationId>\r\n" + "</ArmCorrelationId>\r\n" + "<MessageDateTime>" + dateAndTime
//					+ "</MessageDateTime>\r\n" + "</RequestMessageInfo>\r\n" + "</RequestHeader>\r\n" + "</Header>\r\n"
//					+ "<Body>\r\n" + "<executeFinacleScriptRequest>\r\n" + "<ExecuteFinacleScriptInputVO>\r\n"
//					+ "<requestId>FI_CMN_WithDrawColl.scr</requestId>\r\n" + "</ExecuteFinacleScriptInputVO>\r\n"
//					+ "<executeFinacleScript_CustomData>\r\n" + "<CollateralId>" + collateralId + "</CollateralId>\r\n"
//					+ "<Coll_Code>" + secCode + "</Coll_Code>\r\n" + "<Remarks>" + pinstId + "</Remarks>\r\n"
//					+ "<ServiceCode>LIFEINSU</ServiceCode>\r\n" + // LIFEINSU
//					"</executeFinacleScript_CustomData>\r\n" + "</executeFinacleScriptRequest>\r\n" + "</Body>\r\n"
//					+ "</FIXML>\r\n" + "]]></arg_0_0></web:executeService></soapenv:Body></soapenv:Envelope>";
			
//			rqstPacket = "{" + 
//					"    \"MessageType\": \"1200\"," + 
//					"    \"ProcCode\": \"FI0445\"," + 
//					"    \"FIXML\": {" + 
//					"        \"Header\": {" + 
//					"            \"RequestHeader\": {" + 
//					"                \"MessageKey\": {" + 
//					"                    \"RequestUUID\": \""+ requestUuid+"\"," + 
//					"                    \"ServiceRequestId\": \"executeFinacleScript\"," + 
//					"                    \"ServiceRequestVersion\": \"10.2\"," + 
//					"                    \"ChannelId\": \"UAT\"" + 
//					"                }," + 
//					"                \"RequestMessageInfo\": {" + 
//					"                    \"BankId\": \"BM3\"," + 
//					"                    \"ArmCorrelationId\": {}," + 
//					"                    \"MessageDateTime\": \""+ dateAndTime+"\"" + 
//					"                }" + 
//					"            }" + 
//					"        }," + 
//					"        \"Body\": {" + 
//					"            \"executeFinacleScriptRequest\": {" + 
//					"                \"ExecuteFinacleScriptInputVO\": {" + 
//					"                    \"requestId\": \"FI_CMN_WithDrawColl.scr\"" + 
//					"                }," + 
//					"                \"executeFinacleScript_CustomData\": {" + 
//					"                    \"CollateralId\": \""+ collateralId +"\"," + 
//					"                    \"Coll_Code\": \"" + secCode +"\"," + 
//					"                    \"Remarks\": \""+ pinstId +"\"," + 
//					"                    \"ServiceCode\": \"LIFEINSU\"" + 
//					"                }" + 
//					"            }" + 
//					"        }" + 
//					"    }" + 
//					"}";

			root.put("MessageType", "1200");
			root.put("ProcCode", "FI0445");

			// FIXML
			ObjectNode fixml = root.putObject("FIXML");

			// Header
			ObjectNode header = fixml.putObject("Header");
			ObjectNode requestHeader = header.putObject("RequestHeader");

			// MessageKey
			ObjectNode messageKey = requestHeader.putObject("MessageKey");
			messageKey.put("RequestUUID", requestUuid);
			messageKey.put("ServiceRequestId", "executeFinacleScript");
			messageKey.put("ServiceRequestVersion", "10.2");
			messageKey.put("ChannelId", "UAT");

			// RequestMessageInfo
			ObjectNode requestMessageInfo = requestHeader.putObject("RequestMessageInfo");
			requestMessageInfo.put("BankId", "BM3");
			requestMessageInfo.set("ArmCorrelationId", mapper.createObjectNode()); // empty object
			requestMessageInfo.put("MessageDateTime", dateAndTime);

			// Body
			ObjectNode body = fixml.putObject("Body");
			ObjectNode executeFinacleScriptRequest = body.putObject("executeFinacleScriptRequest");

			// ExecuteFinacleScriptInputVO
			ObjectNode inputVO = executeFinacleScriptRequest.putObject("ExecuteFinacleScriptInputVO");
			inputVO.put("requestId", "FI_CMN_WithDrawColl.scr");

			// executeFinacleScript_CustomData
			ObjectNode customData = executeFinacleScriptRequest.putObject("executeFinacleScript_CustomData");
			customData.put("CollateralId", collateralId);
			customData.put("Coll_Code", secCode);
			customData.put("Remarks", pinstId);
			customData.put("ServiceCode", "LIFEINSU");

			// Convert to JSON string
			rqstPacket = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(root);


		} catch (Exception e) {
			e.printStackTrace();
			logger.info("lodgeCollateralService.createLICRequestPacket()" + OperationUtillity.traceException(e));
		}
		return rqstPacket;
	}

	// pending - not given
	public String createMutualFundsUnitRequestPacket(String pinstId, String secType, String collateralId,
			String secCode) {

		String rqstPacket = "";
		ObjectMapper mapper = new ObjectMapper();
		ObjectNode root = mapper.createObjectNode();
		try {
			String requestUuid = commonUtility.createRequestUUID();
			String dateAndTime = commonUtility.dateFormat();

//			rqstPacket = "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:web=\"http://webservice.fiusb.ci.infosys.com\"><soapenv:Header/><soapenv:Body><web:executeService><arg_0_0><![CDATA[<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
//					+ "<FIXML xsi:schemaLocation=\"http://www.finacle.com/fixml executeFinacleScript.xsd\" xmlns=\"http://www.finacle.com/fixml\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\">\r\n"
//					+ "<Header>\r\n" + "<RequestHeader>\r\n" + "<MessageKey>\r\n" + "<RequestUUID>" + requestUuid
//					+ "</RequestUUID>\r\n" + "<ServiceRequestId>executeFinacleScript</ServiceRequestId>\r\n"
//					+ "<ServiceRequestVersion>10.2</ServiceRequestVersion>\r\n" + "<ChannelId>UAT</ChannelId>\r\n"
//					+ "</MessageKey>\r\n" + "<RequestMessageInfo>\r\n" + "<BankId>BM3</BankId>\r\n"
//					+ "<ArmCorrelationId>\r\n" + "</ArmCorrelationId>\r\n" + "<MessageDateTime>" + dateAndTime
//					+ "</MessageDateTime>\r\n" + "</RequestMessageInfo>\r\n" + "</RequestHeader>\r\n" + "</Header>\r\n"
//					+ "<Body>\r\n" + "<executeFinacleScriptRequest>\r\n" + "<ExecuteFinacleScriptInputVO>\r\n"
//					+ "<requestId>FI_CMN_WithDrawColl.scr</requestId>\r\n" + "</ExecuteFinacleScriptInputVO>\r\n"
//					+ "<executeFinacleScript_CustomData>\r\n" + "<CollateralId>" + collateralId + "</CollateralId>\r\n"
//					+ "<Coll_Code>" + secCode + "</Coll_Code>\r\n" + "<Remarks>" + pinstId + "</Remarks>\r\n"
//					+ "<ServiceCode>MUTUALFUND</ServiceCode>\r\n" + // MUTUALFUND
//					"</executeFinacleScript_CustomData>\r\n" + "</executeFinacleScriptRequest>\r\n" + "</Body>\r\n"
//					+ "</FIXML>\r\n" + "]]></arg_0_0></web:executeService></soapenv:Body></soapenv:Envelope>";
			
//			rqstPacket = "{" + 
//					"    \"MessageType\": \"1200\"," + 
//					"    \"ProcCode\": \"FI0445\"," + 
//					"    \"FIXML\": {" + 
//					"        \"Header\": {" + 
//					"            \"RequestHeader\": {" + 
//					"                \"MessageKey\": {" + 
//					"                    \"RequestUUID\": \""+ requestUuid+"\"," + 
//					"                    \"ServiceRequestId\": \"executeFinacleScript\"," + 
//					"                    \"ServiceRequestVersion\": \"10.2\"," + 
//					"                    \"ChannelId\": \"UAT\"" + 
//					"                }," + 
//					"                \"RequestMessageInfo\": {" + 
//					"                    \"BankId\": \"BM3\"," + 
//					"                    \"ArmCorrelationId\": {}," + 
//					"                    \"MessageDateTime\": \""+ dateAndTime+"\"" + 
//					"                }" + 
//					"            }" + 
//					"        }," + 
//					"        \"Body\": {" + 
//					"            \"executeFinacleScriptRequest\": {" + 
//					"                \"ExecuteFinacleScriptInputVO\": {" + 
//					"                    \"requestId\": \"FI_CMN_WithDrawColl.scr\"" + 
//					"                }," + 
//					"                \"executeFinacleScript_CustomData\": {" + 
//					"                    \"CollateralId\": \""+ collateralId +"\"," + 
//					"                    \"Coll_Code\": \""+ secCode +"\"," + 
//					"                    \"Remarks\": \""+ pinstId +"\"," + 
//					"                    \"ServiceCode\": \"MUTUALFUND\"" + 
//					"                }" + 
//					"            }" + 
//					"        }" + 
//					"    }" + 
//					"}";

			root.put("MessageType", "1200");
			root.put("ProcCode", "FI0445");

			// FIXML
			ObjectNode fixml = root.putObject("FIXML");

			// Header
			ObjectNode header = fixml.putObject("Header");
			ObjectNode requestHeader = header.putObject("RequestHeader");

			// MessageKey
			ObjectNode messageKey = requestHeader.putObject("MessageKey");
			messageKey.put("RequestUUID", requestUuid);
			messageKey.put("ServiceRequestId", "executeFinacleScript");
			messageKey.put("ServiceRequestVersion", "10.2");
			messageKey.put("ChannelId", "UAT");

			// RequestMessageInfo
			ObjectNode requestMessageInfo = requestHeader.putObject("RequestMessageInfo");
			requestMessageInfo.put("BankId", "BM3");
			requestMessageInfo.set("ArmCorrelationId", mapper.createObjectNode()); // empty
			requestMessageInfo.put("MessageDateTime", dateAndTime);

			// Body
			ObjectNode body = fixml.putObject("Body");
			ObjectNode executeFinacleScriptRequest = body.putObject("executeFinacleScriptRequest");

			// ExecuteFinacleScriptInputVO
			ObjectNode inputVO = executeFinacleScriptRequest.putObject("ExecuteFinacleScriptInputVO");
			inputVO.put("requestId", "FI_CMN_WithDrawColl.scr");

			// Custom Data
			ObjectNode customData = executeFinacleScriptRequest.putObject("executeFinacleScript_CustomData");
			customData.put("CollateralId", collateralId);
			customData.put("Coll_Code", secCode);
			customData.put("Remarks", pinstId);
			customData.put("ServiceCode", "MUTUALFUND");

			// Final JSON string
			rqstPacket = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(root);


		} catch (Exception e) {
			e.printStackTrace();
			logger.info("lodgeCollateralService.createMutualFundsUnitRequestPacket()"
					+ OperationUtillity.traceException(e));
		}
		return rqstPacket;
	}

	public String createOthersRequestPacket(String pinstId, String secType, String collateralId, String secCode) {

		String rqstPacket = "";
		try {
			String requestUuid = commonUtility.createRequestUUID();
			String dateAndTime = commonUtility.dateFormat();

//			rqstPacket = "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:web=\"http://webservice.fiusb.ci.infosys.com\"><soapenv:Header/><soapenv:Body><web:executeService><arg_0_0><![CDATA[<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
//					+ "<FIXML xsi:schemaLocation=\"http://www.finacle.com/fixml executeFinacleScript.xsd\" xmlns=\"http://www.finacle.com/fixml\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\">\r\n"
//					+ "<Header>\r\n" + "<RequestHeader>\r\n" + "<MessageKey>\r\n" + "<RequestUUID>" + requestUuid
//					+ "</RequestUUID>\r\n" + "<ServiceRequestId>executeFinacleScript</ServiceRequestId>\r\n"
//					+ "<ServiceRequestVersion>10.2</ServiceRequestVersion>\r\n" + "<ChannelId>UAT</ChannelId>\r\n"
//					+ "</MessageKey>\r\n" + "<RequestMessageInfo>\r\n" + "<BankId>BM3</BankId>\r\n"
//					+ "<ArmCorrelationId>\r\n" + "</ArmCorrelationId>\r\n" + "<MessageDateTime>" + dateAndTime
//					+ "</MessageDateTime>\r\n" + "</RequestMessageInfo>\r\n" + "</RequestHeader>\r\n" + "</Header>\r\n"
//					+ "<Body>\r\n" + "<executeFinacleScriptRequest>\r\n" + "<ExecuteFinacleScriptInputVO>\r\n"
//					+ "<requestId>FI_CMN_WithDrawColl.scr</requestId>\r\n" + "</ExecuteFinacleScriptInputVO>\r\n"
//					+ "<executeFinacleScript_CustomData>\r\n" + "<CollateralId>" + collateralId + "</CollateralId>\r\n"
//					+ "<Coll_Code>" + secCode + "</Coll_Code>\r\n" + "<Remarks>" + pinstId + "</Remarks>\r\n"
//					+ "<ServiceCode>OTHER</ServiceCode>\r\n" + // OTHER
//					"</executeFinacleScript_CustomData>\r\n" + "</executeFinacleScriptRequest>\r\n" + "</Body>\r\n"
//					+ "</FIXML>" + "]]></arg_0_0></web:executeService></soapenv:Body></soapenv:Envelope>";
			
//			rqstPacket = "{" + 
//					"    \"MessageType\": \"1200\"," + 
//					"    \"ProcCode\": \"FI0445\"," + 
//					"    \"FIXML\": {" + 
//					"        \"Header\": {" + 
//					"            \"RequestHeader\": {" + 
//					"                \"MessageKey\": {" + 
//					"                    \"RequestUUID\": \""+ requestUuid+"\"," + 
//					"                    \"ServiceRequestId\": \"executeFinacleScript\"," + 
//					"                    \"ServiceRequestVersion\": \"10.2\"," + 
//					"                    \"ChannelId\": \"UAT\"" + 
//					"                }," + 
//					"                \"RequestMessageInfo\": {" + 
//					"                    \"BankId\": \"BM3\"," + 
//					"                    \"ArmCorrelationId\": {}," + 
//					"                    \"MessageDateTime\": \""+ dateAndTime+"\"" + 
//					"                }" + 
//					"            }" + 
//					"        }," + 
//					"        \"Body\": {" + 
//					"            \"executeFinacleScriptRequest\": {" + 
//					"                \"ExecuteFinacleScriptInputVO\": {" + 
//					"                    \"requestId\": \"FI_CMN_WithDrawColl.scr\"" + 
//					"                }," + 
//					"                \"executeFinacleScript_CustomData\": {" + 
//					"                    \"CollateralId\": \""+ collateralId +"\"," + 
//					"                    \"Coll_Code\": \"" + secCode +"\"," + 
//					"                    \"Remarks\": \""+ pinstId +"\"," + 
//					"                    \"ServiceCode\": \"OTHER\"" + 
//					"                }" + 
//					"            }" + 
//					"        }" + 
//					"    }" + 
//					"}";
			
			ObjectMapper mapper = new ObjectMapper();
			ObjectNode root = mapper.createObjectNode();

			root.put("MessageType", "1200");
			root.put("ProcCode", "FI0445");

			// FIXML
			ObjectNode fixml = root.putObject("FIXML");

			// Header
			ObjectNode header = fixml.putObject("Header");
			ObjectNode requestHeader = header.putObject("RequestHeader");

			// MessageKey
			ObjectNode messageKey = requestHeader.putObject("MessageKey");
			messageKey.put("RequestUUID", requestUuid);
			messageKey.put("ServiceRequestId", "executeFinacleScript");
			messageKey.put("ServiceRequestVersion", "10.2");
			messageKey.put("ChannelId", "UAT");

			// RequestMessageInfo
			ObjectNode requestMessageInfo = requestHeader.putObject("RequestMessageInfo");
			requestMessageInfo.put("BankId", "BM3");
			requestMessageInfo.set("ArmCorrelationId", mapper.createObjectNode());
			requestMessageInfo.put("MessageDateTime", dateAndTime);

			// Body
			ObjectNode body = fixml.putObject("Body");
			ObjectNode executeFinacleScriptRequest = body.putObject("executeFinacleScriptRequest");

			// ExecuteFinacleScriptInputVO
			ObjectNode inputVO = executeFinacleScriptRequest.putObject("ExecuteFinacleScriptInputVO");
			inputVO.put("requestId", "FI_CMN_WithDrawColl.scr");

			// executeFinacleScript_CustomData
			ObjectNode customData = executeFinacleScriptRequest.putObject("executeFinacleScript_CustomData");
			customData.put("CollateralId", collateralId);
			customData.put("Coll_Code", secCode);
			customData.put("Remarks", pinstId);
			customData.put("ServiceCode", "OTHER");

			// Final JSON string
			rqstPacket = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(root);


		} catch (Exception e) {
			e.printStackTrace();
			logger.info("lodgeCollateralService.createOthersRequestPacket()" + OperationUtillity.traceException(e));
		}
		return rqstPacket;
	}

	public String createTSRequestPacket(String pinstId, String secType, String collateralId, String secCode) {
		String rqstPacket = "";
		ObjectMapper mapper = new ObjectMapper();
		ObjectNode root = mapper.createObjectNode();
		try {

			String requestUuid = commonUtility.createRequestUUID();
			String dateAndTime = commonUtility.dateFormat();

//			rqstPacket = "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:web=\"http://webservice.fiusb.ci.infosys.com\"><soapenv:Header/><soapenv:Body><web:executeService><arg_0_0><![CDATA[<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
//					+ "<FIXML xsi:schemaLocation=\"http://www.finacle.com/fixml executeFinacleScript.xsd\" xmlns=\"http://www.finacle.com/fixml\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\">\r\n"
//					+ "<Header>\r\n" + "<RequestHeader>\r\n" + "<MessageKey>\r\n" + "<RequestUUID>" + requestUuid
//					+ "</RequestUUID>\r\n" + "<ServiceRequestId>executeFinacleScript</ServiceRequestId>\r\n"
//					+ "<ServiceRequestVersion>10.2</ServiceRequestVersion>\r\n" + "<ChannelId>UAT</ChannelId>\r\n"
//					+ "</MessageKey>\r\n" + "<RequestMessageInfo>\r\n" + "<BankId>BM3</BankId>\r\n"
//					+ "<ArmCorrelationId>\r\n" + "</ArmCorrelationId>\r\n" + "<MessageDateTime>" + dateAndTime
//					+ "</MessageDateTime>\r\n" + "</RequestMessageInfo>\r\n" + "</RequestHeader>\r\n" + "</Header>\r\n"
//					+ "<Body>\r\n" + "<executeFinacleScriptRequest>\r\n" + "<ExecuteFinacleScriptInputVO>\r\n"
//					+ "<requestId>FI_CMN_WithDrawColl.scr</requestId>\r\n" + "</ExecuteFinacleScriptInputVO>\r\n"
//					+ "<executeFinacleScript_CustomData>\r\n" + "<CollateralId>" + collateralId + "</CollateralId>\r\n"
//					+ "<Coll_Code>" + secCode + "</Coll_Code>\r\n" + "<Remarks>" + pinstId + "</Remarks>\r\n"
//					+ "<ServiceCode>TRADSEC</ServiceCode>\r\n" + // TRADSEC
//					"</executeFinacleScript_CustomData>\r\n" + "</executeFinacleScriptRequest>\r\n" + "</Body>\r\n"
//					+ "</FIXML>\r\n" + "]]></arg_0_0></web:executeService></soapenv:Body></soapenv:Envelope>";
			
//			rqstPacket = "{" + 
//					"    \"MessageType\": \"1200\"," + 
//					"    \"ProcCode\": \"FI0445\"," + 
//					"    \"FIXML\": {" + 
//					"        \"Header\": {" + 
//					"            \"RequestHeader\": {" + 
//					"                \"MessageKey\": {" + 
//					"                    \"RequestUUID\": \""+ requestUuid+"\"," + 
//					"                    \"ServiceRequestId\": \"executeFinacleScript\"," + 
//					"                    \"ServiceRequestVersion\": \"10.2\"," + 
//					"                    \"ChannelId\": \"UAT\"" + 
//					"                }," + 
//					"                \"RequestMessageInfo\": {" + 
//					"                    \"BankId\": \"BM3\"," + 
//					"                    \"ArmCorrelationId\": {}," + 
//					"                    \"MessageDateTime\": \""+ dateAndTime+"\"" + 
//					"                }" + 
//					"            }" + 
//					"        }," + 
//					"        \"Body\": {" + 
//					"            \"executeFinacleScriptRequest\": {" + 
//					"                \"ExecuteFinacleScriptInputVO\": {" + 
//					"                    \"requestId\": \"FI_CMN_WithDrawColl.scr\"" + 
//					"                }," + 
//					"                \"executeFinacleScript_CustomData\": {" + 
//					"                    \"CollateralId\": \""+ collateralId +"\"," + 
//					"                    \"Coll_Code\": \""+ secCode +"\"," + 
//					"                    \"Remarks\": \""+ pinstId +"\"," + 
//					"                    \"ServiceCode\": \"TRADSEC\"" + 
//					"                }" + 
//					"            }" + 
//					"        }" + 
//					"    }" + 
//					"}";

			root.put("MessageType", "1200");
			root.put("ProcCode", "FI0445");

			// FIXML
			ObjectNode fixml = root.putObject("FIXML");

			// Header
			ObjectNode header = fixml.putObject("Header");
			ObjectNode requestHeader = header.putObject("RequestHeader");

			// MessageKey
			ObjectNode messageKey = requestHeader.putObject("MessageKey");
			messageKey.put("RequestUUID", requestUuid);
			messageKey.put("ServiceRequestId", "executeFinacleScript");
			messageKey.put("ServiceRequestVersion", "10.2");
			messageKey.put("ChannelId", "UAT");

			// RequestMessageInfo
			ObjectNode requestMessageInfo = requestHeader.putObject("RequestMessageInfo");
			requestMessageInfo.put("BankId", "BM3");
			requestMessageInfo.set("ArmCorrelationId", mapper.createObjectNode());  // empty object
			requestMessageInfo.put("MessageDateTime", dateAndTime);

			// Body
			ObjectNode body = fixml.putObject("Body");
			ObjectNode executeFinacleScriptRequest = body.putObject("executeFinacleScriptRequest");

			// ExecuteFinacleScriptInputVO
			ObjectNode inputVO = executeFinacleScriptRequest.putObject("ExecuteFinacleScriptInputVO");
			inputVO.put("requestId", "FI_CMN_WithDrawColl.scr");

			// Custom Data
			ObjectNode customData = executeFinacleScriptRequest.putObject("executeFinacleScript_CustomData");
			customData.put("CollateralId", collateralId);
			customData.put("Coll_Code", secCode);
			customData.put("Remarks", pinstId);
			customData.put("ServiceCode", "TRADSEC");

			// Final JSON String
			rqstPacket = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(root);


		} catch (Exception e) {
			e.printStackTrace();
			logger.info("lodgeCollateralService.createTSRequestPacket()" + OperationUtillity.traceException(e));
		}
		return rqstPacket;
	}

	public String createFDRequestPacket(String pinstId, String secType, String collateralId, String secCode) {

		String rqstPacket = "";
		ObjectMapper mapper = new ObjectMapper();
		ObjectNode root = mapper.createObjectNode();
		try {
			String requestUuid = commonUtility.createRequestUUID();
			String dateAndTime = commonUtility.dateFormat();

//			rqstPacket = "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:web=\"http://webservice.fiusb.ci.infosys.com\"><soapenv:Header/><soapenv:Body><web:executeService><arg_0_0><![CDATA[<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
//					+ "<FIXML xsi:schemaLocation=\"http://www.finacle.com/fixml executeFinacleScript.xsd\" xmlns=\"http://www.finacle.com/fixml\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\">\r\n"
//					+ "<Header>\r\n" + "<RequestHeader>\r\n" + "<MessageKey>\r\n" + "<RequestUUID>" + requestUuid
//					+ "</RequestUUID>\r\n" + "<ServiceRequestId>executeFinacleScript</ServiceRequestId>\r\n"
//					+ "<ServiceRequestVersion>10.2</ServiceRequestVersion>\r\n" + "<ChannelId>UAT</ChannelId>\r\n"
//					+ "</MessageKey>\r\n" + "<RequestMessageInfo>\r\n" + "<BankId>BM3</BankId>\r\n"
//					+ "<ArmCorrelationId>\r\n" + "</ArmCorrelationId>\r\n" + "<MessageDateTime>" + dateAndTime
//					+ "</MessageDateTime>\r\n" + "</RequestMessageInfo>\r\n" + "</RequestHeader>\r\n" + "</Header>\r\n"
//					+ "<Body>\r\n" + "<executeFinacleScriptRequest>\r\n" + "<ExecuteFinacleScriptInputVO>\r\n"
//					+ "<requestId>FI_CMN_WithDrawColl.scr</requestId>\r\n" + "</ExecuteFinacleScriptInputVO>\r\n"
//					+ "<executeFinacleScript_CustomData>\r\n" + "<CollateralId>" + collateralId + "</CollateralId>\r\n"
//					+ "<Coll_Code>" + secCode + "</Coll_Code>\r\n" + "<Remarks>" + pinstId + "</Remarks>\r\n"
//					+ "<ServiceCode>DEPOSIT</ServiceCode>\r\n" + // DEPOSIT
//					"</executeFinacleScript_CustomData>\r\n" + "</executeFinacleScriptRequest>\r\n" + "</Body>\r\n"
//					+ "</FIXML>" + "]]></arg_0_0></web:executeService></soapenv:Body></soapenv:Envelope>";
			
//			rqstPacket = "{" + 
//					"    \"MessageType\": \"1200\"," + 
//					"    \"ProcCode\": \"FI0445\"," + 
//					"    \"FIXML\": {" + 
//					"        \"Header\": {" + 
//					"            \"RequestHeader\": {" + 
//					"                \"MessageKey\": {" + 
//					"                    \"RequestUUID\": \""+ requestUuid+"\"," + 
//					"                    \"ServiceRequestId\": \"executeFinacleScript\"," + 
//					"                    \"ServiceRequestVersion\": \"10.2\"," + 
//					"                    \"ChannelId\": \"UAT\"" + 
//					"                }," + 
//					"                \"RequestMessageInfo\": {" + 
//					"                    \"BankId\": \"BM3\"," + 
//					"                    \"ArmCorrelationId\": {}," + 
//					"                    \"MessageDateTime\": \""+ dateAndTime+"\"" + 
//					"                }" + 
//					"            }" + 
//					"        }," + 
//					"        \"Body\": {" + 
//					"            \"executeFinacleScriptRequest\": {" + 
//					"                \"ExecuteFinacleScriptInputVO\": {" + 
//					"                    \"requestId\": \"FI_CMN_WithDrawColl.scr\"" + 
//					"                }," + 
//					"                \"executeFinacleScript_CustomData\": {" + 
//					"                    \"CollateralId\": \""+ collateralId +"\"," + 
//					"                    \"Coll_Code\": \""+ secCode + "\"," + 
//					"                    \"Remarks\": \""+ pinstId + "\"," + 
//					"                    \"ServiceCode\": \"DEPOSIT\"" + 
//					"                }" + 
//					"            }" + 
//					"        }" + 
//					"    }" + 
//					"}";

			root.put("MessageType", "1200");
			root.put("ProcCode", "FI0445");

			// FIXML
			ObjectNode fixml = root.putObject("FIXML");

			// Header
			ObjectNode header = fixml.putObject("Header");
			ObjectNode requestHeader = header.putObject("RequestHeader");

			// MessageKey
			ObjectNode messageKey = requestHeader.putObject("MessageKey");
			messageKey.put("RequestUUID", requestUuid);
			messageKey.put("ServiceRequestId", "executeFinacleScript");
			messageKey.put("ServiceRequestVersion", "10.2");
			messageKey.put("ChannelId", "UAT");

			// RequestMessageInfo
			ObjectNode requestMessageInfo = requestHeader.putObject("RequestMessageInfo");
			requestMessageInfo.put("BankId", "BM3");
			requestMessageInfo.set("ArmCorrelationId", mapper.createObjectNode()); // empty
			requestMessageInfo.put("MessageDateTime", dateAndTime);

			// Body
			ObjectNode body = fixml.putObject("Body");
			ObjectNode executeFinacleScriptRequest = body.putObject("executeFinacleScriptRequest");

			// ExecuteFinacleScriptInputVO
			ObjectNode inputVO = executeFinacleScriptRequest.putObject("ExecuteFinacleScriptInputVO");
			inputVO.put("requestId", "FI_CMN_WithDrawColl.scr");

			// executeFinacleScript_CustomData
			ObjectNode customData = executeFinacleScriptRequest.putObject("executeFinacleScript_CustomData");
			customData.put("CollateralId", collateralId);
			customData.put("Coll_Code", secCode);
			customData.put("Remarks", pinstId);
			customData.put("ServiceCode", "DEPOSIT");

			// Final JSON string
			rqstPacket = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(root);


		} catch (Exception e) {
			e.printStackTrace();
			logger.info("lodgeCollateralService.createFDRequestPacket()" + OperationUtillity.traceException(e));
		}
		return rqstPacket;
	}

	public String createIMMRequestPacket(String pinstId, String secType, String collateralId, String secCode) {

		String rqstPacket = "";
		try {
			String requestUuid = commonUtility.createRequestUUID();
			String dateAndTime = commonUtility.dateFormat();

//			rqstPacket = "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:web=\"http://webservice.fiusb.ci.infosys.com\"><soapenv:Header/><soapenv:Body><web:executeService><arg_0_0><![CDATA[<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
//					+ "<FIXML xsi:schemaLocation=\"http://www.finacle.com/fixml executeFinacleScript.xsd\" xmlns=\"http://www.finacle.com/fixml\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\">\r\n"
//					+ "<Header>\r\n" + "<RequestHeader>\r\n" + "<MessageKey>\r\n" + "<RequestUUID>" + requestUuid
//					+ "</RequestUUID>\r\n" + "<ServiceRequestId>executeFinacleScript</ServiceRequestId>\r\n"
//					+ "<ServiceRequestVersion>10.2</ServiceRequestVersion>\r\n" + "<ChannelId>UAT</ChannelId>\r\n"
//					+ "</MessageKey>\r\n" + "<RequestMessageInfo>\r\n" + "<BankId>BM3</BankId>\r\n"
//					+ "<ArmCorrelationId>\r\n" + "</ArmCorrelationId>\r\n" + "<MessageDateTime>" + dateAndTime
//					+ "</MessageDateTime>\r\n" + "</RequestMessageInfo>\r\n" + "</RequestHeader>\r\n" + "</Header>\r\n"
//					+ "<Body>\r\n" + "<executeFinacleScriptRequest>\r\n" + "<ExecuteFinacleScriptInputVO>\r\n"
//					+ "<requestId>FI_CMN_WithDrawColl.scr</requestId>\r\n" + "</ExecuteFinacleScriptInputVO>\r\n"
//					+ "<executeFinacleScript_CustomData>\r\n" + "<CollateralId>" + collateralId + "</CollateralId>\r\n"
//					+ "<Coll_Code>" + secCode + "</Coll_Code>\r\n" + "<Remarks>" + pinstId + "</Remarks>\r\n"
//					+ "<ServiceCode>IMMOVPROP</ServiceCode>\r\n" + // IMMOVPROP
//					"</executeFinacleScript_CustomData>\r\n" + "</executeFinacleScriptRequest>\r\n" + "</Body>\r\n"
//					+ "</FIXML>" + "]]></arg_0_0></web:executeService></soapenv:Body></soapenv:Envelope>";
			
//			rqstPacket = "{" + 
//					"    \"MessageType\": \"1200\"," + 
//					"    \"ProcCode\": \"FI0445\"," + 
//					"    \"FIXML\": {" + 
//					"        \"Header\": {" + 
//					"            \"RequestHeader\": {" + 
//					"                \"MessageKey\": {" + 
//					"                    \"RequestUUID\": \""+ requestUuid+"\"," + 
//					"                    \"ServiceRequestId\": \"executeFinacleScript\"," + 
//					"                    \"ServiceRequestVersion\": \"10.2\"," + 
//					"                    \"ChannelId\": \"UAT\"" + 
//					"                }," + 
//					"                \"RequestMessageInfo\": {" + 
//					"                    \"BankId\": \"BM3\"," + 
//					"                    \"ArmCorrelationId\": {}," + 
//					"                    \"MessageDateTime\": \"" + dateAndTime+"\"" + 
//					"                }" + 
//					"            }" + 
//					"        }," + 
//					"        \"Body\": {" + 
//					"            \"executeFinacleScriptRequest\": {" + 
//					"                \"ExecuteFinacleScriptInputVO\": {" + 
//					"                    \"requestId\": \"FI_CMN_WithDrawColl.scr\"" + 
//					"                }," + 
//					"                \"executeFinacleScript_CustomData\": {" + 
//					"                    \"CollateralId\": \""+ collateralId + "\"," + 
//					"                    \"Coll_Code\": \""+ secCode +"\"," + 
//					"                    \"Remarks\": \""+ pinstId + "\"," + 
//					"                    \"ServiceCode\": \"IMMOVPROP\"" + 
//					"                }" + 
//					"            }" + 
//					"        }" + 
//					"    }" + 
//					"}";
			
			ObjectMapper mapper = new ObjectMapper();
			ObjectNode root = mapper.createObjectNode();

			root.put("MessageType", "1200");
			root.put("ProcCode", "FI0445");

			// FIXML node
			ObjectNode fixml = root.putObject("FIXML");

			// Header
			ObjectNode header = fixml.putObject("Header");
			ObjectNode requestHeader = header.putObject("RequestHeader");

			// MessageKey
			ObjectNode messageKey = requestHeader.putObject("MessageKey");
			messageKey.put("RequestUUID", requestUuid);
			messageKey.put("ServiceRequestId", "executeFinacleScript");
			messageKey.put("ServiceRequestVersion", "10.2");
			messageKey.put("ChannelId", "UAT");

			// RequestMessageInfo
			ObjectNode messageInfo = requestHeader.putObject("RequestMessageInfo");
			messageInfo.put("BankId", "BM3");
			messageInfo.set("ArmCorrelationId", mapper.createObjectNode()); // Empty object
			messageInfo.put("MessageDateTime", dateAndTime);

			// Body
			ObjectNode body = fixml.putObject("Body");
			ObjectNode execRequest = body.putObject("executeFinacleScriptRequest");

			// ExecuteFinacleScriptInputVO
			ObjectNode inputVO = execRequest.putObject("ExecuteFinacleScriptInputVO");
			inputVO.put("requestId", "FI_CMN_WithDrawColl.scr");

			// Custom Data
			ObjectNode customData = execRequest.putObject("executeFinacleScript_CustomData");
			customData.put("CollateralId", collateralId);
			customData.put("Coll_Code", secCode);
			customData.put("Remarks", pinstId);
			customData.put("ServiceCode", "IMMOVPROP");

			// Final String
			rqstPacket = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(root);


		} catch (Exception e) {
			e.printStackTrace();
			logger.info("lodgeCollateralService.createFDRequestPacket()" + OperationUtillity.traceException(e));
		}
		return rqstPacket;
	}
	
	public Map<String, String> convertLodgeCollateralResToPojo(String pinstId, String lodgeCollateralResponsePacket,
			String Status,JsonNode root,String  requestType) throws JsonProcessingException, SQLException {
		Map<String, String> lodgeCollateralRspnsPckt = new WeakHashMap<>();
		String message = "",errorDesc = "";
		int counter =0;
		
		try {
			if (!(Status.equalsIgnoreCase("Success"))) {
				JsonNode errorArray = null;
				if(lodgeCollateralResponsePacket.contains("FISystemException")) {
				     errorArray = root.path("FIXML").path("Body").path("Error").path("FISystemException").path("ErrorDetail");
				} else {
					 errorArray = root.path("FIXML").path("Body").path("Error").path("FIBusinessException").path("ErrorDetail");
				}
				
				if (errorArray.isArray()) {
		            for (JsonNode error : errorArray) {
		            	++counter ;
		                 errorDesc =   errorDesc + " " + counter + error.path("ErrorDesc").asText();
		                 lodgeCollateralRspnsPckt.put("ErrorDesc", errorDesc);
		                 logger.info("lodgeCollateralService.convertwithDrawalResToPojo() inside if "+requestType);
		            }
		        } else {
		        	if(lodgeCollateralResponsePacket.contains("FISystemException")) {
			        	message = root.path("FIXML").path("Body").path("Error")
							    .path("FISystemException").path("ErrorDetail").path("ErrorDesc").asText();
						} else {
				        	message = root.path("FIXML").path("Body").path("Error")
								    .path("FIBusinessException").path("ErrorDetail").path("ErrorDesc").asText();
						}
		        	lodgeCollateralRspnsPckt.put("ErrorDesc", message);
		        }
				lodgeCollateralRspnsPckt.put("Status", Status);
			} else {
				logger.info("\nlodgeCollateralService.convertwithDrawalResToPojo() inside else  "+requestType);
//				message = root.path("FIXML").path("Body").path("unlinkCollateralDetailsResponse")
//					    .path("CIUnLinkCollateralDtlOutput").path("result").asText();
				lodgeCollateralRspnsPckt.put("ErrorDesc", Status);
			}
			
		} catch (Exception e) {
			logger.info("\nlodgeCollateralService.convertLodgeCollateralResToPojo()",OperationUtillity.traceException(pinstId, e));
		}
		return lodgeCollateralRspnsPckt;
	}

}
