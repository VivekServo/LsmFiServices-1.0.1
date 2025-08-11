package com.svt.service;

import java.io.IOException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import javax.xml.soap.SOAPException;

import org.apache.commons.lang3.StringEscapeUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.svt.crypto.HybridEncrDecr;
import com.svt.dao.CommonDaoForInqDlnkWtdrwl;
import com.svt.dao.FetchStatus;
import com.svt.model.commonModel.InnerPojo;
import com.svt.model.commonModel.MainPojo;
import com.svt.model.commonModel.serviceDetails.ServiceDetails;
import com.svt.utils.common.CommonDataUtility;
import com.svt.utils.common.Constants;
import com.svt.utils.common.OperationUtillity;
import com.svt.utils.common.SOAPRequestUtility;
import com.svt.utils.common.commonUtility;
import com.svt.utils.common.updateServiceDetails;
import com.svt.utils.common.xmlToMap;

@Service
public class SvtUnlinkService {

	@Autowired
	CommonDaoForInqDlnkWtdrwl svtUnlinkDao;

	@Autowired
	SOAPRequestUtility soapRequestUtility;

	@Autowired
	updateServiceDetails updtServiceDetails;

	@Autowired
	FetchStatus fetchStatus;

	private static final Logger logger = LoggerFactory.getLogger(SvtUnlinkService.class);

	PreparedStatement statement = null;
	ResultSet rs = null;

	public List<Object> unlinkCollateralDetailsImpl(String pinstid, String processName, String collateralId) {

		List<Object> resultList = new ArrayList<>();

		System.out.println("SvtUnlinkService.unlinkCollateralDetailsImpl().pinstid(" + pinstid + ")");

		ArrayList<MainPojo> subTypeSecurityList = svtUnlinkDao.fetchCommonData(pinstid, processName);

		for (MainPojo mainPojo : subTypeSecurityList) {
			for (InnerPojo innerPojo : mainPojo.getInnerPojo()) {

				try {
					String requestUuid = commonUtility.createRequestUUID();
					String dateAndTime = commonUtility.dateFormat();

					mainPojo.setSubTypeSecurity(innerPojo.getSubTypeSecurity());
					mainPojo.setTypeOfSecurity(innerPojo.getTypeOfSecurity());
					mainPojo.setProduct(innerPojo.getProduct());
					mainPojo.setLimitPrefix(innerPojo.getLimitPrefix());
					mainPojo.setLimitSuffix(innerPojo.getLimitSuffix());
					mainPojo.setCollateralCode(CommonDataUtility.getCollateralCode(innerPojo.getTypeOfSecurity()));
					mainPojo.setCollateralId(CommonDataUtility.getCollateralCode(innerPojo.getTypeOfSecurity()));
					mainPojo.setRequestId(requestUuid);
					mainPojo.setDateAndTime(dateAndTime);
					mainPojo.setColtrlLinkage("Yes");

				//	resultList.add(executeSvtUnlinkSrvcImpl(pinstid, mainPojo, processName,collateralId));

				} catch (Exception e) {

				}
			}
		}
		return resultList;
	}

