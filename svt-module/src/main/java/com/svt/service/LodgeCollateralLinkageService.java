package com.svt.service;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import javax.xml.soap.SOAPException;
import org.apache.commons.lang3.StringEscapeUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.svt.crypto.HybridEncrDecr;
import com.svt.dao.CommonDaoForInqDlnkWtdrwl;
import com.svt.dao.FetchStatus;
import com.svt.dao.lodgeCollateralDaoImpl;
import com.svt.model.commonModel.InnerPojo;
import com.svt.model.commonModel.MainPojo;
import com.svt.model.commonModel.serviceDetails.ServiceDetails;
import com.svt.utils.common.Constants;
import com.svt.utils.common.OperationUtillity;
import com.svt.utils.common.commonUtility;
import com.svt.utils.common.updateServiceDetails;
import com.svt.utils.common.xmlToMap;

@Service
public class LodgeCollateralLinkageService {
	
	private static final Logger logger = LoggerFactory.getLogger(LodgeCollateralLinkageService.class);
	
	@Autowired
	lodgeCollateralDaoImpl daoImpl;

	@Autowired
	CommonDaoForInqDlnkWtdrwl commonDaoForInqDlnkWtdrwl;

	@Autowired
	FetchStatus fetchStatus;

	@Autowired
	updateServiceDetails updtServiceDetails;
	
	@Autowired
	HybridEncrDecr hybrd;
	
	public Object executeLodgeCollateralLinkageService(String pinstid, String securityName, String subTypeSecurity,
			String typeOfSvt, String product, String processName,Map<String,String> linksmap ) throws Exception {

		List<Object> lodgeCollateralResult = new ArrayList<>();
		if (subTypeSecurity.equals("ALL")) {
			ArrayList<MainPojo> subTypeSecurityList = commonDaoForInqDlnkWtdrwl.fetchCommonData(pinstid, processName);

			logger.info("LodgeCollateralLinkageService.executeLodgeCollateralService(ALL).subTypeSecurityList = "
					+ subTypeSecurityList);

			for (MainPojo MainPojo : subTypeSecurityList) {
				for (InnerPojo svtSecDtls : MainPojo.getInnerPojo()) {
					try {

						String requestUuid = commonUtility.createRequestUUID();
						String dateAndTime = commonUtility.dateFormat();

						MainPojo.setRequestId(requestUuid);
						MainPojo.setDateAndTime(dateAndTime);
						MainPojo.setSubTypeSecurity(svtSecDtls.getSubTypeSecurity());
						MainPojo.setTypeOfSecurity(svtSecDtls.getTypeOfSecurity());
						MainPojo.setProduct(svtSecDtls.getProduct());
						MainPojo.setLimitPrefix(svtSecDtls.getLimitPrefix());
						MainPojo.setLimitSuffix(svtSecDtls.getLimitSuffix());
						MainPojo.setColtrlLinkage("Yes");
						MainPojo.setPolicy_No(svtSecDtls.getPolicyNumber());
						MainPojo.setPolicy_Amt(svtSecDtls.getPolicyAmount());

						MainPojo.setCollateralCode(daoImpl.getCollateralCode(MainPojo.getTypeOfSecurity()));

						lodgeCollateralResult.add(LodgeSubTypeSecCollateralLinkage(pinstid, MainPojo,svtSecDtls, processName,linksmap));
					} catch (Exception e) {
						logger.info(OperationUtillity.traceException(pinstid, e));
					}
				}
			}
		} else {
			MainPojo lodgeCollateralSec = commonDaoForInqDlnkWtdrwl.fetchIndividualProductDtls(pinstid, securityName,
					subTypeSecurity, typeOfSvt, product, processName);

			logger.info("LodgeCollateralLinkageService.executeLodgeCollateralService(Else).subTypeSecurityList = "
					+ lodgeCollateralSec.toString());

			for (InnerPojo svtSecDtls : lodgeCollateralSec.getInnerPojo()) {
				try {
					if (daoImpl.checkServiceStatus(pinstid, svtSecDtls, lodgeCollateralSec)) {

						String requestUuid = commonUtility.createRequestUUID();
						String dateAndTime = commonUtility.dateFormat();

						lodgeCollateralSec.setRequestId(requestUuid);
						lodgeCollateralSec.setDateAndTime(dateAndTime);

						lodgeCollateralSec.setSubTypeSecurity(svtSecDtls.getSubTypeSecurity());
						lodgeCollateralSec.setTypeOfSecurity(svtSecDtls.getTypeOfSecurity());
						lodgeCollateralSec.setProduct(svtSecDtls.getProduct());
						lodgeCollateralSec
								.setCollateralCode(daoImpl.getCollateralCode(lodgeCollateralSec.getTypeOfSecurity()));
						lodgeCollateralSec.setTypeOfCharge(svtSecDtls.getTypeOfCharge());
						lodgeCollateralSec.setPolicy_No(svtSecDtls.getPolicyNumber());
						lodgeCollateralSec.setLimitPrefix(svtSecDtls.getLimitPrefix());
						lodgeCollateralSec.setLimitSuffix(svtSecDtls.getLimitSuffix());
						commonDaoForInqDlnkWtdrwl.getSecurityOtherDetails(pinstid, lodgeCollateralSec);
						lodgeCollateralResult.add(LodgeSubTypeSecCollateralLinkage(pinstid, lodgeCollateralSec,svtSecDtls, processName,linksmap));
					}
				} catch (Exception e) {
					logger.info(OperationUtillity.traceException(pinstid, e));
				}
			}
//			}
		}
		logger.info("\nLodgeCollateralLinkageService.executeLodgeCollateralService() lodgeCollateralResult ->"
				+ lodgeCollateralResult);

		return lodgeCollateralResult;
	}
	
