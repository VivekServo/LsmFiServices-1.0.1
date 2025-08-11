package com.LsmFiServices.Utility;

import java.net.InetAddress;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.LsmFiServices.dao.SvtMonitoringDao;
import com.LsmFiServices.pojo.serviceexecutiondetails.ResponseWrapper;
import com.LsmFiServices.pojo.serviceexecutiondetails.ServiceDetailsUpdatePojo;
import com.LsmFiServices.pojo.serviceexecutiondetails.ServiceExecutionDetails;
import com.LsmFiServices.pojo.svtModuleCommon.InnerPojo;
import com.LsmFiServices.pojo.svtModuleCommon.MainPojo;
import com.LsmFiServices.LsmFiCommonData.childListCommonMapData;
import com.LsmFiServices.Utility.commonUtility;

@Service
public class ServiceDetails {

	private static final Logger logger = LoggerFactory.getLogger(ServiceDetails.class);

	@Autowired
	private LEI_URCCNumberEnquiryUtility utility;

	@Autowired
	private SVTFIServiceUtility svtFIServiceUtility;

	@Autowired
	private SVTLinkageServiceUtility svtLinkageUtils;

	@Autowired
	private ParentLimitNodeModificationUtility parentModUtility;

	@Autowired
	private ESMUtils esmUtils;

	@Autowired
	private CreateFacilityLimitList createFacilityLimitList;

	@Autowired
	private StatusCodeServiceUtility statusUtils;

	@Autowired
	private LEI_URCCNumberEnquiryUtility leiUrcUtil;

	@Autowired
	private DrawingPowerUtility drgPwrUtils;

	@Autowired
	SvtMonitoringDao svtMonitoringDao;

	@Autowired
	private ParentLimitNodeModificationUtility parentLimitNodeModificationUtility;
	
	@Autowired
    private childListCommonMapData childListCommonMapData;

	public int[] insertServiceExecutionDetails(String pinstId) {
		int[] afftectedRows = {};
		ResponseWrapper respWrapper = prepareServiceExecutionDetails(pinstId);

		if (!("".equalsIgnoreCase(respWrapper.getMessage())) && respWrapper.getMessage() != null) {
			return afftectedRows;
		}
		List<ServiceExecutionDetails> inputDataList = respWrapper.getListPojo();
		logger.info("Entered into ServiceDetails.insertServiceExecutionDetails()-->" + pinstId);
		try (Connection con = DBConnect.getConnection();

				PreparedStatement ps = con.prepareStatement(Queries.SAVE_SERVICE_EXECUTION_DETAILS);
				PreparedStatement ps1 = con.prepareStatement(Queries.SAVE_SERVICE_EXECUTION_DETAILS_MON);) {
			for (ServiceExecutionDetails ipDetails : inputDataList) {

				logger.info("generateBatch.ServiceDetails.insertServiceExecutionDetails().pinstid("
						+ ipDetails.getPinstId() + ").facility(" + ipDetails.getFacility() + ").ServiceName("
						+ ipDetails.getServiceName() + ").RequestType(" + ipDetails.getRequestType() + ")");

				ps.setString(1, ipDetails.getPinstId());
				ps.setString(2, ipDetails.getServiceName());
				ps.setString(3, ipDetails.getRequestType());
				ps.setString(4, ipDetails.getFacility());
				ps.setString(5, ipDetails.getAccountNumber());
				ps.setString(6, ipDetails.getRequest());
				ps.setString(7, ipDetails.getResponse());
				ps.setString(8, ipDetails.getStatus());
				ps.setString(9, ipDetails.getMessage());
				ps.setString(10, ipDetails.getRequestuuid());
				ps.setString(11, InetAddress.getLocalHost().getHostAddress());
				ps.setInt(12, (ipDetails.getSerSeqID()!= null && !ipDetails.getSerSeqID().isEmpty())?Integer.parseInt(ipDetails.getSerSeqID()): -1);
				ps.addBatch();

				if (ipDetails.getPinstId().contains("MON")) {
					ps1.setString(1, ipDetails.getPinstId());
					ps1.setString(2, ipDetails.getServiceName());
					ps1.setString(3, ipDetails.getRequestType());
					ps1.setString(4, ipDetails.getFacility());
					ps1.setString(5, ipDetails.getAccountNumber());
					ps1.setString(6, ipDetails.getRequest());
					ps1.setString(7, ipDetails.getResponse());
					ps1.setString(8, ipDetails.getStatus());
					ps1.setString(9, ipDetails.getMessage());
					ps1.setString(10, ipDetails.getRequestuuid());
					ps1.addBatch();
				}

			}

			afftectedRows = ps.executeBatch();
			int[] affectedRowsPs1 = ps1.executeBatch();

			// If both batches executed successfully, commit the transaction
			if (afftectedRows.length > 0 || affectedRowsPs1.length > 0) {
				con.commit();
			}
		} catch (Exception e) {
			logger.info("ServiceDetails.insertServiceExecutionDetails() " + OperationUtillity.traceException(e));
		}
		return afftectedRows;
	}

	public Map<String, List<String>> getServiceInputDetails(String pinstId) {
		logger.info("Entered into ServiceDetails.getServiceInputDetails()" + pinstId);
		List<String> facilityList = RevisedServiceSequence.getAllFacilities(pinstId);
		Map<String, List<String>> map = new LinkedHashMap<>();
		for (String facility : facilityList) {
			List<String> accountNumbers = new LinkedList<>();
			try (Connection con = DBConnect.getConnection();
					PreparedStatement ps = con.prepareStatement(Queries.GET_SERVICE_INPUT_DETAILS)) {
				ps.setString(1, pinstId);
				ps.setString(2, facility);
				try (ResultSet rs = ps.executeQuery()) {
					while (rs.next()) {
						accountNumbers.add(OperationUtillity.NullReplace(rs.getString("ACCOUNT_NUMBER")));
					}
				}
			} catch (Exception e) {
				logger.info("ServiceDetails.saveServiceDetails().Exception {}", OperationUtillity.traceException(e));
			}
			map.put(facility, accountNumbers);
		}
		logger.info("Pinstid :: " + pinstId + " & map check {} ", map);
		return map;
	}

