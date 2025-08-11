package com.LsmFiServices.FiLsmService;

import java.io.IOException;
import java.sql.SQLException;
import java.text.ParseException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.WeakHashMap;
import javax.xml.soap.SOAPException;
import javax.xml.soap.SOAPMessage;
import org.apache.commons.lang3.StringEscapeUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.LsmFiServices.Utility.OperationUtillity;
import com.LsmFiServices.Utility.SOAPRequestUtility;
import com.LsmFiServices.Utility.ServiceDetails;
import com.LsmFiServices.Utility.commonUtility;
import com.LsmFiServices.Utility.xmlToMap;
import com.LsmFiServices.dao.FeeRecoveryCGTDao;
import com.LsmFiServices.pojo.serviceexecutiondetails.ServiceDetailsUpdatePojo;

@Service
public class FeeRecoveryCGTService {

	private static final Logger logger = LoggerFactory.getLogger(FeeRecoveryCGTService.class);

	@Autowired
	private ServiceDetails serviceDetails;

	@Autowired
	private FeeRecoveryCGTDao feeRecoveryCGTDao;

	public Map<String, String> feeRecoveryCGTService(String PINSTID, String feeID) throws SOAPException, SQLException {
		logger.info("Entering into feeRecoveryCGTService for -->" + PINSTID + " feeId->" + feeID);

		Map<String, String> API_REQ_RES_map = new LinkedHashMap<String, String>();
		String feeRecoveryResponse = "" ,Transaction_Id = "",HostTransaction = "", Status = "";
		SOAPMessage soapRequest = null;
		Map<String, String> GetFeeCGTData = new LinkedHashMap<String, String>();
		String requestType = "";

		ServiceDetailsUpdatePojo pojo = new ServiceDetailsUpdatePojo();

		try {
			GetFeeCGTData = feeRecoveryCGTDao.getfeeRecoveryCGTData(PINSTID, feeID);

			if ("CGTMSE Fee".equalsIgnoreCase(GetFeeCGTData.get("Fee_Type"))) {
				pojo.setPinstId(PINSTID);
				pojo.setServiceName("FEE RECOVERY");
				pojo.setFacility(GetFeeCGTData.get("Fee_Type"));
				pojo.setAccountNumber(GetFeeCGTData.get("Account_Number"));
				Map<String, String> inputMap = createSOAPRequest(PINSTID, GetFeeCGTData, pojo.getServiceName(),pojo.getFacility());
				logger.info("inputMap.get SOAP_MESSAGE-->" + inputMap.get("SOAP_MESSAGE"));
				String request = inputMap.get("SOAP_MESSAGE");
				soapRequest = OperationUtillity.convertStringToSoapMessage(request); // converting string into
				pojo.setServiceRequest(OperationUtillity.soapMessageToString(soapRequest));
				pojo.setStatus("Request Sent...!");
				pojo.setReTrigger(true);
				requestType = "FEE RECOVERY SERVICE : Fee Type :: " + GetFeeCGTData.get("Fee_Type") + ":: Event ID :: " + inputMap.get("EVENT_ID");
				pojo.setRequestType(requestType);
				serviceDetails.updateInitialStatusInFiExecutionTable(pojo);

				feeRecoveryResponse = SOAPRequestUtility.soapResponse30Sec(OperationUtillity.soapMessageToString(soapRequest));
				feeRecoveryResponse = StringEscapeUtils.unescapeXml(feeRecoveryResponse);

				if (feeRecoveryResponse.contains("<HostTransaction>")) {
					HostTransaction = feeRecoveryResponse.substring(
							feeRecoveryResponse.indexOf("<HostTransaction>") + "<HostTransaction>".length(),
							feeRecoveryResponse.indexOf("</HostTransaction>"));
					if (HostTransaction.contains("<Status>")) {
						Status = HostTransaction.substring(HostTransaction.indexOf("<Status>") + "<Status>".length(),
								HostTransaction.indexOf("</Status>"));
					}
				}
				logger.info(" CGTMSE Status check  in fee --> " + Status);
				if (Status.equalsIgnoreCase("SUCCESS")) {
					API_REQ_RES_map.put("Status", Status);
					API_REQ_RES_map = xmlToMap.successPacketDataToMapfeeRecovery(PINSTID, feeRecoveryResponse);
					String rawResp = API_REQ_RES_map.get("Response");
					String[] tempdata = rawResp.split(":");
					if (tempdata.length > 1) {
						Transaction_Id = tempdata[1].trim();
						GetFeeCGTData.put("Transaction_Id", Transaction_Id);
						logger.info("CGTMSE GetEXTData transaction ID------>" + GetFeeCGTData);
						OperationUtillity.saveTxnID(PINSTID, GetFeeCGTData, 1);
					}
					logger.info("CGTMSE fee recobvery success -->" + API_REQ_RES_map);
					pojo.setStatus(API_REQ_RES_map.get("Status"));

					try {
						pojo.setMessage(API_REQ_RES_map.get("message"));
					} catch (Exception e) {
						logger.info("Fee Recovery CGTMSE message key test-->" + API_REQ_RES_map+ "Exception "+e.fillInStackTrace());
					}
					pojo.setRequestType(requestType);
					pojo.setServiceResponse(feeRecoveryResponse);
					pojo.setReTrigger(false);
					if (API_REQ_RES_map.get("Status").equalsIgnoreCase("FAILURE")) {
						pojo.setReTrigger(true);
					}
					   serviceDetails.updateInitialStatusInFiExecutionTable(pojo);
				} else {
					API_REQ_RES_map = xmlToMap.packetDataToMap(PINSTID, feeRecoveryResponse);
					logger.info("Into Rate Of CGTMSE fee  Recovery failure -->" + API_REQ_RES_map);
					pojo.setStatus(API_REQ_RES_map.get("Status"));
					if (!"".equals(API_REQ_RES_map.get("ErrorDesc"))) {
						pojo.setMessage(API_REQ_RES_map.get("ErrorDesc"));
					}
					pojo.setRequestType(requestType);
					pojo.setServiceResponse(feeRecoveryResponse);
					logger.info("Pojo check in Failed CGTMSE fee Recovery ->" + pojo);
					pojo.setReTrigger(true);
					serviceDetails.updateInitialStatusInFiExecutionTable(pojo);
				}
				OperationUtillity.API_RequestResponse_Insert_CGTMSE(OperationUtillity.soapMessageToString(soapRequest),
						feeRecoveryResponse, requestType, PINSTID, API_REQ_RES_map, "", "", "");
			}
		} catch (Exception Ex) {
			API_REQ_RES_map.put("RequestUUID", "");
			API_REQ_RES_map.put("MessageDateTime", "");
			API_REQ_RES_map.put("Error_Code", "500");
			API_REQ_RES_map.put("message", Ex.getMessage());
			API_REQ_RES_map.put("Status", "FAILED");
			API_REQ_RES_map.put("Error_At", "Fee Recovery Service");
			API_REQ_RES_map.put("request body", String.valueOf(soapRequest));
			API_REQ_RES_map.put("response", feeRecoveryResponse);
			logger.info("Exception in CGTMSE feeRecoveryService()->" + OperationUtillity.traceException(Ex));
		}
		return API_REQ_RES_map;
	}

