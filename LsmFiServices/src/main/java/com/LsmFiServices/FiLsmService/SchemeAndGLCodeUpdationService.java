package com.LsmFiServices.FiLsmService;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringEscapeUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.LsmFiServices.Utility.Constants;
import com.LsmFiServices.Utility.OperationUtillity;
import com.LsmFiServices.Utility.RevisedServiceSequence;
import com.LsmFiServices.Utility.SchemeCodeUtils;
import com.LsmFiServices.Utility.ServiceDetails;
import com.LsmFiServices.Utility.commonUtility;
import com.LsmFiServices.Utility.xmlToMap;
import com.LsmFiServices.pojo.schemecode.ProposedSchemeCodeDetails;
import com.LsmFiServices.pojo.serviceexecutiondetails.ServiceDetailsUpdatePojo;

@Service
@SuppressWarnings("deprecation")
public class SchemeAndGLCodeUpdationService {

    private final RestTemplate restTemplate;
    private final SchemeCodeUtils schemeCodeUtils;
    private final ServiceDetails serviceDetails;
    private static final Logger logger = LoggerFactory.getLogger(SchemeAndGLCodeUpdationService.class);

    public SchemeAndGLCodeUpdationService(RestTemplate restTemplate, SchemeCodeUtils schemeCodeUtils,
	    ServiceDetails serviceDetails) {
	this.restTemplate = restTemplate;
	this.schemeCodeUtils = schemeCodeUtils;
	this.serviceDetails = serviceDetails;
    }

