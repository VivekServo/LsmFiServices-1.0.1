package com.LsmFiServices.FiLsmService;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
import java.text.ParseException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import javax.xml.soap.MessageFactory;
import javax.xml.soap.SOAPConnection;
import javax.xml.soap.SOAPConnectionFactory;
import javax.xml.soap.SOAPException;
import javax.xml.soap.SOAPMessage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.LsmFiServices.Utility.Constants;
import com.LsmFiServices.Utility.OperationUtillity;
import com.LsmFiServices.Utility.commonUtility;
import com.LsmFiServices.Utility.xmlToMap;

@SuppressWarnings("deprecation")
@Service
public class lienModificationService {

//	private static final Logger logger = LoggerFactory.getLogger(lienModificationService.class);
	private static final Logger logger = LoggerFactory.getLogger(lienModificationService.class);

	public String lienModService(Map<String, String> lienData) throws SOAPException, SQLException {

		Map<String, String> API_REQ_RES_map = new HashMap<>();
		String pinstid = lienData.get("pinstid");
		String lienModificationResponse = "";
		SOAPMessage soapRequest = null;
		String RequestUUID = "";
		String HostTransaction = "";
		String Status = "";
		String requestType = "ACCOUNT LIEN MODIFICATION";

		try {

			SOAPConnectionFactory soapConnectionFactory = SOAPConnectionFactory.newInstance();
			SOAPConnection soapConnection = soapConnectionFactory.createConnection();

			soapRequest = createSOAPRequest(pinstid);

			SOAPMessage soapResponse = soapConnection.call(soapRequest, Constants.FIWebService);
			lienModificationResponse = OperationUtillity.soapMessageToString(soapResponse);
			if (lienModificationResponse.contains("<HostTransaction>")) {
				HostTransaction = lienModificationResponse.substring(
						lienModificationResponse.indexOf("<HostTransaction>") + "<HostTransaction>".length(),
						lienModificationResponse.indexOf("</HostTransaction>"));
				if (HostTransaction.contains("<Status>")) {
					Status = HostTransaction.substring(HostTransaction.indexOf("<Status>") + "<Status>".length(),
							HostTransaction.indexOf("</Status>"));
				}
			}
			if (Status.equalsIgnoreCase("SUCCESS")) {
				API_REQ_RES_map = xmlToMap.successMapForLienInquiry(pinstid, lienModificationResponse);
			} else {
				API_REQ_RES_map = xmlToMap.packetDataToMap(pinstid, lienModificationResponse);
				Status = "Account Lien Modification Failed";
			}
			OperationUtillity.API_RequestResponse_Insert(OperationUtillity.soapMessageToString(soapRequest),
					lienModificationResponse, requestType, pinstid, API_REQ_RES_map, RequestUUID);
		} catch (Exception Ex) {
			API_REQ_RES_map.put("RequestUUID", "");
			API_REQ_RES_map.put("MessageDateTime", "");
			API_REQ_RES_map.put("Error_Code", "500");
			API_REQ_RES_map.put("message", Ex.getMessage());
			API_REQ_RES_map.put("Status", "FAILED");
			API_REQ_RES_map.put("Error_At", "Account Lien Inquiry");
			API_REQ_RES_map.put("request Header", soapRequest.getSOAPHeader().toString());
			API_REQ_RES_map.put("request body", soapRequest.getSOAPBody().toString());
			API_REQ_RES_map.put("response", lienModificationResponse);
			Status = "Account Lien Modification Failed";
			logger.info("LienInquiryService.lienInquiryService()::" + pinstid + "\n "
					+ OperationUtillity.traceException(Ex));
		}
		return Status;
	}

	public SOAPMessage createSOAPRequest(String pinstid) throws IOException, SOAPException, ParseException {

		logger.info("Entered into LienInquiryService.createSOAPRequest() ----------> " + pinstid);

		String soapMessage = "";

		try {
			soapMessage = "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:web=\"http://webservice.fiusb.ci.infosys.com\">"
					+ "<soapenv:Header/>" + "<soapenv:Body>" + "<web:executeService>"
					+ "<arg_0_0><![CDATA[<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
					+ "<FIXML xmlns=\"http://www.finacle.com/fixml\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xsi:schemaLocation=\"http://www.finacle.com/fixml AcctLienMod.xsd\">"
					+ "<Header>" + "<RequestHeader>" + "<MessageKey>" + "<RequestUUID>"
					+ commonUtility.createRequestUUID() + "</RequestUUID>"
					+ "<ServiceRequestId>AcctLienMod</ServiceRequestId>"
					+ "<ServiceRequestVersion>10.2</ServiceRequestVersion>" + "<ChannelId>CLS</ChannelId>"
					+ "<LanguageId/>" + "</MessageKey>" + "<RequestMessageInfo>" + "<BankId>BM3</BankId>"
					+ "<TimeZone/>" + "<EntityId/>" + "<EntityType/>" + "<ArmCorrelationId/>" + "<MessageDateTime>"
					+ LocalDateTime.now() + "</MessageDateTime>" + "</RequestMessageInfo>" + "<Security>" + "<Token>"
					+ "<PasswordToken>" + "<UserId/>" + "<Password/>" + "</PasswordToken>" + "</Token>"
					+ "<FICertToken/>" + "<RealUserLoginSessionId/>" + "<RealUser/>" + "<RealUserPwd/>"
					+ "<SSOTransferToken/>" + "</Security>" + "</RequestHeader>" + "</Header>" + "<Body>"
					+ "<AcctLienModRequest>" + "<AcctLienModRq>" + "<AcctId>" + "<AcctId>114081000023</AcctId>"
					+ "</AcctId>" + "<ModuleType>ULIEN</ModuleType>" + "<LienDtls>" + "<LienId>M337914054</LienId>"
					+ "<NewLienAmt>" + "<amountValue>100</amountValue>" + "<currencyCode>INR</currencyCode>"
					+ "</NewLienAmt>" + "<ReasonCode>POLIC</ReasonCode>" + "<Rmks>test</Rmks>" + "</LienDtls>"
					+ "</AcctLienModRq>" + "</AcctLienModRequest>" + "</Body>" + "</FIXML>"
					+ "]]></arg_0_0></web:executeService></soapenv:Body></soapenv:Envelope>";

		} catch (Exception e) {
			logger.info("LienInquiryService.createSOAPRequest()" + OperationUtillity.traceException(e));
		}
		InputStream is = new ByteArrayInputStream(soapMessage.getBytes());
		SOAPMessage requestSoap = MessageFactory.newInstance().createMessage(null, is);
		requestSoap.saveChanges();
		//Akhil changes
		return requestSoap;
	}

}