	public Map<String, String> LodgeSubTypeSecCollateralLinkage(String pinstid, MainPojo mp,InnerPojo ip,
			String processName,Map<String,String> linksmap) throws IOException, SOAPException {

		logger.info("LodgeCollateralLinkageService.LodgeSubTypeSecCollateralLinkage() pinstId : " + pinstid + ",  lodgeCollateralRequestPj : " + mp);
		String soapRequestPacket = "",EncryptedPacket ="",lodgeCollLinkageResponse="",responePacket="";
		Map<String, String> lodgeCollateralLinkageResponseMap = new HashMap<>();
		try {

			String rqstType = "LODGE COLLATERAL LINKAGE : "
					+ OperationUtillity.NullReplace(mp.getSecurityName()) + " : " + ""
					+ OperationUtillity.NullReplace(mp.getSubTypeSecurity()) + " : "
					+ OperationUtillity.NullReplace(mp.getTypeOfSecurity()) + " : "
					+ OperationUtillity.NullReplace(mp.getProduct());
			
			String rqstTypeLC = "LODGE COLLATERAL : "
					+ OperationUtillity.NullReplace(mp.getSecurityName()) + " : " + ""
					+ OperationUtillity.NullReplace(mp.getSubTypeSecurity()) + " : "
					+ OperationUtillity.NullReplace(mp.getTypeOfSecurity()) + " : "
					+ OperationUtillity.NullReplace(mp.getProduct()) ;
			
			logger.info("before switch : " + pinstid + ",  lodgeCollateralRequestPj : "+mp.getSubTypeSecurity());

			switch (mp.getSubTypeSecurity()) {

			case "LIFE_INSURANCE": // LI
				 rqstType = "LODGE COLLATERAL LINKAGE : "
						+ OperationUtillity.NullReplace(mp.getSecurityName()) + " : " + ""
						+ OperationUtillity.NullReplace(mp.getSubTypeSecurity()) + " : "
						+ OperationUtillity.NullReplace(mp.getTypeOfSecurity()) + " : "
						+ OperationUtillity.NullReplace(mp.getProduct()) + " : "
						+ OperationUtillity.NullReplace(mp.getPolicy_No());
				 
				 rqstTypeLC = "LODGE COLLATERAL : "
							+ OperationUtillity.NullReplace(mp.getSecurityName()) + " : " + ""
							+ OperationUtillity.NullReplace(mp.getSubTypeSecurity()) + " : "
							+ OperationUtillity.NullReplace(mp.getTypeOfSecurity()) + " : "
							+ OperationUtillity.NullReplace(mp.getProduct()) + " : "
							+ OperationUtillity.NullReplace(mp.getPolicy_No());
				 
			case "Mutual_funds_Units": //  MFU
				 rqstType = "LODGE COLLATERAL LINKAGE : "
						+ OperationUtillity.NullReplace(mp.getSecurityName()) + " : " + ""
						+ OperationUtillity.NullReplace(mp.getSubTypeSecurity()) + " : "
						+ OperationUtillity.NullReplace(mp.getTypeOfSecurity()) + " : "
						+ OperationUtillity.NullReplace(mp.getProduct()) + " : "
						+ OperationUtillity.NullReplace(mp.getPolicy_No());
				 
			    rqstTypeLC = "LODGE COLLATERAL : "
							+ OperationUtillity.NullReplace(mp.getSecurityName()) + " : " + ""
							+ OperationUtillity.NullReplace(mp.getSubTypeSecurity()) + " : "
							+ OperationUtillity.NullReplace(mp.getTypeOfSecurity()) + " : "
							+ OperationUtillity.NullReplace(mp.getProduct()) + " : "
							+ OperationUtillity.NullReplace(mp.getPolicy_No());
			    
			case "DEPOSITS": //  MFU
				 rqstType = "LODGE COLLATERAL LINKAGE : "
						+ OperationUtillity.NullReplace(mp.getSecurityName()) + " : " + ""
						+ OperationUtillity.NullReplace(mp.getSubTypeSecurity()) + " : "
						+ OperationUtillity.NullReplace(mp.getTypeOfSecurity()) + " : "
						+ OperationUtillity.NullReplace(mp.getProduct()) + " : "
						+ OperationUtillity.NullReplace(mp.getPolicy_No());
				 
			    rqstTypeLC = "LODGE COLLATERAL : "
							+ OperationUtillity.NullReplace(mp.getSecurityName()) + " : " + ""
							+ OperationUtillity.NullReplace(mp.getSubTypeSecurity()) + " : "
							+ OperationUtillity.NullReplace(mp.getTypeOfSecurity()) + " : "
							+ OperationUtillity.NullReplace(mp.getProduct()) + " : "
							+ OperationUtillity.NullReplace(mp.getPolicy_No());
				
				 break;
			default:
				break;
			}
			
			mp.setRequestType(rqstType);
			logger.info("before switch : " + pinstid + ",  lodgeCollateralRequestPj : "+mp.getRequestType());
				
			String coll_ID = commonDaoForInqDlnkWtdrwl.getLodgeColl_ID(pinstid,rqstTypeLC,processName);
			mp.setLodgeColllateralID(coll_ID);
			Boolean executeStatus = fetchStatus.getStatusForService(pinstid, mp.getRequestType(),processName);
			logger.info("LodgeCollateralLinkageService.LodgeSubTypeSecCollateralLinkage()   executeStatus: " + executeStatus );

			if (executeStatus) {
				try {
				logger.info("LodgeCollateralLinkageService.LodgeSubTypeSecCollateralLinkage() inside  executeStatus: " + executeStatus );
			    soapRequestPacket = createLodgeCollLinkageRequestPacket(pinstid,mp,ip);
			    logger.info("LodgeCollateralLinkageService.LodgeSubTypeSecCollateralLinkage() soapRequestPacket: " + soapRequestPacket );
			  
				 EncryptedPacket = HybridEncrDecr.getEncryptedRequestPacket(soapRequestPacket);
				logger.info("\n[LodgeCollateralLinkageService.getEncryptedRequestPacket()].[EncryptedPacket] === "+EncryptedPacket);
			    lodgeCollLinkageResponse = commonUtility.getResponseFromMW(EncryptedPacket,linksmap.get("FI_MW_APEEGEE"),linksmap.get("LSM_SVT_APIKEY"));
				logger.info("\n[LodgeCollateralLinkageService.lodgeCollLinkageResponse()].[Response] === "+ lodgeCollLinkageResponse);
				 responePacket = HybridEncrDecr.getDecryptedResponsePacket(lodgeCollLinkageResponse);
				logger.info("\n[LodgeCollateralLinkageService.getDecryptedResponsePacket()].[responePacket] === "+ responePacket);

				
			    	lodgeCollateralLinkageResponseMap.put("requestType", mp.getRequestType());
			    	lodgeCollateralLinkageResponseMap.put("requestPacket", soapRequestPacket);
			    	lodgeCollateralLinkageResponseMap.put("responsePacket", lodgeCollLinkageResponse);
					String Status = "";
					
					ObjectMapper mapper = new ObjectMapper();
					JsonNode root = mapper.readTree(responePacket);

					Status = root.path("FIXML").path("Header").path("ResponseHeader")
						    .path("HostTransaction").path("Status").asText();
				    logger.info("LodgeCollateralLinkageService.LodgeSubTypeSecCollateralLinkage() Status::: " + Status );

					String message = root.path("SOAPMessage").path("Envelope").path("Body").path("executeServiceResponse")
						    .path("executeServiceReturn").path("FIXML").path("Body").path("executeFinacleScriptResponse")
						    .path("executeFinacleScript_CustomData").path("message").asText();
					
					lodgeCollateralLinkageResponseMap
							.putAll(convertLodgeCollateralResToPojo(pinstid, lodgeCollLinkageResponse, Status,root));
					
					lodgeCollateralLinkageResponseMap.put(mp.getRequestType(), Status);

					Boolean retriger = false;
					if (!"SUCCESS".equalsIgnoreCase(Status)) {
						retriger = true;
					}
					
					ServiceDetails sdUpdate = new ServiceDetails(pinstid, mp.getRequestType(),
							"LODGE COLLATERAL LINKAGE", mp.getRequestType(), Status, soapRequestPacket,
							responePacket, lodgeCollateralLinkageResponseMap.get("ErrorDesc"), retriger);

					updtServiceDetails.updateInitialStatusInFiExecutionTable(sdUpdate);

					if (processName.equalsIgnoreCase("Limit_Setup")) {
						OperationUtillity.API_RequestResponse_Insert(soapRequestPacket, responePacket,
								mp.getRequestType(), pinstid, lodgeCollateralLinkageResponseMap, 
								mp.getRequestId(),EncryptedPacket,lodgeCollLinkageResponse);
					} else if (processName.equalsIgnoreCase("Monitoring")) {
						OperationUtillity.insertFiReqResMonitoring(soapRequestPacket, responePacket,
								mp.getRequestType(), pinstid, lodgeCollateralLinkageResponseMap, 
								mp.getRequestId(),EncryptedPacket,lodgeCollLinkageResponse);
					}
				} catch (Exception e) {
					logger.info("\nLodgeCollateralLinkageService.LodgeSubTypeSecCollateralLinkage().Exception -->"
							+ OperationUtillity.traceException(pinstid, e));
				}

			}
			
			
					} catch (Exception e) {
			logger.info("\nException.LodgeCollateralLinkageService.LodgeSubTypeSecCollateralLinkage().pinstid " + pinstid + " ::\n "
					+ OperationUtillity.traceException(pinstid, e));
			ServiceDetails sdUpdateex = new ServiceDetails(pinstid, mp.getRequestType(),
					"LODGE COLLATERAL LINKAGE", mp.getRequestType(), "FAILURE", soapRequestPacket,
					"", e.getMessage(), true);
			updtServiceDetails.updateInitialStatusInFiExecutionTable(sdUpdateex);
		}
		logger.info("\nLodgeCollateralLinkageService.LodgeSubTypeSecCollateralLinkage().lodgeCollateralResponsePojoList check-->"
				+ mp);
		return lodgeCollateralLinkageResponseMap;
	}

	
	public String createLodgeCollLinkageRequestPacket(String pinstId,MainPojo mp,InnerPojo ip) throws JsonProcessingException {
		String rqstPacket = "";
	    ObjectMapper mapper = new ObjectMapper();
	    ObjectNode root = mapper.createObjectNode();
		try {

			logger.info("Entering into svtLinkageService.createSOAPRequest : : " + pinstId+"  and MainPojo{} -->"+mp);
			
			//AMIT_B commented
//			rqstPacket  = 		"<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:web=\"http://webservice.fiusb.ci.infosys.com\"><soapenv:Header/><soapenv:Body><web:executeService><arg_0_0><![CDATA[<?xml version=\"1.0\" encoding=\"UTF-8\"?>" + 
//				"<FIXML xmlns=\"http://www.finacle.com/fixml\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xsi:schemaLocation=\"http://www.finacle.com/fixml ColtrlLinkAdd.xsd\">" + 
//				"   <Header>" + 
//				"      <RequestHeader>" + 
//				"         <MessageKey>" + 
//				"            <RequestUUID>"+commonUtility.createRequestUUID()+"</RequestUUID>" + 
//				"            <ServiceRequestId>ColtrlLinkAdd</ServiceRequestId>" + 
//				"            <ServiceRequestVersion>10.2</ServiceRequestVersion>" + 
//				"            <ChannelId>CLS</ChannelId>" + 
//				"            <LanguageId />" + 
//				"         </MessageKey>" + 
//				"         <RequestMessageInfo>" + 
//				"            <BankId>BM3</BankId>" + 
//				"            <TimeZone />" + 
//				"            <EntityId />" + 
//				"            <EntityType />" + 
//				"            <ArmCorrelationId />" + 
//				"            <MessageDateTime>"+LocalDateTime.now()+"</MessageDateTime>" + 
//				"         </RequestMessageInfo>" + 
//				"         <Security>" + 
//				"            <Token>" + 
//				"               <PasswordToken>" + 
//				"                  <UserId />" + 
//				"                  <Password />" + 
//				"               </PasswordToken>" + 
//				"            </Token>" + 
//				"            <FICertToken />" + 
//				"            <RealUserLoginSessionId />" + 
//				"            <RealUser />" + 
//				"            <RealUserPwd />" + 
//				"            <SSOTransferToken />" + 
//				"         </Security>" + 
//				"      </RequestHeader>" + 
//				"   </Header>" + 
//				"   <Body>" + 
//				"      <ColtrlLinkAddRequest>" + 
//				"         <ColtrlLinkAddRq>" + 
//				"            <ColtrlLinkageType>N</ColtrlLinkageType>	" + 
//				"            <LimitNodeId>" + 
//				"               <LimitPrefix>"+mp.getLimitPrefix()+"</LimitPrefix>" + 
//				"               <LimitSuffix>"+mp.getLimitSuffix()+"</LimitSuffix>" + 
//				"            </LimitNodeId>" + 
//				"            <ColtrlId>"+mp.getLodgeColllateralID()+"</ColtrlId>" + 
//				"            <ApportionedAmt>" + 
//				"               <amountValue>"+commonUtility.millionString(ip.getSecurityValueMn())+"</amountValue>" + 
//				"               <currencyCode>INR</currencyCode>" + 
//				"            </ApportionedAmt>" + 
//				"            <ColtrlNatureInd>C</ColtrlNatureInd>	" + 
//				"            <MarginPcnt>" + 
//				"			<value></value>" + 
//				"		</MarginPcnt>" + 
//				"		<LoanToValuePcnt>" + 
//				"			<value></value>" + 
//				"		</LoanToValuePcnt>" + 
//				"         </ColtrlLinkAddRq>" + 
//				"      </ColtrlLinkAddRequest>" + 
//				"   </Body>" + 
//				"</FIXML>" + 
//				"]]></arg_0_0></web:executeService></soapenv:Body></soapenv:Envelope>";
			
//			rqstPacket  = "{" + 
//					"    \"XML\": {" + 
//					"        \"ProcCode\": \"FI0312\"," + 
//					"        \"MessageType\": 1200," + 
//					"        \"FIXML\": {" + 
//					"            \"schemaLocation\": \"http://www.finacle.com/fixml ColtrlLinkAdd.xsd\"," + 
//					"            \"Header\": {" + 
//					"                \"RequestHeader\": {" + 
//					"                    \"MessageKey\": {" + 
//					"                        \"RequestUUID\": \""+commonUtility.createRequestUUID()+"\"," + 
//					"                        \"ServiceRequestId\": \"ColtrlLinkAdd\"," + 
//					"                        \"ServiceRequestVersion\": 10.2," + 
//					"                        \"ChannelId\": \"CLS\"," + 
//					"                        \"LanguageId\": {}" + 
//					"                    }," + 
//					"                    \"RequestMessageInfo\": {" + 
//					"                        \"BankId\": \"BM3\"," + 
//					"                        \"TimeZone\": {}," + 
//					"                        \"EntityId\": {}," + 
//					"                        \"EntityType\": {}," + 
//					"                        \"ArmCorrelationId\": {}," + 
//					"                        \"MessageDateTime\": \""+LocalDateTime.now()+"\"" + 
//					"                    }," + 
//					"                    \"Security\": {" + 
//					"                        \"Token\": {" + 
//					"                            \"PasswordToken\": {" + 
//					"                                \"UserId\": {}," + 
//					"                                \"Password\": {}" + 
//					"                            }" + 
//					"                        }," + 
//					"                        \"FICertToken\": {}," + 
//					"                        \"RealUserLoginSessionId\": {}," + 
//					"                        \"RealUser\": {}," + 
//					"                        \"RealUserPwd\": {}," + 
//					"                        \"SSOTransferToken\": {}" + 
//					"                    }" + 
//					"                }" + 
//					"            }," + 
//					"            \"Body\": {" + 
//					"                \"ColtrlLinkAddRequest\": {" + 
//					"                    \"ColtrlLinkAddRq\": {" + 
//					"                        \"ColtrlLinkageType\": \"N\"," + 
//					"                        \"LimitNodeId\": {" + 
//					"                            \"LimitPrefix\": \""+mp.getLimitPrefix()+"\"," + 
//					"                            \"LimitSuffix\": \""+mp.getLimitSuffix()+"\"" + 
//					"                        }," + 
//					"                        \"ColtrlId\": \""+mp.getLodgeColllateralID()+"\"," + 
//					"                        \"ApportionedAmt\": {" + 
//					"                            \"amountValue\": "+commonUtility.millionString(ip.getSecurityValueMn())+"," + 
//					"                            \"currencyCode\": \"INR\"" + 
//					"                        }," + 
//					"                        \"ColtrlNatureInd\": \"C\"," + 
//					"                        \"MarginPcnt\": {" + 
//					"                            \"value\": {}" + 
//					"                        }," + 
//					"                        \"LoanToValuePcnt\": {" + 
//					"                            \"value\": {}" + 
//					"                        }" + 
//					"                    }" + 
//					"                }" + 
//					"            }" + 
//					"        }" + 
//					"    }" + 
//					"}";
			
			ObjectNode xmlNode = root.putObject("XML");

			xmlNode.put("ProcCode", "FI0312");
			xmlNode.put("MessageType", 1200);

			// FIXML
			ObjectNode fixml = xmlNode.putObject("FIXML");
			fixml.put("schemaLocation", "http://www.finacle.com/fixml ColtrlLinkAdd.xsd");

			// Header
			ObjectNode header = fixml.putObject("Header");
			ObjectNode requestHeader = header.putObject("RequestHeader");

			// MessageKey
			ObjectNode messageKey = requestHeader.putObject("MessageKey");
			messageKey.put("RequestUUID", commonUtility.createRequestUUID());
			messageKey.put("ServiceRequestId", "ColtrlLinkAdd");
			messageKey.put("ServiceRequestVersion", 10.2);
			messageKey.put("ChannelId", "CLS");
			messageKey.set("LanguageId", mapper.createObjectNode());

			// RequestMessageInfo
			ObjectNode messageInfo = requestHeader.putObject("RequestMessageInfo");
			messageInfo.put("BankId", "BM3");
			messageInfo.set("TimeZone", mapper.createObjectNode());
			messageInfo.set("EntityId", mapper.createObjectNode());
			messageInfo.set("EntityType", mapper.createObjectNode());
			messageInfo.set("ArmCorrelationId", mapper.createObjectNode());
			messageInfo.put("MessageDateTime", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));

			// Security
			ObjectNode security = requestHeader.putObject("Security");
			ObjectNode token = security.putObject("Token");
			ObjectNode passwordToken = token.putObject("PasswordToken");
			passwordToken.set("UserId", mapper.createObjectNode());
			passwordToken.set("Password", mapper.createObjectNode());

			security.set("FICertToken", mapper.createObjectNode());
			security.set("RealUserLoginSessionId", mapper.createObjectNode());
			security.set("RealUser", mapper.createObjectNode());
			security.set("RealUserPwd", mapper.createObjectNode());
			security.set("SSOTransferToken", mapper.createObjectNode());

			// Body
			ObjectNode body = fixml.putObject("Body");
			ObjectNode coltrlLinkAddRequest = body.putObject("ColtrlLinkAddRequest");
			ObjectNode coltrlLinkAddRq = coltrlLinkAddRequest.putObject("ColtrlLinkAddRq");

			coltrlLinkAddRq.put("ColtrlLinkageType", "N");

			// LimitNodeId
			ObjectNode limitNodeId = coltrlLinkAddRq.putObject("LimitNodeId");
			limitNodeId.put("LimitPrefix", mp.getLimitPrefix());
			limitNodeId.put("LimitSuffix", mp.getLimitSuffix());

			coltrlLinkAddRq.put("ColtrlId", mp.getLodgeColllateralID());

			// ApportionedAmt
			ObjectNode apportionedAmt = coltrlLinkAddRq.putObject("ApportionedAmt");
			apportionedAmt.put("amountValue", commonUtility.millionString(ip.getSecurityValueMn()));
			apportionedAmt.put("currencyCode", "INR");

			coltrlLinkAddRq.put("ColtrlNatureInd", "C");

			// MarginPcnt
			ObjectNode marginPcnt = coltrlLinkAddRq.putObject("MarginPcnt");
			marginPcnt.set("value", mapper.createObjectNode());

			// LoanToValuePcnt
			ObjectNode loanToValuePcnt = coltrlLinkAddRq.putObject("LoanToValuePcnt");
			loanToValuePcnt.set("value", mapper.createObjectNode());
			
//			InputStream is = new ByteArrayInputStream(rqstPacket.getBytes());
//			SOAPMessage requestSoap = MessageFactory.newInstance().createMessage(null, is);
//			requestSoap.saveChanges();
			
		} catch(Exception e) {
			logger.info("\nlodgeCollateralLinkageService.createLodgeCollLinkageRequestPacket()",OperationUtillity.traceException(pinstId, e));
		}
	    return mapper.writeValueAsString(root);
	}
	
	public Map<String, String> convertLodgeCollateralResToPojo(String pinstId, String lodgeCollateralResponsePacket,
			String Status,JsonNode root) throws JsonProcessingException, SQLException {
		Map<String, String> lodgeCollateralRspnsPckt = new WeakHashMap<>();
		String message = "",errorDesc = "";
		int counter =0;
		try {
			if (!(Status.equalsIgnoreCase("Success"))) {
				JsonNode errorArray = null;
				if(lodgeCollateralResponsePacket.contains("FISystemException")) {
				     errorArray = root.path("FIXML").path("Body").path("Error").path("FISystemException").path("ErrorDetail");
				} else {
					 errorArray = root.path("FIXML").path("Body").path("Error").path("FIBusinessException").path("ErrorDetail");
				}
				
				if (errorArray.isArray()) {
		            for (JsonNode error : errorArray) {
		            	++counter ;
		                 errorDesc =   errorDesc + " " + counter + error.path("ErrorDesc").asText();
		                 lodgeCollateralRspnsPckt.put("ErrorDesc", errorDesc);
		            }
	                 logger.info("lodgeCollateralLinkageService.convertwithDrawalResToPojo() inside if "+errorDesc);
		        } else {
		        	if(lodgeCollateralResponsePacket.contains("FISystemException")) {
			        	message = root.path("FIXML").path("Body").path("Error")
							    .path("FISystemException").path("ErrorDetail").path("ErrorDesc").asText();
						} else {
				        	message = root.path("FIXML").path("Body").path("Error")
								    .path("FIBusinessException").path("ErrorDetail").path("ErrorDesc").asText();
						}
				lodgeCollateralRspnsPckt.put("ErrorDesc", message);
		        }
			} else {
				lodgeCollateralRspnsPckt.put("ErrorDesc", Status);
			}
			logger.info("LodgeCollateralLinkageService.LodgeSubTypeSecCollateralLinkage() message::: " + message);
		} catch (Exception e) {
			logger.info("\nlodgeCollateralService.convertLodgeCollateralResToPojo()", OperationUtillity.traceException(pinstId, e));
		}
		return lodgeCollateralRspnsPckt; // lodgeCollateralResponsePojo
	}

}


