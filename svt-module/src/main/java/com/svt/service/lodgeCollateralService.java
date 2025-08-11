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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.svt.dao.CommonDaoForInqDlnkWtdrwl;
import com.svt.dao.FetchStatus;
import com.svt.dao.SvtMonitoringDao;
import com.svt.dao.lodgeCollateralDaoImpl;
import com.svt.model.commonModel.InnerPojo;
import com.svt.model.commonModel.MainPojo;
import com.svt.model.commonModel.serviceDetails.ServiceDetails;
import com.svt.utils.common.Constants;
import com.svt.utils.common.OperationUtillity;
import com.svt.utils.common.commonUtility;
import com.svt.utils.common.updateServiceDetails;
import com.svt.crypto.HybridEncrDecr;
import com.fasterxml.jackson.databind.node.ArrayNode;

@Service
public class lodgeCollateralService {

	private static final Logger logger = LoggerFactory.getLogger(lodgeCollateralService.class);

	@Autowired
	lodgeCollateralDaoImpl daoImpl;

	@Autowired
	CommonDaoForInqDlnkWtdrwl commonDaoForInqDlnkWtdrwl;

	@Autowired
	FetchStatus fetchStatus;

	@Autowired
	updateServiceDetails updtServiceDetails;

	@Autowired
	LodgeCollateralLinkageService lodgeCollaterallinkageSrvc;

	@Autowired
	SvtMonitoringDao svtMonDao;
	
	@Autowired
	commonUtility common;
	
	@Autowired
	HybridEncrDecr hybrd;

	public Object executeLodgeCollateralService(String pinstid, String securityName, String subTypeSecurity,
			String typeOfSvt, String product, String processName, String limitType,Map<String,String> linksmap) throws Exception {

		logger.info("lodgeCollateralService.executeLodgeCollateralService().pinstId : " + pinstid + " securityName "
				+ securityName);

		List<Object> lodgeCollateralResult = new ArrayList<>();
		if (subTypeSecurity.equals("ALL")) {
			ArrayList<MainPojo> subTypeSecurityList = commonDaoForInqDlnkWtdrwl.fetchCommonData(pinstid, processName);

			for (MainPojo MainPojo : subTypeSecurityList) {

				// security created to be check for production
//				if (OperationUtillity.NullReplace(lodgeCollateralSec.getSecurity_Created()).equalsIgnoreCase("Yes")) {
		  if("Yes".equalsIgnoreCase(MainPojo.getSecurity_Created()) && "Activity completed".equalsIgnoreCase(MainPojo.getReasonForClosure())) {
			//	if("Activity completed".equalsIgnoreCase(MainPojo.getReasonForClosure())) {
				for (InnerPojo svtSecDtls : MainPojo.getInnerPojo()) {
					try {
						Map<String, String> resultMap = new HashMap<>();
						String requestUuid = commonUtility.createRequestUUID();
						String dateAndTime = commonUtility.dateFormat();

						MainPojo.setRequestId(requestUuid);
						MainPojo.setDateAndTime(dateAndTime);
						MainPojo.setSubTypeSecurity(svtSecDtls.getSubTypeSecurity());
						MainPojo.setTypeOfSecurity(svtSecDtls.getTypeOfSecurity());
						MainPojo.setProduct(svtSecDtls.getProduct());
						MainPojo.setLimitPrefix(svtSecDtls.getLimitPrefix());
						MainPojo.setLimitSuffix(svtSecDtls.getLimitSuffix());
						MainPojo.setPolicy_No(svtSecDtls.getPolicyNumber());
						MainPojo.setPolicy_Amt(svtSecDtls.getPolicyAmount());
						MainPojo.setColtrlLinkage("Yes");
						MainPojo.setValSubTypeSecInMn(svtSecDtls.getValSubTypeSecMn());
						MainPojo.setSecurityValueInMn(svtSecDtls.getSecurityValueMn());
						MainPojo.setNameofHoldingStock(svtSecDtls.getNameofHoldingStock());
						MainPojo.setUnitValue(svtSecDtls.getUnitValue());
						MainPojo.setNoOfUnits(svtSecDtls.getNoOfUnits());
						MainPojo.setCollateralCode(daoImpl.getCollateralCode(MainPojo.getTypeOfSecurity()));
						MainPojo.setTypeOfCharge(svtSecDtls.getTypeOfCharge());
						commonDaoForInqDlnkWtdrwl.getSecurityOtherDetails(pinstid, MainPojo);

						String rqstType = OperationUtillity.NullReplace(MainPojo.getSecurityName()) + " : "
								+ OperationUtillity.NullReplace(MainPojo.getSubTypeSecurity()) + " : "
								+ OperationUtillity.NullReplace(MainPojo.getTypeOfSecurity()) + " : "
								+ OperationUtillity.NullReplace(MainPojo.getProduct());

						logger.info(
								"\n[100]lodgeCollateralService.executeLodgeCollateralService(ALL).pinstid(" + pinstid
										+ ").rqstType(" + rqstType + ").mainPojo[InnerPojo] = " + MainPojo.toString());

						resultMap.putAll(LodgeSubTypeSecCollateral(pinstid, MainPojo, processName, limitType,linksmap));
						lodgeCollateralResult.add(resultMap);
						if (OperationUtillity.NullReplace(resultMap.get("LODGE COLLATERAL : " + rqstType))
								.equals("SUCCESS")
								|| OperationUtillity
										.NullReplace(resultMap.get("LODGE COLLATERAL : " + rqstType + " : "
												+ OperationUtillity.NullReplace(MainPojo.getPolicy_No())))
										.equals("SUCCESS")) {
							resultMap.putAll(lodgeCollaterallinkageSrvc.LodgeSubTypeSecCollateralLinkage(pinstid,
									MainPojo, svtSecDtls, processName,linksmap));

							logger.info("CommonService.executeServices().pinstid(" + pinstid
									+ ").lodgeCollaterallinkageSrvc = " + resultMap.toString());
						} else {
							resultMap.put("LODGE COLLATERAL : " + rqstType + " : "
									+ OperationUtillity.NullReplace(MainPojo.getPolicy_No()), "Not Executed");
						}

					} catch (Exception e) {
						logger.info(OperationUtillity.traceException(pinstid, e));
					}
				}
		      }
			}
		} else {
			MainPojo lodgeCollateralSec = commonDaoForInqDlnkWtdrwl.fetchIndividualProductDtls(pinstid, securityName,
					subTypeSecurity, typeOfSvt, product, processName);

			logger.info("lodgeCollateralService.executeLodgeCollateralService().pinstId : [" + pinstid
					+ "] securityName [" + securityName + "] subTypeSecurity [" + subTypeSecurity + "]");

			// security created to be check for production
//			if (OperationUtillity.NullReplace(lodgeCollateralSec.getSecurity_Created()).equalsIgnoreCase("Yes")) {
		    if("Yes".equalsIgnoreCase(lodgeCollateralSec.getSecurity_Created()) && "Activity completed".equalsIgnoreCase(lodgeCollateralSec.getReasonForClosure())) {
		//	if("Activity completed".equalsIgnoreCase(lodgeCollateralSec.getReasonForClosure())) {
			for (InnerPojo svtSecDtls : lodgeCollateralSec.getInnerPojo()) {
				try {
					Map<String, String> resultMap = new HashMap<String, String>();
					if (daoImpl.checkServiceStatus(pinstid, svtSecDtls, lodgeCollateralSec)) {

						String requestUuid = commonUtility.createRequestUUID();
						String dateAndTime = commonUtility.dateFormat();

						lodgeCollateralSec.setRequestId(requestUuid);
						lodgeCollateralSec.setDateAndTime(dateAndTime);

						lodgeCollateralSec.setSubTypeSecurity(svtSecDtls.getSubTypeSecurity());
						lodgeCollateralSec.setTypeOfSecurity(svtSecDtls.getTypeOfSecurity());
						lodgeCollateralSec.setProduct(svtSecDtls.getProduct());
						lodgeCollateralSec.setPolicy_No(svtSecDtls.getPolicyNumber());
						lodgeCollateralSec.setPolicy_Amt(svtSecDtls.getPolicyAmount());
						lodgeCollateralSec.setTypeOfCharge(svtSecDtls.getTypeOfCharge());
						lodgeCollateralSec.setValSubTypeSecInMn(svtSecDtls.getValSubTypeSecMn());
						lodgeCollateralSec.setSecurityValueInMn(svtSecDtls.getSecurityValueMn());
						lodgeCollateralSec.setNameofHoldingStock(svtSecDtls.getNameofHoldingStock());
						lodgeCollateralSec.setUnitValue(svtSecDtls.getUnitValue());
						lodgeCollateralSec.setNoOfUnits(svtSecDtls.getNoOfUnits());
						commonDaoForInqDlnkWtdrwl.getSecurityOtherDetails(pinstid, lodgeCollateralSec);

						String rqstType = OperationUtillity.NullReplace(lodgeCollateralSec.getSecurityName()) + " : "
								+ OperationUtillity.NullReplace(lodgeCollateralSec.getSubTypeSecurity()) + " : "
								+ OperationUtillity.NullReplace(lodgeCollateralSec.getTypeOfSecurity()) + " : "
								+ OperationUtillity.NullReplace(lodgeCollateralSec.getProduct());

						logger.info("\n[400]lodgeCollateralService.executeLodgeCollateralService(else).pinstid("
								+ pinstid + ").rqstType(" + rqstType + ").mainPojo[InnerPojo] = "
								+ lodgeCollateralSec.toString());

						lodgeCollateralSec
								.setCollateralCode(daoImpl.getCollateralCode(lodgeCollateralSec.getTypeOfSecurity()));

						resultMap
								.putAll(LodgeSubTypeSecCollateral(pinstid, lodgeCollateralSec, processName, limitType,linksmap));
						lodgeCollateralResult.add(resultMap);

						if (OperationUtillity.NullReplace(resultMap.get("LODGE COLLATERAL : " + rqstType))
								.equals("SUCCESS")
								|| OperationUtillity
										.NullReplace(resultMap.get("LODGE COLLATERAL : " + rqstType + " : "
												+ OperationUtillity.NullReplace(lodgeCollateralSec.getPolicy_No())))
										.equals("SUCCESS")) {
							resultMap.putAll(lodgeCollaterallinkageSrvc.LodgeSubTypeSecCollateralLinkage(pinstid,
									lodgeCollateralSec, svtSecDtls, processName,linksmap));

							logger.info("CommonService.executeServices().pinstid(" + pinstid
									+ ").lodgeCollaterallinkageSrvc = " + resultMap.toString());
						} else {
							resultMap.put(
									"LODGE COLLATERAL : " + rqstType + " : "
											+ OperationUtillity.NullReplace(lodgeCollateralSec.getPolicy_No()),
									"Not Executed");

						}
					}
				} catch (Exception e) {
					logger.info(OperationUtillity.traceException(pinstid, e));
				}
			}
		}
		}
		logger.info("\nlodgeCollateralService.executeLodgeCollateralService() lodgeCollateralResult ->"
				+ lodgeCollateralResult);

		return lodgeCollateralResult;
	}

	public Map<String, String> LodgeSubTypeSecCollateral(String pinstid, MainPojo lodgeCollateralRequestPj,
			String processName, String limitType,Map<String,String> linksmap) throws IOException, SOAPException {

		logger.info("lodgeCollateralService.LodgeSubTypeSecCollateral() pinstId : " + pinstid + ",  LCRequestPj : "
				+ lodgeCollateralRequestPj);

		String soapRequestPacket = "";
		Boolean isExecute = true;
		String requestParam = "";
		Map<String, String> lodgeCollateralResponsePojoList = new HashMap<>();

		try {

			if (lodgeCollateralRequestPj.getSubTypeSecurity().equalsIgnoreCase("Other")
					|| lodgeCollateralRequestPj.getSubTypeSecurity().equalsIgnoreCase("Others")) {
				lodgeCollateralRequestPj.setSubTypeSecurity("Other");
			}

			String rqstType = "LODGE COLLATERAL : "
					+ OperationUtillity.NullReplace(lodgeCollateralRequestPj.getSecurityName()) + " : " + ""
					+ OperationUtillity.NullReplace(lodgeCollateralRequestPj.getSubTypeSecurity()) + " : "
					+ OperationUtillity.NullReplace(lodgeCollateralRequestPj.getTypeOfSecurity()) + " : "
					+ OperationUtillity.NullReplace(lodgeCollateralRequestPj.getProduct());

			lodgeCollateralRequestPj.setRequestType(rqstType);

			switch (lodgeCollateralRequestPj.getSubTypeSecurity()) {

			case "BOOK_DEBTS": // BD
				requestParam = "FI_LodgeCollateral_BD";     
				soapRequestPacket = createBookDebtRequestPacket(lodgeCollateralRequestPj, pinstid);
				break;
			case "STOCK": // inv
				requestParam = "FI_LodgeCollateral_Inv";
				soapRequestPacket = createInventoryStockRequestPacket(lodgeCollateralRequestPj, pinstid);
				logger.info("lodgeCollateralService.BeforeCleaningPacket.STOCK::::::" + soapRequestPacket);				
				break;
			case "MACHINERIES": // MAC
				requestParam = "FI_LodgeCollateral_Mac";
				soapRequestPacket = createMachineryRequestPacket(lodgeCollateralRequestPj, pinstid);
				logger.info("lodgeCollateralService.BeforeCleaningPacket.MACHINERIES::::::" + soapRequestPacket);				
				break;
			case "LIFE_INSURANCE": // LI
				requestParam = "FI_LodgeCollateral_LI";
				rqstType = "LODGE COLLATERAL : "
						+ OperationUtillity.NullReplace(lodgeCollateralRequestPj.getSecurityName()) + " : "
						+ OperationUtillity.NullReplace(lodgeCollateralRequestPj.getSubTypeSecurity()) + " : "
						+ OperationUtillity.NullReplace(lodgeCollateralRequestPj.getTypeOfSecurity()) + " : "
						+ OperationUtillity.NullReplace(lodgeCollateralRequestPj.getProduct()) + " : "
						+ OperationUtillity.NullReplace(lodgeCollateralRequestPj.getPolicy_No());

				lodgeCollateralRequestPj.setRequestType(rqstType);
				soapRequestPacket = createLICRequestPacket(lodgeCollateralRequestPj, pinstid);
				logger.info("lodgeCollateralService.BeforeCleaningPacket.LIFE_INSURANCE::::::" + soapRequestPacket);				
				break;
			case "Mutual_funds_Units": // MFU
				requestParam = "FI_LodgeCollateral_MFU";
				rqstType = "LODGE COLLATERAL : "
						+ OperationUtillity.NullReplace(lodgeCollateralRequestPj.getSecurityName()) + " : "
						+ OperationUtillity.NullReplace(lodgeCollateralRequestPj.getSubTypeSecurity()) + " : "
						+ OperationUtillity.NullReplace(lodgeCollateralRequestPj.getTypeOfSecurity()) + " : "
						+ OperationUtillity.NullReplace(lodgeCollateralRequestPj.getProduct()) + " : "
						+ OperationUtillity.NullReplace(lodgeCollateralRequestPj.getPolicy_No());

				lodgeCollateralRequestPj.setRequestType(rqstType);

				soapRequestPacket = createMutualFundsUnitRequestPacket(lodgeCollateralRequestPj, pinstid);
				logger.info("lodgeCollateralService.BeforeCleaningPacket.Mutual_funds_Units::::::" + soapRequestPacket);				
				break;
			case "Other": // Other/
				requestParam = "FI_LodgeCollateral_Oth";
				soapRequestPacket = createOthersRequestPacket(lodgeCollateralRequestPj, pinstid);
				logger.info("lodgeCollateralService.BeforeCleaningPacket.Other::::::" + soapRequestPacket);				
				break;
			case "Tradable_Securities": // TS
				requestParam = "FI_LodgeCollateral_TS";
				soapRequestPacket = createTSRequestPacket(pinstid, lodgeCollateralRequestPj);
				logger.info("lodgeCollateralService.BeforeCleaningPacket.Tradable_Securities::::::" + soapRequestPacket);				
				break;

			case "IMMOVABLE_PROPERTIES": // IMM
				requestParam = "FI_LodgeCollateral_Immov";
				soapRequestPacket = createIMMRequestPacket(pinstid, lodgeCollateralRequestPj);
				logger.info("lodgeCollateralService.BeforeCleaningPacket.IMMOVABLE_PROPERTIES::::::" + soapRequestPacket);				
				break;

			case "DEPOSITS": // FD
				requestParam = "FI_MW_APEEGEE";
				rqstType = "LODGE COLLATERAL : "
						+ OperationUtillity.NullReplace(lodgeCollateralRequestPj.getSecurityName()) + " : "
						+ OperationUtillity.NullReplace(lodgeCollateralRequestPj.getSubTypeSecurity()) + " : "
						+ OperationUtillity.NullReplace(lodgeCollateralRequestPj.getTypeOfSecurity()) + " : "
						+ OperationUtillity.NullReplace(lodgeCollateralRequestPj.getProduct()) + " : "
						+ OperationUtillity.NullReplace(lodgeCollateralRequestPj.getPolicy_No());

				lodgeCollateralRequestPj.setRequestType(rqstType);
				soapRequestPacket = createFDRequestPacket(pinstid, lodgeCollateralRequestPj);
				logger.info("lodgeCollateralService.BeforeCleaningPacket.DEPOSITS::::::" + soapRequestPacket);				
				break;

			default:
				break;
			}

			if (!("First Limit setup".toUpperCase().equalsIgnoreCase(limitType))
					&& !("First Limit set up".toUpperCase().equalsIgnoreCase(limitType))) { // MODIFICATION FOR RENEWAL
																							// 05032025

			} else {
				if ("Monitoring".equalsIgnoreCase(processName)
						&& svtMonDao.checkIsExecutedOnceLCInLsm(pinstid, rqstType)) {
					logger.info("lodgeCollateralService.LodgeSubTypeSecCollateral() --> pinstid [" + pinstid
							+ "] processName [" + processName + "]");
					isExecute = false;
				}
			}
			logger.info("lodgeCollateralService.LodgeSubTypeSecCollateral() -->pinstid [" + pinstid + "] processName ["
					+ processName + "] isExecute [" + isExecute + "]");
			if (isExecute) {
				lodgeCollateralResponsePojoList.putAll(
						executeSoapMsgAndCreateRes(soapRequestPacket, pinstid, lodgeCollateralRequestPj, processName,requestParam,linksmap));
			}

		} catch (Exception e) {
			logger.info("\nException.lodgeCollateralService.LodgeSubTypeSecCollateral().pinstid " + pinstid + " ::\n "
					+ OperationUtillity.traceException(pinstid, e));

			updtServiceDetails.updateInitialStatusInFiExecutionTable(new ServiceDetails(pinstid,
					lodgeCollateralRequestPj.getRequestType(), "LODGE COLLATERAL",
					lodgeCollateralRequestPj.getRequestType(), "FAILURE", soapRequestPacket, "", e.getMessage(), true));
		}
		logger.info("\nlodgeCollateralService.LodgeSubTypeSecCollateral().lodgeCollateralResponsePojoList check-->"
				+ lodgeCollateralResponsePojoList);
		return lodgeCollateralResponsePojoList;
	}