	public Map<String, String> convertwithDrawalResToPojo(String pinstid, String svtWithdrawalResMsg, String status,JsonNode root,String requestType)
			throws JsonProcessingException, SQLException { 

		Map<String, String> svtWithdrawalResMap = new WeakHashMap<>();
		String message = "",errorDesc = "";
		int counter =0;

		if (!(status.equalsIgnoreCase("Success"))) {
			
			JsonNode errorArray = null;
			if(svtWithdrawalResMsg.contains("FISystemException")) {
			     errorArray = root.path("FIXML").path("Body").path("Error").path("FISystemException").path("ErrorDetail");
			} else {
				 errorArray = root.path("FIXML").path("Body").path("Error").path("FIBusinessException").path("ErrorDetail");
			}
			
			if (errorArray.isArray()) {
	            for (JsonNode error : errorArray) {
	            	++counter ;
	                 errorDesc =   errorDesc + " " + counter + error.path("ErrorDesc").asText();
	                 svtWithdrawalResMap.put("ErrorDesc", errorDesc);
	                 logger.info("lodgeCollateralService.convertwithDrawalResToPojo() inside if "+requestType);
	            }
	        } else {
	        	if(svtWithdrawalResMsg.contains("FISystemException")) {
		        	message = root.path("FIXML").path("Body").path("Error")
						    .path("FISystemException").path("ErrorDetail").path("ErrorDesc").asText();
					} else {
			        	message = root.path("FIXML").path("Body").path("Error")
							    .path("FIBusinessException").path("ErrorDetail").path("ErrorDesc").asText();
					}
	        	svtWithdrawalResMap.put("ErrorDesc", message);
	        }
			svtWithdrawalResMap.put("Status", status);
		} else {

			message = root.path("FIXML").path("Body").path("unlinkCollateralDetailsResponse")
				    .path("CIUnLinkCollateralDtlOutput").path("result").asText();
            logger.info("lodgeCollateralService.convertwithDrawalResToPojo.[[message in else]]"+message);
            
			svtWithdrawalResMap.put("ErrorDesc", status);
		}
		logger.info("\nlodgeCollateralService.convertunlinkResToPojo().svtWithdrawalResMap  "+svtWithdrawalResMap);
		return svtWithdrawalResMap;
	}

	@SuppressWarnings({ "unused", "static-access" })
	public Map<String, String> executeSvtUnlinkSrvcImpl(String pinstid, String processName,String collateralId,String facilityname,String[] pref_suff,Map<String,String> linksmap) throws Exception {
		Map<String, String> unlinkResMap = new HashMap<>();
		String requestPacket = "" , responsePacket  = "", requestType  = "", Status = "";
		Boolean retriger = false;
		
		logger.info("SvtUnlinkService.executeSvtUnlinkSrvcImpl().pinstid ["+pinstid+"] IN ");
		
		 requestType = "SVT DELINK : "+facilityname +" : "+ collateralId;

		try {

			Boolean executeStatus = fetchStatus.getStatusForService(pinstid, requestType,processName);
			logger.info("SvtUnlinkService.executeSvtUnlinkSrvcImpl().pinstid [" + pinstid + "] executeStatus [" + executeStatus + "]");
			if (executeStatus) { // FI EXECUTION is not equall to SUCCESS

				 requestPacket = createunlinkCollateraldataPacket(collateralId,pref_suff);
				logger.info("SvtUnlinkService.createunlinkCollateraldataPacket().pinstid [" + pinstid + "] requestPacket === [" + requestPacket + "]");
//				unlinkResMap.put("limitPrefixSuffix",
//						unlinkReqPojo.getLimitPrefix() + "/" + unlinkReqPojo.getLimitSuffix());
				
//				 responePacket = soapRequestUtility.soapResponse(requestPacket);
				
				String EncryptedPacket = HybridEncrDecr.getEncryptedRequestPacket(requestPacket);
				logger.info("\n[SvtUnlinkService.getEncryptedRequestPacket()].[EncryptedPacket] === "+EncryptedPacket);
			    String	lodgeCollateralResponsePacket = commonUtility.getResponseFromMW(EncryptedPacket,linksmap.get("FI_MW_APEEGEE"),linksmap.get("LSM_SVT_APIKEY"));
				logger.info("\n[SvtUnlinkService.lodgeCollateralResponsePacket()].[Response] === "+ lodgeCollateralResponsePacket);
				responsePacket = HybridEncrDecr.getDecryptedResponsePacket(lodgeCollateralResponsePacket);
				logger.info("\n[SvtUnlinkService.getDecryptedResponsePacket()].[responePacket] === "+ responsePacket);

				try {
					
					ObjectMapper mapper = new ObjectMapper();
					JsonNode root = mapper.readTree(responsePacket);
					 
						Status = root.path("FIXML").path("Header").path("ResponseHeader")
							    .path("HostTransaction").path("Status").asText();
						logger.info("\nSvtUnlinkService.[executeSvtUnlinkSrvcImpl.[Status] === "+ Status);
					
					String message = root.path("FIXML").path("Body").path("unlinkCollateralDetailsResponse")
				    .path("CIUnLinkCollateralDtlOutput").path("result").asText();
					logger.info("\nSvtUnlinkService.[executeSvtUnlinkSrvcImpl.[message] === "+ message);
					
					unlinkResMap.putAll(convertwithDrawalResToPojo(pinstid, responsePacket, Status,root,requestType));

					if (!"SUCCESS".equalsIgnoreCase(Status)) {
						retriger = true;
					}

					unlinkResMap.put(requestType, Status);
					updtServiceDetails.updateInitialStatusInFiExecutionTable(
							new ServiceDetails(pinstid, requestType, "SVT DELINK", requestType, Status, requestPacket,
									responsePacket, unlinkResMap.get("ErrorDesc"), retriger));

					if (processName.equalsIgnoreCase("Limit_Setup")) {
						OperationUtillity.API_RequestResponse_Insert(requestPacket, responsePacket, requestType, pinstid,
								unlinkResMap, "",EncryptedPacket,lodgeCollateralResponsePacket);
					} else if (processName.equalsIgnoreCase("Monitoring")) {
						OperationUtillity.insertFiReqResMonitoring(requestPacket, responsePacket, requestType, pinstid,
								unlinkResMap, "",EncryptedPacket,lodgeCollateralResponsePacket);
					}

				} catch (Exception e) {
					e.printStackTrace();
					logger.info("SvtUnlinkService.executeSvtUnlinkSrvcImpl()"
							+ OperationUtillity.traceException(pinstid, e));
					updtServiceDetails.updateInitialStatusInFiExecutionTable(
							new ServiceDetails(pinstid, requestType, "SVT DELINK", requestType, Status, requestPacket,
									responsePacket, unlinkResMap.get("ErrorDesc"), retriger));
				}
			} else {
				unlinkResMap.put(requestType, "SUCCESS");
				unlinkResMap.put("DELINK : " + facilityname + " : " + collateralId, "SUCCESS");
			}

		} catch (IOException | SOAPException e) {
			e.printStackTrace();
			logger.info("Exception while getting Response = " + e.getMessage());
			
			updtServiceDetails.updateInitialStatusInFiExecutionTable(
					new ServiceDetails(pinstid, requestType, "SVT DELINK", requestType, "FAILURE", requestPacket,
							responsePacket, e.getMessage(), false));
		}
		return unlinkResMap;
	}

