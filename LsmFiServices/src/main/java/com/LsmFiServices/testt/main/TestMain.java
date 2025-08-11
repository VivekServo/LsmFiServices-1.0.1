package com.LsmFiServices.testt.main;

import java.sql.SQLException;
import java.util.WeakHashMap;

import org.springframework.beans.factory.annotation.Autowired;

import com.LsmFiServices.Utility.limitFetchFiCmartUtility;
import com.fasterxml.jackson.core.JsonProcessingException;

public class TestMain {

	@Autowired
	static
	limitFetchFiCmartUtility tcc;
	
	public static void main(String args[]) throws JsonProcessingException, SQLException {
		String star = "<?xml version='1.0' encoding='UTF-8'?>\r\n" + 
				"<S:Envelope xmlns:S=\"http://schemas.xmlsoap.org/soap/envelope/\">\r\n" + 
				"<S:Body>\r\n" + 
				"<ns0:executeServiceResponse xmlns:ns0=\"http://webservice.fiusb.ci.infosys.com\">\r\n" + 
				"<executeServiceReturn xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xsi:type=\"xsd:string\">\r\n" + 
				"<FIXML xsi:schemaLocation=\"http://www.finacle.com/fixml executeFinacleScript.xsd\" xmlns=\"http://www.finacle.com/fixml\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\">\r\n" + 
				"<Header>\r\n" + 
				"<ResponseHeader>\r\n" + 
				"<RequestMessageKey>\r\n" + 
				"<RequestUUID>CLS_19062025125435576</RequestUUID>\r\n" + 
				"<ServiceRequestId>executeFinacleScript</ServiceRequestId>\r\n" + 
				"<ServiceRequestVersion>10.2</ServiceRequestVersion>\r\n" + 
				"<ChannelId>CLS</ChannelId>\r\n" + 
				"</RequestMessageKey>\r\n" + 
				"<ResponseMessageInfo>\r\n" + 
				"<BankId>BM3</BankId>\r\n" + 
				"<TimeZone>GMT+05:30</TimeZone>\r\n" + 
				"<MessageDateTime>2025-06-19T12:54:54.747</MessageDateTime>\r\n" + 
				"</ResponseMessageInfo>\r\n" + 
				"<UBUSTransaction>\r\n" + 
				"<Id/>\r\n" + 
				"<Status/>\r\n" + 
				"</UBUSTransaction>\r\n" + 
				"<HostTransaction>\r\n" + 
				"<Id/>\r\n" + 
				"<Status>SUCCESS</Status>\r\n" + 
				"</HostTransaction>\r\n" + 
				"<HostParentTransaction>\r\n" + 
				"<Id/>\r\n" + 
				"<Status/>\r\n" + 
				"</HostParentTransaction>\r\n" + 
				"<CustomInfo/>\r\n" + 
				"</ResponseHeader>\r\n" + 
				"</Header>\r\n" + 
				"<Body>\r\n" + 
				"<executeFinacleScriptResponse>\r\n" + 
				"<ExecuteFinacleScriptOutputVO>\r\n" + 
				"</ExecuteFinacleScriptOutputVO>\r\n" + 
				"<executeFinacleScript_CustomData>\r\n" + 
				"<Limit_Details>\r\n" + 
				"<SerialNo>1</SerialNo>\r\n" + 
				"<LimitPrefix>MEGACONST02</LimitPrefix>\r\n" + 
				"<LimitSuffix>PL</LimitSuffix>\r\n" + 
				"<Level>1</Level>\r\n" + 
				"<SanctionLimit>32500000</SanctionLimit>\r\n" + 
				"<UtilizedAmount>31225955.93</UtilizedAmount>\r\n" + 
				"<ExtensionDate>31-05-2025</ExtensionDate>\r\n" + 
				"<ExpiryDate>31-05-2025</ExpiryDate>\r\n" + 
				"</Limit_Details>\r\n" + 
				"<Limit_Details>\r\n" + 
				"<SerialNo>2</SerialNo>\r\n" + 
				"<LimitPrefix>MEGACONST03</LimitPrefix>\r\n" + 
				"<LimitSuffix>CC</LimitSuffix>\r\n" + 
				"<Level>2</Level>\r\n" + 
				"<SanctionLimit>32500000</SanctionLimit>\r\n" + 
				"<UtilizedAmount>31225955.93</UtilizedAmount>\r\n" + 
				"<ExtensionDate>31-05-2025</ExtensionDate>\r\n" + 
				"<ExpiryDate>31-05-2025</ExpiryDate>\r\n" + 
				"</Limit_Details>\r\n" + 
				"<Limit_Details>\r\n" + 
				"<SerialNo>3</SerialNo>\r\n" + 
				"<LimitPrefix>CRC-MEGACON</LimitPrefix>\r\n" + 
				"<LimitSuffix>CC</LimitSuffix>\r\n" + 
				"<Level>3</Level>\r\n" + 
				"<SanctionLimit>1</SanctionLimit>\r\n" + 
				"<UtilizedAmount>0</UtilizedAmount>\r\n" + 
				"<ExtensionDate>31-05-2025</ExtensionDate>\r\n" + 
				"<ExpiryDate>31-05-2025</ExpiryDate>\r\n" + 
				"</Limit_Details>\r\n" + 
				"</executeFinacleScript_CustomData>\r\n" + 
				"</executeFinacleScriptResponse>\r\n" + 
				"</Body>\r\n" + 
				"</FIXML>\r\n" + 
				"</executeServiceReturn>\r\n" + 
				"</ns0:executeServiceResponse>\r\n" + 
				"</S:Body>\r\n" + 
				"</S:Envelope>\r\n" + 
				"\r\n" + 
				"	Error\r\n" + 
				"\r\n" + 
				" ";
		
		WeakHashMap<String, Object>  ag = tcc.successPacketDataToMaplimitFetchFiCmart("abc",star,"","");
		System.out.println("XXXMMLLLLLL "+ag);
		
		double  d = 31225955.93;
		double  d1 = 0;
		System.out.println("sagar noni "+d);
		System.out.println("sagar noni "+String.format("%.2f",d));
	}
	
}