	public Map<String, String> createSOAPRequest(String PINSTID, Map<String, String> GetEXTData, String serviceName,
			String facility) throws IOException, SOAPException, ParseException {

		logger.info("Entered into CGTMSE Fee recovery request  checking map data ------->" + GetEXTData);

		String requestUuid = "";
		String dateAndTime = commonUtility.dateFormat();
		String accNo = "", feeAmt = "", feeType = "", acctSolid = "";
		String EventId = "CNCGTMFP";
		Map<String, String> opMap = new WeakHashMap<>();

		try {
			for (Map.Entry<String, String> map : GetEXTData.entrySet()) {
				if (map.getKey().contains("Account_Number")) {
					accNo = map.getValue();
				} else if (map.getKey().contains("Fee_Amount")) {
					feeAmt = map.getValue();
				} else if (map.getKey().contains("Fee_Type")) {
					feeType = map.getValue();
				}
			}
			opMap.put("EVENT_ID", EventId);
			acctSolid = FeeRecoveryCGTDao.fetchAcctSolidCGTfromLsmRmSignedApiInfo(PINSTID, accNo);
			requestUuid = FeeRecoveryCGTDao.getRequestUUIDFeeRecoveryFromDB(PINSTID, feeType);

			if ("".equals(requestUuid)) {
				requestUuid = commonUtility.createRequestUUID();
			}

			String soapMessage = "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:web=\"http://webservice.fiusb.ci.infosys.com\"><soapenv:Header/><soapenv:Body><web:executeService><arg_0_0><![CDATA[<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
					+ "<FIXML xmlns=\"http://www.finacle.com/fixml\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\">"
					+ "   <Body>" + "      <executeFinacleScriptRequest>" + "         <executeFinacleScript_CustomData>"
					+ "            <Acct_solid>" + acctSolid + "</Acct_solid>" + "            <Amt>"
					+ OperationUtillity.NullReplace(feeAmt) + "</Amt>" + "            <Chupl_flg>N</Chupl_flg>"
					+ "            <EventId>" + OperationUtillity.NullReplace(EventId) + "</EventId>"
					+ "            <EventType>GCHRG</EventType>" + "            <Exmpt_Flg>N</Exmpt_Flg>"
					+ "            <Oper_acctId>" + OperationUtillity.NullReplace(accNo) + "</Oper_acctId>"
					+ "            <Tran_Partclrs>" + OperationUtillity.NullReplace(feeType) + " " + PINSTID
					+ "</Tran_Partclrs>" + "            <Tran_rmks>"
					+ OperationUtillity.NullReplace(GetEXTData.get("Remark")) + "</Tran_rmks>" + // LSM number
					"         </executeFinacleScript_CustomData>" + "         <ExecuteFinacleScriptInputVO>"
					+ "            <requestId>FI_Process_upload.scr</requestId>"
					+ "         </ExecuteFinacleScriptInputVO>" + "      </executeFinacleScriptRequest>" + "   </Body>"
					+ "   <Header>" + "      <RequestHeader>" + "         <MessageKey>"
					+ "            <ChannelId>CLS</ChannelId>" + "            <LanguageId></LanguageId>"
					+ "            <RequestUUID>" + requestUuid + "</RequestUUID>"
					+ "            <ServiceRequestId>executeFinacleScript</ServiceRequestId>"
					+ "            <ServiceRequestVersion>10.2</ServiceRequestVersion>" + "         </MessageKey>"
					+ "         <RequestMessageInfo>" + "            <ArmCorrelationId></ArmCorrelationId>"
					+ "            <BankId>BM3</BankId>" + "            <EntityId></EntityId>"
					+ "            <EntityType></EntityType>" + "            <MessageDateTime>" + dateAndTime
					+ "</MessageDateTime>" + "            <TimeZone></TimeZone>" + "         </RequestMessageInfo>"
					+ "         <Security>" + "            <FICertToken></FICertToken>"
					+ "            <SSOTransferToken></SSOTransferToken>" + "            <RealUser></RealUser>"
					+ "            <RealUserLoginSessionId></RealUserLoginSessionId>"
					+ "            <RealUserPwd></RealUserPwd>" + "            <Token>"
					+ "               <PasswordToken>" + "                  <Password></Password>"
					+ "                  <UserId></UserId>" + "               </PasswordToken>" + "            </Token>"
					+ "         </Security>" + "      </RequestHeader>" + "   </Header>" + "</FIXML>"
					+ "]]></arg_0_0></web:executeService></soapenv:Body></soapenv:Envelope>";
			
			opMap.put("SOAP_MESSAGE", soapMessage);

		} catch (Exception e) {
			logger.info("There is problem with setting Event ID and Bussiness Group--->"+ OperationUtillity.traceException(e));
		}
		return opMap;
	}
}