	public Map<String, String> executeSoapMsgAndCreateRes(String soapRequestPacket, String pinstid,
			MainPojo lodgeCollateralRequestPj, String processName,String requestParam,Map<String,String> linksmap ) throws Exception {
		String Status = "", EncryptedPacket ="", lodgeCollateralResponsePacket ="" , responsePacket="";
		logger.info(
				"\n[lodgeCollateralService.LodgeSubTypeSecCollateral()].[pinstid: " + pinstid + " ].[requestType] --> "
						+ lodgeCollateralRequestPj.getRequestType() + "\n" + lodgeCollateralRequestPj);

		Map<String, String> lodgeCollateralResponseMap = new HashMap<>();

		Boolean executeStatus = fetchStatus.getStatusForService(pinstid, lodgeCollateralRequestPj.getRequestType(),
				processName);

		logger.info("\n[lodgeCollateralService.LodgeSubTypeSecCollateral()].[pinstid = " + pinstid + " ].[requestType ="
				+ lodgeCollateralRequestPj.getRequestType() + "[executeStatus =" + executeStatus);
      
		if (executeStatus) {
			try {
			    EncryptedPacket = HybridEncrDecr.getEncryptedRequestPacket(soapRequestPacket);

		    	lodgeCollateralResponsePacket = commonUtility.getResponseFromMW(EncryptedPacket,linksmap.get(requestParam),linksmap.get("LSM_SVT_APIKEY"));

			logger.info("\n[lodgeCollateralService.lodgeCollateralResponsePacket()].[Final Response Before Decrypt ] === "+ lodgeCollateralResponsePacket);
			 responsePacket = HybridEncrDecr.getDecryptedResponsePacket(lodgeCollateralResponsePacket);
			logger.info("\n[lodgeCollateralService.getDecryptedResponsePacket()].[Final Response After Decrypt] === "+ responsePacket);
			
		
				
				lodgeCollateralResponseMap.put("requestType", lodgeCollateralRequestPj.getRequestType());
				lodgeCollateralResponseMap.put("requestPacket", soapRequestPacket);
				lodgeCollateralResponseMap.put("responsePacket", responsePacket);
				
				ObjectMapper mapper = new ObjectMapper();
				JsonNode root = mapper.readTree(responsePacket);

				if(lodgeCollateralRequestPj.getRequestType().contains("Fixed Deposit"))
				{
					Status = root.path("SOAPMessage").path("Envelope").path("Body").path("executeServiceResponse")
			                .path("executeServiceReturn").path("FIXML").path("Header").path("ResponseHeader")
						    .path("HostTransaction").path("Status").asText();
				} else {   
					Status = root.path("FIXML").path("Header").path("ResponseHeader")
						    .path("HostTransaction").path("Status").asText();
				}
				 
				if("SUCCESS".equalsIgnoreCase(Status)) {
                        lodgeCollateralResponseMap.put("Status",Status);
				}
				lodgeCollateralResponseMap
						.putAll(convertLodgeCollateralResToPojo(pinstid, lodgeCollateralResponsePacket, Status,root,lodgeCollateralRequestPj.getRequestType()));

				lodgeCollateralResponseMap.put(lodgeCollateralRequestPj.getRequestType(), Status);

				Boolean retriger = false;
				if (!"SUCCESS".equalsIgnoreCase(Status)) {
					retriger = true;
				}

				ServiceDetails sdUpdate = new ServiceDetails(pinstid, lodgeCollateralRequestPj.getRequestType(),
						"LODGE COLLATERAL", lodgeCollateralRequestPj.getRequestType(), Status, soapRequestPacket,
						responsePacket, lodgeCollateralResponseMap.get("ErrorDesc"), retriger);

				updtServiceDetails.updateInitialStatusInFiExecutionTable(sdUpdate);

				if (processName.equalsIgnoreCase("Limit_Setup")) {
					OperationUtillity.API_RequestResponse_Insert(soapRequestPacket, responsePacket,
							lodgeCollateralRequestPj.getRequestType(), pinstid, lodgeCollateralResponseMap,
							lodgeCollateralRequestPj.getRequestId(),EncryptedPacket,lodgeCollateralResponsePacket);
				} else if (processName.equalsIgnoreCase("Monitoring")) {
					OperationUtillity.insertFiReqResMonitoring(soapRequestPacket, responsePacket,
							lodgeCollateralRequestPj.getRequestType(), pinstid, lodgeCollateralResponseMap,
							lodgeCollateralRequestPj.getRequestId(),EncryptedPacket,lodgeCollateralResponsePacket);
				}
			} catch (Exception e) {
				logger.info("\nlodgeCollateralService.executeSoapMsgAndCreateRes().Exception -->"
						+ OperationUtillity.traceException(pinstid, e));
				ServiceDetails sdUpdateex = new ServiceDetails(pinstid, lodgeCollateralRequestPj.getRequestType(),
						"LODGE COLLATERAL", lodgeCollateralRequestPj.getRequestType(), "FAILURE", soapRequestPacket,
						responsePacket, e.getMessage(), true);
				logger.info("\nlodgeCollateralService.executeSoapMsgAndCreateRes().Exception sdUpdateex BEFORE -->"
						+ sdUpdateex);
				updtServiceDetails.updateInitialStatusInFiExecutionTable(sdUpdateex);
				logger.info("\nlodgeCollateralService.executeSoapMsgAndCreateRes().Exception sdUpdateex AFTER -->"
						+ sdUpdateex);
			}
		} else {
			lodgeCollateralResponseMap.put(lodgeCollateralRequestPj.getRequestType(), "SUCCESS");
			lodgeCollateralResponseMap.put("Execute Status", "STATUS = SUCCESS in LSM_FI_EXECUTION_DETAILS");
		}
		return lodgeCollateralResponseMap;
	}

