package com.LsmFiServices.FiLsmService;

import java.io.IOException;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;
import java.text.ParseException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.validation.constraints.NotNull;
import javax.xml.soap.SOAPException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.ResponseBody;

import com.LsmFiServices.Utility.DBConnect;
import com.LsmFiServices.Utility.OperationUtillity;
import com.LsmFiServices.Utility.SOAPRequestUtility;
import com.LsmFiServices.Utility.ServiceDetails;
import com.LsmFiServices.Utility.commonUtility;
import com.LsmFiServices.Utility.xmlToMap;
import com.LsmFiServices.pojo.serviceexecutiondetails.ServiceDetailsUpdatePojo;

@Service
public class StatusUpdateService {

    @NotNull
    private Object objectValue = null;

    @Autowired
    private ServiceDetails serviceDetails;

    private static final Logger logger = LoggerFactory.getLogger(StatusUpdateService.class);

    public @ResponseBody Map<String, Object> executeSatusCode(String pinstId, String statusCode,
	    Map<String, String> mapData) throws SQLException {

	logger.info("statusUpdateService.executeStatusCode_UpdationService():: " + pinstId + " and Status_code-->["
		+ statusCode + "] and Map -> " + mapData);

	String Status = "";
	Map<String, Object> statusUpdationMap = new ConcurrentHashMap<>();
	Map<String, String> respMap = new HashMap<>();
	ServiceDetailsUpdatePojo pojo = new ServiceDetailsUpdatePojo();
	String reqType = "";//
	String CallProc = "";
	String OutPut_SC = "";
	String Error_MSg = "";
	try {
	    pojo.setPinstId(pinstId);
	    pojo.setServiceName("STATUS CODE UPDATION");
	    pojo.setAccountNumber(mapData.get("Account_Id"));
	    
	    if(OperationUtillity.getStatusCodeForUpdate(pinstId,statusCode) == 0 ) {
		  CallProc = " {call SP_GETPROPOSEDTOT_STATUSCODE(?,?,?)}";
		    try (Connection con = DBConnect.getConnection(); CallableStatement cst = con.prepareCall(CallProc);) {
			cst.setString(1, pinstId);
			cst.registerOutParameter(2, Types.NVARCHAR);
			cst.registerOutParameter(3, Types.NVARCHAR);
			cst.execute();
			OutPut_SC = cst.getString(2);
			Error_MSg = cst.getString(3);
			logger.info("Data From Procedure :: Error_MSg ["+ Error_MSg + "] and OutPut_SC --> [" + OutPut_SC + "]");
		    } catch (Exception e) {
			logger.info("Error while Executing Procedure  -->"+ OperationUtillity.traceException(e));
		    }
		    
		    
		    if ("OK".equalsIgnoreCase(Error_MSg)) {
			String statusCodeUpdationSoapRequest = createSOAPRequest(pinstId, OutPut_SC, mapData);
			pojo.setServiceRequest(statusCodeUpdationSoapRequest);
			pojo.setStatus("Request Sent...!");
			pojo.setReTrigger(true);
			serviceDetails.updateInitialStatusInFiExecutionTable(pojo);
			String statusUpdationSoapResponse = SOAPRequestUtility.soapResponse(statusCodeUpdationSoapRequest);
			if (statusUpdationSoapResponse.contains("<HostTransaction>")) {
			    statusUpdationSoapResponse = statusUpdationSoapResponse.substring(
				    statusUpdationSoapResponse.indexOf("<HostTransaction>") + "<HostTransaction>".length(),
				    statusUpdationSoapResponse.indexOf("</HostTransaction>"));
			    if (statusUpdationSoapResponse.contains("<Status>")) {
				Status = statusUpdationSoapResponse.substring(
					statusUpdationSoapResponse.indexOf("<Status>") + "<Status>".length(),
					statusUpdationSoapResponse.indexOf("</Status>"));
			    }
			}
			   reqType = "STATUS CODE UPDATION :: " + "ACCOUNT NUMBER :: " + mapData.get("Account_Id")+ ", STATUS CODE :: " + OutPut_SC;
			if (Status.equalsIgnoreCase("SUCCESS")) {
			    respMap = xmlToMap.successPacketDataToMapStatusCodeUpdation(pinstId,statusUpdationSoapResponse);
			    pojo.setServiceResponse(statusUpdationSoapResponse);
			    pojo.setStatus(Status);
			    pojo.setMessage(respMap.get("message"));
			    pojo.setReTrigger(false);
			    pojo.setRequestType(reqType);
			    serviceDetails.updateInitialStatusInFiExecutionTable(pojo);
			} else {
			    respMap = xmlToMap.packetDataToMap(pinstId, statusUpdationSoapResponse);
			    pojo.setServiceResponse(statusUpdationSoapResponse);
			    pojo.setStatus(Status);
			    pojo.setMessage(respMap.get("message"));
			    pojo.setReTrigger(true);
			    pojo.setRequestType(reqType);
			    serviceDetails.updateInitialStatusInFiExecutionTable(pojo);
			}
			logger.info("mapData-->"+mapData);
			  
			    OperationUtillity.API_RequestResponse_Insert(statusCodeUpdationSoapRequest,
				    statusUpdationSoapResponse, reqType, pinstId, respMap, respMap.get("RequestUUID"));
	    }
	    } // Status Code Service Procedure OK Block
	} catch (Exception e) {
	    logger.error("StatusUpdateService.executeSatusCode(){} ", OperationUtillity.traceException(e));
	}
	logger.info("StatusUpdateService.executeSatusCode(){}", statusUpdationMap);
	return statusUpdationMap;
    }

