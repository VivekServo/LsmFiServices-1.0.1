package com.LsmFiServices.testt.main;

import java.io.IOException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;


public class TestNew {
	public static void main(String args[]) throws JsonProcessingException, IOException  {
		
		String status = "";
    String str = "{\r\n" + 
    		"    \"MessageType\": \"1210\",\r\n" + 
    		"    \"ProcCode\": \"FI0314\",\r\n" + 
    		"    \"ActCode\": \"000\",\r\n" + 
    		"    \"FIXML\": {\r\n" + 
    		"        \"schemaLocation\": \"http://www.finacle.com/fixml executeFinacleScript.xsd\",\r\n" + 
    		"        \"Header\": {\r\n" + 
    		"            \"ResponseHeader\": {\r\n" + 
    		"                \"RequestMessageKey\": {\r\n" + 
    		"                    \"RequestUUID\": \"CMART_20241018T062905311_ACCOUNT\",\r\n" + 
    		"                    \"ServiceRequestId\": \"executeFinacleScript\",\r\n" + 
    		"                    \"ServiceRequestVersion\": \"10.2\",\r\n" + 
    		"                    \"ChannelId\": \"CMT\"\r\n" + 
    		"                },\r\n" + 
    		"                \"ResponseMessageInfo\": {\r\n" + 
    		"                    \"BankId\": \"BM3\",\r\n" + 
    		"                    \"TimeZone\": \"GMT+05:30\",\r\n" + 
    		"                    \"MessageDateTime\": \"2025-06-26T16:53:05.342\"\r\n" + 
    		"                },\r\n" + 
    		"                \"UBUSTransaction\": {\r\n" + 
    		"                    \"Id\": \"\",\r\n" + 
    		"                    \"Status\": \"\"\r\n" + 
    		"                },\r\n" + 
    		"                \"HostTransaction\": {\r\n" + 
    		"                    \"Id\": \"\",\r\n" + 
    		"                    \"Status\": \"SUCCESS\"\r\n" + 
    		"                },\r\n" + 
    		"                \"HostParentTransaction\": {\r\n" + 
    		"                    \"Id\": \"\",\r\n" + 
    		"                    \"Status\": \"\"\r\n" + 
    		"                },\r\n" + 
    		"                \"CustomInfo\": \"\"\r\n" + 
    		"            }\r\n" + 
    		"        },\r\n" + 
    		"        \"Body\": {\r\n" + 
    		"            \"executeFinacleScriptResponse\": {\r\n" + 
    		"                \"ExecuteFinacleScriptOutputVO\": \"\",\r\n" + 
    		"                \"executeFinacleScript_CustomData\": {\r\n" + 
    		"                    \"Cust_Id\": \"574855534\",\r\n" + 
    		"                    \"Scheme_Code\": \"CCGEN\",\r\n" + 
    		"                    \"Scheme_Type\": \"CCA\",\r\n" + 
    		"                    \"GL_Code\": \"60010\",\r\n" + 
    		"                    \"Sanction_Limit\": \"135000000\",\r\n" + 
    		"                    \"Status_Code\": \"CAM2O\",\r\n" + 
    		"                    \"Limit_Prefix\": \"INTMXX-SARVA\",\r\n" + 
    		"                    \"Limit_Suffix\": \"CC\",\r\n" + 
    		"                    \"Currency\": \"INR\",\r\n" + 
    		"                    \"Freeze_Code\": \"\",\r\n" + 
    		"                    \"PAN_No\": \"ABDCS8620H\"\r\n" + 
    		"                }\r\n" + 
    		"            }\r\n" + 
    		"        }\r\n" + 
    		"    }\r\n" + 
    		"}";
    
    str = str.replace('\u00A0', ' '); // <-- Fix non-breaking spaces

    
    System.out.println("STRING b0dy ====>>> "+str);
    
	ObjectMapper mapper = new ObjectMapper();
	JsonNode root = mapper.readTree(str);

//	Status = root.path("FIXML").path("Header").path("ResponseHeader")
//		    .path("HostTransaction").path("Status").asText();

	if(str.contains("Status")) {
	    System.out.println("chala na ====>>> ");

		
		status = root.path("FIXML").path("Header").path("ResponseHeader")
		    .path("HostTransaction").path("Status").asText();
	}else {
		status = "chala nahi";
	}
	    System.out.println("status====>>> "+status);

	}
}
