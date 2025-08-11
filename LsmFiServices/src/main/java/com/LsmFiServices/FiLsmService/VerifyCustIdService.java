package com.LsmFiServices.FiLsmService;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.ParseException;
import java.util.Map;

import javax.xml.soap.MessageFactory;
import javax.xml.soap.MimeHeaders;
import javax.xml.soap.SOAPException;
import javax.xml.soap.SOAPMessage;

import com.LsmFiServices.Utility.commonUtility;

public class VerifyCustIdService {
//	private static final Logger logger = LoggerFactory.getLogger(VerifyCustIdService.class);

	public static SOAPMessage createSOAPRequest(String PINSTID, Map<String, String> GetEXTData, String CUSTID)
			throws IOException, SOAPException, ParseException {
		
		String dateAndTime = commonUtility.dateFormat();
		String requestUuid = commonUtility.createRequestUUID();

		// verify custID
//		String soapMessage = "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:web=\"http://webservice.fiusb.ci.infosys.com\"><soapenv:Header/><soapenv:Body><web:executeService><arg_0_0><![CDATA[<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
//				+ "<FIXML xmlns=\"http://www.finacle.com/fixml\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\">"
//				+ "<Body>" + "<verifyCustomerDetailsRequest>"
//				+ "<CustomerVerifyRq>"
//				+ "<cifId>" + CUSTID+ "</cifId>"
//				+ "<decision>Approve</decision>"
//				+ "<entityName>CorporateCustomer</entityName>"
//				+ "</CustomerVerifyRq>"
//				+ "</verifyCustomerDetailsRequest>"
//				+ "</Body>"
//				+ "<Header>"
//				+ "<RequestHeader>"
//				+ "<MessageKey>"
//				+ "<ChannelId>CLS</ChannelId>"
//				+ "<LanguageId></LanguageId>" 
//				+ "<RequestUUID>" + requestUuid + "</RequestUUID>"
//				+ "<ServiceRequestId>verifyCustomerDetails</ServiceRequestId>"
//				+ "<ServiceRequestVersion>10.2</ServiceRequestVersion>" 
//				+ "</MessageKey>"
//				+ "<RequestMessageInfo>"
//				+ "<ArmCorrelationId></ArmCorrelationId>"
//				+ "<BankId>BM3</BankId>"
//				+ "<EntityId></EntityId>"
//				+ "<EntityType></EntityType>"
//				+ "<MessageDateTime>" + dateAndTime+ "</MessageDateTime>"
//				+ "<TimeZone></TimeZone>"
//				+ "</RequestMessageInfo>"
//				+ "<Security>"
//				+ "<FICertToken></FICertToken>" 
//				+ "<SSOTransferToken></SSOTransferToken>"
//				+ "<RealUser></RealUser>"
//				+ "<RealUserLoginSessionId></RealUserLoginSessionId>"
//				+ "<RealUserPwd></RealUserPwd>"
//				+ "<Token>" + "<PasswordToken>"
//				+ "<Password></Password>"
//				+ "<UserId></UserId>"
//				+ "</PasswordToken>" 
//				+ "</Token>"
//				+ "</Security>"
//				+ "</RequestHeader>" 
//				+ "</Header>"
//				+ "</FIXML>"
//				+ "]]></arg_0_0></web:executeService></soapenv:Body></soapenv:Envelope>";

		// Inquiry cust ID
		String soapMessageInquiry = "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:web=\"http://webservice.fiusb.ci.infosys.com\"><soapenv:Header/><soapenv:Body><web:executeService><arg_0_0><![CDATA[<?xml version=\"1.0\" encoding=\"UTF-8\"?>" + 
				"<FIXML xmlns=\"http://www.finacle.com/fixml\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\">" + 
				"	<Header>" + 
				"		<RequestHeader>" + 
				"			<MessageKey>" + 
				"				<RequestUUID>" + requestUuid + "</RequestUUID>" + 
				"				<ServiceRequestId>executeFinacleScript</ServiceRequestId>" + 
				"				<ServiceRequestVersion>10.2</ServiceRequestVersion>" + 
//				"				<ChannelId>CMT</ChannelId>" + 
				"				<ChannelId>CLS</ChannelId>" +//changed on 26.10.2023 
				"				<LanguageId></LanguageId>" + 
				"			</MessageKey>" + 
				"			<RequestMessageInfo>" + 
				"				<BankId>BM3</BankId>" + 
				"				<TimeZone></TimeZone>" + 
				"				<EntityId></EntityId>" + 
				"				<EntityType></EntityType>" + 
				"				<ArmCorrelationId></ArmCorrelationId>" + 
				"				<MessageDateTime>" + dateAndTime+ "</MessageDateTime>" + 
				"			</RequestMessageInfo>" + 
				"			<Security>" + 
				"				<Token>" + 
				"					<PasswordToken>" + 
				"						<UserId></UserId>" + 
				"						<Password></Password>" + 
				"					</PasswordToken>" + 
				"				</Token>" + 
				"				<FICertToken></FICertToken>" + 
				"				<RealUserLoginSessionId></RealUserLoginSessionId>" + 
				"				<RealUser></RealUser>" + 
				"				<RealUserPwd></RealUserPwd>" + 
				"				<SSOTransferToken></SSOTransferToken>" + 
				"			</Security>" + 
				"		</RequestHeader>" + 
				"	</Header>" + 
				"	<Body>" + 
				"		<executeFinacleScriptRequest>" + 
				"			<ExecuteFinacleScriptInputVO>" + 
				"				<requestId>FI_CMART_CustInquiry.scr</requestId>" + 
				"			</ExecuteFinacleScriptInputVO>" + 
				"			<executeFinacleScript_CustomData>" + 
				"				<Customer_Id>" + CUSTID+ "</Customer_Id>" + 
				"			</executeFinacleScript_CustomData>" + 
				"		</executeFinacleScriptRequest>" + 
				"	</Body>" + 
				"</FIXML>" + 
				"]]></arg_0_0></web:executeService></soapenv:Body></soapenv:Envelope>";
		
		
//		logger.info("soapMessage----------> " + soapMessageInquiry, "");
		InputStream is = new ByteArrayInputStream(soapMessageInquiry.getBytes());
		SOAPMessage requestSoap = MessageFactory.newInstance().createMessage(null, is);
		MimeHeaders headers = requestSoap.getMimeHeaders();
		requestSoap.saveChanges();
		return requestSoap;
	}

}
