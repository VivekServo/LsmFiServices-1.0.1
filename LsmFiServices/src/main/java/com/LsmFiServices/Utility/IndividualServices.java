package com.LsmFiServices.Utility;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;
import javax.xml.soap.SOAPException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.LsmFiServices.FiLsmController.lodgeCollateralController;
import com.LsmFiServices.FiLsmService.ChildLimitNodeModificationService;
import com.LsmFiServices.FiLsmService.FeeRecoveryService;
import com.LsmFiServices.FiLsmService.SVTFIService;
import com.LsmFiServices.Utility.CreateFacilityLimitList;
import com.LsmFiServices.Utility.ESMUtils;
import com.LsmFiServices.Utility.OperationUtillity;
import com.LsmFiServices.Utility.ParentLimitNodeModificationUtility;
import com.LsmFiServices.Utility.ServicesSequenceLogics;
import com.LsmFiServices.dao.AccountAndLimitNodeLinkageDao;
import com.LsmFiServices.dao.ChildLimitNodeCreationDao;
import com.LsmFiServices.dao.PSLDao;
import com.LsmFiServices.dao.RateOfInterestDao;
import com.LsmFiServices.dao.SanctionedLimitDao;

@Component
public class IndividualServices {
	private static final Logger logger = LoggerFactory.getLogger(IndividualServices.class);

	@Autowired
	private CreateFacilityLimitList createFacilityLimitList;

	@Autowired
	private ChildLimitNodeModificationService childLimitNodeModificationService;

	@Autowired
	private SanctionedLimitDao sanctionedLimitDao;

	@Autowired
	private ChildLimitNodeCreationDao childLimitNodeCreationDao;

	@Autowired
	private AccountAndLimitNodeLinkageDao accountAndLimitNodeLinkageDao;

	@Autowired
	private PSLDao PSLDao;

	@Autowired
	private RateOfInterestDao RateOfInterestDao;

	@Autowired
	private SVTFIService svtService;

	@Autowired
	private FeeRecoveryService feeService;

	@Autowired
	private lodgeCollateralController lodgeCollateralCntlr;

	@Autowired
	private ParentLimitNodeModificationUtility parentModUtility;

	@Autowired
	private ESMUtils esmUtils;

	public Map<String, Map<String, String>> executeChildServiceIndividually(String pinstId, String facility,
			HttpServletRequest req) {
		Map<String, String> childLimitNodeResponseMap = new LinkedHashMap<>();
		String proposalType = OperationUtillity.getProposalType(pinstId);
		Map<String, Map<String, String>> fiServiceResMap = new HashMap<>();
		Map<String, String> individualFacilityDataMap = new LinkedHashMap<>();
		try {
			individualFacilityDataMap = createFacilityLimitList.getfacilityWiseData(pinstId, facility);

			if (!"FRESH SANCTION".equalsIgnoreCase(proposalType) && ((!facility.contains("CROSS CALL")
					&& parentModUtility.isLimitAsPerSanctionIsZero(pinstId, facility))
					|| (facility.contains("CROSS CALL")
							&& parentModUtility.isLimitAsPerSanctionIsZeroForCrossCall(pinstId, facility)))) {
				logger.info("IndividualServices.executeChildServiceIndividually() :: Child Service check for PINSTID "
						+ pinstId + " :: Into 1st condition");
				childLimitNodeResponseMap = childLimitNodeCreationDao.childLimitNodeCreationDaoImlp(pinstId,
						individualFacilityDataMap);
				logger.info("childLimitNodeCreationDaoImlp-->" + childLimitNodeResponseMap);
				fiServiceResMap.put(
						"childLimitNodeResponseMap" + " : "
								+ OperationUtillity.NullReplace(individualFacilityDataMap.get("FACILITY_NAME")),
						childLimitNodeResponseMap);
			}

			else if (((!facility.contains("CROSS CALL")
					&& !parentModUtility.isLimitAsPerSanctionIsZero(pinstId, facility))
					|| (facility.contains("CROSS CALL")
							&& !parentModUtility.isLimitAsPerSanctionIsZeroForCrossCall(pinstId, facility)))
					&& (proposalType.contains("RENEWAL") || proposalType.contains("ENHANCEMENT"))) {
				logger.info("IndividualServices.executeChildServiceIndividually() :: Child Service check for PINSTID "
						+ pinstId + " :: Into 2nd condition");
				String status = childLimitNodeModificationService
						.childLimitNodeModificationService(pinstId, individualFacilityDataMap).get("Status");
				logger.info("childLimitNodeModificationService-->" + childLimitNodeResponseMap);
				fiServiceResMap.put(
						"childLimitNodeModification" + " : "
								+ OperationUtillity.NullReplace(individualFacilityDataMap.get("FACILITY_NAME")),
						childLimitNodeResponseMap);
			} else {
				logger.info("IndividualServices.executeChildServiceIndividually() :: Child Service check for PINSTID "
						+ pinstId + " :: Into 3rd condition");
				childLimitNodeResponseMap = childLimitNodeCreationDao.childLimitNodeCreationDaoImlp(pinstId,
						individualFacilityDataMap);
				logger.info("childLimitNodeCreationDaoImlp-->" + childLimitNodeResponseMap);
				fiServiceResMap.put(
						"childLimitNodeResponseMap" + " : "
								+ OperationUtillity.NullReplace(individualFacilityDataMap.get("FACILITY_NAME")),
						childLimitNodeResponseMap);
			}
		} catch (Exception e) {
			logger.info(
					"IndividualServices.executeChildServiceIndividually()-->" + OperationUtillity.traceException(e));
		}
		return fiServiceResMap;
	}

	public String executeLSMChildsAfterESM(String pinstId, String facility, HttpServletRequest req) {
		Map<String, String> childLimitNodeResponseMap = new LinkedHashMap<>();
		String status = "";
		try {
			Map<String, String> individualFacData = createFacilityLimitList.getfacilityWiseData(pinstId, facility);
			String facilityName = individualFacData.get("FACILITY_NAME");
			boolean isLimitAmountZero = false;
			isLimitAmountZero = commonUtility.isZero(individualFacData.get("AMOUNT_LIMIT"));
			if (facilityName.contains("CROSS CALL")) {
				if (isLimitAmountZero && !esmUtils.caseTypeIsESM(pinstId)) {
					return status;
				}
			} else {
				if (isLimitAmountZero && parentModUtility.isLimitAsPerSanctionIsZero(pinstId, facilityName)
						&& !esmUtils.caseTypeIsESM(pinstId)) {
					return status; // if limit amount is 0 then child and subsequent services wont execute
				}
			}
			status = childLimitNodeModificationService.childLimitNodeModificationService(pinstId, individualFacData)
					.get("Status");
			logger.info("childLimitNodeModificationDaoImlp-->" + childLimitNodeResponseMap);

		} catch (Exception e) {
			logger.error("IndividualServices.executeLSMChildsAfterESM(){}", OperationUtillity.traceException(e));
		}
		return status;
	}
}