    public String createSOAPRequest(String pinstId, String status_code, Map<String, String> mapData)
	    throws IOException, SOAPException, ParseException {
	return "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:web=\"http://webservice.fiusb.ci.infosys.com\"><soapenv:Header/><soapenv:Body><web:executeService><arg_0_0><![CDATA[<FIXML xmlns=\"http://www.finacle.com/fixml\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xsi:schemaLocation=\"http://www.finacle.com/fixml updateCorpCustomer.xsd\">"
		+ "        <Header>" + "            <RequestHeader>" + "                <MessageKey>"
		+ "                    <RequestUUID>" + commonUtility.createRequestUUID() + "</RequestUUID>"
		+ "                    <ServiceRequestId>executeFinacleScript</ServiceRequestId>"
		+ "                    <ServiceRequestVersion>10.2</ServiceRequestVersion>"
		+ "                    <ChannelId>CLS</ChannelId>" + "                    <LanguageId></LanguageId>"
		+ "                </MessageKey>" + "                <RequestMessageInfo>"
		+ "                    <BankId>BM3</BankId>" + "                    <TimeZone></TimeZone>"
		+ "                    <EntityId></EntityId>" + "                    <EntityType></EntityType>"
		+ "                    <ArmCorrelationId></ArmCorrelationId>" 
		+ "                    <MessageDateTime>"+ LocalDateTime.now() + "</MessageDateTime>" 
		+ "                </RequestMessageInfo>"
		+ "                <Security>" + "                    <Token>"
		+ "                        <PasswordToken>" + "                            <UserId></UserId>"
		+ "                            <Password></Password>" + "                        </PasswordToken>"
		+ "                    </Token>" + "                    <FICertToken></FICertToken>"
		+ "                    <RealUserLoginSessionId></RealUserLoginSessionId>"
		+ "                    <RealUser></RealUser>" + "                    <RealUserPwd></RealUserPwd>"
		+ "                    <SSOTransferToken></SSOTransferToken>" + "                   </Security>"
		+ "            </RequestHeader>" + "        </Header>" + "        <Body>"
		+ "            <executeFinacleScriptRequest>" + "            <executeFinacleScriptInputVO>"
		+ "             <requestId>FI_cmn_demogUpdate.scr</requestId>"
		+ "            </executeFinacleScriptInputVO>" + "            <executeFinacleScript_CustomData>"
		+ "                <Customer_Id>" + mapData.get("Customer_Id") + "</Customer_Id>"
		+ "                <Status_Code>" + status_code + "</Status_Code>" 
		+ "                <constCode>"+ mapData.get("Constitution_Code") + "</constCode>"
		+ "                <Channel_Id>CLS<user_id></user_id></Channel_Id>"
		+ "            </executeFinacleScript_CustomData>" + "            </executeFinacleScriptRequest>"
		+ "        </Body>"
		+ "    </FIXML>]]></arg_0_0></web:executeService></soapenv:Body></soapenv:Envelope>";
    }

}
