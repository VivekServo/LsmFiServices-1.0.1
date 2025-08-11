package com.LsmFiServices.FiLsmService;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.xml.soap.SOAPException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.LsmFiServices.Utility.OperationUtillity;
import com.LsmFiServices.Utility.commonUtility;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import  com.LsmFiServices.crypto.HybridEncrDecr;

@Service
public class LimitBalanceInquiryService {
	
    private static final Logger logger = LoggerFactory.getLogger(FeeRecoveryService.class);
    
    @Autowired
    private  commonUtility commutil;
    
    public Map<String, String> limitBalanceInquiryService(String PINSTID, String accno) throws SOAPException, SQLException {
    	logger.info("Entering into limitBalanceInquiryService for -->" + PINSTID + " accno->" + accno);

    	Map<String, String> API_REQ_RES_map = new LinkedHashMap<String, String>();
    	
    	String soapRequestPacket = "",Status= "";
		Boolean isExecute = true;
		String requestParam = "FI_CIB_LimitBalInq";
		Map<String, String> limitBalInqResponseMap = new HashMap<>();
		
		String rqstType = "LIMIT BALANCE INQUIRY : " + accno;
		
		try {
			
			logger.info("[limitBalanceInquiryService()].[pinstid = " + PINSTID + "].[requestType ="+rqstType+"]");
			
			Boolean executeStatus = commonUtility.checkStatusOfIndividualServiceFlagForCGT(rqstType,PINSTID);

			logger.info("[limitBalanceInquiryService()].[pinstid = " + PINSTID + "].[requestType ="+rqstType+ "[executeStatus =" + executeStatus);

			if (executeStatus) {
				
				soapRequestPacket = createLimitBalInqRequestPacket(PINSTID,accno);
				
				String EncryptedPacket = HybridEncrDecr.getEncryptedRequestPacket(soapRequestPacket);
		
			    String	LimitBalInqResponsePacket = commonUtility.getResponseFromMW(EncryptedPacket,commutil.getFIServiceLinkservices(requestParam));

				logger.info("[limitBalanceInquiryService.getDecryptedResponsePacket().Final Response Before Decrypt ] === "+ LimitBalInqResponsePacket);
				String responsePacket = HybridEncrDecr.getDecryptedResponsePacket(LimitBalInqResponsePacket);
				logger.info("[limitBalanceInquiryService.getDecryptedResponsePacket()].[Final Response After Decrypt] === "+ responsePacket);
				
				try {
					
					limitBalInqResponseMap.put("requestType", rqstType);
					limitBalInqResponseMap.put("requestPacket", soapRequestPacket);
					limitBalInqResponseMap.put("responsePacket", responsePacket);
					
					ObjectMapper mapper = new ObjectMapper();
					JsonNode root = mapper.readTree(responsePacket);

			         Status = root.path("FIXML").path("Header").path("ResponseHeader").path("HostTransaction").path("Status").asText();
				
				     limitBalInqResponseMap.putAll(commutil.convertFinalResponseToPojo(PINSTID, responsePacket, Status,root,rqstType));

				     limitBalInqResponseMap.put(rqstType, Status);

					if (PINSTID.contains("LSM")) {
						OperationUtillity.API_RequestResponse_Insert(soapRequestPacket, responsePacket,rqstType, PINSTID, limitBalInqResponseMap,rqstType);
					} else if (PINSTID.equalsIgnoreCase("CGT")) {
						OperationUtillity.API_RequestResponse_Insert_CGTMSE(soapRequestPacket, responsePacket,rqstType, PINSTID, limitBalInqResponseMap,"",EncryptedPacket,responsePacket);
					}
				} catch (Exception e) {
					logger.info("limitBalanceInquiryService.Exception -->"+ OperationUtillity.traceException(PINSTID, e));
				}
			} else {
				limitBalInqResponseMap.put(rqstType, "SUCCESS");
				limitBalInqResponseMap.put("Execute Status : SUCCESS", "SERVICE ALREADY EXECUTED");
			}
			return limitBalInqResponseMap;

		} catch (Exception e) {
			logger.error("Exception.limitBalanceInquiryService()-->\n"+OperationUtillity.traceException(e));
		}
		return API_REQ_RES_map;
    }
    
    
	public String createLimitBalInqRequestPacket( String pinstid, String accno) throws JsonProcessingException {

		ObjectMapper mapper = new ObjectMapper();
	    ObjectNode root = mapper.createObjectNode();
	    
		try {

		    root.put("MessageType", 1200);
		    root.put("ProcCode", "FI0422");

		    ObjectNode fixml = root.putObject("FIXML");
		    fixml.put("schemaLocation","http://www.finacle.com/fixml executeFinacleScript.xsd");
		    ObjectNode header = fixml.putObject("Header");
		    ObjectNode requestHeader = header.putObject("RequestHeader");

		    ObjectNode messageKey = requestHeader.putObject("MessageKey");
		    messageKey.put("RequestUUID", commonUtility.createRequestUUID()); // dynamic
		    messageKey.put("ServiceRequestId", "executeFinacleScript");
		    messageKey.put("ServiceRequestVersion", "10.2");
		    messageKey.put("ChannelId", "UAT");
		    messageKey.set("LanguageId", mapper.createObjectNode());

		    ObjectNode requestMessageInfo = requestHeader.putObject("RequestMessageInfo");
		    requestMessageInfo.put("BankId", "BM3");
		    requestMessageInfo.set("TimeZone", mapper.createObjectNode());
		    requestMessageInfo.set("EntityId", mapper.createObjectNode());
		    requestMessageInfo.set("EntityType", mapper.createObjectNode());
		    requestMessageInfo.set("ArmCorrelationId", mapper.createObjectNode());

		    requestMessageInfo.put("MessageDateTime", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));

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

		    ObjectNode body = fixml.putObject("Body");
		    ObjectNode execReq = body.putObject("executeFinacleScriptRequest");

		    ObjectNode inputVO = execReq.putObject("ExecuteFinacleScriptInputVO");
		    inputVO.put("requestId", "FI_CIB_LimitBalInq.scr");

		    ObjectNode customData = execReq.putObject("executeFinacleScript_CustomData");
		    
		    customData.put("Account_No", accno);
						
		} catch (Exception e) {
			logger.info("lodgeCollateralService.createBookDebtRequestPacket()" + OperationUtillity.traceException(e));
		}
	    return mapper.writeValueAsString(root);
	}
    
    

}