	public String createBookDebtRequestPacket(MainPojo ldgCltrlRequestPojo, String pinstid) throws JsonProcessingException {

//		String rqstPacket = "";		
		ObjectMapper mapper = new ObjectMapper();
	    ObjectNode root = mapper.createObjectNode();
		try {

//			rqstPacket = "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:web=\"http://webservice.fiusb.ci.infosys.com\"><soapenv:Header/><soapenv:Body><web:executeService><arg_0_0><![CDATA[<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
//					+ "<FIXML" + "        xmlns='http://www.finacle.com/fixml'"
//					+ "        xmlns:xsi='http://www.w3.org/2001/XMLSchema-instance' xsi:schemaLocation='http://www.finacle.com/fixml executeFinacleScript.xsd'>"
//					+ "<Header>" + "            <RequestHeader>" + " <MessageKey>" + "<RequestUUID>"
//					+ ldgCltrlRequestPojo.getRequestId() + "</RequestUUID>"
//					+ "<ServiceRequestId>executeFinacleScript</ServiceRequestId>"
//					+ " <ServiceRequestVersion>10.2</ServiceRequestVersion>" + " <ChannelId>CLS</ChannelId>"
//					+ " <LanguageId></LanguageId>" + "</MessageKey>" + "<RequestMessageInfo>" + "<BankId>BM3</BankId>"
//					+ "                    <TimeZone></TimeZone>" + "<EntityId></EntityId>"
//					+ "<EntityType></EntityType>" + "<ArmCorrelationId></ArmCorrelationId>" + "<MessageDateTime>"
//					+ ldgCltrlRequestPojo.getDateAndTime() + "</MessageDateTime>" + " </RequestMessageInfo>"
//					+ " <Security>" + "<Token>" + "		<PasswordToken>" + "			<UserId></UserId>"
//					+ " 			<Password></Password>" + " 		</PasswordToken>" + " </Token>"
//					+ "<FICertToken></FICertToken>" + " <RealUserLoginSessionId></RealUserLoginSessionId>"
//					+ " <RealUser></RealUser>" + " <RealUserPwd></RealUserPwd>"
//					+ " <SSOTransferToken></SSOTransferToken>" + "  </Security>" + " </RequestHeader>" + "</Header>"
//					+ "<Body>" + "<executeFinacleScriptRequest>" + "<ExecuteFinacleScriptInputVO>"
//					+ "			<requestId>FI_LodgeCollateral_BD.scr</requestId>" + "</ExecuteFinacleScriptInputVO>"
//					+ "<executeFinacleScript_CustomData>"
////					+ "			<Ceiling_Limit>" + ldgCltrlRequestPojo.getSecurityValueInMn()+ "</Ceiling_Limit>" //commented - 26/12/2024
//					+ "			<Ceiling_Limit>"
//					+ commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn()) + "</Ceiling_Limit>"
//					+ "			<Collateral_Class>" + ldgCltrlRequestPojo.getCollateral_Class() + "</Collateral_Class>"
//					+ "			<Collateral_Code>" + ldgCltrlRequestPojo.getCollateralCode() + "</Collateral_Code>"
//					+ "			<Gross_Val>" + commonUtility.millionString(ldgCltrlRequestPojo.getSecurityValueInMn())
//					+ "</Gross_Val>" + "			<Due_Dt>" + ldgCltrlRequestPojo.getDue_Dt() + "</Due_Dt>"
//					+ "			<Last_Val_Date>" + ldgCltrlRequestPojo.getLast_Val_Date() + "</Last_Val_Date>"
//					+ "			<NatureOfCharge>" + ldgCltrlRequestPojo.getReferenceCode() + "</NatureOfCharge>"
//					// + " <notes>"+ ldgCltrlRequestPojo.getNotes() + "</notes>" //commented -
//					// 26/12/2024
//					+ "			<notes>" + pinstid + "</notes>"
////					+ "			<Receive_Dt>" + OperationUtillity.getSystemDateFormat()+ "</Receive_Dt>"  //merge sysdate on LIVE
//					+ "			<Receive_Dt>02-04-2022</Receive_Dt>" // uat pass hardcoded
//					+ "			<Review_Dt>" + ldgCltrlRequestPojo.getReview_Dt() + "</Review_Dt>"
//					+ "</executeFinacleScript_CustomData>" + "</executeFinacleScriptRequest>" + "</Body>" + "</FIXML>"
//					+ "]]></arg_0_0></web:executeService></soapenv:Body></soapenv:Envelope>";
			
			
//			rqstPacket ="{" + 
//					"    \"MessageType\": 1200," + 
//					"    \"ProcCode\": \"FI0451\"," + 
//					"    \"FIXML\": {" + 
//					"        \"Header\": {" + 
//					"            \"RequestHeader\": {" + 
//					"                    \"MessageKey\": {" + 
//					"                    \"RequestUUID\": \""+commonUtility.createRequestUUID()+"\"," + 
//					"                        \"ServiceRequestId\": \"executeFinacleScript\"," + 
//					"                        \"ServiceRequestVersion\": \"10.2\"," + 
//					"                        \"ChannelId\": \"UAT\"," + 
//					"                        \"LanguageId\": {}" + 
//					"                    }," + 
//					"                    \"RequestMessageInfo\": {" + 
//					"                        \"BankId\": \"BM3\"," + 
//					"                        \"TimeZone\": {}," + 
//					"                        \"EntityId\": {}," + 
//					"                        \"EntityType\": {}," + 
//					"                        \"ArmCorrelationId\": {}," + 
//					"                    \"MessageDateTime\": \""+LocalDateTime.now()+"\"" + 
//					"                }," + 
//					"                \"Security\": {" + 
//					"                    \"Token\": {" + 
//					"                        \"PasswordToken\": {" + 
//					"                            \"UserId\": {}," + 
//					"                            \"Password\": {}" + 
//					"                        }" + 
//					"                    }," + 
//					"                    \"FICertToken\": {}," + 
//					"                    \"RealUserLoginSessionId\": {}," + 
//					"                    \"RealUser\": {}," + 
//					"                    \"RealUserPwd\": {}," + 
//					"                    \"SSOTransferToken\": {}" + 
//					"                }" + 
//					"            }" + 
//					"        }," + 
//					"        \"Body\": {" + 
//					"            \"executeFinacleScriptRequest\": {" + 
//					"                \"ExecuteFinacleScriptInputVO\": {" + 
//					"                    \"requestId\": \"FI_LodgeCollateral_BD.scr\"" + 
//					"                }," + 
//					"                \"executeFinacleScript_CustomData\": {" + 
//					"                   \"Ceiling_Limit\": \"" + ldgCltrlRequestPojo.getSecurityValueInMn()+"\"," + 
//					"                    \"Collateral_Class\": \""+ ldgCltrlRequestPojo.getCollateral_Class()+"\"," + 
//					"                    \"Collateral_Code\": \""+ ldgCltrlRequestPojo.getCollateralCode() +"\"," + 
//					"                    \"Gross_Val\": \""+ commonUtility.millionString(ldgCltrlRequestPojo.getSecurityValueInMn())+"\"," + 
//					"                    \"Due_Dt\": \""+ ldgCltrlRequestPojo.getDue_Dt()+"\"," + 
//					"                    \"Last_Val_Date\": \""+ ldgCltrlRequestPojo.getLast_Val_Date() +"\"," + 
//					"                    \"NatureOfCharge\": \""+ ldgCltrlRequestPojo.getReferenceCode() +"\"," + 
//					"                    \"notes\": \""+ pinstid +"\"," + 
//					"                    \"Receive_Dt\": \"02-04-2022\"," + 
//					"                    \"Review_Dt\": \""+ldgCltrlRequestPojo.getReview_Dt() +"\"" + 
//					"                }" + 
//					"            }" + 
//					"        }" + 
//					"    }" + 
//					"}";
		

		    root.put("MessageType", 1200);
		    root.put("ProcCode", "FI0451");

		    ObjectNode fixml = root.putObject("FIXML");
		    ObjectNode header = fixml.putObject("Header");
		    ObjectNode requestHeader = header.putObject("RequestHeader");

		    ObjectNode messageKey = requestHeader.putObject("MessageKey");
		    messageKey.put("RequestUUID", commonUtility.createRequestUUID()); // dynamic
		    messageKey.put("ServiceRequestId", "executeFinacleScript");
		    messageKey.put("ServiceRequestVersion", "10.2");
		    messageKey.put("ChannelId", "UAT");
		    messageKey.set("LanguageId", mapper.createObjectNode());

		    ObjectNode requestMessageInfo = requestHeader.putObject("RequestMessageInfo");
		    requestMessageInfo.put("BankId", "BM3");
		    requestMessageInfo.set("TimeZone", mapper.createObjectNode());
		    requestMessageInfo.set("EntityId", mapper.createObjectNode());
		    requestMessageInfo.set("EntityType", mapper.createObjectNode());
		    requestMessageInfo.set("ArmCorrelationId", mapper.createObjectNode());

		    requestMessageInfo.put("MessageDateTime", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));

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

		    ObjectNode body = fixml.putObject("Body");
		    ObjectNode execReq = body.putObject("executeFinacleScriptRequest");

		    ObjectNode inputVO = execReq.putObject("ExecuteFinacleScriptInputVO");
		    inputVO.put("requestId", "FI_LodgeCollateral_BD.scr");

		    ObjectNode customData = execReq.putObject("executeFinacleScript_CustomData");

		    // ⬇️ All dynamic values injected here
		    customData.put("Ceiling_Limit", commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn()));
		    customData.put("Collateral_Class", ldgCltrlRequestPojo.getCollateral_Class());
		    customData.put("Collateral_Code", ldgCltrlRequestPojo.getCollateralCode());
		    customData.put("Gross_Val", commonUtility.millionString(ldgCltrlRequestPojo.getSecurityValueInMn()));
		    customData.put("Due_Dt", ldgCltrlRequestPojo.getDue_Dt());
		    customData.put("Last_Val_Date", ldgCltrlRequestPojo.getLast_Val_Date());
		    customData.put("NatureOfCharge", ldgCltrlRequestPojo.getReferenceCode());
		    customData.put("notes", pinstid);
		    customData.put("Receive_Dt", "02-04-2022"); // static
		    customData.put("Review_Dt", ldgCltrlRequestPojo.getReview_Dt());


						
		} catch (Exception e) {
			logger.info("lodgeCollateralService.createBookDebtRequestPacket()" + OperationUtillity.traceException(e));
		}
	    return mapper.writeValueAsString(root);
	}

	public String createInventoryStockRequestPacket(MainPojo ldgCltrlRequestPojo, String pinstid) throws JsonProcessingException {
//		String rqstPacket = "";
		 ObjectMapper mapper = new ObjectMapper();
		  ObjectNode root = mapper.createObjectNode();
		  
		try {

//			rqstPacket = "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:web=\"http://webservice.fiusb.ci.infosys.com\"><soapenv:Header/><soapenv:Body><web:executeService><arg_0_0><![CDATA[<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
//					+ "<FIXML" + "        xmlns='http://www.finacle.com/fixml'"
//					+ "        xmlns:xsi='http://www.w3.org/2001/XMLSchema-instance' xsi:schemaLocation='http://www.finacle.com/fixml executeFinacleScript.xsd'>"
//					+ "        <Header>" + "            <RequestHeader>" + "                <MessageKey>"
//					+ "                    <RequestUUID>" + ldgCltrlRequestPojo.getRequestId() + "</RequestUUID>"
//					+ "                    <ServiceRequestId>executeFinacleScript</ServiceRequestId>"
//					+ "                    <ServiceRequestVersion>10.2</ServiceRequestVersion>"
//					+ "                    <ChannelId>CLS</ChannelId>" + "                    <LanguageId></LanguageId>"
//					+ "                    </MessageKey>" + "				  <RequestMessageInfo>"
//					+ "                    <BankId>BM3</BankId>" + "                   <TimeZone></TimeZone>"
//					+ "                    <EntityId></EntityId>" + "                  <EntityType></EntityType>"
//					+ "                    <ArmCorrelationId></ArmCorrelationId>"
//					+ "                    <MessageDateTime>" + ldgCltrlRequestPojo.getDateAndTime()
//					+ "</MessageDateTime>" + "                    </RequestMessageInfo>"
//					+ " 					<Security>" + "                    <Token>"
//					+ "					<PasswordToken>" + "                            <UserId></UserId>"
//					+ "                            <Password></Password>" + "                   </PasswordToken>"
//					+ "                    </Token>" + "                    <FICertToken></FICertToken>"
//					+ "                    <RealUserLoginSessionId></RealUserLoginSessionId>"
//					+ "                    <RealUser></RealUser>" + "                    <RealUserPwd></RealUserPwd>"
//					+ "                    <SSOTransferToken></SSOTransferToken>" + "                </Security>"
//					+ "            </RequestHeader>" + "        	</Header>" + "<Body>"
//					+ "<executeFinacleScriptRequest>" + "<ExecuteFinacleScriptInputVO>"
//					+ "			<requestId>FI_LodgeCollateral_Inv.scr</requestId>" + "</ExecuteFinacleScriptInputVO>"
//					+ "<executeFinacleScript_CustomData>"
////					+ "			<Ceiling_Limit>" + ldgCltrlRequestPojo.getSecurityValueInMn()+ "</Ceiling_Limit>" //commented - 26/12/2024
//					+ "			<Ceiling_Limit>"
//					+ commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn()) + "</Ceiling_Limit>"
//					+ "			<Collateral_Class>" + ldgCltrlRequestPojo.getCollateral_Class() + "</Collateral_Class>"
//					+ "			<Collateral_Code>" + ldgCltrlRequestPojo.getCollateralCode() + "</Collateral_Code>"
//					+ "			<Gross_Val>" + commonUtility.millionString(ldgCltrlRequestPojo.getSecurityValueInMn())
//					+ "</Gross_Val>" + "			<Due_Dt>" + ldgCltrlRequestPojo.getDue_Dt() + "</Due_Dt>"
//					+ "			<Last_Val_Date>" + ldgCltrlRequestPojo.getLast_Val_Date() + "</Last_Val_Date>"
////					+ "			<notes>"+ ldgCltrlRequestPojo.getNotes() + "</notes>" //commented - 26/12/2024
//					+ "			<notes>" + pinstid + "</notes>"
////					+ "			<Receive_Dt>" + OperationUtillity.getSystemDateFormat()+ "</Receive_Dt>"  //merge sysdate on LIVE
//					+ "			<Receive_Dt>02-04-2022</Receive_Dt>" // uat pass hardcoded
//					+ "			<Review_Dt>" + ldgCltrlRequestPojo.getReview_Dt() + "</Review_Dt>"
//					+ "</executeFinacleScript_CustomData>" + "</executeFinacleScriptRequest>" + "</Body>" + "</FIXML>"
//					+ "]]></arg_0_0></web:executeService></soapenv:Body></soapenv:Envelope>";
			
//			rqstPacket = "{" + 
//					"    \"MessageType\": 1200," + 
//					"    \"ProcCode\": \"FI0447\"," + 
//					"    \"FIXML\": {" + 
//					"        \"Header\": {" + 
//					"            \"RequestHeader\": {" + 
//					"                \"MessageKey\": {" + 
//					"                    \"RequestUUID\": \""+commonUtility.createRequestUUID()+"\"," + 
//					"                    \"ServiceRequestId\": \"executeFinacleScript\"," + 
//					"                    \"ServiceRequestVersion\": 10.2," + 
//					"                    \"ChannelId\": \"UAT\"," + 
//					"                    \"LanguageId\": {}" + 
//					"                }," + 
//					"                \"RequestMessageInfo\": {" + 
//					"                    \"BankId\": \"BM3\"," + 
//					"                    \"TimeZone\": {}," + 
//					"                    \"EntityId\": {}," + 
//					"                    \"EntityType\": {}," + 
//					"                    \"ArmCorrelationId\": {}," + 
//					"                    \"MessageDateTime\": \""+LocalDateTime.now()+"\"" + 
//					"                }," + 
//					"                \"Security\": {" + 
//					"                    \"Token\": {" + 
//					"                        \"PasswordToken\": {" + 
//					"                            \"UserId\": {}," + 
//					"                            \"Password\": {}" + 
//					"                        }" + 
//					"                    }," + 
//					"                    \"FICertToken\": {}," + 
//					"                    \"RealUserLoginSessionId\": {}," + 
//					"                    \"RealUser\": {}," + 
//					"                    \"RealUserPwd\": {}," + 
//					"                    \"SSOTransferToken\": {}" + 
//					"                }" + 
//					"            }" + 
//					"        }," + 
//					"        \"Body\": {" + 
//					"            \"executeFinacleScriptRequest\": {" + 
//					"                \"ExecuteFinacleScriptInputVO\": {" + 
//					"                    \"requestId\": \"FI_LodgeCollateral_Inv.scr\"" + 
//					"                }," + 
//					"                \"executeFinacleScript_CustomData\": {" + 
//					"                   \"Ceiling_Limit\": \"" + ldgCltrlRequestPojo.getSecurityValueInMn()+"\"," + 
//					"                    \"Collateral_Class\": \""+ ldgCltrlRequestPojo.getCollateral_Class()+"\"," + 
//					"                    \"Collateral_Code\": \""+ ldgCltrlRequestPojo.getCollateralCode() +"\"," + 
//					"                    \"Gross_Val\": \""+ commonUtility.millionString(ldgCltrlRequestPojo.getSecurityValueInMn())+"\"," + 
//					"                    \"Due_Dt\": \""+ ldgCltrlRequestPojo.getDue_Dt()+"\"," + 
//					"                    \"Last_Val_Date\": \""+ ldgCltrlRequestPojo.getLast_Val_Date() +"\"," + 
//					"                    \"NatureOfCharge\": \""+ ldgCltrlRequestPojo.getReferenceCode() +"\"," + 
//					"                    \"notes\": \""+ pinstid +"\"," + 
//					"                    \"Receive_Dt\": \"02-04-2022\"," + 
//					"                    \"Review_Dt\": \""+ldgCltrlRequestPojo.getReview_Dt() +"\"" + 
//					"                }" + 
//					"            }" + 
//					"        }" + 
//					"    }" +
//					"  }" ;
			
		

			    // Root fields
			    root.put("MessageType", 1200);
			    root.put("ProcCode", "FI0447");

			    ObjectNode fixml = root.putObject("FIXML");

			    // Header > RequestHeader
			    ObjectNode header = fixml.putObject("Header");
			    ObjectNode requestHeader = header.putObject("RequestHeader");

			    ObjectNode messageKey = requestHeader.putObject("MessageKey");
			    messageKey.put("RequestUUID", commonUtility.createRequestUUID());
			    messageKey.put("ServiceRequestId", "executeFinacleScript");
			    messageKey.put("ServiceRequestVersion", "10.2");
			    messageKey.put("ChannelId", "UAT");
			    messageKey.set("LanguageId", mapper.createObjectNode());

			    ObjectNode requestMessageInfo = requestHeader.putObject("RequestMessageInfo");
			    requestMessageInfo.put("BankId", "BM3");
			    requestMessageInfo.set("TimeZone", mapper.createObjectNode());
			    requestMessageInfo.set("EntityId", mapper.createObjectNode());
			    requestMessageInfo.set("EntityType", mapper.createObjectNode());
			    requestMessageInfo.set("ArmCorrelationId", mapper.createObjectNode());

			    String now = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
			    requestMessageInfo.put("MessageDateTime", now);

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

			    // Body > executeFinacleScriptRequest
			    ObjectNode body = fixml.putObject("Body");
			    ObjectNode scriptRequest = body.putObject("executeFinacleScriptRequest");

			    ObjectNode inputVO = scriptRequest.putObject("ExecuteFinacleScriptInputVO");
			    inputVO.put("requestId", "FI_LodgeCollateral_Inv.scr");

			    ObjectNode customData = scriptRequest.putObject("executeFinacleScript_CustomData");
			    customData.put("Ceiling_Limit", commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn()));
			    customData.put("Collateral_Class", ldgCltrlRequestPojo.getCollateral_Class());
			    customData.put("Collateral_Code", ldgCltrlRequestPojo.getCollateralCode());
			    customData.put("Gross_Val", commonUtility.millionString(ldgCltrlRequestPojo.getSecurityValueInMn()));
			    customData.put("Due_Dt", ldgCltrlRequestPojo.getDue_Dt());  // Format if needed
			    customData.put("Last_Val_Date", ldgCltrlRequestPojo.getLast_Val_Date());
			    customData.put("NatureOfCharge", ldgCltrlRequestPojo.getReferenceCode());
			    customData.put("notes", pinstid);
			    customData.put("Receive_Dt", "02-04-2022");  // Static
			    customData.put("Review_Dt", ldgCltrlRequestPojo.getReview_Dt());

			    // Final JSON string

			
		} catch (Exception e) {
			logger.info(
					"lodgeCollateralService.createInventoryStockRequestPacket()" + OperationUtillity.traceException(e));
		}
	    return mapper.writeValueAsString(root);
	}

	public String createMachineryRequestPacket(MainPojo ldgCltrlRequestPojo, String pinstid) throws JsonProcessingException {

//		String rqstPacket = "";
	    ObjectMapper mapper = new ObjectMapper();
	    ObjectNode root = mapper.createObjectNode();
		try {

//			rqstPacket = "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:web=\"http://webservice.fiusb.ci.infosys.com\"><soapenv:Header/><soapenv:Body><web:executeService><arg_0_0><![CDATA[<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
//					+ "<FIXML" + "        xmlns='http://www.finacle.com/fixml'"
//					+ "        xmlns:xsi='http://www.w3.org/2001/XMLSchema-instance' xsi:schemaLocation='http://www.finacle.com/fixml executeFinacleScript.xsd'>"
//					+ "        <Header>" + "            <RequestHeader>" + "                <MessageKey>"
//					+ "                    <RequestUUID>" + ldgCltrlRequestPojo.getRequestId() + "</RequestUUID>"
//					+ "                    <ServiceRequestId>executeFinacleScript</ServiceRequestId>"
//					+ "                    <ServiceRequestVersion>10.2</ServiceRequestVersion>"
//					+ "                    <ChannelId>CLS</ChannelId>" + "                    <LanguageId></LanguageId>"
//					+ "                </MessageKey>" + "                <RequestMessageInfo>"
//					+ "                    <BankId>BM3</BankId>" + "                    <TimeZone></TimeZone>"
//					+ "                    <EntityId></EntityId>" + "                    <EntityType></EntityType>"
//					+ "                    <ArmCorrelationId></ArmCorrelationId>"
//					+ "                    <MessageDateTime>" + ldgCltrlRequestPojo.getDateAndTime()
//					+ "</MessageDateTime>" + "                </RequestMessageInfo>" + "                <Security>"
//					+ "                    <Token>" + "<PasswordToken>"
//					+ "                            <UserId></UserId>"
//					+ "                            <Password></Password>" + "                        </PasswordToken>"
//					+ "                    </Token>" + "                    <FICertToken></FICertToken>"
//					+ "                    <RealUserLoginSessionId></RealUserLoginSessionId>"
//					+ "                    <RealUser></RealUser>" + "                    <RealUserPwd></RealUserPwd>"
//					+ "                    <SSOTransferToken></SSOTransferToken>" + "                </Security>"
//					+ "            </RequestHeader>" + "        </Header>" + "<Body>" + "<executeFinacleScriptRequest>"
//					+ "<ExecuteFinacleScriptInputVO>" + "<requestId>FI_LodgeCollateral_Mac.scr</requestId>"
//					+ "</ExecuteFinacleScriptInputVO>" + "<executeFinacleScript_CustomData>"
////					+ "			<Ceiling_Limit>" + ldgCltrlRequestPojo.getSecurityValueInMn()+ "</Ceiling_Limit>"  //commented-26/12/2024
//					+ "			<Ceiling_Limit>"
//					+ commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn()) + "</Ceiling_Limit>"
//					+ "			<Collateral_Class>" + ldgCltrlRequestPojo.getCollateral_Class() + "</Collateral_Class>"
//					+ "			<Collateral_Code>" + ldgCltrlRequestPojo.getCollateralCode() + "</Collateral_Code>"
//					+ "			<Due_Dt>" + ldgCltrlRequestPojo.getDue_Dt() + "</Due_Dt>" + "			<Last_Val_Date>"
//					+ ldgCltrlRequestPojo.getLast_Val_Date() + "</Last_Val_Date>" + "			<NatureOfCharge>"
//					+ ldgCltrlRequestPojo.getReferenceCode() + "</NatureOfCharge>"
////					+ "			<notes>"+ ldgCltrlRequestPojo.getNotes() + "</notes>" 
//					+ "			<notes>" + pinstid + "</notes>" + "			<FromDeriveVal>"
//					+ ldgCltrlRequestPojo.getFromDeriveVal() + "</FromDeriveVal>"
//					// + " <FromDeriveVal>A</FromDeriveVal>"
//					+ "			<Value>" + commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn())
//					+ "</Value>"
////					+ "			<Receive_Dt>" + OperationUtillity.getSystemDateFormat()+ "</Receive_Dt>"  //merge sysdate on LIVE
//					+ "			<Receive_Dt>02-04-2022</Receive_Dt>" // uat pass hardcoded
//					+ "			<Review_Dt>" + ldgCltrlRequestPojo.getReview_Dt() + "</Review_Dt>"
//					+ "</executeFinacleScript_CustomData>" + "</executeFinacleScriptRequest>" + "</Body>" + "</FIXML>"
//					+ "]]></arg_0_0></web:executeService></soapenv:Body></soapenv:Envelope>";
			
//			rqstPacket = "{" + 
//					"        \"MessageType\": \"1200\"," + 
//					"        \"ProcCode\": \"FI0448\"," + 
//					"        \"FIXML\": {" + 
//					"            \"Header\": {" + 
//					"                \"RequestHeader\": {" + 
//					"                    \"MessageKey\": {" + 
//					"                    \"RequestUUID\": \""+commonUtility.createRequestUUID()+"\"," + 
//					"                        \"ServiceRequestId\": \"executeFinacleScript\"," + 
//					"                        \"ServiceRequestVersion\": \"10.2\"," + 
//					"                        \"ChannelId\": \"UAT\"," + 
//					"                        \"LanguageId\": {}" + 
//					"                    }," + 
//					"                    \"RequestMessageInfo\": {" + 
//					"                        \"BankId\": \"BM3\"," + 
//					"                        \"TimeZone\": {}," + 
//					"                        \"EntityId\": {}," + 
//					"                        \"EntityType\": {}," + 
//					"                        \"ArmCorrelationId\": {}," + 
//					"                    \"MessageDateTime\": \""+LocalDateTime.now()+"\"" + 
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
//					"                \"executeFinacleScriptRequest\": {" + 
//					"                    \"ExecuteFinacleScriptInputVO\": {" + 
//					"                        \"requestId\": \"FI_LodgeCollateral_Mac.scr\"" + 
//					"                    }," + 
//					"                    \"executeFinacleScript_CustomData\": {" + 
//					"                        \"Ceiling_Limit\": \""+ commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn()) +"\"," + 
//					"                        \"Collateral_Class\": \""+ ldgCltrlRequestPojo.getCollateral_Class() +"\"," + 
//					"                        \"Collateral_Code\": \""+ ldgCltrlRequestPojo.getCollateralCode() +"\"," + 
//					"                        \"Due_Dt\": \""+ ldgCltrlRequestPojo.getDue_Dt() +"\"," + 
//					"                        \"Last_Val_Date\": \""+ ldgCltrlRequestPojo.getLast_Val_Date() +"\"," + 
//					"                        \"NatureOfCharge\": \""+ ldgCltrlRequestPojo.getReferenceCode() +"\"," + 
//					"                        \"notes\": \""+ pinstid +"\"," +
//					"                        \"FromDeriveVal\": \""+ ldgCltrlRequestPojo.getFromDeriveVal() +"\"," + 
//					"                        \"Value\": \"" + commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn())+"\"," + 
//					"                        \"Receive_Dt\": \"02-04-2022\"," + 
//					"                        \"Review_Dt\": \""+ ldgCltrlRequestPojo.getReview_Dt() +"\"" + 
//					"                    }" + 
//					"                }" + 
//					"            }" + 
//					"        }" + 
//					"    }" ;
					

		    root.put("MessageType", "1200");
		    root.put("ProcCode", "FI0448");

		    ObjectNode fixml = root.putObject("FIXML");

		    // Header
		    ObjectNode header = fixml.putObject("Header");
		    ObjectNode requestHeader = header.putObject("RequestHeader");

		    ObjectNode messageKey = requestHeader.putObject("MessageKey");
		    messageKey.put("RequestUUID", commonUtility.createRequestUUID());
		    messageKey.put("ServiceRequestId", "executeFinacleScript");
		    messageKey.put("ServiceRequestVersion", "10.2");
		    messageKey.put("ChannelId", "UAT");
		    messageKey.set("LanguageId", mapper.createObjectNode());

		    ObjectNode requestMessageInfo = requestHeader.putObject("RequestMessageInfo");
		    requestMessageInfo.put("BankId", "BM3");
		    requestMessageInfo.set("TimeZone", mapper.createObjectNode());
		    requestMessageInfo.set("EntityId", mapper.createObjectNode());
		    requestMessageInfo.set("EntityType", mapper.createObjectNode());
		    requestMessageInfo.set("ArmCorrelationId", mapper.createObjectNode());
		    requestMessageInfo.put("MessageDateTime", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));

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
		    ObjectNode scriptRequest = body.putObject("executeFinacleScriptRequest");

		    ObjectNode inputVO = scriptRequest.putObject("ExecuteFinacleScriptInputVO");
		    inputVO.put("requestId", "FI_LodgeCollateral_Mac.scr");

		    ObjectNode customData = scriptRequest.putObject("executeFinacleScript_CustomData");

		    customData.put("Ceiling_Limit", commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn()));
		    customData.put("Collateral_Class", ldgCltrlRequestPojo.getCollateral_Class());
		    customData.put("Collateral_Code", ldgCltrlRequestPojo.getCollateralCode());
		    customData.put("Due_Dt", ldgCltrlRequestPojo.getDue_Dt());
		    customData.put("Last_Val_Date", ldgCltrlRequestPojo.getLast_Val_Date());
		    customData.put("NatureOfCharge", ldgCltrlRequestPojo.getReferenceCode());
		    customData.put("notes", pinstid);
		    customData.put("FromDeriveVal", ldgCltrlRequestPojo.getFromDeriveVal());
		    customData.put("Value", commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn()));
		    customData.put("Receive_Dt", "02-04-2022");
		    customData.put("Review_Dt", ldgCltrlRequestPojo.getReview_Dt());

		} catch (Exception e) {
			logger.info("lodgeCollateralService.createMachineryRequestPacket()" + OperationUtillity.traceException(e));
		}
	    return mapper.writeValueAsString(root);
	}

	public String createLICRequestPacket(MainPojo ldgCltrlRequestPojo, String pinstid) throws JsonProcessingException {

//		String rqstPacket = "";
		   ObjectMapper mapper = new ObjectMapper();
		    ObjectNode root = mapper.createObjectNode();
		try {

//			rqstPacket = "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:web=\"http://webservice.fiusb.ci.infosys.com\"><soapenv:Header/><soapenv:Body><web:executeService><arg_0_0><![CDATA[<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
//					+ "    <FIXML" + "        xmlns='http://www.finacle.com/fixml'"
//					+ "        xmlns:xsi='http://www.w3.org/2001/XMLSchema-instance' xsi:schemaLocation='http://www.finacle.com/fixml executeFinacleScript.xsd'>"
//					+ "        <Header>" + "            <RequestHeader>" + "                <MessageKey>"
//					+ "                    <RequestUUID>" + ldgCltrlRequestPojo.getRequestId() + "</RequestUUID>"
//					+ "                    <ServiceRequestId>executeFinacleScript</ServiceRequestId>"
//					+ "                    <ServiceRequestVersion>10.2</ServiceRequestVersion>"
//					+ "                    <ChannelId>CLS</ChannelId>" + "                    <LanguageId></LanguageId>"
//					+ "                </MessageKey>" + "                <RequestMessageInfo>"
//					+ "                    <BankId>BM3</BankId>" + "                    <TimeZone></TimeZone>"
//					+ "                    <EntityId></EntityId>" + "                    <EntityType></EntityType>"
//					+ "                    <ArmCorrelationId></ArmCorrelationId>"
//					+ "                    <MessageDateTime>" + ldgCltrlRequestPojo.getDateAndTime()
//					+ "</MessageDateTime>" + "                </RequestMessageInfo>" + "                <Security>"
//					+ "                    <Token>" + "                        <PasswordToken>"
//					+ "                            <UserId></UserId>"
//					+ "                            <Password></Password>" + "                        </PasswordToken>"
//					+ "                    </Token>" + "                    <FICertToken></FICertToken>"
//					+ "                    <RealUserLoginSessionId></RealUserLoginSessionId>"
//					+ "                    <RealUser></RealUser>" + "                    <RealUserPwd></RealUserPwd>"
//					+ "                    <SSOTransferToken></SSOTransferToken>" + "                </Security>"
//					+ "            </RequestHeader>" + "        </Header>" + "<Body>" + "<executeFinacleScriptRequest>"
//					+ "<ExecuteFinacleScriptInputVO>" + "			<requestId>FI_LodgeCollateral_LI.scr</requestId>"
//					+ "</ExecuteFinacleScriptInputVO>" + "<executeFinacleScript_CustomData>"
//					+ "				<Ceiling_Limit>"
//					+ commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn()) + "</Ceiling_Limit>"
//					+ "				<Collateral_Class>" + ldgCltrlRequestPojo.getCollateral_Class()
//					+ "</Collateral_Class>" + "				<Collateral_Code>" + ldgCltrlRequestPojo.getCollateralCode()
//					+ "</Collateral_Code>" + "			    <Unit_Val>"
//					+ commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn()) + "</Unit_Val>"
////					+ "			    <No_Of_Units>" + ldgCltrlRequestPojo.getPolicy_No() + "</No_Of_Units>"
//					+ "			    <No_Of_Units>" + commonUtility.millionString(ldgCltrlRequestPojo.getPolicy_No())
//					+ "</No_Of_Units>" + "				<Due_Dt>" + ldgCltrlRequestPojo.getDue_Dt() + "</Due_Dt>"
//					+ "				<Last_Val_Date>" + ldgCltrlRequestPojo.getLast_Val_Date() + "</Last_Val_Date>"
//					+ "				<NatureOfCharge>" + ldgCltrlRequestPojo.getReferenceCode() + "</NatureOfCharge>"
//					+ "				<notes>" + pinstid + "</notes>" + "				<Policy_Amt>"
//					+ commonUtility.millionString(ldgCltrlRequestPojo.getPolicy_Amt()) + "</Policy_Amt>"
//					+ "				<Surrender_Val>"
//					+ commonUtility.millionString(ldgCltrlRequestPojo.getSecurityValueInMn()) + "</Surrender_Val>"
//					+ "				<Policy_No>" + ldgCltrlRequestPojo.getPolicy_No() + "</Policy_No>"
//					+ "				<Review_Dt>" + ldgCltrlRequestPojo.getReview_Dt() + "</Review_Dt>"
////					+ "			<Receive_Dt>" + OperationUtillity.getSystemDateFormat()+ "</Receive_Dt>"  //merge sysdate on LIVE
//					+ "			<Receive_Dt>02-04-2022</Receive_Dt>" // uat pass hardcoded
//					+ "</executeFinacleScript_CustomData>" + "</executeFinacleScriptRequest>" + "</Body>" + "</FIXML>"
//					+ "]]></arg_0_0></web:executeService></soapenv:Body></soapenv:Envelope>";
			
//			rqstPacket = "{" + 
//					"        \"MessageType\": 1200," + 
//					"        \"ProcCode\": \"FI0452\"," + 
//					"        \"FIXML\": {" + 
//					"            \"Header\": {" + 
//					"                \"RequestHeader\": {" + 
//					"                    \"MessageKey\": {" + 
//					"                    \"RequestUUID\": \""+commonUtility.createRequestUUID()+"\"," + 
//					"                        \"ServiceRequestId\": \"executeFinacleScript\"," + 
//					"                        \"ServiceRequestVersion\": 10.2," + 
//					"                        \"ChannelId\": \"UAT\"," + 
//					"                        \"LanguageId\": {}" + 
//					"                    }," + 
//					"                    \"RequestMessageInfo\": {" + 
//					"                        \"BankId\": \"BM3\"," + 
//					"                        \"TimeZone\": {}," + 
//					"                        \"EntityId\": {}," + 
//					"                        \"EntityType\": {}," + 
//					"                        \"ArmCorrelationId\": {}," + 
//					"                    \"MessageDateTime\": \""+LocalDateTime.now()+"\"" + 
//					"                    }," + 
//					"                    \"Security\": {" + 
//					"                        \"Token\": {" + 
//					"                            \"PasswordToken\": {" + 
//					"                                \"UserId\": {}," + 
//					"                                \"Password\": {}" + 
//					"                            }" + 
//					"                        }," + 
//					"                        \"FICertToken\": {}," + 
//					"                        \"RealUserLoginSessionId\": {}," + 
//					"                        \"RealUser\": {}," + 
//					"                        \"RealUserPwd\": {}," + 
//					"                        \"SSOTransferToken\": {}" + 
//					"                    }" + 
//					"                }" + 
//					"            }," + 
//					"            \"Body\": {" + 
//					"                \"executeFinacleScriptRequest\": {" + 
//					"                    \"ExecuteFinacleScriptInputVO\": {" + 
//					"                        \"requestId\": \"FI_LodgeCollateral_LI.scr\"" + 
//					"                    }," + 
//					"                    \"executeFinacleScript_CustomData\": {" + 
//					"\"Ceiling_Limit\": "+ commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn()) +"," + 
//					"                        \"Collateral_Class\": \""+ ldgCltrlRequestPojo.getCollateral_Class() +"\"," + 
//					"                        \"Collateral_Code\": \""+ ldgCltrlRequestPojo.getCollateralCode()+"\"," + 
//					"                        \"Policy_Amt\": "+ commonUtility.millionString(ldgCltrlRequestPojo.getPolicy_Amt()) +"," + 
//					"                        \"Policy_No\": " + ldgCltrlRequestPojo.getPolicy_No() +"," + 
//					"                        \"Due_Dt\": \""+ ldgCltrlRequestPojo.getDue_Dt() +"\"," + 
//					"                        \"Last_Val_Date\": \""+ ldgCltrlRequestPojo.getLast_Val_Date() +"\"," + 
//					"                        \"NatureOfCharge\": \""+ ldgCltrlRequestPojo.getReferenceCode() +"\"," + 
//					"                        \"notes\": \""+ pinstid +"\"," + 
//					"                        \"Review_Dt\": \"" + ldgCltrlRequestPojo.getReview_Dt() +"\"," + 
//					"                        \"Receive_Dt\": \"02-04-2022\""+
//					"                    }" + 
//					"                }" + 
//					"            }" + 
//					"          }" + 
//					"        }" ;
			


			    root.put("MessageType", 1200);
			    root.put("ProcCode", "FI0452");

			    ObjectNode fixml = root.putObject("FIXML");

			    // Header
			    ObjectNode header = fixml.putObject("Header");
			    ObjectNode requestHeader = header.putObject("RequestHeader");

			    ObjectNode messageKey = requestHeader.putObject("MessageKey");
			    messageKey.put("RequestUUID", commonUtility.createRequestUUID());
			    messageKey.put("ServiceRequestId", "executeFinacleScript");
			    messageKey.put("ServiceRequestVersion", "10.2");
			    messageKey.put("ChannelId", "UAT");
			    messageKey.set("LanguageId", mapper.createObjectNode());

			    ObjectNode requestMessageInfo = requestHeader.putObject("RequestMessageInfo");
			    requestMessageInfo.put("BankId", "BM3");
			    requestMessageInfo.set("TimeZone", mapper.createObjectNode());
			    requestMessageInfo.set("EntityId", mapper.createObjectNode());
			    requestMessageInfo.set("EntityType", mapper.createObjectNode());
			    requestMessageInfo.set("ArmCorrelationId", mapper.createObjectNode());
			    requestMessageInfo.put("MessageDateTime", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));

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
			    ObjectNode scriptRequest = body.putObject("executeFinacleScriptRequest");

			    ObjectNode inputVO = scriptRequest.putObject("ExecuteFinacleScriptInputVO");
			    inputVO.put("requestId", "FI_LodgeCollateral_LI.scr");

			    ObjectNode customData = scriptRequest.putObject("executeFinacleScript_CustomData");
			    customData.put("Ceiling_Limit", commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn()));
			    customData.put("Collateral_Class", ldgCltrlRequestPojo.getCollateral_Class());
			    customData.put("Collateral_Code", ldgCltrlRequestPojo.getCollateralCode());
			    customData.put("Policy_Amt", commonUtility.millionString(ldgCltrlRequestPojo.getPolicy_Amt()));
			    customData.put("Policy_No", ldgCltrlRequestPojo.getPolicy_No());
			    customData.put("Due_Dt", ldgCltrlRequestPojo.getDue_Dt());
			    customData.put("Last_Val_Date", ldgCltrlRequestPojo.getLast_Val_Date());
			    customData.put("NatureOfCharge", ldgCltrlRequestPojo.getReferenceCode());
			    customData.put("notes", pinstid);
			    customData.put("Surrender_Val", commonUtility.millionString(ldgCltrlRequestPojo.getSecurityValueInMn()));
			    customData.put("Review_Dt", ldgCltrlRequestPojo.getReview_Dt());
			    customData.put("Receive_Dt", "02-04-2022");


		} catch (Exception e) {
			logger.info("lodgeCollateralService.createLICRequestPacket()" + OperationUtillity.traceException(e));
		}
	    return mapper.writeValueAsString(root);
	}

	public String createMutualFundsUnitRequestPacket(MainPojo ldgCltrlRequestPojo, String pinstid) throws JsonProcessingException {
		ObjectMapper mapper = new ObjectMapper();
	    ObjectNode root = mapper.createObjectNode();
//		String rqstPacket = "";
		try {

//			rqstPacket = "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:web=\"http://webservice.fiusb.ci.infosys.com\"><soapenv:Header/><soapenv:Body><web:executeService><arg_0_0><![CDATA[<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
//					+ "    <FIXML" + "        xmlns='http://www.finacle.com/fixml'"
//					+ "        xmlns:xsi='http://www.w3.org/2001/XMLSchema-instance' xsi:schemaLocation='http://www.finacle.com/fixml executeFinacleScript.xsd'>"
//					+ "        <Header>" + "            <RequestHeader>" + "                <MessageKey>"
//					+ "                    <RequestUUID>" + ldgCltrlRequestPojo.getRequestId() + "</RequestUUID>"
//					+ "                    <ServiceRequestId>executeFinacleScript</ServiceRequestId>"
//					+ "                    <ServiceRequestVersion>10.2</ServiceRequestVersion>"
//					+ "                    <ChannelId>CLS</ChannelId>" + "                    <LanguageId></LanguageId>"
//					+ "                </MessageKey>" + "                <RequestMessageInfo>"
//					+ "                    <BankId>BM3</BankId>" + "                    <TimeZone></TimeZone>"
//					+ "                    <EntityId></EntityId>" + "                    <EntityType></EntityType>"
//					+ "                    <ArmCorrelationId></ArmCorrelationId>"
//					+ "                    <MessageDateTime>" + ldgCltrlRequestPojo.getDateAndTime()
//					+ "</MessageDateTime>" + "                </RequestMessageInfo>" + "                <Security>"
//					+ "                    <Token>" + "                        <PasswordToken>"
//					+ "                            <UserId></UserId>"
//					+ "                            <Password></Password>" + "                        </PasswordToken>"
//					+ "                    </Token>" + "                    <FICertToken></FICertToken>"
//					+ "                    <RealUserLoginSessionId></RealUserLoginSessionId>"
//					+ "                    <RealUser></RealUser>" + "                    <RealUserPwd></RealUserPwd>"
//					+ "                    <SSOTransferToken></SSOTransferToken>" + "                </Security>"
//					+ "            </RequestHeader>" + "        </Header>" + "<Body>" + "<executeFinacleScriptRequest>"
//					+ "<ExecuteFinacleScriptInputVO>" + "<requestId>FI_LodgeCollateral_MFU.scr</requestId>"
//					+ "</ExecuteFinacleScriptInputVO>" + "<executeFinacleScript_CustomData>"
//					+ "			<Ceiling_Limit>"
//					+ commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn()) + "</Ceiling_Limit>"
//					+ "			<Collateral_Class>" + ldgCltrlRequestPojo.getCollateral_Class() + "</Collateral_Class>"
//					+ "			<Collateral_Code>" + ldgCltrlRequestPojo.getNameofHoldingStock() + "</Collateral_Code>"
//					+ "			<Unit_Val>" + ldgCltrlRequestPojo.getUnitValue() + "</Unit_Val>" // changed for absolute
////					+ "			<No_Of_Units>" + ldgCltrlRequestPojo.getNoOfUnits() + "</No_Of_Units>"   //commented on 18-2-2025
//					+ "			<No_Of_Units>" + commonUtility.millionString(ldgCltrlRequestPojo.getNoOfUnits())
//					+ "</No_Of_Units>" // passing absolute value
//					+ "			<Due_Dt>" + ldgCltrlRequestPojo.getDue_Dt() + "</Due_Dt>" + "			<Review_Dt>"
//					+ ldgCltrlRequestPojo.getReview_Dt() + "</Review_Dt>" + "			<Last_Val_Date>"
//					+ ldgCltrlRequestPojo.getLast_Val_Date() + "</Last_Val_Date>" + "			<NatureOfCharge>"
//					+ ldgCltrlRequestPojo.getReferenceCode() + "</NatureOfCharge>" + "			<notes1>" + pinstid
//					+ "</notes1>" + "			<notes2>" + pinstid + "</notes2>" + "</executeFinacleScript_CustomData>"
//					+ "</executeFinacleScriptRequest>" + "</Body>" + "</FIXML>"
//					+ "]]></arg_0_0></web:executeService></soapenv:Body></soapenv:Envelope>";
			
//			rqstPacket = "{" + 
//					"    \"MessageType\": \"1200\"," + 
//					"    \"ProcCode\": \"FI0446\"," + 
//					"    \"FIXML\": {" + 
//					"        \"Header\": {" + 
//					"            \"RequestHeader\": {" + 
//					"                \"MessageKey\": {" + 
//					"                    \"RequestUUID\": \""+commonUtility.createRequestUUID()+"\"," + 
//					"                    \"ServiceRequestId\": \"executeFinacleScript\"," + 
//					"                    \"ServiceRequestVersion\": \"10.2\"," + 
//					"                    \"ChannelId\": \"UAT\"," + 
//					"                    \"LanguageId\": {}" + 
//					"                }," + 
//					"                \"RequestMessageInfo\": {" + 
//					"                    \"BankId\": \"BM3\"," + 
//					"                    \"TimeZone\": {}," + 
//					"                    \"EntityId\": {}," + 
//					"                    \"EntityType\": {}," + 
//					"                    \"ArmCorrelationId\": {}," + 
//					"                    \"MessageDateTime\": \""+LocalDateTime.now()+"\"" + 
//					"                }," + 
//					"                \"Security\": {" + 
//					"                    \"Token\": {" + 
//					"                        \"PasswordToken\": {" + 
//					"                            \"UserId\": {}," + 
//					"                            \"Password\": {}" + 
//					"                        }" + 
//					"                    }," + 
//					"                    \"FICertToken\": {}," + 
//					"                    \"RealUserLoginSessionId\": {}," + 
//					"                    \"RealUser\": {}," + 
//					"                    \"RealUserPwd\": {}," + 
//					"                    \"SSOTransferToken\": {}" + 
//					"                }" + 
//					"            }" + 
//					"        }," + 
//					"        \"Body\": {" + 
//					"            \"executeFinacleScriptRequest\": {" + 
//					"                \"ExecuteFinacleScriptInputVO\": {" + 
//					"                    \"requestId\": \"FI_LodgeCollateral_MFU.scr\"" + 
//					"                }," + 
//					"                \"executeFinacleScript_CustomData\": {" + 
//					"                   \"Ceiling_Limit\": \""+ commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn()) +"\"," + 
//					"                    \"Collateral_Class\": \""+ ldgCltrlRequestPojo.getCollateral_Class() +"\"," + 
//					"                    \"Collateral_Code\": \""+ ldgCltrlRequestPojo.getNameofHoldingStock() +"\"," + 
//					"                    \"Unit_Val\": \""+ ldgCltrlRequestPojo.getUnitValue() +"\"," + 
//					"                    \"No_Of_Units\": \""+ commonUtility.millionString(ldgCltrlRequestPojo.getNoOfUnits())+"\"," + 
//					"                    \"Due_Dt\": \""+ ldgCltrlRequestPojo.getDue_Dt() +"\"," + 
//					"                    \"Last_Val_Date\": \""+ ldgCltrlRequestPojo.getLast_Val_Date() +"\"," + 
//					"                    \"NatureOfCharge\": \""+ ldgCltrlRequestPojo.getReferenceCode() +"\"," + 
//					"                    \"notes1\": \""+ pinstid +"\"," + 
//					"                    \"notes2\": \""+ pinstid +"\"," + 
//					"                    \"Review_Dt\": \""+ ldgCltrlRequestPojo.getReview_Dt() +"\"" + 
//					"                }" + 
//					"            }" + 
//					"        }" + 
//					"    }" + 
//					"}" + 
//					"";


		    root.put("MessageType", 1200);
		    root.put("ProcCode", "FI0446");

		    ObjectNode fixml = root.putObject("FIXML");

		    // Header
		    ObjectNode header = fixml.putObject("Header");
		    ObjectNode requestHeader = header.putObject("RequestHeader");

		    ObjectNode messageKey = requestHeader.putObject("MessageKey");
		    messageKey.put("RequestUUID", commonUtility.createRequestUUID());
		    messageKey.put("ServiceRequestId", "executeFinacleScript");
		    messageKey.put("ServiceRequestVersion", "10.2");
		    messageKey.put("ChannelId", "UAT");
		    messageKey.set("LanguageId", mapper.createObjectNode());

		    ObjectNode requestMessageInfo = requestHeader.putObject("RequestMessageInfo");
		    requestMessageInfo.put("BankId", "BM3");
		    requestMessageInfo.set("TimeZone", mapper.createObjectNode());
		    requestMessageInfo.set("EntityId", mapper.createObjectNode());
		    requestMessageInfo.set("EntityType", mapper.createObjectNode());
		    requestMessageInfo.set("ArmCorrelationId", mapper.createObjectNode());
		    requestMessageInfo.put("MessageDateTime", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));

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
		    ObjectNode scriptRequest = body.putObject("executeFinacleScriptRequest");

		    ObjectNode inputVO = scriptRequest.putObject("ExecuteFinacleScriptInputVO");
		    inputVO.put("requestId", "FI_LodgeCollateral_MFU.scr");

		    ObjectNode customData = scriptRequest.putObject("executeFinacleScript_CustomData");
		    customData.put("Ceiling_Limit", commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn()));
		    customData.put("Collateral_Class", ldgCltrlRequestPojo.getCollateral_Class());
		  //  customData.put("Collateral_Code", ldgCltrlRequestPojo.getNameofHoldingStock());
		    customData.put("Collateral_Code", "MDFINR");
		    customData.put("Unit_Val", ldgCltrlRequestPojo.getUnitValue());
		    customData.put("No_Of_Units", commonUtility.millionString(ldgCltrlRequestPojo.getNoOfUnits()));
		    customData.put("Due_Dt", ldgCltrlRequestPojo.getDue_Dt());
		    customData.put("Last_Val_Date", ldgCltrlRequestPojo.getLast_Val_Date());
		    customData.put("NatureOfCharge", ldgCltrlRequestPojo.getReferenceCode());
		    customData.put("notes1", pinstid);
		    customData.put("notes2", pinstid);
		    customData.put("Review_Dt", ldgCltrlRequestPojo.getReview_Dt());

			
		} catch (Exception e) {
			logger.info("lodgeCollateralService.createMutualFundsUnitRequestPacket()"
					+ OperationUtillity.traceException(e));
		}
	    return mapper.writeValueAsString(root);
	}

	public String createOthersRequestPacket(MainPojo ldgCltrlRequestPojo, String pinstid) throws JsonProcessingException {
		
	    ObjectMapper mapper = new ObjectMapper();
	    ObjectNode root = mapper.createObjectNode();
//		String rqstPacket = "";
		try {

//			rqstPacket = "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:web=\"http://webservice.fiusb.ci.infosys.com\"><soapenv:Header/><soapenv:Body><web:executeService><arg_0_0><![CDATA[<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
//					+ "<FIXML" + "        xmlns='http://www.finacle.com/fixml'"
//					+ "        xmlns:xsi='http://www.w3.org/2001/XMLSchema-instance' xsi:schemaLocation='http://www.finacle.com/fixml executeFinacleScript.xsd'>"
//					+ "        <Header>" + "            <RequestHeader>" + "                <MessageKey>"
//					+ "                    <RequestUUID>" + ldgCltrlRequestPojo.getRequestId() + "</RequestUUID>"
//					+ "                    <ServiceRequestId>executeFinacleScript</ServiceRequestId>"
//					+ "                    <ServiceRequestVersion>10.2</ServiceRequestVersion>"
//					+ "                    <ChannelId>CLS</ChannelId>" + "                    <LanguageId></LanguageId>"
//					+ "                </MessageKey>" + "                <RequestMessageInfo>"
//					+ "                    <BankId>BM3</BankId>" + "                    <TimeZone></TimeZone>"
//					+ "                    <EntityId></EntityId>" + "                    <EntityType></EntityType>"
//					+ "                    <ArmCorrelationId></ArmCorrelationId>"
//					+ "                    <MessageDateTime>" + ldgCltrlRequestPojo.getDateAndTime()
//					+ "</MessageDateTime>" + "                </RequestMessageInfo>" + "                <Security>"
//					+ "                    <Token>" + "                        <PasswordToken>"
//					+ "                            <UserId></UserId>"
//					+ "                            <Password></Password>" + "                        </PasswordToken>"
//					+ "                    </Token>" + "                    <FICertToken></FICertToken>"
//					+ "                    <RealUserLoginSessionId></RealUserLoginSessionId>"
//					+ "                    <RealUser></RealUser>" + "                    <RealUserPwd></RealUserPwd>"
//					+ "                    <SSOTransferToken></SSOTransferToken>" + "                </Security>"
//					+ "            </RequestHeader>" + "        </Header>" + "<Body>" + "<executeFinacleScriptRequest>"
//					+ "<ExecuteFinacleScriptInputVO>" + "          <requestId>FI_LodgeCollateral_Oth.scr</requestId>"
//					+ "</ExecuteFinacleScriptInputVO>" + "<executeFinacleScript_CustomData>"
//					+ "          			<Ceiling_Limit>"
//					+ commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn()) + "</Ceiling_Limit>"
//					+ "					<Collateral_Class>" + ldgCltrlRequestPojo.getCollateral_Class()
//					+ "</Collateral_Class>" + "					<Collateral_Code>"
//					+ ldgCltrlRequestPojo.getCollateralCode() + "</Collateral_Code>" + "					<Due_Dt>"
//					+ ldgCltrlRequestPojo.getDue_Dt() + "</Due_Dt>" + "					<Last_Val_Date>"
//					+ ldgCltrlRequestPojo.getLast_Val_Date() + "</Last_Val_Date>"
//					+ "					<NatureOfCharge>" + ldgCltrlRequestPojo.getReferenceCode() + "</NatureOfCharge>"
//					+ "					<notes>" + pinstid + "</notes>" + "					<Collateral_Value>"
//					+ commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn()) + "</Collateral_Value>"
////					+ "			       <Receive_Dt>" + OperationUtillity.getSystemDateFormat()+ "</Receive_Dt>"  //merge sysdate on LIVE
//					+ "			      <Receive_Dt>02-04-2022</Receive_Dt>" // uat pass hardcoded
//					+ "					<Review_Dt>" + ldgCltrlRequestPojo.getReview_Dt() + "</Review_Dt>"
//					+ "</executeFinacleScript_CustomData>" + "</executeFinacleScriptRequest>" + "</Body>" + "</FIXML>"
//					+ "]]></arg_0_0></web:executeService></soapenv:Body></soapenv:Envelope>";
			
//			rqstPacket = "{" + 
//					"        \"MessageType\": \"1200\"," + 
//					"        \"ProcCode\": \"FI0450\"," + 
//					"        \"FIXML\": {" + 
//					"            \"Header\": {" + 
//					"                \"RequestHeader\": {" + 
//					"                    \"MessageKey\": {" + 
//					"                    \"RequestUUID\": \""+commonUtility.createRequestUUID()+"\"," + 
//					"                        \"ServiceRequestId\": \"executeFinacleScript\"," + 
//					"                        \"ServiceRequestVersion\": \"10.2\"," + 
//					"                        \"ChannelId\": \"UAT\"," + 
//					"                        \"LanguageId\": {}" + 
//					"                    }," + 
//					"                    \"RequestMessageInfo\": {" + 
//					"                        \"BankId\": \"BM3\"," + 
//					"                        \"TimeZone\": {}," + 
//					"                        \"EntityId\": {}," + 
//					"                        \"EntityType\": {}," + 
//					"                        \"ArmCorrelationId\": {}," + 
//					"                    \"MessageDateTime\": \""+LocalDateTime.now()+"\"" + 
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
//					"                \"executeFinacleScriptRequest\": {" + 
//					"                    \"ExecuteFinacleScriptInputVO\": {" + 
//					"                        \"requestId\": \"FI_LodgeCollateral_Oth.scr\"" + 
//					"                    }," + 
//					"                    \"executeFinacleScript_CustomData\": {" + 
//					"                   \"Ceiling_Limit\": \""+ commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn()) +"\"," + 
//					"                    \"Collateral_Class\": \""+ ldgCltrlRequestPojo.getCollateral_Class()+"\"," + 
//					"                    \"Collateral_Code\": \""+ ldgCltrlRequestPojo.getCollateralCode() +"\"," + 
//					"                    \"Due_Dt\": \""+ ldgCltrlRequestPojo.getDue_Dt() +"\"," + 
//					"                    \"Last_Val_Date\": \""+ ldgCltrlRequestPojo.getLast_Val_Date() +"\"," + 
//					"                    \"NatureOfCharge\": \""+ ldgCltrlRequestPojo.getReferenceCode() +"\"," + 
//					"                    \"notes\": \""+ pinstid +"\"," + 
//					"                    \"Collateral_Value\": \""+ commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn()) +"\"," +
//					"                    \"Review_Dt\": \""+ ldgCltrlRequestPojo.getReview_Dt() +"\"," +
//					"                    \"Receive_Dt\": \"02-04-2022\""+
//					"                    }" + 
//					"                }" + 
//					"            }" + 
//					"        }" + 
//					"    }" ;


		    root.put("MessageType", 1200);
		    root.put("ProcCode", "FI0450");

		    ObjectNode fixml = root.putObject("FIXML");

		    // Header
		    ObjectNode header = fixml.putObject("Header");
		    ObjectNode requestHeader = header.putObject("RequestHeader");

		    ObjectNode messageKey = requestHeader.putObject("MessageKey");
		    messageKey.put("RequestUUID", commonUtility.createRequestUUID());
		    messageKey.put("ServiceRequestId", "executeFinacleScript");
		    messageKey.put("ServiceRequestVersion", "10.2");
		    messageKey.put("ChannelId", "UAT");
		    messageKey.set("LanguageId", mapper.createObjectNode());

		    ObjectNode requestMessageInfo = requestHeader.putObject("RequestMessageInfo");
		    requestMessageInfo.put("BankId", "BM3");
		    requestMessageInfo.set("TimeZone", mapper.createObjectNode());
		    requestMessageInfo.set("EntityId", mapper.createObjectNode());
		    requestMessageInfo.set("EntityType", mapper.createObjectNode());
		    requestMessageInfo.set("ArmCorrelationId", mapper.createObjectNode());
		    requestMessageInfo.put("MessageDateTime", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));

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
		    ObjectNode scriptRequest = body.putObject("executeFinacleScriptRequest");

		    ObjectNode inputVO = scriptRequest.putObject("ExecuteFinacleScriptInputVO");
		    inputVO.put("requestId", "FI_LodgeCollateral_Oth.scr");

		    ObjectNode customData = scriptRequest.putObject("executeFinacleScript_CustomData");
		    customData.put("Ceiling_Limit", commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn()));
		    customData.put("Collateral_Class", ldgCltrlRequestPojo.getCollateral_Class());
		    customData.put("Collateral_Code", ldgCltrlRequestPojo.getCollateralCode());
		    customData.put("Due_Dt", ldgCltrlRequestPojo.getDue_Dt());
		    customData.put("Last_Val_Date", ldgCltrlRequestPojo.getLast_Val_Date());
		    customData.put("NatureOfCharge", ldgCltrlRequestPojo.getReferenceCode());
		    customData.put("notes", pinstid);
		    customData.put("Collateral_Value", commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn()));
		    customData.put("Review_Dt", ldgCltrlRequestPojo.getReview_Dt());
		    customData.put("Receive_Dt", "02-04-2022");

			
		} catch (Exception e) {
			logger.info("lodgeCollateralService.createOthersRequestPacket()" + OperationUtillity.traceException(e));
		}
	    return mapper.writeValueAsString(root);
	}

	public String createTSRequestPacket(String pinstid, MainPojo ldgCltrlRequestPojo) throws JsonProcessingException {
//		String rqstPacket = "";
		 ObjectMapper mapper = new ObjectMapper();
		  ObjectNode root = mapper.createObjectNode();
		  
		try {

//			rqstPacket = "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:web=\"http://webservice.fiusb.ci.infosys.com\"><soapenv:Header/><soapenv:Body><web:executeService><arg_0_0><![CDATA[<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
//					+ "<FIXML" + "        xmlns='http://www.finacle.com/fixml'"
//					+ "        xmlns:xsi='http://www.w3.org/2001/XMLSchema-instance' xsi:schemaLocation='http://www.finacle.com/fixml executeFinacleScript.xsd'>"
//					+ "        <Header>" + "            <RequestHeader>" + "                <MessageKey>"
//					+ "                    <RequestUUID>" + ldgCltrlRequestPojo.getRequestId() + "</RequestUUID>"
//					+ "                    <ServiceRequestId>executeFinacleScript</ServiceRequestId>"
//					+ "                    <ServiceRequestVersion>10.2</ServiceRequestVersion>"
//					+ "                    <ChannelId>CLS</ChannelId>" + "                    <LanguageId></LanguageId>"
//					+ "                </MessageKey>" + "                <RequestMessageInfo>"
//					+ "                    <BankId>BM3</BankId>" + "                    <TimeZone></TimeZone>"
//					+ "                    <EntityId></EntityId>" + "                    <EntityType></EntityType>"
//					+ "                    <ArmCorrelationId></ArmCorrelationId>"
//					+ "                    <MessageDateTime>" + ldgCltrlRequestPojo.getDateAndTime()
//					+ "</MessageDateTime>" + "                </RequestMessageInfo>" + "                <Security>"
//					+ "                    <Token>" + "                        <PasswordToken>"
//					+ "                            <UserId></UserId>"
//					+ "                            <Password></Password>" + "                        </PasswordToken>"
//					+ "                    </Token>" + "                    <FICertToken></FICertToken>"
//					+ "                    <RealUserLoginSessionId></RealUserLoginSessionId>"
//					+ "                    <RealUser></RealUser>" + "                    <RealUserPwd></RealUserPwd>"
//					+ "                    <SSOTransferToken></SSOTransferToken>" + "                </Security>"
//					+ "            </RequestHeader>" + "        </Header>" + "<Body>" + "<executeFinacleScriptRequest>"
//					+ "<ExecuteFinacleScriptInputVO>" + "			<requestId>FI_LodgeCollateral_TS.scr</requestId>"
//					+ "</ExecuteFinacleScriptInputVO>" + "<executeFinacleScript_CustomData>"
//					+ "				<Ceiling_Limit>"
//					+ commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn()) + "</Ceiling_Limit>"
//					+ "				<Collateral_Class>" + ldgCltrlRequestPojo.getCollateral_Class()
//					+ "</Collateral_Class>" + "				<Collateral_Code>"
//					+ ldgCltrlRequestPojo.getNameofHoldingStock() + "</Collateral_Code>" + "				<Unit_Val>"
//					+ ldgCltrlRequestPojo.getUnitValue() + "</Unit_Val>	"
////					+ "				<No_Of_Units>" + ldgCltrlRequestPojo.getNoOfUnits() + "</No_Of_Units>" 
//					+ "				<No_Of_Units>" + commonUtility.millionString(ldgCltrlRequestPojo.getNoOfUnits())
//					+ "</No_Of_Units>" + "				<Due_Dt>" + ldgCltrlRequestPojo.getDue_Dt() + "</Due_Dt>"
//					+ "				<Last_Val_Date>" + ldgCltrlRequestPojo.getLast_Val_Date() + "</Last_Val_Date>"
//					+ "				<NatureOfCharge>" + ldgCltrlRequestPojo.getReferenceCode() + "</NatureOfCharge>"
//					+ "				<notes1>" + pinstid + "</notes1>" + "				<notes2>" + pinstid
//					+ "</notes2>" + "				<Review_Dt>" + ldgCltrlRequestPojo.getReview_Dt() + "</Review_Dt>"
//					+ "</executeFinacleScript_CustomData>" + "</executeFinacleScriptRequest>" + "</Body>" + "</FIXML>"
//					+ "]]></arg_0_0></web:executeService></soapenv:Body></soapenv:Envelope>";
			
//			rqstPacket = "{" + 
//					"    \"MessageType\": \"1200\"," + 
//					"    \"ProcCode\": \"FI0449\"," + 
//					"    \"FIXML\": {" + 
//					"        \"Header\": {" + 
//					"            \"RequestHeader\": {" + 
//					"                \"MessageKey\": {" + 
//					"                    \"RequestUUID\": \""+commonUtility.createRequestUUID()+"\"," + 
//					"                    \"ServiceRequestId\": \"executeFinacleScript\"," + 
//					"                    \"ServiceRequestVersion\": \"10.2\"," + 
//					"                    \"ChannelId\": \"UAT\"," + 
//					"                    \"LanguageId\": {}" + 
//					"                }," + 
//					"                \"RequestMessageInfo\": {" + 
//					"                    \"BankId\": \"BM3\"," + 
//					"                    \"TimeZone\": {}," + 
//					"                    \"EntityId\": {}," + 
//					"                    \"EntityType\": {}," + 
//					"                    \"ArmCorrelationId\": {}," + 
//					"                    \"MessageDateTime\": \""+LocalDateTime.now()+"\"" + 
//					"                }," + 
//					"                \"Security\": {" + 
//					"                    \"Token\": {" + 
//					"                        \"PasswordToken\": {" + 
//					"                            \"UserId\": {}," + 
//					"                            \"Password\": {}" + 
//					"                        }" + 
//					"                    }," + 
//					"                    \"FICertToken\": {}," + 
//					"                    \"RealUserLoginSessionId\": {}," + 
//					"                    \"RealUser\": {}," + 
//					"                    \"RealUserPwd\": {}," + 
//					"                    \"SSOTransferToken\": {}" + 
//					"                }" + 
//					"            }" + 
//					"        }," + 
//					"        \"Body\": {" + 
//					"            \"executeFinacleScriptRequest\": {" + 
//					"                \"ExecuteFinacleScriptInputVO\": {" + 
//					"                    \"requestId\": \"FI_LodgeCollateral_TS.scr\"" + 
//					"                }," + 
//					"                \"executeFinacleScript_CustomData\": {" + 
//					"                    \"Ceiling_Limit\": \""+ commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn()) +"\"," + 
//					"                    \"Collateral_Class\": \""+ ldgCltrlRequestPojo.getCollateral_Class()+"\"," + 
//					"                    \"Collateral_Code\": \""+ ldgCltrlRequestPojo.getNameofHoldingStock() +"\"," + 
//					"                    \"Unit_Val\": \""+ ldgCltrlRequestPojo.getUnitValue() +"\"," + 
//					"                    \"No_Of_Units\": \"" + commonUtility.millionString(ldgCltrlRequestPojo.getNoOfUnits())+"\"," + 
//					"                    \"Due_Dt\": \""+ ldgCltrlRequestPojo.getDue_Dt() + "\"," + 
//					"                    \"Last_Val_Date\": \""+ ldgCltrlRequestPojo.getLast_Val_Date() + "\"," + 
//					"                    \"NatureOfCharge\": \""+ ldgCltrlRequestPojo.getReferenceCode() +"\"," + 
//					"                    \"notes1\": \""+ pinstid +"\"," + 
//					"                    \"notes2\": \""+ pinstid +"\"," + 
//					"                    \"Review_Dt\": \""+ ldgCltrlRequestPojo.getReview_Dt() + "\"" + 
//					"                }" + 
//					"            }" + 
//					"        }" + 
//					"    }" + 
//					"}" + 
//					"";


			    root.put("MessageType", 1200);
			    root.put("ProcCode", "FI0449");

			    ObjectNode fixml = root.putObject("FIXML");

			    // Header
			    ObjectNode header = fixml.putObject("Header");
			    ObjectNode requestHeader = header.putObject("RequestHeader");

			    ObjectNode messageKey = requestHeader.putObject("MessageKey");
			    messageKey.put("RequestUUID", commonUtility.createRequestUUID());
			    messageKey.put("ServiceRequestId", "executeFinacleScript");
			    messageKey.put("ServiceRequestVersion", "10.2");
			    messageKey.put("ChannelId", "UAT");
			    messageKey.set("LanguageId", mapper.createObjectNode());

			    ObjectNode requestMessageInfo = requestHeader.putObject("RequestMessageInfo");
			    requestMessageInfo.put("BankId", "BM3");
			    requestMessageInfo.set("TimeZone", mapper.createObjectNode());
			    requestMessageInfo.set("EntityId", mapper.createObjectNode());
			    requestMessageInfo.set("EntityType", mapper.createObjectNode());
			    requestMessageInfo.set("ArmCorrelationId", mapper.createObjectNode());
			    requestMessageInfo.put("MessageDateTime", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));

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
			    ObjectNode scriptRequest = body.putObject("executeFinacleScriptRequest");

			    ObjectNode inputVO = scriptRequest.putObject("ExecuteFinacleScriptInputVO");
			    inputVO.put("requestId", "FI_LodgeCollateral_TS.scr");

			    ObjectNode customData = scriptRequest.putObject("executeFinacleScript_CustomData");
			    customData.put("Ceiling_Limit", commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn()));
			    customData.put("Collateral_Class", ldgCltrlRequestPojo.getCollateral_Class());
			  //  customData.put("Collateral_Code", ldgCltrlRequestPojo.getNameofHoldingStock());  ICO-11849
			    customData.put("Collateral_Code", "TDFINR");
			    customData.put("Unit_Val", ldgCltrlRequestPojo.getUnitValue());
			    customData.put("No_Of_Units", commonUtility.millionString(ldgCltrlRequestPojo.getNoOfUnits()));
			    customData.put("Due_Dt", ldgCltrlRequestPojo.getDue_Dt());
			    customData.put("Last_Val_Date", ldgCltrlRequestPojo.getLast_Val_Date());
			    customData.put("NatureOfCharge", ldgCltrlRequestPojo.getReferenceCode());
			    customData.put("notes1", pinstid);
			    customData.put("notes2", pinstid);
			    customData.put("Review_Dt", ldgCltrlRequestPojo.getReview_Dt());

						
		} catch (Exception e) {
			logger.info("lodgeCollateralService.createTSRequestPacket()" + OperationUtillity.traceException(e));
		}
	    return mapper.writeValueAsString(root);
	}

	public String createIMMRequestPacket(String pinstid, MainPojo ldgCltrlRequestPojo) throws JsonProcessingException {
	    ObjectMapper mapper = new ObjectMapper();
	    ObjectNode root = mapper.createObjectNode();
//		String rqstPacket = "";
		String Assessed_Value = "";
		String Market_Value = "";
		String Invoice_Value = "";
		String writtenDownValue = "";
		String addressLine1 = ldgCltrlRequestPojo.getAddressLine1() + ", " + ldgCltrlRequestPojo.getArea();
		String addressLine2 = ldgCltrlRequestPojo.getRoad() + ", " + ldgCltrlRequestPojo.getLandmark();
		String stateCode = ldgCltrlRequestPojo.getAddressCode().getStateCode();
		String cityCode = ldgCltrlRequestPojo.getAddressCode().getCityCode();
		String apportionedValueInString = ldgCltrlRequestPojo.getValue();

		String fromDerivedVal = "".equalsIgnoreCase(ldgCltrlRequestPojo.getFromDeriveVal())
				? ldgCltrlRequestPojo.getFromDeriveVal()
				: ldgCltrlRequestPojo.getFromDeriveVal().substring(0, 1);

		// new changes - JIRA 10199
		if ("A".equalsIgnoreCase(fromDerivedVal)) {
			Assessed_Value = commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn());
			logger.info("Assessed_Value---" + Assessed_Value);
		} else if ("M".equalsIgnoreCase(fromDerivedVal)) {
			Market_Value = commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn());
			logger.info("Market_Value---" + Market_Value);
		} else if ("I".equalsIgnoreCase(fromDerivedVal)) {
			Invoice_Value = commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn());
			logger.info("Invoice_Value---" + Invoice_Value);
		} else if ("W".equalsIgnoreCase(fromDerivedVal)) {
			writtenDownValue = commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn());
			logger.info("writtenDownValue---" + writtenDownValue);
		}

		if (!apportionedValueInString.equalsIgnoreCase("0") || !apportionedValueInString.equalsIgnoreCase("")) {
			apportionedValueInString = commonUtility.millionString(apportionedValueInString);
		}

		if ((!"".equals(addressLine1)) && (!addressLine1.equals(null)) && ((addressLine1.length() > 45))) {
			addressLine1 = addressLine1.substring(0, 45);
		}
		if ((!"".equals(addressLine2)) && (!addressLine2.equals(null)) && ((addressLine2.length() > 45))) {
			addressLine2 = addressLine2.substring(0, 45);
		}

		try {

//			rqstPacket = "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:web=\"http://webservice.fiusb.ci.infosys.com\"><soapenv:Header/><soapenv:Body><web:executeService><arg_0_0><![CDATA[<FIXML xmlns=\"http://www.finacle.com/fixml\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\"><Header>"
//					+ "      <RequestHeader>" + "         <MessageKey>" + "            <ChannelId>CLS</ChannelId>"
//					+ "            <LanguageId></LanguageId>" + "            <RequestUUID>"
//					+ commonUtility.createRequestUUID() + "</RequestUUID>"
//					+ "            <ServiceRequestId>executeFinacleScript</ServiceRequestId>"
//					+ "            <ServiceRequestVersion>10.2</ServiceRequestVersion>" + "         </MessageKey>"
//					+ "         <RequestMessageInfo>" + "            <ArmCorrelationId></ArmCorrelationId>"
//					+ "            <BankId>BM3</BankId>" + "            <EntityId></EntityId>"
//					+ "            <EntityType></EntityType>" + "            <MessageDateTime>" + LocalDateTime.now()
//					+ "</MessageDateTime>" + "            <TimeZone></TimeZone>" + "         </RequestMessageInfo>"
//					+ "         <Security>" + "            <FICertToken></FICertToken>"
//					+ "            <SSOTransferToken></SSOTransferToken>" + "            <RealUser></RealUser>"
//					+ "            <RealUserLoginSessionId></RealUserLoginSessionId>"
//					+ "            <RealUserPwd></RealUserPwd>" + "            <Token>"
//					+ "               <passwordToken>" + "                  <password></password>"
//					+ "                  <userId></userId>" + "               </passwordToken>" + "            </Token>"
//					+ "         </Security>" + "      </RequestHeader>" + "   </Header><Body>"
//					+ "      <executeFinacleScriptRequest>" + "         <ExecuteFinacleScriptInputVO>"
//					+ "            <requestId>FI_LodgeCollateral_Immov.scr</requestId>"
//					+ "         </ExecuteFinacleScriptInputVO>" + "         <executeFinacleScript_CustomData>"
//					+ "            <Address_Line1>" + commonUtility.removeSpecialCharacters(addressLine1)
//					+ "</Address_Line1>" + "            <Address_Line2>"
//					+ commonUtility.removeSpecialCharacters(addressLine2) + "</Address_Line2>"
//					+ "            <Address_Line3>" + ldgCltrlRequestPojo.getCity() + "</Address_Line3>" +
////					"            <Assessed_Value>"+commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn())+"</Assessed_Value>" + 
//					"            <Built_Area></Built_Area>" +
////					"            <Ceiling_Limit>"+ldgCltrlRequestPojo.getSecurityValueInMn()+"</Ceiling_Limit>" +  //commented - 26/12/2024
//					"            <Ceiling_Limit>"
//					+ commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn()) + "</Ceiling_Limit>" +
////					"            <Charge_Amount>"+ldgCltrlRequestPojo.getValue()+"</Charge_Amount>" + //CHANGED
//					"            <Charge_Amount>" + ldgCltrlRequestPojo.getSecurityValueInMn() + "</Charge_Amount>" + // column
//																														// SEC_VAL_IN_MN
//					"            <City>" + cityCode + "</City>" + "            <Collateral_Class>"
//					+ ldgCltrlRequestPojo.getCollateral_Class() + "</Collateral_Class>"
//					+ "            <Collateral_Code>" + ldgCltrlRequestPojo.getCollateralCode() + "</Collateral_Code>"
//					+ "            <Collateral_Group>01RES</Collateral_Group>" + "            <Collateral_Value>"
//					+ commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn()) + "</Collateral_Value>"
//					+ "            <DueDate_For_Visit>05-12-2017</DueDate_For_Visit>" +
////					"            <Due_Date>02-04-2022</Due_Date>" +   //FOU UAT AND SYSDATE FOR LIVE
//					"            <Due_Date>" + ldgCltrlRequestPojo.getDue_Dt() + "</Due_Date>"
//					+ "            <From_Deried_Value>" + fromDerivedVal + "</From_Deried_Value>"
//					+ "            <Assessed_Value>" + Assessed_Value + "</Assessed_Value>" + // new changes - JIRA
//																								// 10199
//					"            <Market_Value>" + Market_Value + "</Market_Value>" + "            <Invoice_Value>"
//					+ Invoice_Value + "</Invoice_Value>" + "            <writtenDownValue>" + writtenDownValue
//					+ "</writtenDownValue>" + "            <Inspected_Value>"
//					+ commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn()) + "</Inspected_Value>" +
////					"            <Inspection_Type>L&amp;B</Inspection_Type>" + 
//					"            <Inspection_Type>&amp;</Inspection_Type>" +
////					"            <Last_Valuation_Date>05-12-2017</Last_Valuation_Date>" + 
//					"            <Last_Valuation_Date>" + ldgCltrlRequestPojo.getLast_Val_Date()
//					+ "</Last_Valuation_Date>" + "            <Nature_Of_Charge>"
//					+ ldgCltrlRequestPojo.getReferenceCode() + "</Nature_Of_Charge>" + "            <Notes>" + pinstid
//					+ "</Notes>" + "            <Particular_AddressLine1>"
//					+ commonUtility.removeSpecialCharacters(addressLine1) + "</Particular_AddressLine1>"
//					+ "            <Particular_AddressLine2>" + commonUtility.removeSpecialCharacters(addressLine2)
//					+ "</Particular_AddressLine2>" + "            <Particular_City>" + cityCode + "</Particular_City>"
//					+ "            <Particular_Notes>" + pinstid + "</Particular_Notes>"
//					+ "            <Particular_PostalCode>" + ldgCltrlRequestPojo.getPincode()
//					+ "</Particular_PostalCode>" + "            <Particular_State>" + stateCode + "</Particular_State>"
//					+ "            <Postal_Code>" + ldgCltrlRequestPojo.getPincode() + "</Postal_Code>"
//					+ "            <Property_Doc_No>" + ldgCltrlRequestPojo.getUcc_Based_CustId() + "</Property_Doc_No>"
//					+ "            <Property_Owner>" + (ldgCltrlRequestPojo.getPropertyowner()).replaceAll("&", "&amp;")
//					+ "</Property_Owner>" + "            <Receipt_Date>05-12-2017</Receipt_Date>" +
//					// " <Received_Date>"+ldgCltrlRequestPojo.getReceive_Dt()+"</Received_Date>" +
//					// // FOR LIVE
//					"            <Received_Date>02-04-2022</Received_Date>" + // FOR UAT
//					"            <Registration_Auth>SUB REGISTER</Registration_Auth>"
//					+ "            <Registration_Date>05-12-2017</Registration_Date>" + "            <Review_Date>"
//					+ ldgCltrlRequestPojo.getReview_Dt() + "</Review_Date>" + "            <State>" + stateCode
//					+ "</State>" + "            <Visit_Date>05-12-2017</Visit_Date>"
//					+ "         </executeFinacleScript_CustomData>" + "      </executeFinacleScriptRequest>"
//					+ "   </Body></FIXML>]]></arg_0_0></web:executeService></soapenv:Body></soapenv:Envelope>";
			
//			rqstPacket = "{" + 
//					"        \"MessageType\": 1200," + 
//					"        \"ProcCode\": \"FI0453\"," + 
//					"        \"FIXML\": {" + 
//					"            \"Header\": {" + 
//					"                \"RequestHeader\": {" + 
//					"                    \"MessageKey\": {" + 
//					"                        \"ChannelId\": \"CLS\"," + 
//					"                        \"LanguageId\": {}," + 
//					"                        \"RequestUUID\": \""+commonUtility.createRequestUUID()+"\"," + 
//					"                        \"ServiceRequestId\": \"executeFinacleScript\"," + 
//					"                        \"ServiceRequestVersion\": 10.2" + 
//					"                    }," + 
//					"                    \"RequestMessageInfo\": {" + 
//					"                        \"ArmCorrelationId\": {}," + 
//					"                        \"BankId\": \"BM3\"," + 
//					"                        \"EntityId\": {}," + 
//					"                        \"EntityType\": {}," + 
//					"                        \"MessageDateTime\": \""+LocalDateTime.now()+"\"," + 
//					"                        \"TimeZone\": {}" + 
//					"                    }," + 
//					"                    \"Security\": {" + 
//					"                        \"FICertToken\": {}," + 
//					"                        \"SSOTransferToken\": {}," + 
//					"                        \"RealUser\": {}," + 
//					"                        \"RealUserLoginSessionId\": {}," + 
//					"                        \"RealUserPwd\": {}," + 
//					"                        \"Token\": {" + 
//					"                            \"passwordToken\": {" + 
//					"                                \"password\": {}," + 
//					"                                \"userId\": {}" + 
//					"                            }" + 
//					"                        }" + 
//					"                    }" + 
//					"                }" + 
//					"            }," + 
//					"            \"Body\": {" + 
//					"                \"executeFinacleScriptRequest\": {" + 
//					"                    \"ExecuteFinacleScriptInputVO\": {" + 
//					"                        \"requestId\": \"FI_LodgeCollateral_Immov.scr\"" + 
//					"                    }," + 
//					"                    \"executeFinacleScript_CustomData\": {" + 
//					"                        \"Address_Line1\": \""+ commonUtility.removeSpecialCharacters(addressLine1)+"\"," + 
//					"                        \"Address_Line2\": \""+ commonUtility.removeSpecialCharacters(addressLine2)+"\"," + 
//					"                        \"Address_Line3\": \""+ ldgCltrlRequestPojo.getCity() +"\"," + 
//					"                        \"Assessed_Value\": \""+ Assessed_Value +"\"," +   
//					"                        \"Built_Area\": {}," + 
//					"                        \"Ceiling_Limit\": "+ commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn()) +"," + 
//					"                        \"Charge_Amount\": "+ ldgCltrlRequestPojo.getSecurityValueInMn() +"," + 
//					"                        \"City\": \""+ cityCode +"\"," + 
//					"                        \"Collateral_Class\": \""+ ldgCltrlRequestPojo.getCollateral_Class() +"\"," + 
//					"                        \"Collateral_Code\": \""+ ldgCltrlRequestPojo.getCollateralCode() +"\"," + 
//					"                        \"Collateral_Group\": \"01RES\"," + 
//					"                        \"Collateral_Value\": "+ commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn()) +"," + 
//					"                        \"DueDate_For_Visit\": \"05-12-2017\"," + 
//					"                        \"Due_Date\": \""+ ldgCltrlRequestPojo.getDue_Dt() +"\"," + 
//					"                        \"From_Deried_Value\": \""+ fromDerivedVal +"\"," + 
//					"                        \"Inspected_Value\": "+ commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn()) +"," + 
//					"                        \"Inspection_Type\": \"&amp;\"," + 
//					"                        \"Last_Valuation_Date\": \""+ ldgCltrlRequestPojo.getLast_Val_Date()+"\"," + 
//					"                        \"Nature_Of_Charge\": {}," + 
//					"                        \"Notes\": \""+pinstid+"\"," + 
//					"                        \"Particular_AddressLine1\": \""+ commonUtility.removeSpecialCharacters(addressLine1) +"\"," + 
//					"                        \"Particular_AddressLine2\": \""+ commonUtility.removeSpecialCharacters(addressLine2) +" \"," + 
//					"                        \"Particular_City\": \"" + cityCode +"\"," + 
//					"                        \"Particular_Notes\": \""+pinstid+"\"," + 
//					"                        \"Particular_PostalCode\": " + ldgCltrlRequestPojo.getPincode()+"," + 
//					"                        \"Particular_State\": \""+ stateCode +"\"," + 
//					"                        \"Postal_Code\": "+ ldgCltrlRequestPojo.getPincode() +"," + 
//					"                        \"Property_Doc_No\": " + ldgCltrlRequestPojo.getUcc_Based_CustId() +"," + 
//					"                        \"Property_Owner\": \""+ (ldgCltrlRequestPojo.getPropertyowner()).replaceAll("&", "&amp;")+"\"," + 
//					"                        \"Receipt_Date\": \"05-12-2017\"," + 
//					"                        \"Received_Date\": \"02-04-2022\"," + 
//					"                        \"Registration_Auth\": \"SUB REGISTER\"," + 
//					"                        \"Registration_Date\": \"05-12-2017\"," + 
//					"                        \"Review_Date\": \""+ ldgCltrlRequestPojo.getReview_Dt() +"\"," + 
//					"                        \"State\": \""+ stateCode+"\"," + 
//					"                        \"Visit_Date\": \"05-12-2017\"" + 
//					"                    }" + 
//					"                }" + 
//					"            }" + 
//					"        }" + 
//					"    }" + 
//					"";
			


		    root.put("MessageType", 1200);
		    root.put("ProcCode", "FI0453");

		    ObjectNode fixml = root.putObject("FIXML");

		    // Header
		    ObjectNode header = fixml.putObject("Header");
		    ObjectNode requestHeader = header.putObject("RequestHeader");

		    ObjectNode messageKey = requestHeader.putObject("MessageKey");
		    messageKey.put("ChannelId", "CLS");
		    messageKey.set("LanguageId", mapper.createObjectNode());
		    messageKey.put("RequestUUID", commonUtility.createRequestUUID());
		    messageKey.put("ServiceRequestId", "executeFinacleScript");
		    messageKey.put("ServiceRequestVersion", 10.2);

		    ObjectNode requestMessageInfo = requestHeader.putObject("RequestMessageInfo");
		    requestMessageInfo.set("ArmCorrelationId", mapper.createObjectNode());
		    requestMessageInfo.put("BankId", "BM3");
		    requestMessageInfo.set("EntityId", mapper.createObjectNode());
		    requestMessageInfo.set("EntityType", mapper.createObjectNode());
		    requestMessageInfo.put("MessageDateTime", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
		    requestMessageInfo.set("TimeZone", mapper.createObjectNode());

		    ObjectNode security = requestHeader.putObject("Security");
		    security.set("FICertToken", mapper.createObjectNode());
		    security.set("SSOTransferToken", mapper.createObjectNode());
		    security.set("RealUser", mapper.createObjectNode());
		    security.set("RealUserLoginSessionId", mapper.createObjectNode());
		    security.set("RealUserPwd", mapper.createObjectNode());

		    ObjectNode token = security.putObject("Token");
		    ObjectNode passwordToken = token.putObject("passwordToken");
		    passwordToken.set("password", mapper.createObjectNode());
		    passwordToken.set("userId", mapper.createObjectNode());

		    // Body
		    ObjectNode body = fixml.putObject("Body");
		    ObjectNode scriptRequest = body.putObject("executeFinacleScriptRequest");

		    ObjectNode inputVO = scriptRequest.putObject("ExecuteFinacleScriptInputVO");
		    inputVO.put("requestId", "FI_LodgeCollateral_Immov.scr");

		    ObjectNode customData = scriptRequest.putObject("executeFinacleScript_CustomData");
		    customData.put("Address_Line1", commonUtility.removeSpecialCharacters(addressLine1));
		    customData.put("Address_Line2", commonUtility.removeSpecialCharacters(addressLine2));
		    customData.put("Address_Line3", ldgCltrlRequestPojo.getCity());
		    customData.put("Assessed_Value", Assessed_Value);
		    customData.set("Built_Area", mapper.createObjectNode());
		    customData.put("Ceiling_Limit", commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn()));
		    customData.put("Charge_Amount", ldgCltrlRequestPojo.getSecurityValueInMn());
		    customData.put("City", cityCode);
		    customData.put("Collateral_Class", ldgCltrlRequestPojo.getCollateral_Class());
		    customData.put("Collateral_Code", ldgCltrlRequestPojo.getCollateralCode());
		    customData.put("Collateral_Group", "01RES");
		    customData.put("Collateral_Value", commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn()));
		    customData.put("DueDate_For_Visit", "05-12-2017");
		    customData.put("Due_Date", ldgCltrlRequestPojo.getDue_Dt());
		    customData.put("From_Deried_Value", fromDerivedVal);
		    customData.put("Inspected_Value", commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn()));
		    customData.put("Inspection_Type", "&amp;");
		    customData.put("Last_Valuation_Date", ldgCltrlRequestPojo.getLast_Val_Date());
		    customData.put("Nature_Of_Charge", ldgCltrlRequestPojo.getReferenceCode());
		    customData.put("Notes", pinstid);
		    customData.put("Particular_AddressLine1", commonUtility.removeSpecialCharacters(addressLine1));
		    customData.put("Particular_AddressLine2", commonUtility.removeSpecialCharacters(addressLine2));
		    customData.put("Particular_City", cityCode);
		    customData.put("Particular_Notes", pinstid);
		    customData.put("Particular_PostalCode", ldgCltrlRequestPojo.getPincode());
		    customData.put("Particular_State", stateCode);
		    customData.put("Market_Value", Market_Value); 
		    customData.put("Invoice_Value", Invoice_Value); 
		    customData.put("writtenDownValue", writtenDownValue); 
		    customData.put("Postal_Code", ldgCltrlRequestPojo.getPincode());
		    customData.put("Property_Doc_No", ldgCltrlRequestPojo.getUcc_Based_CustId());
		    customData.put("Property_Owner", ldgCltrlRequestPojo.getPropertyowner().replaceAll("&", "&amp;"));
		    customData.put("Receipt_Date", "05-12-2017");
		    customData.put("Received_Date", "02-04-2022");
		    customData.put("Registration_Auth", "SUB REGISTER");
		    customData.put("Registration_Date", "05-12-2017");
		    customData.put("Review_Date", ldgCltrlRequestPojo.getReview_Dt());
		    customData.put("State", stateCode);
		    customData.put("Visit_Date", "05-12-2017");

		} catch (Exception e) {
			logger.info("lodgeCollateralService.createIMMRequestPacket()" + OperationUtillity.traceException(e));
		}
	    return mapper.writeValueAsString(root);
	}

	public String createFDRequestPacket(String pinstid, MainPojo ldgCltrlRequestPojo) throws JsonProcessingException {
//		String rqstPacket = "";
		String fdAmount = "0.0";
		 ObjectMapper mapper = new ObjectMapper();
		    ObjectNode root = mapper.createObjectNode();
		    
		try {
			
			//FD commented - 28-04-2025
//			rqstPacket = "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:web=\"http://webservice.fiusb.ci.infosys.com\"><soapenv:Header/><soapenv:Body><web:executeService><arg_0_0><![CDATA[<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
//					+ "<FIXML xmlns=\"http://www.finacle.com/fixml\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\">"
//					+ "   <Body>" + "      <executeFinacleScriptRequest>" + "         <executeFinacleScript_CustomData>"
//					+ "            <Ceiling_Limit>"
//					+ commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn()) + "</Ceiling_Limit>"
//					+ "            <Collateral_Code>" + ldgCltrlRequestPojo.getCollateralCode() + "</Collateral_Code>"
//					+ "            <Collateral_Class>" + ldgCltrlRequestPojo.getCollateral_Class()
//					+ "</Collateral_Class>" 
//					+ "         <Margin_Pcnt>10</Margin_Pcnt>" 
//					+ "            <LoanToValue_Pcnt>90</LoanToValue_Pcnt>" 
//					+ "            <DrAcct_No>" + ldgCltrlRequestPojo.getPolicy_No() + "</DrAcct_No>"  // need to map
//					+ "            <Received_Dt>02-04-2022</Received_Dt>" 
//					+ "            <Due_Dt>02-04-2022</Due_Dt>"  // FOU UAT AND SYSDATE FOR LIVE
//					+ "            <Review_Dt>" + ldgCltrlRequestPojo.getReview_Dt() + "</Review_Dt>"
//					+ "            <ApportionAmt>100</ApportionAmt>" 
//					+ "            <Notes>" + pinstid + "</Notes>"
//					+ "         </executeFinacleScript_CustomData>" 
//					+ "         <ExecuteFinacleScriptInputVO>" 
////					+ "            <requestId>FI_LodgeCollateral_Deposits.scr</requestId>" +
//					+ "            <requestId>FI_OMNI_LodgeCollateral.scr</requestId>" + // changed fd script - 31-01-2025
//					"         </ExecuteFinacleScriptInputVO>" + "      </executeFinacleScriptRequest>" + "   </Body>"
//					+ "   <Header>" + "      <RequestHeader>" + "         <MessageKey>"
//					+ "            <ChannelId>CLS</ChannelId>" + "            <LanguageId></LanguageId>"
//					+ "            <RequestUUID>" + commonUtility.createRequestUUID() + "</RequestUUID>"
//					+ "            <ServiceRequestId>executeFinacleScript</ServiceRequestId>"
//					+ "            <ServiceRequestVersion>10.2</ServiceRequestVersion>" + "         </MessageKey>"
//					+ "         <RequestMessageInfo>" + "            <ArmCorrelationId></ArmCorrelationId>"
//					+ "            <BankId>BM3</BankId>" + "            <EntityId></EntityId>"
//					+ "            <EntityType></EntityType>" + "            <MessageDateTime>" + LocalDateTime.now()
//					+ "</MessageDateTime>" + "            <TimeZone></TimeZone>" + "         </RequestMessageInfo>"
//					+ "         <Security>" + "            <FICertToken></FICertToken>"
//					+ "            <SSOTransferToken></SSOTransferToken>" + "            <RealUser></RealUser>"
//					+ "            <RealUserLoginSessionId></RealUserLoginSessionId>"
//					+ "            <RealUserPwd></RealUserPwd>" + "            <Token>"
//					+ "               <PasswordToken>" + "                  <Password></Password>"
//					+ "                  <UserId></UserId>" + "               </PasswordToken>" + "            </Token>"
//					+ "         </Security>" + "      </RequestHeader>" + "   </Header>" + "</FIXML>"
//					+ "]]></arg_0_0></web:executeService></soapenv:Body></soapenv:Envelope>";
			
//			rqstPacket ="{" + 
//					"    \"XML\": {" + 
//					"        \"MessageType\": [" + 
//					"            \"1200\"" + 
//					"        ]," + 
//					"        \"ProcCode\": [" + 
//					"            \"FI2001\"" + 
//					"        ]," + 
//					"        \"FIXML\": [" + 
//					"            {" + 
//					"                \"Header\": [" + 
//					"                    {" + 
//					"                        \"RequestHeader\": [" + 
//					"                            {" + 
//					"                                \"MessageKey\": [" + 
//					"                                    {" + 
//					"                                        \"RequestUUID\": [" + 
//					"                                            \""+commonUtility.createRequestUUID()+"\"" + 
//					"                                        ]," + 
//					"                                        \"ServiceRequestId\": [" + 
//					"                                            \"executeFinacleScript\"" + 
//					"                                        ]," + 
//					"                                        \"ServiceRequestVersion\": [" + 
//					"                                            \"10.2\"" + 
//					"                                        ]," + 
//					"                                        \"ChannelId\": [" + 
//					"                                            \"CLS\"" + 
//					"                                        ]," + 
//					"                                        \"LanguageId\": [" + 
//					"                                            \"\"" + 
//					"                                        ]" + 
//					"                                    }" + 
//					"                                ]," + 
//					"                                \"RequestMessageInfo\": [" + 
//					"                                    {" + 
//					"                                        \"BankId\": [" + 
//					"                                            \"BM3\"" + 
//					"                                        ]," + 
//					"                                        \"TimeZone\": [" + 
//					"                                            \"\"" + 
//					"                                        ]," + 
//					"                                        \"EntityId\": [" + 
//					"                                            \"\"" + 
//					"                                        ]," + 
//					"                                        \"EntityType\": [" + 
//					"                                            \"\"" + 
//					"                                        ]," + 
//					"                                        \"ArmCorrelationId\": [" + 
//					"                                            \"\"" + 
//					"                                        ]," + 
//					"                                        \"MessageDateTime\": [" + 
//					"                                            \""+LocalDateTime.now()+"\"" + 
//					"                                        ]" + 
//					"                                    }" + 
//					"                                ]," + 
//					"                                \"Security\": [" + 
//					"                                    {" + 
//					"                                        \"Token\": [" + 
//					"                                            {" + 
//					"                                                \"PasswordToken\": [" + 
//					"                                                    {" + 
//					"                                                        \"UserId\": [" + 
//					"                                                            \"\"" + 
//					"                                                        ]," + 
//					"                                                        \"Password\": [" + 
//					"                                                            \"\"" + 
//					"                                                        ]" + 
//					"                                                    }" + 
//					"                                                ]" + 
//					"                                            }" + 
//					"                                        ]," + 
//					"                                        \"FICertToken\": [" + 
//					"                                            \"\"" + 
//					"                                        ]," + 
//					"                                        \"RealUserLoginSessionId\": [" + 
//					"                                            \"\"" + 
//					"                                        ]," + 
//					"                                        \"RealUser\": [" + 
//					"                                            \"\"" + 
//					"                                        ]," + 
//					"                                        \"RealUserPwd\": [" + 
//					"                                            \"\"" + 
//					"                                        ]," + 
//					"                                        \"SSOTransferToken\": [" + 
//					"                                            \"\"" + 
//					"                                        ]" + 
//					"                                    }" + 
//					"                                ]" + 
//					"                            }" + 
//					"                        ]" + 
//					"                    }" + 
//					"                ]," + 
//					"                \"Body\": [" + 
//					"                    {" + 
//					"                        \"executeFinacleScriptRequest\": [" + 
//					"                            {" + 
//					"                                \"ExecuteFinacleScriptInputVO\": [" + 
//					"                                    {" + 
//					"                                        \"requestId\": [" + 
//					"                                            \"FI_OMNI_LodgeCollateral.scr\"" + 
//					"                                        ]" + 
//					"                                    }" + 
//					"                                ]," + 
//					"                                \"executeFinacleScript_CustomData\": [" + 
//					"                                    {" + 
//					"                                        \"DrawingPwr\": [" + 
//					"                                            \"0.0\"" + 
//					"                                        ]," + 
//					"                                        \"Collateral_Code\": [" + 
//					"                                            \""+ ldgCltrlRequestPojo.getCollateralCode() +"\"" + 
//					"                                        ]," + 
//					"                                        \"Collateral_Class\": [" + 
//					"                                            \""+ ldgCltrlRequestPojo.getCollateral_Class()+"\"" + 
//					"                                        ]," + 
//					"                                        \"Ceiling_Limit\": [" + 
//					"                                            \""+ commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn()) +"\"" + 
//					"                                        ]," + 
//					"                                        \"Margin_Pcnt\": [" + 
//					"                                            \"10\"" + 
//					"                                        ]," + 
//					"                                        \"LoanToValue_Pcnt\": [" + 
//					"                                            \"90\"" + 
//					"                                        ]," + 
//					"                                        \"DrAcct_No\": [" + 
//					"                                            \""+ ldgCltrlRequestPojo.getPolicy_No() +"\"" + 
//					"                                        ]," + 
//					"                                        \"Last_Valuation_Dt\": [" + 
//					"                                            \"\"" + 
//					"                                        ]," + 
//					"                                        \"Received_Dt\": [" + 
//					"                                            \"02-04-2022\"" + 
//					"                                        ]," + 
//					"                                        \"Due_Dt\": [" + 
//					"                                            \"02-04-2022\"" + 
//					"                                        ]," + 
//					"                                        \"Review_Dt\": [" + 
//					"                                            \""+ldgCltrlRequestPojo.getReview_Dt() +"\"" + 
//					"                                        ]," + 
//					"                                        \"Notes\": [" + 
//					"                                            \""+pinstid+"\"" + 
//					"                                        ]" + 
//					"                                    }" + 
//					"                                ]" + 
//					"                            }" + 
//					"                        ]" + 
//					"                    }" + 
//					"                ]" + 
//					"            }" + 
//					"        ]" + 
//					"    }" + 
//					"}" ;
			

			    ObjectNode xmlNode = root.putObject("XML");

			    ArrayNode messageTypeArray = mapper.createArrayNode().add("1200");
			    ArrayNode procCodeArray = mapper.createArrayNode().add("FI2001");
			    xmlNode.set("MessageType", messageTypeArray);
			    xmlNode.set("ProcCode", procCodeArray);

			    ArrayNode fixmlArray = xmlNode.putArray("FIXML");
			    ObjectNode fixml = fixmlArray.addObject();

			    // Header
			    ArrayNode headerArray = fixml.putArray("Header");
			    ObjectNode header = headerArray.addObject();

			    ArrayNode requestHeaderArray = header.putArray("RequestHeader");
			    ObjectNode requestHeader = requestHeaderArray.addObject();

			    ArrayNode messageKeyArray = requestHeader.putArray("MessageKey");
			    ObjectNode messageKey = messageKeyArray.addObject();
			    messageKey.set("RequestUUID", mapper.createArrayNode().add(commonUtility.createRequestUUID()));
			    messageKey.set("ServiceRequestId", mapper.createArrayNode().add("executeFinacleScript"));
			    messageKey.set("ServiceRequestVersion", mapper.createArrayNode().add("10.2"));
			    messageKey.set("ChannelId", mapper.createArrayNode().add("CLS"));
			    messageKey.set("LanguageId", mapper.createArrayNode().add(""));

			    ArrayNode requestMessageInfoArray = requestHeader.putArray("RequestMessageInfo");
			    ObjectNode messageInfo = requestMessageInfoArray.addObject();
			    messageInfo.set("BankId", mapper.createArrayNode().add("BM3"));
			    messageInfo.set("TimeZone", mapper.createArrayNode().add(""));
			    messageInfo.set("EntityId", mapper.createArrayNode().add(""));
			    messageInfo.set("EntityType", mapper.createArrayNode().add(""));
			    messageInfo.set("ArmCorrelationId", mapper.createArrayNode().add(""));
			    messageInfo.set("MessageDateTime", mapper.createArrayNode().add(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)));

			    ArrayNode securityArray = requestHeader.putArray("Security");
			    ObjectNode security = securityArray.addObject();

			    // Token -> PasswordToken
			    ArrayNode tokenArray = security.putArray("Token");
			    ObjectNode token = tokenArray.addObject();
			    ArrayNode passwordTokenArray = token.putArray("PasswordToken");
			    ObjectNode passwordToken = passwordTokenArray.addObject();
			    passwordToken.set("UserId", mapper.createArrayNode().add(""));
			    passwordToken.set("Password", mapper.createArrayNode().add(""));

			    // Other security fields
			    security.set("FICertToken", mapper.createArrayNode().add(""));
			    security.set("RealUserLoginSessionId", mapper.createArrayNode().add(""));
			    security.set("RealUser", mapper.createArrayNode().add(""));
			    security.set("RealUserPwd", mapper.createArrayNode().add(""));
			    security.set("SSOTransferToken", mapper.createArrayNode().add(""));

			    // Body
			    ArrayNode bodyArray = fixml.putArray("Body");
			    ObjectNode body = bodyArray.addObject();

			    ArrayNode scriptRequestArray = body.putArray("executeFinacleScriptRequest");
			    ObjectNode scriptRequest = scriptRequestArray.addObject();

			    // Input VO
			    ArrayNode inputVOArray = scriptRequest.putArray("ExecuteFinacleScriptInputVO");
			    ObjectNode inputVO = inputVOArray.addObject();
			    inputVO.set("requestId", mapper.createArrayNode().add("FI_OMNI_LodgeCollateral.scr"));

			    // Custom Data
			    ArrayNode customDataArray = scriptRequest.putArray("executeFinacleScript_CustomData");
			    ObjectNode customData = customDataArray.addObject();
			    customData.set("DrawingPwr", mapper.createArrayNode().add("0.0"));
			    customData.set("Collateral_Code", mapper.createArrayNode().add(ldgCltrlRequestPojo.getCollateralCode()));
			    customData.set("Collateral_Class", mapper.createArrayNode().add(ldgCltrlRequestPojo.getCollateral_Class()));
			    customData.set("Ceiling_Limit", mapper.createArrayNode().add(commonUtility.millionString(ldgCltrlRequestPojo.getValSubTypeSecInMn())));
			    customData.set("Margin_Pcnt", mapper.createArrayNode().add("10"));
			    customData.set("LoanToValue_Pcnt", mapper.createArrayNode().add("90"));
			    customData.set("DrAcct_No", mapper.createArrayNode().add(ldgCltrlRequestPojo.getPolicy_No()));
			    customData.set("Last_Valuation_Dt", mapper.createArrayNode().add(""));
			    customData.set("Received_Dt", mapper.createArrayNode().add("02-04-2022"));
			    customData.set("Due_Dt", mapper.createArrayNode().add("02-04-2022"));
			    customData.set("Review_Dt", mapper.createArrayNode().add(ldgCltrlRequestPojo.getReview_Dt()));
			    customData.set("Notes", mapper.createArrayNode().add(pinstid));

		} catch (Exception e) {
			logger.info("lodgeCollateralService.createIMMRequestPacket() " + OperationUtillity.traceException(e));
		}
	    return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(root);
	}

	public Map<String, String> convertLodgeCollateralResToPojo(String pinstId, String lodgeCollateralResponsePacket,
			String Status,JsonNode root,String reqType ) throws JsonProcessingException, SQLException {
		Map<String, String> lodgeCollateralRspnsPckt = new WeakHashMap<>();
		String message = "",errorDesc = "";
		int counter =0;
		try {
			if (!(Status.equalsIgnoreCase("Success"))) {
				logger.info("\nlodgeCollateralService.convertLodgeCollateralResToPojo()",reqType);
				if(reqType.contains("Fixed Deposit")){
					JsonNode errorArray = null;
					if(lodgeCollateralResponsePacket.contains("FISystemException")) {
					     errorArray = root.path("SOAPMessage").path("Envelope").path("Body").path("executeServiceResponse")
					    		 .path("executeServiceReturn").path("FIXML").path("Body").path("Error")
			                     .path("FISystemException").path("ErrorDetail");
					} else {
						 errorArray = root.path("SOAPMessage").path("Envelope").path("Body").path("executeServiceResponse")
								 .path("executeServiceReturn").path("FIXML").path("Body").path("Error")
				                .path("FIBusinessException").path("ErrorDetail");
					}
					
					if (errorArray.isArray()) {
			            for (JsonNode error : errorArray) {
			            	++counter ;
			                 errorDesc =   errorDesc + " " + counter + " " +  error.path("ErrorDesc").asText();
			            }
			            lodgeCollateralRspnsPckt.put("ErrorDesc", errorDesc);
			        } else {

			        	if(lodgeCollateralResponsePacket.contains("FISystemException")) {
			        		message = root.path("SOAPMessage").path("Envelope").path("Body").path("executeServiceResponse")
						    		 .path("executeServiceReturn").path("FIXML").path("Body").path("Error")
				                     .path("FISystemException").path("ErrorDetail").path("ErrorDesc").asText();
						} else {
							message = root.path("SOAPMessage").path("Envelope").path("Body").path("executeServiceResponse")
									 .path("executeServiceReturn").path("FIXML").path("Body").path("Error")
					                .path("FIBusinessException").path("ErrorDetail").path("ErrorDesc").asText();
						}
					 lodgeCollateralRspnsPckt.put("ErrorDesc", message);
			        }

				} else {   
					
					logger.info("\nlodgeCollateralService.convertLodgeCollateralResToPojo() inside else",reqType);
					JsonNode errorArray = null;
					//JsonNode errorArray = root.path("FIXML").path("Body").path("Error").path("FIBusinessException").path("ErrorDetail");
					if(lodgeCollateralResponsePacket.contains("FISystemException")) {
					     errorArray = root.path("FIXML").path("Body").path("Error").path("FISystemException").path("ErrorDetail");
					} else {
						 errorArray = root.path("FIXML").path("Body").path("Error").path("FIBusinessException").path("ErrorDetail");
					}
//					FISystemException
					if (errorArray.isArray()) {
			            for (JsonNode error : errorArray) {
			            	++counter ;
			                 errorDesc =   errorDesc + " " + counter + error.path("ErrorDesc").asText();
			            }
			            lodgeCollateralRspnsPckt.put("ErrorDesc", errorDesc);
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
					}
				  lodgeCollateralRspnsPckt.put("Status", Status);
				logger.info("lodgeCollateralService.convertLodgeCollateralResToPojo().message "+reqType+" message :"+message);
			} else {
				logger.info("lodgeCollateralService.convertLodgeCollateralResToPojo() inside else of failure");

				if(reqType.contains("Fixed Deposit")) {
				logger.info("lodgeCollateralService.convertLodgeCollateralResToPojo() inside if of failure"+reqType);
				   message = root.path("SOAPMessage").path("Envelope").path("Body").path("executeServiceResponse")
					    .path("executeServiceReturn").path("FIXML").path("Body").path("executeFinacleScriptResponse")
					    .path("executeFinacleScript_CustomData").path("message").asText();
				 lodgeCollateralRspnsPckt.put("ErrorDesc", message);
					logger.info("lodgeCollateralService.convertLodgeCollateralResToPojo() message"+message);
		        } else {
					logger.info("lodgeCollateralService.convertLodgeCollateralResToPojo() inside else of fd"+reqType);
				message = root.path("FIXML").path("Body").path("executeFinacleScriptResponse")
					    .path("executeFinacleScript_CustomData").path("message").asText();
				lodgeCollateralRspnsPckt.put("ErrorDesc", message);
		        }
			}
			
			logger.info("lodgeCollateralService.convertLodgeCollateralResToPojo().lodgeCollateralRspnsPckt :: "+lodgeCollateralRspnsPckt+"reqtype => "+ reqType);
		} catch (Exception e) {
			logger.info("lodgeCollateralService.convertLodgeCollateralResToPojo()",OperationUtillity.traceException(pinstId, e));
		}
		return lodgeCollateralRspnsPckt;
	}

}
