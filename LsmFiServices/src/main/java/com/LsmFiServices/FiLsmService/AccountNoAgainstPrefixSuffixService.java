package com.LsmFiServices.FiLsmService;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.WeakHashMap;
import javax.xml.soap.SOAPException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import com.LsmFiServices.Utility.OperationUtillity;
import com.LsmFiServices.Utility.SOAPRequestUtility;
import com.LsmFiServices.Utility.commonUtility;
import com.LsmFiServices.Utility.xmlToMap;

@Service
public class AccountNoAgainstPrefixSuffixService {

	private static final Logger logger = LoggerFactory.getLogger(AccountNoAgainstPrefixSuffixService.class);

	public WeakHashMap<String, Object> getAccountNoAgainstPrefixSuffix(String pinstId, String prefix, String suffix)
			throws IOException, SOAPException, SQLException {

		String soapRequest = createRequestPacket(pinstId, prefix, suffix);
		String soapResponse = SOAPRequestUtility.soapResponse(soapRequest);

		WeakHashMap<String, Object> AccountNoAgainstPrefixSuffixMap = new WeakHashMap<>();

		String HostTransaction;
		String Status = "";
		if (soapResponse.contains("<HostTransaction>")) {
			HostTransaction = soapResponse.substring(
					soapResponse.indexOf("<HostTransaction>") + "<HostTransaction>".length(),
					soapResponse.indexOf("</HostTransaction>"));
			if (HostTransaction.contains("<Status>")) {
				Status = HostTransaction.substring(HostTransaction.indexOf("<Status>") + "<Status>".length(),
						HostTransaction.indexOf("</Status>"));
			}
		}

		if (Status.equalsIgnoreCase("SUCCESS")) {
			AccountNoAgainstPrefixSuffixMap = successPacketDataToMap(pinstId, soapResponse, prefix, suffix);
			logger.info("AccountNoAgainstPrefixSuffixService.getAccountNoAgainstPrefixSuffix().responsePacket("
					+ pinstId + ")\n" + soapResponse);
		} else {
			AccountNoAgainstPrefixSuffixMap.putAll(xmlToMap.packetDataToMap(pinstId, soapResponse));
		}

		try {
			WeakHashMap<String, String> convertedMap = new WeakHashMap<>();
			for (Map.Entry<String, Object> obj : AccountNoAgainstPrefixSuffixMap.entrySet()) {
				convertedMap.put(obj.getKey(), obj.getValue().toString());
			}

			OperationUtillity.API_RequestResponse_Insert(soapRequest, soapResponse,
					" Account No Against Preffix and Suffix " + prefix + "" + suffix, pinstId, convertedMap, "");
		} catch (Exception e) {
			logger.info("AccountNoAgainstPrefixSuffixService.getAccountNoAgainstPrefixSuffix()\n"
					+ OperationUtillity.traceException(e));
		}

		return AccountNoAgainstPrefixSuffixMap;

	}

	private String createRequestPacket(String pinstId, String prefix, String suffix) {
		

		String requestPacket = "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:web=\"http://webservice.fiusb.ci.infosys.com\"><soapenv:Header/><soapenv:Body><web:executeService><arg_0_0><![CDATA[<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
				+"<FIXML xmlns=\"http://www.finacle.com/fixml\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\">"
				+ "<Header>"
				+ "<RequestHeader>"
				+ "<MessageKey>"
				+ "<RequestUUID>" + commonUtility.createRequestUUID() + "</RequestUUID>"
				+ "<ServiceRequestId>executeFinacleScript</ServiceRequestId>"
				+ "<ServiceRequestVersion>10.2</ServiceRequestVersion>"
				+ "<ChannelId>CLS</ChannelId>"
				+ "<LanguageId />"
				+ "</MessageKey>"
				+ "<RequestMessageInfo>"
				+ "<BankId>BM3</BankId>"
				+ "<TimeZone />"
				+ "<EntityId />"
				+ "<EntityType />"
				+ "<ArmCorrelationId />"
				+ "<MessageDateTime>" + LocalDateTime.now() + "</MessageDateTime>" // date and time to be map
				+ "</RequestMessageInfo>"
				+ "<Security>"
				+ "<Token>"
				+ "<PasswordToken>"
				+ "<UserId /><Password />"
				+ "</PasswordToken>"
				+ "</Token>"
				+ "<FICertToken />"
				+ "<RealUserLoginSessionId />"
				+ "<RealUser /><RealUserPwd />"
				+ "<SSOTransferToken />"
				+ "</Security>"
				+ "</RequestHeader>"
				+ "</Header>"
				+ "<Body>"
				+ "<executeFinacleScriptRequest>"
				+ "<ExecuteFinacleScriptInputVO>"
				+ "<requestId>FI_CMART_LimitTreeInq.scr</requestId>"
				+ "</ExecuteFinacleScriptInputVO>"
				+ "<executeFinacleScript_CustomData>"
//				+ "<Limit_Prefix>"+ prefix +"</Limit_Prefix>"   //// prefix to be map
//				+ "<Limit_Suffix>"+ suffix +"</Limit_Suffix>"     //// suffix to be map
				+"<Limit_Prefix>ANVILCABL09</Limit_Prefix><Limit_Suffix>CC</Limit_Suffix>"
				+ "</executeFinacleScript_CustomData>"
				+ "</executeFinacleScriptRequest>"
				+ "</Body>"
				+ "</FIXML>"
				+ "]]></arg_0_0></web:executeService></soapenv:Body></soapenv:Envelope>";

		return requestPacket;

	}

	
	private WeakHashMap<String, Object> successPacketDataToMap(String pinstId, String soapResponse, String prefix, String suffix) {
		
		return null;
	}
}
