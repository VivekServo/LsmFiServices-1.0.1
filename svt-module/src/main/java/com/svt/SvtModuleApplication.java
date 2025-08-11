package com.svt;

import java.io.IOException;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.svt.crypto.HybridEncrDecr;
import com.svt.utils.common.commonUtility;

@SpringBootApplication
public class SvtModuleApplication {

	public static void main(String[] args) throws  IOException, InvalidKeyException, NoSuchAlgorithmException, InvalidKeySpecException, NoSuchPaddingException, InvalidAlgorithmParameterException, IllegalBlockSizeException, BadPaddingException {
//		SpringApplication.run(SvtModuleApplication.class, args);
		String reqType = "LODGE COLLATERAL LINKAGE : Security (1) : IMMOVABLE_PROPERTIES : FACTORY LAND : Overdraft";
//				 
////		String respackt = "{��N{\"MessageType\":\"1210\",\"ProcCode\":\"FI0312\",\"ActCode\":\"000\",\"FIXML\":{\"schemaLocation\":\"http:\\/\\/www.finacle.com\\/fixml ColtrlLinkAdd.xsd\",\"Header\":{\"ResponseHeader\":{\"RequestMessageKey\":{\"RequestUUID\":\"CLS_10062025113754454\",\"ServiceRequestId\":\"ColtrlLinkAdd\",\"ServiceRequestVersion\":\"10.2\",\"ChannelId\":\"CLS\"},\"ResponseMessageInfo\":{\"BankId\":\"BM3\",\"TimeZone\":\"GMT+05:30\",\"MessageDateTime\":\"2025-06-10T11:38:13.663\"},\"UBUSTransaction\":{\"Id\":\"\",\"Status\":\"\"},\"HostTransaction\":{\"Id\":\"\",\"Status\":\"SUCCESS\"},\"HostParentTransaction\":{\"Id\":\"\",\"Status\":\"\"},\"CustomInfo\":\"\"}},\"Body\":{\"ColtrlLinkAddResponse\":{\"ColtrlLinkAddRs\":{\"ColtrlId\":\"04A11492928\",\"ColtrlLinkageType\":\"N\",\"LimitNodeId\":{\"LimitPrefix\":\"ODA1629A\",\"LimitSuffix\":\"OD\"},\"AcctId\":\"\"},\"ColtrlLinkAdd_CustomData\":\"\"}}}}\r\n";
////		String respackt = "{                \"requestId\": \"\",                \"encryption\": true,                \"encryptedKey\": \"EE3SoThY9Gkmc2HOTrte2Zl3MLtpDEouam26Jr9NgpMsbvK5qct/HwPDu14sN6lpiOT+pRdTtBajACjCD6mVQnNRSOLm7zz6ugcqGTOYFi5ZnUEwteko5oKEjkRAH6lapleTWcnWf5PtOgfmfu2eyllE0oPap/63S8TCfONTkfKTBrME3eYvTNgtD6uIgWdIAM8Jnj7jN2lmWqQgjQSVHSFfOGtRsDPdDyiLGef8rS0OmQW2T8W3jUJre013Zr29kO0URJfP1nTnHCTJ4IR5ca8/EkJ8GN5LiDFuKxvrUBRdkKfwrRrux7ZVYJBtt1K2gkeUgOngiM1yoB55P6L+pUmVVT4sYN8cEmn3bBXzTrsEe6xDxL3kDmbANmyEc/10AcVImwT7icuTHyVnfvY7YE/wLj5AXRTAJaa1y9B3CraqEsIkBwYFpzcPFAatL8tJKfDKv7UCAVD6Io01Cp9KI6dllQQR6gPnY1uP042ZcFtydSzLPOMgfkhRhd26RHyz76KyMa+7ZYGFujFcNIouenAYLdf5+aR4znsQOwFrT+Ww4gju8ZnwdgY3x4CtRCnzFoVrXQ/mv8AyU3SbYbkGrS/CmApJVzSY4vqqwDtGo9SgQslWAwDyCdQPCxc5Rxt6+07JX06HoMfwd3RHZxMx0f3nTW2wbwsQTwl5bQVLVT8=\",                \"oaepHashingAlgorithm\": \"NONE\",                \"iv\": \"xW3bcnXGXmWJM1G+cRmb9A==\",                \"encryptedData\": \"aDVsd3RwaXg0N3RUWDVmQ6aGIt5W+Aq9E4MKsu3xM+GwgRYSCBHZc5GumKmsXSmiBH5cFrRjfOILtaXrgcvcc+uKlfYLW28eMNNRG2EZSRp2kBWtIPSk5W3snTxylC6Ol/7FJER9+I2wsgvDo5+1KTRvheQ+xevO36K/3JzF95Ay5B0D0Av3lsvcjphYRoPeUaiYbgSfHm0rk2iQVscGPFaoNgfXyfT3Cmh3S/fzSN4kmaLmRPXjcm/9nBiFPVRpbIjpE7oIgHSbrtbUaJMFBd8llsPsXMypvJ2tkOV1JOJP26KLu6yd70kJuhOr92TR+qjZFuXrUxGYkGgg7KGZNq1EIM1Eukiofo4i/pLPGyaOgCUUWzecdVCrm8bmPq1XV1++IJNYkwYdanHSPS4jd2lbpsHctI+OnPbHmFeyYTcy4rMBRpz/086BUxHWMXO+xnmUFshNxrnzk8KRCTDmOFAtWtAut5jUXGgACyRMS9u+URcp9prwDJbPses63TVW8mntGfZfr1KgLOVZWNOMGeDv/AIqcT4StkI2K6I5f0n4CvuH29dnA1OrHEq3C3XNW7A31ywn0CFWnkdWc0qusr81KE//14t85gLQxo7mhq1di+MOVciDdn5eLvlSKqNRbvcnD/ZTuHTNBREZ2yTe5vxEomB2b2/Mcx8vpOvVa9l4TV+T4nfob3lm4Nilvdf35U5iGtJd8aXb+AvF09GHYTYVp4gcwEiVsludvZ0odowy+heuJBqlMV+CsfyRD5uZAXiOEL1OHzgXz1hzYrruM/yZ0CvOSgNzwd1BtD9PqtnqyTW6CyS+798Fr6u8oTyMPOV/Ve7IYLdOgcAJocYx+FFgR0UWp1dZQ8XYm4lhZkf6Sx2EdDlIDCCmfZ4k/xq77acLCgQ2wD5CxImmDU/XAm8J2PJPkeSQq98450+h0Dd+bHZ39+JB2Dh4o/77l80ulf5qDEDcvH7W1odIO9fl8GW92rYFkvIl1ExhosawCI8iszXbDvVQMtLmXY3pZmjC9vqDTXDuoqadLXqEKbpW9oq7nBAnbVnxQ1GeFNoGlgE=\",                \"clientInfo\": \"\",                \"optionalParam\": \"\",                \"source\": \"\"            }";
        String respackt = "{" + 
        		"    \"MessageType\": \"1210\"," + 
        		"    \"ProcCode\": \"FI0447\"," + 
        		"    \"ActCode\": \"000\"," + 
        		"    \"FIXML\": {" + 
        		"        \"schemaLocation\": \"http://www.finacle.com/fixml" + 
        		" executeFinacleScript.xsd\"," + 
        		"   \"Header\": {" + 
        		"            \"ResponseHeader\": {" + 
        		"                \"RequestMessageKey\": {" + 
        		"                    \"GlobalUUID\": \"\"," + 
        		"                    \"RequestUUID\": \"CLS_11072025104833826\"," + 
        		"                    \"ServiceRequestId\": \"executeFinacleScript\"," + 
        		"                    \"ServiceId\": \"executeFinacleScript\"," + 
        		"                    \"ServiceRequestVersion\": \"10.2\"," + 
        		"                    \"ServiceVersion\": \"10.2\"," + 
        		"                    \"ChannelId\": \"CLS\"," + 
        		"                    \"OriginatorId\": \"CLS\"," + 
        		"                    \"OriginatorInstanceId\": \"\"," + 
        		"                    \"OriginatorVersion\": \"\"," + 
        		"                    \"LanguageId\": \"en_US\"" + 
        		"                }," + 
        		"                \"ResponseMessageInfo\": {" + 
        		"                    \"BankId\": \"BM3\"," + 
        		"                    \"TimeZone\": \"GMT+05:30\"," + 
        		"                    \"MessageDateTime\": \"2025-07-11T10:48:34.021\"" + 
        		"                }," + 
        		"                \"UBUSTransaction\": {" + 
        		"                    \"Id\": \"null\"," + 
        		"                    \"Status\": \"FAILED\"" + 
        		"                }," + 
        		"                \"HostTransaction\": {" + 
        		"                    \"Id\": \"E0000\"," + 
        		"                    \"Status\": \"FAILURE\"" + 
        		"                }," + 
        		"                \"HostParentTransaction\": {" + 
        		"                    \"Id\": \"null\"," + 
        		"                    \"Status\": \"null\"" + 
        		"                }," + 
        		"                \"CustomInfo\": \"\"" + 
        		"            }" + 
        		"        }," + 
        		"        \"Body\": {" + 
        		"            \"Error\": {" + 
        		"                \"FISystemException\": {" + 
        		"                    \"ErrorDetail\": {" + 
        		"                        \"ErrorCode\": \"W0205\"," + 
        		"                        \"ErrorDesc\": \"Field must be entered.Field must be entered.\"," + 
        		"                        \"ErrorSource\": \"\"," + 
        		"                        \"ErrorType\": \"BE\"" + 
        		"                    }" + 
        		"                }" + 
        		"            }" + 
        		"        }" + 
        		"    }" + 
        		"}";
//		System.out.println("respackt :: "+respackt);
//		String drypt = HybridEncrDecr.getDecryptedResponsePacket(respackt);
//		System.out.println("drypt:::: :: "+drypt);
//		//String newDecrypteddata = drypt.substring(drypt.indexOf("{\""));
//		System.out.println("newDecrypteddata :: "+drypt);
		//JsonNode req = extractValidJson(new String(newDecrypteddata));
//		
		ObjectMapper mapper = new ObjectMapper();
		JsonNode root = mapper.readTree(respackt);
	    String Status = "SUCCESS";
		String message = "",errorDesc = "";
		int counter =0;
		if (!(Status.equalsIgnoreCase("Success"))) {
			System.out.println("\nlodgeCollateralService.convertLodgeCollateralResToPojo()"+reqType);
			if(reqType.contains("Fixed Deposit"))
			{
				
				JsonNode errorArray = root.path("SOAPMessage").path("Envelope").path("Body").path("executeServiceResponse")
						    .path("executeServiceReturn").path("FIXML").path("Body").path("Error")
						    .path("FIBusinessException").path("ErrorDetail");
				
				if (errorArray.isArray()) {
		            for (JsonNode error : errorArray) {
		            	++counter ;
		                 errorDesc =   errorDesc + " " + counter + " " +  error.path("ErrorDesc").asText();
		            }
//		            lodgeCollateralRspnsPckt.put("ErrorDesc", errorDesc);
		        } else {
				 message = root.path("SOAPMessage").path("Envelope").path("Body").path("executeServiceResponse")
					    .path("executeServiceReturn").path("FIXML").path("Body").path("Error")
					    .path("FIBusinessException").path("ErrorDetail").path("ErrorDesc").asText();
		        }

			} else {   
				
				System.out.println("\nlodgeCollateralService.convertLodgeCollateralResToPojo() inside else"+reqType);
				JsonNode errorArray = root.path("FIXML").path("Body").path("Error")
		                .path("FIBusinessException").path("ErrorDetail");
				
				if (errorArray.isArray()) {
		            for (JsonNode error : errorArray) {
		            	++counter ;
		                 errorDesc =   errorDesc + " " + counter + error.path("ErrorDesc").asText();
		                System.out.println("ErrorDesc: " + errorDesc);
		            }
//		            lodgeCollateralRspnsPckt.put("ErrorDesc", errorDesc);
		        } else {
		        	
		        	message = root.path("FIXML").path("Body").path("Error")
						    .path("FIBusinessException").path("ErrorDetail").path("ErrorDesc").asText();
//				lodgeCollateralRspnsPckt.put("ErrorDesc", message);
		        	
		        }
				}
		
			System.out.println("\nlodgeCollateralService.convertLodgeCollateralResToPojo().message "+reqType+" message :"+message);
//			lodgeCollateralRspnsPckt.put("ErrorDesc", message);

		} else {
			System.out.println("\nlodgeCollateralService.convertLodgeCollateralResToPojo() inside else of failure");

//			if(reqType.contains("Fixed Deposit")) {
//				System.out.println("\nlodgeCollateralService.convertLodgeCollateralResToPojo() inside if of failure"+reqType);
//			 message = root.path("SOAPMessage").path("Envelope").path("Body").path("executeServiceResponse")
//				    .path("executeServiceReturn").path("FIXML").path("Body").path("executeFinacleScriptResponse")
//				    .path("executeFinacleScript_CustomData").path("message").asText();
//			 
//			 
//				System.out.println("\nlodgeCollateralService.convertLodgeCollateralResToPojo() message"+message);
//	        } else {
//				System.out.println("\nlodgeCollateralService.convertLodgeCollateralResToPojo() inside else of fd"+reqType);
//
//			message = root.path("FIXML").path("Body").path("executeFinacleScriptResponse")
//				    .path("executeFinacleScript_CustomData").path("message").asText();
////			lodgeCollateralRspnsPckt.put("ErrorDesc", message);
//	        }
			
			JsonNode errorArray = null;
				System.out.println("\nFIBusinessException if");
				if(respackt.contains("FISystemException")) {
				     errorArray = root.path("FIXML").path("Body").path("Error")
		                .path("FISystemException").path("ErrorDetail");
				} else {
					 errorArray = root.path("FIXML").path("Body").path("Error")
			                .path("FIBusinessException").path("ErrorDetail");
				}
				
				if (errorArray.isArray()) {
		            for (JsonNode error : errorArray) {
		            	++counter ;
		                 errorDesc =   errorDesc + " " + counter + error.path("ErrorDesc").asText();
		                System.out.println("ErrorDesc: " + errorDesc);
		            }
//		            lodgeCollateralRspnsPckt.put("ErrorDesc", errorDesc);
		        } else {
					System.out.println("FIBusinessException else");
					if(respackt.contains("FISystemException")) {
		        	message = root.path("FIXML").path("Body").path("Error")
						    .path("FISystemException").path("ErrorDetail").path("ErrorDesc").asText();
					} else {
			        	message = root.path("FIXML").path("Body").path("Error")
							    .path("FIBusinessException").path("ErrorDetail").path("ErrorDesc").asText();
					}
//				lodgeCollateralRspnsPckt.put("ErrorDesc", message);
					System.out.println("FIBusinessException message"+message);

		        	
		        }
		}
//
//		System.out.println("mapper.writeValueAsString(root):::: " + mapper.writeValueAsString(root));
//		
//		System.out.println("before:::: " + respackt);
////	    ObjectMapper mapper = new ObjectMapper();
//	    JsonNode node = mapper.readTree(respackt);
//	    String compactJson = mapper.writeValueAsString(node);
//		System.out.println("compactJson:::: " + compactJson);
//
////	    System.out.println("compactJson::::"+compactJson);
////		ObjectMapper mapper = new ObjectMapper();
////		JsonNode root = mapper.readTree(respackt);
//
////		String status = root.path("SOAPMessage").path("Envelope").path("Body").path("executeServiceResponse")
////                .path("executeServiceReturn").path("FIXML").path("Header").path("ResponseHeader")
////			    .path("HostTransaction").path("Status").asText();
////		
////		message = root.path("SOAPMessage").path("Envelope").path("Body").path("executeServiceResponse")
////			    .path("executeServiceReturn").path("FIXML").path("Body").path("executeFinacleScriptResponse")
////			    .path("executeFinacleScript_CustomData").path("message").asText();
////		
//
		System.out.println("status: " + Status);
		System.out.println("message: " + message);
		
		
	}
	
	 public static  JsonNode extractValidJson(String packet) {
	        try {
	            // Locate first '{' and last '}'
	            int start = packet.indexOf('{');
	            int end = packet.lastIndexOf('}');

	            if (start != -1 && end != -1 && end > start) {
	                // Strip off junk before first '{' and after last '}'
	                String cleanJson = packet.substring(start, end + 1);
	            	System.out.println("cleanJson we got::::::"+cleanJson);

	                // Parse JSON
	                ObjectMapper mapper = new ObjectMapper();
	                return mapper.readTree(cleanJson);
	            } else {
	            	System.out.println("JSON start/end not found.");
	            }
	        } catch (Exception e) {
	        	System.out.println("JSON parsing error: " + e.getMessage());
	        }
	        return null;
	    }
	
//	@Bean
//	public CommandLineRunner commandLineRunner(ApplicationContext ctx) {
//		return args -> {
//			
//			MyComponent myc = ((BeanFactory) ctx).getBean(MyComponent.class);
//			myc.print();
//		};
//	}

}