	public String createunlinkCollateraldataPacket(String collateralId,String[] pref_suff) {
		logger.info("SvtUnlinkService.createunlinkCollateraldataPacket().collateralId = " + collateralId + " prefix ["+pref_suff[0]+ "] suffix [ "+pref_suff[1]+ "]");
		String rqstPacket = "";
		String requestUuid = commonUtility.createRequestUUID();
		String dateAndTime = commonUtility.dateFormat();
		ObjectMapper mapper = new ObjectMapper();
		ObjectNode root = mapper.createObjectNode();
		try {
//			rqstPacket = "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:web=\"http://webservice.fiusb.ci.infosys.com\"><soapenv:Header/><soapenv:Body><web:executeService><arg_0_0><![CDATA[<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
//					+ "<FIXML xmlns=\"http://www.finacle.com/fixml\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xsi:schemaLocation=\"http://www.finacle.com/fixml unlinkCollateralDetails.xsd\">\r\n"
//					+ "<Header>\r\n"
//					+ "<RequestHeader>\r\n" 
//					+ "<MessageKey>\r\n"
//					+ "<RequestUUID>"+ requestUuid + "</RequestUUID>\r\n"
//					+ "<ServiceRequestId>unlinkCollateralDetails</ServiceRequestId>\r\n"
//					+ "<ServiceRequestVersion>10.2</ServiceRequestVersion>\r\n" 
//					+ "<ChannelId>CLS</ChannelId>\r\n"
//					+ "<LanguageId>\r\n" 
//					+ "</LanguageId>\r\n" 
//					+ "</MessageKey>\r\n" 
//					+ "<RequestMessageInfo>\r\n"
//					+ "<BankId>BM3</BankId>\r\n" 
//					+ "<TimeZone>\r\n" 
//					+ "</TimeZone>\r\n" 
//					+ "<EntityId>\r\n"
//					+ "</EntityId>\r\n" 
//					+ "<EntityType> </EntityType>\r\n"
//					+ "<ArmCorrelationId>\r\n"
//					+ "</ArmCorrelationId>\r\n"
//					+ "<MessageDateTime>" + dateAndTime+ "</MessageDateTime>\r\n" 
//					+ "</RequestMessageInfo>\r\n"
//					+ "<Security>\r\n"
//					+ "<Token>\r\n"
//					+ "<PasswordToken>\r\n" 
//					+ "<UserId>\r\n" + "</UserId>\r\n" 
//					+ "<Password>\r\n" + "</Password>\r\n"
//					+ "</PasswordToken>\r\n" 
//					+ "</Token>\r\n" 
//					+ "<FICertToken>\r\n" + "</FICertToken>\r\n"
//					+ "<RealUserLoginSessionId> </RealUserLoginSessionId>\r\n"
//					+ "<RealUser>\r\n" + "</RealUser>\r\n"
//					+ "<RealUserPwd>\r\n" + "</RealUserPwd>\r\n"
//					+ "<SSOTransferToken>\r\n" + "</SSOTransferToken>\r\n"
//					+ "</Security> </RequestHeader>\r\n"
//					+ "</Header>\r\n" 
//					+ "<Body>\r\n"
//					+ "<CIColtrlUnLinkDtlsMsg>\r\n" 
//					+ "<coltrlCrit>\r\n" 
//					+ "<nodeId>\r\n"
//					+ "<limitPrefix>"+ pref_suff[0] + "</limitPrefix>\r\n"
//					+ "<limitSuffix>"+ pref_suff[1] + "</limitSuffix>\r\n"
//					+ "</nodeId>\r\n"
//					+ "<coltrlLinkage>N</coltrlLinkage>\r\n" // 
//					+ "<coltrlSrlNum>" + collateralId + "</coltrlSrlNum>\r\n"
//					+ "</coltrlCrit>\r\n" 
//					+ "<withdrawReasonCode>WDRW</withdrawReasonCode>\r\n"
//					+ "</CIColtrlUnLinkDtlsMsg>\r\n" 
//					+ "</Body>\r\n" 
//					+ "</FIXML>\r\n"
//					+ "]]></arg_0_0></web:executeService></soapenv:Body></soapenv:Envelope>";
			
//			rqstPacket = "{" + 
//					"    \"XML\": {" + 
//					"        \"ProcCode\": \"FI0204\"," + 
//					"        \"MessageType\": 1200," + 
//					"        \"FIXML\": {" + 
//					"            \"schemaLocation\": \"http://www.finacle.com/fixml unlinkCollateralDetails.xsd\"," + 
//					"            \"Header\": {" + 
//					"                \"RequestHeader\": {" + 
//					"                    \"MessageKey\": {" + 
//					"                        \"RequestUUID\": \""+commonUtility.createRequestUUID()+"\"," + 
//					"                        \"ServiceRequestId\": \"unlinkCollateralDetails\"," + 
//					"                        \"ServiceRequestVersion\": 10.2," + 
//					"                        \"ChannelId\": \"MSD\"," + 
//					"                        \"LanguageId\": {}" + 
//					"                    }," + 
//					"                    \"RequestMessageInfo\": {" + 
//					"                        \"BankId\": \"BM3\"," + 
//					"                        \"TimeZone\": {}," + 
//					"                        \"EntityId\": {}," + 
//					"                        \"EntityType\": {}," + 
//					"                        \"ArmCorrelationId\": {}," + 
//					"                        \"MessageDateTime\": \""+LocalDateTime.now()+"\""+
//					"                    }," + 
//					"                    \"Security\": {" + 
//					"                        \"Token\": {" + 
//					"                            \"PasswordToken\": {" + 
//					"                                \"UserId\": {}," + 
//					"                                \"Password\": {}" + 
//					"                            }" + 
//					"                        }," + 
//					"                        \"FICertToken\": {}," + 
//					"                        \"RealUserLoginSessionId\": {}," + 
//					"                        \"RealUser\": {}," + 
//					"                        \"RealUserPwd\": {}," + 
//					"                        \"SSOTransferToken\": {}" + 
//					"                    }" + 
//					"                }" + 
//					"            }," + 
//					"            \"Body\": {" + 
//					"                \"CIColtrlUnLinkDtlsMsg\": {" + 
//					"                    \"coltrlCrit\": {" + 
//					"                        \"nodeId\": {" + 
//					"                            \"limitPrefix\": \""+ pref_suff[0] +"\"," + 
//					"                            \"limitSuffix\": \""+ pref_suff[1] +"\"" + 
//					"                        }," + 
//					"                        \"coltrlLinkage\": \"N\"," + 
//					"                        \"coltrlSrlNum\": \""+collateralId+"\"" + 
//					"                    }" + 
//					"                }" + 
//					"            }" + 
//					"        }" + 
//					"    }" + 
//					"}" ;
			
			
			ObjectNode xmlNode = root.putObject("XML");
			xmlNode.put("ProcCode", "FI0204");
			xmlNode.put("MessageType", 1200);

			// FIXML
			ObjectNode fixml = xmlNode.putObject("FIXML");
			fixml.put("schemaLocation", "http://www.finacle.com/fixml unlinkCollateralDetails.xsd");

			// Header
			ObjectNode header = fixml.putObject("Header");
			ObjectNode requestHeader = header.putObject("RequestHeader");

			// MessageKey
			ObjectNode messageKey = requestHeader.putObject("MessageKey");
			messageKey.put("RequestUUID", requestUuid);
			messageKey.put("ServiceRequestId", "unlinkCollateralDetails");
			messageKey.put("ServiceRequestVersion", 10.2);
			messageKey.put("ChannelId", "CLS");
			messageKey.set("LanguageId", mapper.createObjectNode());  // Empty object

			// RequestMessageInfo
			ObjectNode messageInfo = requestHeader.putObject("RequestMessageInfo");
			messageInfo.put("BankId", "BM3");
			messageInfo.set("TimeZone", mapper.createObjectNode());
			messageInfo.set("EntityId", mapper.createObjectNode());
			messageInfo.set("EntityType", mapper.createObjectNode());
			messageInfo.set("ArmCorrelationId", mapper.createObjectNode());
			messageInfo.put("MessageDateTime", dateAndTime);

			// Security
			ObjectNode security = requestHeader.putObject("Security");
			ObjectNode token = security.putObject("Token");
			ObjectNode passwordToken = token.putObject("PasswordToken");
			passwordToken.set("UserId", mapper.createObjectNode());
			passwordToken.set("Password", mapper.createObjectNode());

			security.set("FICertToken", mapper.createObjectNode());
			security.set("RealUserLoginSessionId", mapper.createObjectNode());
			security.set("RealUser", mapper.createObjectNode());
			security.set("RealUserPwd", mapper.createObjectNode());
			security.set("SSOTransferToken", mapper.createObjectNode());

			// Body
			ObjectNode body = fixml.putObject("Body");
			ObjectNode ciColtrlUnLinkDtlsMsg = body.putObject("CIColtrlUnLinkDtlsMsg");

			ObjectNode coltrlCrit = ciColtrlUnLinkDtlsMsg.putObject("coltrlCrit");
			ObjectNode nodeId = coltrlCrit.putObject("nodeId");
			nodeId.put("limitPrefix", pref_suff[0]);
			nodeId.put("limitSuffix", pref_suff[1]);

			coltrlCrit.put("coltrlLinkage", "N");
			coltrlCrit.put("coltrlSrlNum", collateralId);
			coltrlCrit.put("withdrawReasonCode", "WDRW");
			

			// Final JSON string
			rqstPacket = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(root);
			logger.info("rqstPacket for svt delink = " + rqstPacket);

			
		} catch (Exception e) {
			e.printStackTrace();
			logger.info("Exception in InqueryscreateunlinkCollateraldataPacket" + OperationUtillity.traceException(e));
		}
		return rqstPacket;
	}

}