	public ResponseWrapper prepareServiceExecutionDetails(String pinstId) {

		logger.info("ServiceDetails.prepareServiceExecutionDetails()" + pinstId);
		List<ServiceExecutionDetails> listOfPojo = new LinkedList<>();
		ResponseWrapper respWrapper = new ResponseWrapper();
		String proposalType = parentModUtility.getProposalType(pinstId);
		String flag = childListCommonMapData.getIsMWFlag(pinstId);
		String limitType = parentLimitNodeModificationUtility.getLimitType(pinstId); // ADDED BY MAHESHV ON 27122024 FOR
																						// RENEWAL

		if (esmUtils.caseTypeIsESM(pinstId)) {
			try {
				logger.info(pinstId + " :: Case type is plain ESM");
				String childaction = "CREATION";
				List<Map<String, String>> childFacilityList = createFacilityLimitList.createChildList(pinstId);

				if (!"FRESH SANCTION".equalsIgnoreCase(proposalType)) {
					listOfPojo.add(new ServiceExecutionDetails(pinstId, "PARENT LIMIT NODE MODIFICATION", null, null,
							null, null, null, "This service must success for further execution", null,
							commonUtility.createRequestUUID(), "1"));
				} else {
					listOfPojo.add(new ServiceExecutionDetails(pinstId, "PARENT LIMIT NODE CREATION", null, null, null,
							null, null, "This service must success for further execution", null,
							commonUtility.createRequestUUID(), "1"));
				}
				int childCounterESM = 1;
				for (Map<String, String> inputESMMap : childFacilityList) {
					String facility = inputESMMap.get("FACILITY_NAME");

					if (proposalType.contains("RENEWAL") || proposalType.contains("ENHANCEMENT")) {
						logger.info(
								"ServiceDetails.prepareServiceExecutionDetails() :: Child Service check for PINSTID "
										+ pinstId + " :: Into 1st condition");
						childaction = "MODIFICATION";
					}
					if (!facility.contains("CROSS CALL") && !"FRESH SANCTION".equalsIgnoreCase(proposalType)
							&& parentModUtility.isLimitAsPerSanctionIsZero(pinstId, facility)) {
						logger.info(
								"ServiceDetails.prepareServiceExecutionDetails() :: Child Service check for PINSTID "
										+ pinstId + " :: Into 2nd condition");
						childaction = "CREATION";
					} else if (facility.contains("CROSS CALL") && (!"FRESH SANCTION".equalsIgnoreCase(proposalType)
							&& parentModUtility.isLimitAsPerSanctionIsZeroForCrossCall(pinstId, facility))) {
						logger.info(
								"ServiceDetails.prepareServiceExecutionDetails() :: Child Service check for PINSTID "
										+ pinstId + " :: Into 3rd condition");
						childaction = "CREATION";
					}
					logger.info("ServiceDetails.prepareServiceExecutionDetails() :: Child Service check for PINSTID "
							+ pinstId + " :: action2 :: " + childaction);

					if (facility.contains("CROSS CALL")) {
						if (isLimitAmountZeroCrossCall(pinstId, facility))
							continue; // if limit amount is 0 then child and subsequent services wont execute
					} else {
						if (isLimitAmountZero(pinstId, facility)) {
							continue; // if limit amount is 0 then child and subsequent services wont execute
						}
					}
					listOfPojo.add(new ServiceExecutionDetails(pinstId, "CHILD LIMIT NODE " + childaction, null,
							inputESMMap.get("FACILITY_NAME"), null, null, null,
							"Parent service must be success for further execution", null,
							commonUtility.createRequestUUID(), "2" + childCounterESM));
					childCounterESM++;
				}
				respWrapper.setListPojo(listOfPojo);
				return respWrapper;
			} catch (SQLException e) {
				logger.info("ServiceDetails.prepareServiceExecutionDetails()-->" + OperationUtillity.traceException(e));
			}

		} else if (esmUtils.getESMFlagForLSM(pinstId)) {
			try {
				logger.info(pinstId + " :: Case type is LSM after ESM");
				Map<String, List<String>> inputMap = getServiceInputDetails(pinstId);
				listOfPojo.addAll(schemeAndStatusCodeDetails(pinstId));
				listOfPojo.add(new ServiceExecutionDetails(pinstId, "PARENT LIMIT NODE MODIFICATION", null, null, null,
						null, null, "This service must success for further execution", null,
						commonUtility.createRequestUUID(), "1"));
				logger.info("ServiceDetails.prepareServiceExecutionDetails() inputMap-->" + inputMap);
				int childCounterLSMAfterESM = 1;
				for (Map.Entry<String, List<String>> entry : inputMap.entrySet()) {
					String facility = entry.getKey();
					if (((facility.contains("Cash Credit") || facility.contains("Overdraft")
							|| facility.contains("Drop Line Overdraft")) && !facility.contains("CROSS CALL"))) {
						logger.info("entry.getValue().size() <= 0 for facility ::" + facility + "::"
								+ entry.getValue().size());
						if (entry.getValue().size() == 0) {
							if (!isLimitAmountZero(pinstId, facility)) {
								respWrapper
										.setMessage("Kindly select an account number for '" + facility + "' facility.");
								return respWrapper;
							}
						}
					}
					if (facility.contains("CROSS CALL")) {
						if (isLimitAmountZeroCrossCall(pinstId, facility)
								&& !isTypeOfServiceClosedCrossCall(pinstId, facility))
							continue; // if limit amount is 0 then child and subsequent services wont execute
					} else {
						if (isLimitAmountZero(pinstId, facility) && !isTypeOfServiceClosed(pinstId, facility)) {
							continue; // if limit amount is 0 then child and subsequent services wont execute
						}
					}
					listOfPojo.add(new ServiceExecutionDetails(pinstId, "CHILD LIMIT NODE MODIFICATION", null, facility,
							null, null, null, "Parent service must be success for further execution", null,
							commonUtility.createRequestUUID(), "2" + childCounterLSMAfterESM));
					int sancCounterLSMAfterESM = 1;
					for (String accountNum : entry.getValue()) {
						listOfPojo.add(new ServiceExecutionDetails(pinstId, "SANCTION LIMIT NODE", null, facility,
								accountNum, null, null,
								"Child service for " + facility + " must be success for further execution", null,
								commonUtility.createRequestUUID(),
								"3" + childCounterLSMAfterESM + sancCounterLSMAfterESM));
						listOfPojo.add(new ServiceExecutionDetails(pinstId, "ACCOUNT AND LIMIT NODE LINKAGE", null,
								facility, accountNum, null, null,
								"Sanction service for " + facility + " : " + accountNum
										+ " must be success for further execution",
								null, commonUtility.createRequestUUID(),
								"4" + childCounterLSMAfterESM + sancCounterLSMAfterESM));

						if (!"Fresh Sanction".equalsIgnoreCase(proposalType)
								&& drgPwrUtils.getFlagForDrgPwrCheck(pinstId, facility)
								&& (!parentModUtility.isLimitAsPerSanctionIsZero(pinstId, facility)
										&& !isLimitAmountZero(pinstId, facility))) {
							listOfPojo.addAll(drawingPowerCheckDetails(pinstId, facility, accountNum));
						} else if ("Fresh Sanction".equalsIgnoreCase(proposalType) && drgPwrUtils.getFlagForDrgPwrCheck(pinstId, facility)
								&& !isLimitAmountZero(pinstId, facility)) { // Added By Suraj for Fresh
							listOfPojo.addAll(drawingPowerCheckDetails(pinstId, facility, accountNum));
						}
						listOfPojo
								.add(new ServiceExecutionDetails(pinstId, "PSL", null, facility, accountNum, null, null,
										"Account & Limit Node Linkage service for " + facility + " : " + accountNum
												+ " must be success for further execution",
										null, commonUtility.createRequestUUID(),
										"6" + childCounterLSMAfterESM + sancCounterLSMAfterESM));
						listOfPojo.add(new ServiceExecutionDetails(pinstId, "RATE OF INTEREST", null, facility,
								accountNum, null, null,
								"Account & Limit Node Linkage service for " + facility + " : " + accountNum
										+ " must be success for further execution",
								null, commonUtility.createRequestUUID(),
								"7" + childCounterLSMAfterESM + sancCounterLSMAfterESM));
						sancCounterLSMAfterESM++;
					}
					childCounterLSMAfterESM++;
				}
				listOfPojo.addAll(feeDetails(pinstId));
				// SN OF Closed on 26122024 by AMIT/MAHESHV
//				listOfPojo
//						.addAll(svtServiceDetails(pinstId, svtFIServiceUtility.getSVTDataListOfMap(pinstId, "common")));
				// EN OF Closed on 26122024 by AMIT/MAHESHV
				listOfPojo.addAll(leiUrccDetails(pinstId));
					if("Y".equalsIgnoreCase(flag)) {
						listOfPojo.addAll(svtModuleCommon(pinstId, limitType));
					} else {
						listOfPojo.addAll(svtServiceDetails(pinstId, svtFIServiceUtility.getSVTDataListOfMap(pinstId, "common")));
					}
			} catch (Exception e) {
				logger.info("ServiceDetails.prepareServiceExecutionDetails().Exception " + pinstId + " :"
						+ OperationUtillity.traceException(e));
			}
		} else {
			try {
				logger.info(pinstId + " :: Case type is plain LSM ");
				String action = "CREATION";
				Map<String, List<String>> inputMap = getServiceInputDetails(pinstId);
				listOfPojo.addAll(schemeAndStatusCodeDetails(pinstId));
//				if ("Renewal with Enhancement of limits".equalsIgnoreCase(proposalType)
//						|| "Pure Enhancement".equalsIgnoreCase(proposalType)) {
				if (!("First Limit setup".toUpperCase().equalsIgnoreCase(limitType))
						&& !("First Limit set up".toUpperCase().equalsIgnoreCase(limitType))) { // MODIFICATION FOR
																								// RENEWAL CASE
					action = "MODIFICATION";
				}
				listOfPojo.add(new ServiceExecutionDetails(pinstId, "PARENT LIMIT NODE " + action, null, null, null,
						null, null, "This service must success for further execution", null,
						commonUtility.createRequestUUID(), "1"));
				logger.info("ServiceDetails.prepareServiceExecutionDetails() inputMap-->" + inputMap);
				int childCounter = 1;
				for (Map.Entry<String, List<String>> entry : inputMap.entrySet()) {
					String facility = entry.getKey();
					String action2 = "CREATION";
//					if ("Renewal with Enhancement of limits".equalsIgnoreCase(proposalType)
//							|| "Pure Enhancement".equalsIgnoreCase(proposalType)) {

					if (proposalType.contains("RENEWAL") || proposalType.contains("ENHANCEMENT")) {
						logger.info(
								"ServiceDetails.prepareServiceExecutionDetails() :: Child Service check for PINSTID "
										+ pinstId + " :: Into 1st condition");
						action2 = "MODIFICATION";
					}
					if (!facility.contains("CROSS CALL") && !"FRESH SANCTION".equalsIgnoreCase(proposalType)
							&& parentModUtility.isLimitAsPerSanctionIsZero(pinstId, facility)) {
						logger.info(
								"ServiceDetails.prepareServiceExecutionDetails() :: Child Service check for PINSTID "
										+ pinstId + " :: Into 2nd condition");
						action2 = "CREATION";
					} else if (facility.contains("CROSS CALL") && (!"FRESH SANCTION".equalsIgnoreCase(proposalType)
							&& parentModUtility.isLimitAsPerSanctionIsZeroForCrossCall(pinstId, facility))) {
						logger.info(
								"ServiceDetails.prepareServiceExecutionDetails() :: Child Service check for PINSTID "
										+ pinstId + " :: Into 3rd condition");
						action2 = "CREATION";
					}
					logger.info("ServiceDetails.prepareServiceExecutionDetails() :: Child Service check for PINSTID "
							+ pinstId + " :: action2 :: " + action2);
					logger.info("Facility check-->in service details -->" + facility);
					if (((facility.contains("Cash Credit") || facility.contains("Overdraft")
							|| facility.contains("Drop Line Overdraft")) && !facility.contains("CROSS CALL"))) {

						if (entry.getValue().size() <= 0) {

							if (!isLimitAmountZero(pinstId, facility)) {
								respWrapper
										.setMessage("Kindly select an account number for '" + facility + "' facility.");
								return respWrapper;
							}
						}
					}
					if (facility.contains("CROSS CALL")) {
						if (isLimitAmountZeroCrossCall(pinstId, facility)
								&& !isTypeOfServiceClosedCrossCall(pinstId, facility))
							continue; // if limit amount is 0 then child and subsequent services wont execute
					} else {
						if (isLimitAmountZero(pinstId, facility) && !isTypeOfServiceClosed(pinstId, facility)) {
							continue; // if limit amount is 0 then child and subsequent services wont execute
						}
					}

					listOfPojo.add(new ServiceExecutionDetails(pinstId, "CHILD LIMIT NODE " + action2, null, facility,
							null, null, null, "Parent service must be success for further execution", null,
							commonUtility.createRequestUUID(), "2" + childCounter));
					int sancCounter = 1;
					for (String accountNum : entry.getValue()) {
						listOfPojo.add(new ServiceExecutionDetails(pinstId, "SANCTION LIMIT NODE", null, facility,
								accountNum, null, null,
								"Child service for " + facility + " must be success for further execution", null,
								commonUtility.createRequestUUID(), "3" + childCounter + sancCounter));
						listOfPojo.add(new ServiceExecutionDetails(pinstId, "ACCOUNT AND LIMIT NODE LINKAGE", null,
								facility, accountNum, null, null,
								"Sanction service for " + facility + " : " + accountNum
										+ " must be success for further execution",
								null, commonUtility.createRequestUUID(), "4" + childCounter + sancCounter));

						logger.info("!\"Fresh Sanction\".equalsIgnoreCase(proposalType) :: "
								+ !"Fresh Sanction".equalsIgnoreCase(proposalType));
						logger.info("drgPwrUtils.getFlagForDrgPwrCheck(pinstId, facility) :: "
								+ drgPwrUtils.getFlagForDrgPwrCheck(pinstId, facility));

						if (!"Fresh Sanction".equalsIgnoreCase(proposalType)
								&& drgPwrUtils.getFlagForDrgPwrCheck(pinstId, facility)
								&& (!parentModUtility.isLimitAsPerSanctionIsZero(pinstId, facility) && !isLimitAmountZero(pinstId, facility))) {
							logger.info("inside if before adding :: " + listOfPojo);
							listOfPojo.add(new ServiceExecutionDetails(pinstId, "DRAWING POWER CHECK", null, facility,
									accountNum, null, null,
									"Account and Limit Node Linkgae Service must success for further execution", null,
									commonUtility.createRequestUUID(), "0"));
							listOfPojo.add(new ServiceExecutionDetails(pinstId, "DRAWING POWER UPDATE", null, facility,
									accountNum, null, null,
									"Drawing Power Updation Service must success for further execution", null,
									commonUtility.createRequestUUID(), "5" + childCounter + sancCounter));
							logger.info("inside if after	 adding :: " + listOfPojo);
						}  else if ("Fresh Sanction".equalsIgnoreCase(proposalType) && drgPwrUtils.getFlagForDrgPwrCheck(pinstId, facility)
								&& !isLimitAmountZero(pinstId, facility)) { // Added By Suraj for Fresh
							logger.info("inside else before adding :: " + listOfPojo);
							listOfPojo.add(new ServiceExecutionDetails(pinstId, "DRAWING POWER CHECK", null, facility,
									accountNum, null, null,
									"Account and Limit Node Linkgae Service must success for further execution", null,
									commonUtility.createRequestUUID(), "0"));
							listOfPojo.add(new ServiceExecutionDetails(pinstId, "DRAWING POWER UPDATE", null, facility,
									accountNum, null, null,
									"Drawing Power Updation Service must success for further execution", null,
									commonUtility.createRequestUUID(), "5" + childCounter + sancCounter));
						}
						listOfPojo
								.add(new ServiceExecutionDetails(pinstId, "PSL", null, facility, accountNum, null, null,
										"Account & Limit Node Linkage service for " + facility + " : " + accountNum
												+ " must be success for further execution",
										null, commonUtility.createRequestUUID(), "6" + childCounter + sancCounter));
						listOfPojo.add(new ServiceExecutionDetails(pinstId, "RATE OF INTEREST", null, facility,
								accountNum, null, null,
								"Account & Limit Node Linkage service for " + facility + " : " + accountNum
										+ " must be success for further execution",
								null, commonUtility.createRequestUUID(), "7" + childCounter + sancCounter));
						sancCounter++;
					}
					childCounter++;
				}
				listOfPojo.addAll(feeDetails(pinstId));
				// SN OF Closed on 26122024 by AMIT/MAHESHV
//				listOfPojo
//						.addAll(svtServiceDetails(pinstId, svtFIServiceUtility.getSVTDataListOfMap(pinstId, "common"))); 
				// EN OF Closed on 26122024 by AMIT/MAHESHV
				listOfPojo.addAll(leiUrccDetails(pinstId));
				if("Y".equalsIgnoreCase(flag)) {
					listOfPojo.addAll(svtModuleCommon(pinstId, limitType));
				} else {
					listOfPojo.addAll(svtServiceDetails(pinstId, svtFIServiceUtility.getSVTDataListOfMap(pinstId, "common")));
				}
			} catch (Exception e) {
				logger.info("ServiceDetails.prepareServiceExecutionDetails().Exception " + pinstId + " :"
						+ OperationUtillity.traceException(e));
			}
		}
		logger.info("linst of pojo check in prepareServiceExecutionDetails()-->" + listOfPojo);
		respWrapper.setListPojo(listOfPojo);
		return respWrapper;
	}