	public String executeSchemeCode(String pinstid, Map<String, String> inputMap) throws Exception {
		logger.info("input Map in scheme code :: " + inputMap);
		List<String> codeList = Arrays.asList("CAGEN", "CAKIT", "CABUS");

		if (codeList.contains(inputMap.get("Schm_code"))) {

			Map<String, String> responseMap = null;
			try {
				ServiceDetailsUpdatePojo pojo = new ServiceDetailsUpdatePojo();
				String requestType = "SCHEME CODE :: ACCOUNT NUMBER :: " + inputMap.get("Account_Id")
						+ ", SCHEME CODE :: " + inputMap.get("Schm_code");
				if (RevisedServiceSequence.checkStatusOfIndividualServiceFlag(requestType, pinstid)) {
					HttpHeaders headers = new HttpHeaders();
					headers.setContentType(MediaType.TEXT_XML);
					String requestBody = prepareRequest(inputMap);
					logger.info("Request :: " + requestBody);
					pojo.setPinstId(pinstid);
					pojo.setServiceName("SCHEME CODE UPDATION");
					pojo.setServiceRequest(requestBody);
					pojo.setRequestType(requestType);
					pojo.setStatus("Request Sent..!");
					pojo.setAccountNumber(inputMap.get("Account_Id"));
					pojo.setReTrigger(true);
					serviceDetails.updateInitialStatusInFiExecutionTable(pojo);
					HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);
					ResponseEntity<String> resEntiy = restTemplate.exchange(Constants.API_URL, HttpMethod.POST, entity,
							String.class);
					String response = StringEscapeUtils.unescapeXml(resEntiy.getBody());

					logger.info("responseXML: " + response);
					String Status = commonUtility.getStatus(response);

					if ("SUCCESS".equalsIgnoreCase(Status)) {
						logger.info("Scheme Code Status Check :: " + Status);
						responseMap = xmlToMap.successMapForSchemeCode(pinstid, response);
						logger.info("Scheme Code responseMap Check :: " + responseMap);
						pojo.setReTrigger(false);
						pojo.setStatus(Status);
						pojo.setServiceResponse(response);
						serviceDetails.updateInitialStatusInFiExecutionTable(pojo);
					} else {
						responseMap = xmlToMap.packetDataToMap(pinstid, response);
						pojo.setMessage(responseMap.get("ErrorDesc"));
						pojo.setStatus(responseMap.get("Status"));
						pojo.setReTrigger(true);
						pojo.setServiceResponse(response);
						serviceDetails.updateInitialStatusInFiExecutionTable(pojo);
						logger.info("Scheme Code API_REQ_RES_map Check :: " + responseMap);
					}
					OperationUtillity.API_RequestResponse_Insert(requestBody, response, requestType, pinstid,
							responseMap, responseMap.get("RequestUUID"));
				} else {
					return "Already success";
				}
			} catch (Exception e) {
				logger.info(OperationUtillity.traceException(e, pinstid));
			}
			if (responseMap != null) // Was responseMap.size() > 0 before
				return responseMap.get("Status");
			else
				return "Something went wrong";
		} else {
			return "Scheme Code : " + inputMap.get("Schm_code") + " is not applicable..!";
		}
	}
        
        public String prepareRequest(Map<String,String> inputMap) {
            ProposedSchemeCodeDetails proposedSchemeCodeDetails = schemeCodeUtils.getDetails(inputMap);
            return "<soapenv:Envelope\r\n" + 
                   	"    xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:web=\"http://webservice.fiusb.ci.infosys.com\">\r\n" + 
                   	"    <soapenv:Header/><soapenv:Body><web:executeService><arg_0_0>\r\n" + 
                   	"                <![CDATA[<FIXML xmlns=\"http://www.finacle.com/fixml\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xsi:schemaLocation=\"http://www.finacle.com/fixml updateCorpCustomer.xsd\">\r\n" + 
                   	"    <Header>\r\n" + 
                   	"        <RequestHeader>\r\n" + 
                   	"            <MessageKey>\r\n" + 
                   	"                <RequestUUID>"+commonUtility.createRequestUUID()+"</RequestUUID>\r\n" + 
                   	"                <ServiceRequestId>executeFinacleScript</ServiceRequestId>\r\n" + 
                   	"                <ServiceRequestVersion>10.2</ServiceRequestVersion>\r\n" + 
                   	"                <ChannelId>CLS</ChannelId>\r\n" + 
                   	"            </MessageKey>\r\n" + 
                   	"            <RequestMessageInfo>\r\n" + 
                   	"                <BankId>BM3</BankId>\r\n" + 
                   	"                <MessageDateTime>"+LocalDateTime.now()+"</MessageDateTime>\r\n" + 
                   	"            </RequestMessageInfo>\r\n" + 
                   	"        </RequestHeader>\r\n" + 
                   	"    </Header>\r\n" + 
                   	"    <Body>\r\n" + 
                   	"        <executeFinacleScriptRequest>\r\n" + 
                   	"            <ExecuteFinacleScriptInputVO>\r\n" + 
                   	"                <requestId>FI_CMN_SchmCode_Modify.scr</requestId>\r\n" + 
                   	"            </ExecuteFinacleScriptInputVO>\r\n" + 
                   	"            <executeFinacleScript_CustomData>\r\n" + 
                   	"                <Account_Number>"+inputMap.get("Account_Id")+"</Account_Number>\r\n" + 
                   	"                <Channel_Id>CLOS Scheme Change</Channel_Id>\r\n" + 
                   	"                <Dest_SchmCode>"+proposedSchemeCodeDetails.getProposedSchemeCode()+"</Dest_SchmCode>\r\n" + 
                   	"                <Dest_glCode>"+proposedSchemeCodeDetails.getProposedGLCode()+"</Dest_glCode>\r\n" + 
                   	"            </executeFinacleScript_CustomData>\r\n" + 
                   	"        </executeFinacleScriptRequest>\r\n" + 
                   	"    </Body>\r\n" + 
                   	"				</FIXML>]]>\r\n" + 
                   	"			</arg_0_0>\r\n" + 
                   	"		</web:executeService>\r\n" + 
                   	"	</soapenv:Body>\r\n" + 
                   	"</soapenv:Envelope>";
        }
}