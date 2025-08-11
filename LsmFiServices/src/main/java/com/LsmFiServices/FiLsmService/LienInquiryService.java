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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.LsmFiServices.Utility.Constants;
import com.LsmFiServices.Utility.OperationUtillity;
import com.LsmFiServices.Utility.SOAPRequestUtility;
import com.LsmFiServices.Utility.commonUtility;
import com.LsmFiServices.Utility.xmlToMap;

@SuppressWarnings("deprecation")
@Service
public class LienInquiryService {

	private static final Logger logger = LoggerFactory.getLogger(LienInquiryService.class);

	@Autowired
	private lienModificationService lienModificationService;

	public String lienInquiryService(Map<String, String> lienData) throws SOAPException, SQLException {
		
		Map<String, String> API_REQ_RES_map = new HashMap<>();
		String pinstid = lienData.get("pinstid");
		logger.info("Entered in lienInquiryService for PINSTID :: " + pinstid);
		String lienInquiryResponse = "";
		SOAPMessage soapRequest = null;
		String RequestUUID = "";
		String HostTransaction = "";
		String Status = "";
		String requestType = "ACCOUNT LIEN INQUIRY";

		try {

			SOAPConnectionFactory soapConnectionFactory = SOAPConnectionFactory.newInstance();
			SOAPConnection soapConnection = soapConnectionFactory.createConnection();

			soapRequest = createSOAPRequest(pinstid);

			//TIMEOUT CHANGES
//			SOAPMessage soapResponse = soapConnection.call(soapRequest, Constants.FIWebService);
//			lienInquiryResponse = OperationUtillity.soapMessageToString(soapResponse);			
			lienInquiryResponse = SOAPRequestUtility.soapResponse30Sec(OperationUtillity.soapMessageToString(soapRequest));

			if (lienInquiryResponse.contains("<HostTransaction>")) {
				HostTransaction = lienInquiryResponse.substring(
						lienInquiryResponse.indexOf("<HostTransaction>") + "<HostTransaction>".length(),
						lienInquiryResponse.indexOf("</HostTransaction>"));
				if (HostTransaction.contains("<Status>")) {
					Status = HostTransaction.substring(HostTransaction.indexOf("<Status>") + "<Status>".length(),
							HostTransaction.indexOf("</Status>"));
				}
			}
			if (Status.equalsIgnoreCase("SUCCESS")) {
				API_REQ_RES_map = xmlToMap.successMapForLienInquiry(pinstid, lienInquiryResponse);
				lienData.putAll(API_REQ_RES_map);
				Status = lienModificationService.lienModService(lienData);

			} else {
				API_REQ_RES_map = xmlToMap.packetDataToMap(pinstid, lienInquiryResponse);
				Status = "Account Lien Inquiry Failed";
			}
			OperationUtillity.API_RequestResponse_Insert(OperationUtillity.soapMessageToString(soapRequest),
					lienInquiryResponse, requestType, pinstid, API_REQ_RES_map, RequestUUID);
		} catch (Exception Ex) {
			API_REQ_RES_map.put("RequestUUID", "");
			API_REQ_RES_map.put("MessageDateTime", "");
			API_REQ_RES_map.put("Error_Code", "500");
			API_REQ_RES_map.put("message", Ex.getMessage());
			API_REQ_RES_map.put("Status", "FAILED");
			API_REQ_RES_map.put("Error_At", "Account Lien Inquiry");
			API_REQ_RES_map.put("request Header", soapRequest.getSOAPHeader().toString());
			API_REQ_RES_map.put("request body", soapRequest.getSOAPBody().toString());
			API_REQ_RES_map.put("response", lienInquiryResponse);
			Status = "Account Lien Inquiry Failed";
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
					+ "<FIXML xmlns=\"http://www.finacle.com/fixml\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xsi:schemaLocation=\"http://www.finacle.com/fixml AcctInq.xsd\">"
					+ "<Header>" + "<RequestHeader>" + "<MessageKey>" + "<RequestUUID>"
					+ commonUtility.createRequestUUID() + "</RequestUUID>"
					+ "<ServiceRequestId>AcctLienInq</ServiceRequestId>"
					+ "<ServiceRequestVersion>10.2</ServiceRequestVersion>" + "<ChannelId>CLS</ChannelId>"
					+ "</MessageKey>" + "<RequestMessageInfo>" + "<BankId>BM3</BankId>" + "<MessageDateTime>"
					+ LocalDateTime.now() + "</MessageDateTime>" + "</RequestMessageInfo>" + "</RequestHeader>"
					+ "</Header>" + "<Body>" + "<AcctLienInqRequest>" + "<AcctLienInqRq>" + "<AcctId>"
					+ "<AcctId>114081000023</AcctId>" + "</AcctId>" + "<ModuleType>ULIEN</ModuleType>"
					+ "</AcctLienInqRq>" + "</AcctLienInqRequest>" + "</Body>" + "</FIXML>"
					+ "]]></arg_0_0></web:executeService></soapenv:Body></soapenv:Envelope>";

		} catch (Exception e) {
			logger.info("LienInquiryService.createSOAPRequest()" + OperationUtillity.traceException(e));
		}
		InputStream is = new ByteArrayInputStream(soapMessage.getBytes());
		SOAPMessage requestSoap = MessageFactory.newInstance().createMessage(null, is);
		requestSoap.saveChanges();
		return requestSoap;
	}
}