	public int getCountFromExecutionTable(String pinstId) {
		String query = "SELECT  COUNT(REQUEST_TYPE) as COUNT   FROM LSM_FI_EXECUTION_DETAILS WHERE PINSTID =  ?";
		int count = 0;
		try (Connection con = DBConnect.getConnection(); PreparedStatement ps = con.prepareStatement(query);) {
			ps.setString(1, pinstId);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					count = rs.getInt("COUNT");
				}
			}
		} catch (Exception e) {
			logger.info("ServiceDetails.getCountFromExecutionTable().Exception {}",
					OperationUtillity.traceException(e));
		}
		return count;
	}

	public int getCountFromExtTable(String pinstId) {
		int count = 0;
		try (Connection con = DBConnect.getConnection();
				PreparedStatement ps = con.prepareStatement(Queries.GET_FI_COUNT_FROM_EXT);) {
			ps.setString(1, pinstId);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					count = rs.getInt("FI_EXECUTION_COUNT");
				}
			}
		} catch (Exception e) {
			logger.info("ServiceDetails.getCountFromExtTable().Exception " + pinstId + " :"
					+ OperationUtillity.traceException(e));
		}
		return count;
	}

	public int updateFIExecutionCountInExtTable(String pinstId, int countFromExecutionTable) {
		logger.info("ServiceDetails.updateFIExecutionCountInExtTable()-->" + pinstId + " countFromExecutionTable :"
				+ countFromExecutionTable);
		int count = 0;
		try (Connection con = DBConnect.getConnection();
				PreparedStatement ps = con.prepareStatement(Queries.UPDATE_COUNT_IN_EXT);) {
			ps.setInt(1, countFromExecutionTable);
			ps.setString(2, pinstId);
			int afftectedRows = ps.executeUpdate();
			if (afftectedRows > 0) {
				con.commit();
			}
		} catch (Exception e) {
			logger.info("ServiceDetails.updateFIExecutionCountInExtTable(){}", OperationUtillity.traceException(e));
		}
		return count;
	}

	public Pair<Boolean, String> saveCountInExt(String pinstId) {
		boolean flag = false;
		ResponseWrapper respWrapper = prepareServiceExecutionDetails(pinstId);
		logger.info("ResponseWrapper in ServiceDetails.saveCountInExt() ::\n" + respWrapper);
		logger.info("if(!(\"\".equalsIgnoreCase(respWrapper.getMessage())) || respWrapper.getMessage()!= null) ::\n"
				+ (!("".equalsIgnoreCase(respWrapper.getMessage())) && respWrapper.getMessage() != null));
		if (!("".equalsIgnoreCase(respWrapper.getMessage())) && respWrapper.getMessage() != null) {
			return Pair.of(false, respWrapper.getMessage());
		}

		int countOfPojo = respWrapper.getListPojo().size();
		int counFromExtTable = getCountFromExtTable(pinstId);

		logger.info("countFromExecutionTable check in saveCountInExt()-->" + countOfPojo);
		logger.info("counFromExtTable check in saveCountInExt()-->" + counFromExtTable);

		if (counFromExtTable == 0 || countOfPojo != counFromExtTable) {
			logger.info("into if of ServiceDetails.saveCountInExt()->" + pinstId);
			try (Connection con = DBConnect.getConnection();
					PreparedStatement ps = con.prepareStatement(Queries.FLUSH_DATA);) {
				ps.setString(1, pinstId);
				int c = ps.executeUpdate();
				int[] afftectedRows = insertServiceExecutionDetails(pinstId);
				logger.info("checking   rows in saveCountInExt()-->" + Arrays.toString(afftectedRows));
				logger.info("checking insertion affected rows in saveCountInExt()-->" + Arrays.toString(afftectedRows));
				logger.info("checking insertion affected rows in saveCountInExt()-->" + afftectedRows.length);
				int updatedRows = updateFIExecutionCountInExtTable(pinstId, countOfPojo);
				logger.info("checking updated rows in saveCountInExt()-->" + updatedRows);
				flag = true;
				if (c > 0) {
					con.commit();
				}
			} catch (Exception e) {
				logger.info("ServiceDetails.saveCountInExt().Exception " + pinstId + " :"
						+ OperationUtillity.traceException(e, pinstId));
			}
		} else {
			flag = true;
		}
		return Pair.of(flag, respWrapper.getMessage());
	}

	public int getCountFromFIExecutionTable(String pinstId) {
		int count = 0;
		try (Connection con = DBConnect.getConnection();
				PreparedStatement ps = con.prepareStatement(Queries.GET_FI_COUNT_EXECUTION_TABLE);) {
			ps.setString(1, pinstId);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					count = rs.getInt("COUNTFROMEXECUTIONTABLE");
				}
			}
		} catch (Exception e) {
			logger.info("ServiceDetails.getCountFromExtTable().Exception " + pinstId + "{}",
					OperationUtillity.traceException(e));
		}
		return count;
	}

	public boolean isTypeOfServiceClosed(String pinstId, String facility) throws SQLException {
		boolean isTOSClosed = false;
		try (Connection con = DBConnect.getConnection();
				PreparedStatement ps = con.prepareStatement(Queries.GET_TYPE_OF_SERVICE)) {
			ps.setString(1, pinstId);
			ps.setString(2, facility);
			ps.setString(3, "226");
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					isTOSClosed = "Limit to be closed"
							.equalsIgnoreCase(OperationUtillity.NullReplace(rs.getString("TYPEOFSERVICE")));
				}
			}
		} catch (Exception e) {
			logger.error("ServiceDetails.isTypeOfServiceClosed(){}" + pinstId, e);
		}
		return isTOSClosed;
	}

	public boolean isTypeOfServiceClosedCrossCall(String pinstId, String facility) throws SQLException {
		boolean isTOSClosed = false;
		try (Connection con = DBConnect.getConnection();
				PreparedStatement ps = con.prepareStatement(Queries.GET_TYPE_OF_SERVICE_CROSS_CALL)) {
			ps.setString(1, pinstId);
			ps.setString(2, facility);
			ps.setString(3, "226");
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					isTOSClosed = "Limit to be closed"
							.equalsIgnoreCase(OperationUtillity.NullReplace(rs.getString("TYPEOFSERVICE")));
				}
			}
		} catch (Exception e) {
			logger.error("ServiceDetails.isTypeOfServiceClosedCrossCall(){}" + pinstId, e);
		}
		return isTOSClosed;
	}

	public boolean isLimitAmountZero(String pinstId, String facility) throws SQLException {
		boolean isLimitZero = false;
		try (Connection con = DBConnect.getConnection();
				PreparedStatement ps = con.prepareStatement(Queries.GET_FACILITY_LIMIT_AMOUNT)) {
			ps.setString(1, pinstId);
			ps.setString(2, facility);
			ps.setString(3, "127");
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					isLimitZero = commonUtility.isZero(rs.getString("FAC_LIMIT_AMOUNT"));
				}
			}
		} catch (Exception e) {
			logger.error("ServiceDetails.isLimitAmountZero(){}" + pinstId, e);
		}
		return isLimitZero;
	}

	public boolean isLimitAmountZeroCrossCall(String pinstId, String facility) throws SQLException {
		boolean isLimitZero = false;
		try (Connection con = DBConnect.getConnection();
				PreparedStatement ps = con.prepareStatement(Queries.GET_FACILITY_LIMIT_AMOUNT_CROSS_CALL)) {
			ps.setString(1, pinstId);
			ps.setString(2, facility);
			ps.setString(3, "127");
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					isLimitZero = commonUtility.isZero(rs.getString("FAC_LIMIT_AMOUNT"));
				}
			}
		} catch (Exception e) {
			logger.error("ServiceDetails.isLimitAmountZeroCrossCall(){}" + pinstId, e);
		}
		return isLimitZero;
	}

	public void updateInitialStatusInFiExecutionTable(ServiceDetailsUpdatePojo pojo) {
		logger.info("ServiceDetails.updateReqAndInitStatusInFiExecutionTable()->pojo2->" + pojo);
		String query = "";
		boolean flag = false;
		List<String> nameList = Arrays.asList("SANCTION LIMIT NODE", "ACCOUNT AND LIMIT NODE LINKAGE",
				"RATE OF INTEREST", "PSL", "STATUS CODE UPDATION", "SCHEME CODE UPDATION", "DRAWING POWER CHECK",
				"DRAWING POWER UPDATE");
		if ((pojo.getFacility() != null && !"".equals(pojo.getFacility()))
				&& !nameList.contains(pojo.getServiceName())) {
			logger.info("Into 1st query");
			query = "UPDATE LSM_FI_EXECUTION_DETAILS SET HOST_NAME=?, STATUS =?, REQUEST=?,RESPONSE=?, MESSAGE =?, REQUEST_TYPE = ?, DATETIME = SYSDATE, ACCOUNT_NUMBER = ?, RETRIGGER = ? WHERE PINSTID = ? AND SERVICE_NAME = ? AND FACILITY = '"
					+ pojo.getFacility() + "'";
		} else if (nameList.contains(pojo.getServiceName())) {
			flag = true;
			query = "UPDATE LSM_FI_EXECUTION_DETAILS   SET HOST_NAME=?, STATUS =?, REQUEST=?,RESPONSE=?, MESSAGE =?, REQUEST_TYPE = ?, DATETIME = SYSDATE, RETRIGGER = ?  WHERE ACCOUNT_NUMBER = ? AND PINSTID = ? AND SERVICE_NAME = ?";
			logger.info("Into 2nd query");
		} else {
			query = "UPDATE LSM_FI_EXECUTION_DETAILS   SET HOST_NAME=?, STATUS =?, REQUEST=?,RESPONSE=?, MESSAGE =?, REQUEST_TYPE = ?, DATETIME = SYSDATE, ACCOUNT_NUMBER = ?, RETRIGGER = ? WHERE PINSTID = ? AND SERVICE_NAME = ?";
			logger.info("Into 3rd query");
		}
		int afftectedRows = 0;
		try (Connection con = DBConnect.getConnection(); PreparedStatement ps = con.prepareStatement(query);) {
			ps.setString(1, InetAddress.getLocalHost().getHostAddress());
			ps.setString(2, pojo.getStatus());
			ps.setString(3, pojo.getServiceRequest());
			ps.setString(4, pojo.getServiceResponse());
			ps.setString(5, pojo.getMessage());
			ps.setString(6, pojo.getRequestType());
			if (flag) {
				logger.info("------------------------- Flag is true ---------------------");
				ps.setString(7, String.valueOf(pojo.isReTrigger()));
				ps.setString(8, pojo.getAccountNumber());
			} else {
				ps.setString(7, pojo.getAccountNumber());
				ps.setString(8, String.valueOf(pojo.isReTrigger()));
			}
			ps.setString(9, pojo.getPinstId());
			ps.setString(10, pojo.getServiceName());
			afftectedRows = ps.executeUpdate();
			if (afftectedRows > 0) {
				con.commit();
				logger.info("Status Updated Successfully!!!");
			} else {
				logger.info("Status Not Updated !!!");
			}
		} catch (Exception e) {
			logger.info("ServiceDetails.updateInitialStatusInFiExecutionTable() {}\n"
					+ OperationUtillity.traceException(e));
		}
		logger.info("ServiceDetails.updateInitialStatusInFiExecutionTable()-->" + afftectedRows);
	}

	public List<ServiceExecutionDetails> svtServiceDetails(String pinstId, List<Map<String, String>> finalListOfMap) {
		List<ServiceExecutionDetails> listOfPojo = new ArrayList<>();
		for (Map<String, String> IndividualSecurityMapData : finalListOfMap) {
			if ("Fixed Deposit (Others)".equalsIgnoreCase(IndividualSecurityMapData.get("SECURITY_TYPE"))) {
				List<Map<String, String>> fdDetailsList = svtFIServiceUtility.getFixedDepositDetails(pinstId,
						IndividualSecurityMapData.get("SECURITY_NAME"));
				logger.info("FD DETAILS CHECK {}", fdDetailsList);
				if (!fdDetailsList.isEmpty()) {
					for (Map<String, String> fdMap : fdDetailsList) {
//			new ServiceExecutionDetails(pinstId, serviceName, requestType, facility, accountNumber, request, response, status, message);
						listOfPojo.add(new ServiceExecutionDetails(pinstId, "SVT", null,
								fdMap.get("SECURITY_NAME") + " :: " + IndividualSecurityMapData.get("SECURITY_TYPE")
										+ " :: " + fdMap.get("FD_ACCOUNT_NUMBER"),
								fdMap.get("SECURITY_TYPE"), null, null, "All Child services must success", null,
								commonUtility.createRequestUUID(), "10"));
						listOfPojo.addAll(svtLinkgaeDetails(pinstId, IndividualSecurityMapData));
					}
				}
			} else if ("Immovable Fixed Assets".equalsIgnoreCase(IndividualSecurityMapData.get("SECURITY_TYPE"))) {
				listOfPojo.add(new ServiceExecutionDetails(pinstId, "SVT", null,
						IndividualSecurityMapData.get("SECURITY_NAME"), IndividualSecurityMapData.get("SECURITY_TYPE"),
						null, null, "All Child services must success", null, commonUtility.createRequestUUID(), "10"));
				listOfPojo.addAll(svtLinkgaeDetails(pinstId, IndividualSecurityMapData));
			}
		}
		return listOfPojo;
	}

	public List<ServiceExecutionDetails> svtLinkgaeDetails(String pinstId,
			Map<String, String> IndividualSecurityMapData) {
		List<ServiceExecutionDetails> listOfPojo = new LinkedList<>();
		try {
			List<String> products = svtLinkageUtils.getSecurityWiseProducts(pinstId,
					IndividualSecurityMapData.get("SECURITY_NAME"));
			if (!products.isEmpty()) {
				for (String product : products) {
					String facility = "SVTLinkageService :" + IndividualSecurityMapData.get("SECURITY_NAME") + " : "
							+ IndividualSecurityMapData.get("SECURITY_TYPE") + " : " + product
							+ " ::: SUB_TYPE_SECURITY - " + IndividualSecurityMapData.get("SUB_TYPE_SECURITY_SVT");
					listOfPojo.add(new ServiceExecutionDetails(pinstId, "SVT LINKAGE", null, facility, null, null, null,
							"SVT Service must success for further execution", null, commonUtility.createRequestUUID(),
							"10"));
				}
			}
		} catch (Exception e) {
			logger.error("ServiceDetails.svtLinkgaeDetails(){}", e);
		}
		logger.info("svtLinkgaeDetails{}", listOfPojo);
		return listOfPojo;
	}

	public List<ServiceExecutionDetails> drawingPowerCheckDetails(String pinstId, String facility,
			String accountNumber) {
		List<ServiceExecutionDetails> listOfPojo = new ArrayList<>();
		listOfPojo.add(new ServiceExecutionDetails(pinstId, "DRAWING POWER CHECK", null, facility, accountNumber, null,
				null, "Account and Limit Node Linkgae Service must success for further execution", null,
				commonUtility.createRequestUUID(), "0"));
		listOfPojo.add(new ServiceExecutionDetails(pinstId, "DRAWING POWER UPDATE", null, facility, accountNumber, null,
				null, "Drawing Power Updation Service must success for further execution", null,
				commonUtility.createRequestUUID(), "0"));
		return listOfPojo;
	}

	public List<ServiceExecutionDetails> feeDetails(String pinstId) {
		List<Map<String, String>> getDataListOfMap = OperationUtillity.getFeeRecoveryData(pinstId, "common");
		List<ServiceExecutionDetails> listOfPojo = new ArrayList<>();
		for (Map<String, String> mapp : getDataListOfMap) {
			logger.info("mapp check in 1st fro-->" + mapp);
			for (Entry<String, String> entry : mapp.entrySet()) {
				logger.info("mapp check in 2ndfor -->" + mapp);
				if (entry.getKey().contains("Fee_Type")) {
					String s = entry.getKey().split("_")[2];
					logger.info("s check-->" + s);
					if (OperationUtillity.NullReplace(mapp.get("Fee_Type_" + s)).equalsIgnoreCase("Loan Processing Fee")
							|| OperationUtillity.NullReplace(mapp.get("Fee_Type_" + s))
									.equalsIgnoreCase("Valuation Charges")
							|| OperationUtillity.NullReplace(mapp.get("Fee_Type_" + s)).equalsIgnoreCase("Legal Fees")
							|| OperationUtillity.NullReplace(mapp.get("Fee_Type_" + s))
									.equalsIgnoreCase("Processing Fee")
							|| OperationUtillity.NullReplace(mapp.get("Fee_Type_" + s))
									.equalsIgnoreCase("Valuation Fee/Legal Fees (if there)")
							|| OperationUtillity.NullReplace(mapp.get("Fee_Type_" + s))
									.equalsIgnoreCase("Processing Fee/Valuation Fee")) {
						listOfPojo.add(new ServiceExecutionDetails(pinstId, "FEE RECOVERY", null,
								mapp.get("Fee_Type_" + s), null, null, null,
								"Account & Limit Node Linkage service must be success for further execution", null,
								commonUtility.createRequestUUID(), "8"));
						break;
					}
				}
			}
		}
		return listOfPojo;
	}

	public List<ServiceExecutionDetails> leiUrccDetails(String pinstId) {
		List<ServiceExecutionDetails> listOfPojo = new ArrayList<>();
		List<Map<String, String>> uniqueCustIdsListofMap;

		try {
			uniqueCustIdsListofMap = utility.getStatusCodeDataMap(pinstId);
			if (uniqueCustIdsListofMap.size() == 0) {
				Map<String, String> map = leiUrcUtil.getLeiUrccNums(pinstId).get(0);
				listOfPojo.add(new ServiceExecutionDetails(pinstId, "LEI_URCC_NUMBER_ENQUIRY", null, map.get("CUSTID"),
						null, null, null, "Parent service must success for further execution", null,
						commonUtility.createRequestUUID(), "9"));
				if (map.get("LEI_NUMBER") != null && !"".equals(map.get("LEI_NUMBER"))) {
					listOfPojo.add(new ServiceExecutionDetails(pinstId, "LEI NUMBER", null, map.get("CUSTID"),
							map.get("LEI_NUMBER"), null, null, "LEI Enquiry service must success for further execution",
							null, commonUtility.createRequestUUID(), "9"));
//					listOfPojo.add(new ServiceExecutionDetails(pinstId, "LEI VERIFICATION", null, map.get("CUSTID"),
//							map.get("LEI_NUMBER"), null, null,
//							"LEI Add/Update service must success for further execution", null,
//							commonUtility.createRequestUUID(), "9"));
				}
				if (map.get("URCC_NUMBER") != null && !"".equals(map.get("URCC_NUMBER"))) {
					listOfPojo.add(new ServiceExecutionDetails(pinstId, "URCC NUMBER", null, map.get("CUSTID"),
							map.get("URCC_NUMBER"), null, null,
							"URCC Enquiry service must success for further execution", null,
							commonUtility.createRequestUUID(), "9"));
//					listOfPojo.add(new ServiceExecutionDetails(pinstId, "URCC VERIFICATION", null, map.get("CUSTID"),
//							map.get("URCC_NUMBER"), null, null,
//							"URCC Add/Update service must success for further execution", null,
//							commonUtility.createRequestUUID(), "9"));
				}
			} else {
				Map<String, String> inputMap2 = utility.getLEI_URCC_InputDate(pinstId);
				for (Map<String, String> map : uniqueCustIdsListofMap) {
					listOfPojo.add(new ServiceExecutionDetails(pinstId, "LEI_URCC_NUMBER_ENQUIRY", null,
							map.get("CUSTID"), null, null, null, "Parent service must success for further execution",
							null, commonUtility.createRequestUUID(), "9"));

					if (inputMap2.get("LEI_NUMBER") != null && !"".equals(inputMap2.get("LEI_NUMBER"))) {
						logger.info("Inserting LEI data for custid ->" + map.get("CUSTID"));
						listOfPojo.add(new ServiceExecutionDetails(pinstId, "LEI NUMBER", null, map.get("CUSTID"),
								inputMap2.get("LEI_NUMBER"), null, null,
								"LEI Enquiry service must success for further execution", null,
								commonUtility.createRequestUUID(), "9"));
//						listOfPojo.add(new ServiceExecutionDetails(pinstId, "LEI VERIFICATION", null, map.get("CUSTID"),
//								inputMap2.get("LEI_NUMBER"), null, null,
//								"LEI Add/Update service must success for further execution", null,
//								commonUtility.createRequestUUID(), "9"));
					}
					if (inputMap2.get("URCC_NUMBER") != null && !"".equals(inputMap2.get("URCC_NUMBER"))) {
						logger.info("Inserting URCC data for custid ->" + map.get("CUSTID"));
						listOfPojo.add(new ServiceExecutionDetails(pinstId, "URCC NUMBER", null, map.get("CUSTID"),
								inputMap2.get("URCC_NUMBER"), null, null,
								"URCC Enquiry service must success for further execution", null,
								commonUtility.createRequestUUID(), "9"));
//						listOfPojo.add(new ServiceExecutionDetails(pinstId, "URCC VERIFICATION", null,
//								map.get("CUSTID"), inputMap2.get("URCC_NUMBER"), null, null,
//								"URCC Add/Update service must success for further execution", null,
//								commonUtility.createRequestUUID(), "9"));
					}
				}
			}
		} catch (SQLException e) {
			logger.error("ServiceDetails.leiUrccDetails(){}", OperationUtillity.traceException(e));
		}
		return listOfPojo;
	}

	public List<ServiceExecutionDetails> schemeAndStatusCodeDetails(String pinstId) {
		List<ServiceExecutionDetails> listOfPojo = new ArrayList<>();
		List<String> codeList = Arrays.asList("CAGEN", "CAKIT", "CABUS");
		Map<String, Map<String, String>> statusCodeMap = statusUtils.finalMap(pinstId);
		for (Map.Entry<String, Map<String, String>> inputStatusMap : statusCodeMap.entrySet()) {
			listOfPojo.add(new ServiceExecutionDetails(pinstId, "STATUS CODE UPDATION", null, null,
					inputStatusMap.getValue().get("Account_Id"), null, null, null, null,
					commonUtility.createRequestUUID(), ""));
			if (codeList.contains(inputStatusMap.getValue().get("Schm_code"))) {
				listOfPojo.add(new ServiceExecutionDetails(pinstId, "SCHEME CODE UPDATION", null, null,
						inputStatusMap.getValue().get("Account_Id"), null, null, null, null,
						commonUtility.createRequestUUID(), ""));
			}
		}
		return listOfPojo;
	}

	public List<ServiceExecutionDetails> svtModuleCommon(String pinstId, String limitType) throws SQLException {

		logger.info("ServiceDetails.svtModuleCommon().called().lineNo=701 pinstId [" + pinstId + "] limitType ["
				+ limitType + "]");

		String processName = pinstId.contains("LSM") ? "Limit_Setup" : "Monitoring";

		List<ServiceExecutionDetails> listOfPojo = new ArrayList<>();

		Map<String, String[]> limitData = new HashMap<String, String[]>();

		List<MainPojo> mainPojoList = svtMonitoringDao.getSvtModuleCommonDataList(pinstId, processName);

		logger.info("ServiceDetails.svtModuleCommon().limitType(" + limitType + ").MainPojoList = "
				+ mainPojoList.toString());

		if (!("First Limit setup".toUpperCase().equalsIgnoreCase(limitType))
				&& !("First Limit set up".toUpperCase().equalsIgnoreCase(limitType))) { // MODIFICATION FOR RENEWAL CASE
			logger.info(" if case is renewal--" + limitType);
			int count_inq = 0;
			try (Connection con = DBConnect.getConnection()) {
				limitData = SvtMonitoringDao.fetchLimitPrefixSuffix(pinstId, con, processName);
			}

			for (Map.Entry<String, String[]> entry : limitData.entrySet()) {
				String facilityname = entry.getKey();
				String[] pref_suff = entry.getValue();

				List<Map<String, String>> listOfCC = svtMonitoringDao.checkInquiryDetailsInMaster(pinstId, processName,
						pref_suff);

				logger.info("\n[110]ServiceDetails.svtModuleCommon().pinstid(" + pinstId + ").listOfCC = "
						+ listOfCC.toString());

				for (Map<String, String> map : listOfCC) {
					logger.info("\n[110]ServiceDetails.svtModuleCommon().pinstid(" + pinstId + ").listOfCC map= "
							+ map.toString());
					if (map.containsValue("FAILED")) {
						listOfPojo.add(new ServiceExecutionDetails(pinstId, "SVT INQUIRY",
								"SVT INQUIRY : " + facilityname + " : " + pref_suff[0].trim() + "/"
										+ pref_suff[1].trim(),
								"SVT INQUIRY : " + facilityname + " : " + pref_suff[0].trim() + "/"
										+ pref_suff[1].trim(),
								null, null, null, "All Child services must success", null,
								commonUtility.createRequestUUID(), "10"));
					}
					if (map.containsValue("SUCCESS")) {
//						if (count_inq == 0) {
							listOfPojo.add(new ServiceExecutionDetails(pinstId, "SVT INQUIRY",
									"SVT INQUIRY : " + facilityname + " : " + pref_suff[0].trim() + "/"
											+ pref_suff[1].trim(),
									"SVT INQUIRY : " + facilityname + " : " + pref_suff[0].trim() + "/"
											+ pref_suff[1].trim(),
									null, null, null, "All Child services must success", null,
									commonUtility.createRequestUUID(), "10"));
//						}
						logger.info("ServiceDetails.svtModuleCommon().pinstid(" + pinstId + ").COLLATERAL_ID = ["+ map.get("COLLATERAL_ID")+"]");
						if( map.get("COLLATERAL_ID") != null && !map.get("COLLATERAL_ID").isEmpty()) {
							
							listOfPojo.add(new ServiceExecutionDetails(pinstId, "SVT DELINK",
									"SVT DELINK : " + facilityname + " : " + map.get("COLLATERAL_ID"),
									"SVT DELINK : " + facilityname + " : " + map.get("COLLATERAL_ID"), null, null, null,
									"All Child services must success", null, commonUtility.createRequestUUID(), "10"));
							listOfPojo.add(new ServiceExecutionDetails(pinstId, "SVT WITHDRAWAL",
									"SVT WITHDRAWAL : " + facilityname + " : " + map.get("SEC_TYPE") + " : "
											+ map.get("COLLATERAL_ID"),
									"SVT WITHDRAWAL : " + facilityname + " : " + map.get("SEC_TYPE") + " : "
											+ map.get("COLLATERAL_ID"),
									null, null, null, "All Child services must success", null,
									commonUtility.createRequestUUID(), "10"));
							
						}
						
					}
					count_inq++;
				}
			}
		}

		for (MainPojo mainPojo : mainPojoList) {

		if ("Yes".equalsIgnoreCase(mainPojo.getSecurity_Created()) && "Activity completed".equalsIgnoreCase(mainPojo.getReasonForClosure())) {
		//	if ("Activity completed".equalsIgnoreCase(mainPojo.getReasonForClosure())) {
				for (InnerPojo innerPojo : mainPojo.getInnerPojo()) {

					String requestUuid = commonUtility.createRequestUUID();
					String dateAndTime = commonUtility.dateFormat();

					mainPojo.setSubTypeSecurity(innerPojo.getSub_Type_Security());
					mainPojo.setTypeOfSecurity(innerPojo.getType_Of_Security());
					mainPojo.setProduct(innerPojo.getProduct());
					mainPojo.setLimitPrefix(innerPojo.getLimit_Prefix());
					mainPojo.setLimitSuffix(innerPojo.getLimit_Suffix());
					mainPojo.setCollateralId("");
					mainPojo.setRequestId(requestUuid);
					mainPojo.setDateAndTime(dateAndTime);
					mainPojo.setPolicyNo(innerPojo.getPolicy_Number());

					logger.info("main pojo--" + mainPojo);
					logger.info("request type for others--mainPojo.getSubTypeSecurity() [" + mainPojo.getSubTypeSecurity() + "]");
					logger.info("request type for others-- "+mainPojo.getPolicyNo()+"]");

					String rqstType = "";
					if (mainPojo.getSubTypeSecurity().equalsIgnoreCase("Other")
							|| mainPojo.getSubTypeSecurity().equalsIgnoreCase("Others")) {
						mainPojo.setSubTypeSecurity("Other");
					}

					if (mainPojo.getSubTypeSecurity().equalsIgnoreCase("LIFE_INSURANCE")
							|| mainPojo.getSubTypeSecurity().equalsIgnoreCase("Mutual_funds_Units") 
							|| mainPojo.getSubTypeSecurity().equalsIgnoreCase("DEPOSITS")) {
						
						logger.info("request type for others--" + rqstType + "["+mainPojo.getSubTypeSecurity()+"]");

						rqstType = OperationUtillity.NullReplace(mainPojo.getSecurityName()) + " : "
								+ OperationUtillity.NullReplace(mainPojo.getSubTypeSecurity()) + " : "
								+ OperationUtillity.NullReplace(mainPojo.getTypeOfSecurity()) + " : "
								+ OperationUtillity.NullReplace(mainPojo.getProduct()) + " : "
								+ OperationUtillity.NullReplace(mainPojo.getPolicyNo());

					} else {

						rqstType = OperationUtillity.NullReplace(mainPojo.getSecurityName()) + " : "
								+ OperationUtillity.NullReplace(mainPojo.getSubTypeSecurity()) + " : "
								+ OperationUtillity.NullReplace(mainPojo.getTypeOfSecurity()) + " : "
								+ OperationUtillity.NullReplace(mainPojo.getProduct());

					}

					logger.info("request type for others--" + rqstType);

					listOfPojo.add(new ServiceExecutionDetails(pinstId, "LODGE COLLATERAL",
							"LODGE COLLATERAL : " + rqstType, "LODGE COLLATERAL : " + rqstType, null, null, null,
							"All Child services must success", null, commonUtility.createRequestUUID(), "10"));
					listOfPojo.add(new ServiceExecutionDetails(pinstId, "LODGE COLLATERAL LINKAGE",
							"LODGE COLLATERAL LINKAGE : " + rqstType, "LODGE COLLATERAL LINKAGE : " + rqstType, null,
							null, null, "Lodge Collateral must be success", null, commonUtility.createRequestUUID(),
							"10"));
				}
			}
		}

		return listOfPojo;
	}
}
