package com.LsmFiServices.FiLsmService;

import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.LsmFiServices.FiLsmController.AccountAndLimitNodeLinkageController;
import com.LsmFiServices.FiLsmController.ChildLimitNodeCreationController;
import com.LsmFiServices.FiLsmController.ChildLimitNodeModificationController;
import com.LsmFiServices.FiLsmController.DrawingPowerUpdationController;
import com.LsmFiServices.FiLsmController.FeeRecoveryController;
import com.LsmFiServices.FiLsmController.LEI_URCC_NumberEnquiryController;
import com.LsmFiServices.FiLsmController.PSLController;
import com.LsmFiServices.FiLsmController.ParentLimitNodeCreationController;
import com.LsmFiServices.FiLsmController.ParentLimitNodeModificationController;
import com.LsmFiServices.FiLsmController.RateLinksController;
import com.LsmFiServices.FiLsmController.SanctionedLimitController;
import com.LsmFiServices.FiLsmController.lodgeCollateralController;
import com.LsmFiServices.Utility.CreateFacilityLimitList;
import com.LsmFiServices.Utility.DrawingPowerUtility;
import com.LsmFiServices.Utility.OperationUtillity;
import com.LsmFiServices.Utility.RevisedServiceSequence;
import com.LsmFiServices.dao.ReRunDao;
import com.LsmFiServices.FiLsmService.FeeRecoveryService;

@Service
public class ReRunService {

	private static final Logger logger = LoggerFactory.getLogger(ReRunService.class);

	@Autowired
	private ReRunDao reRunDao;

	@Autowired
	private RevisedServiceSequence rss;

	@Autowired
	private CreateFacilityLimitList createFacilityLimitList;

	@Autowired
	private ParentLimitNodeCreationController parentnodecreation;

	@Autowired
	private ParentLimitNodeModificationController parentnodemodify;

	@Autowired
	private FeeRecoveryController feerecovery;

	@Autowired
	private LEI_URCC_NumberEnquiryController leiUrccController;

	@Autowired
	private lodgeCollateralController LCController;

	@Autowired
	private FeeRecoveryService feeRecoveryService;

	@SuppressWarnings("static-access")
	public Map<String, String> reRunService(String PINSTID, HttpServletRequest req) {
		logger.info("Entering into reRunService STARTED FOR PINSTID --> [" + PINSTID + "]");

		Map<String, String> reRunFinalMap = new LinkedHashMap<String, String>();
		Map<String, Object> LeiNumberResp = new LinkedHashMap<>();

		try {

			List<String> listofrerunservice = reRunDao.getRerunServiceList(PINSTID);

			if (!listofrerunservice.isEmpty()) {
				reRunFinalMap.putAll(executeRunService(PINSTID, listofrerunservice, req));
//				LeiNumberResp = leiUrccController.runLEI_URCCNumberEnquiry(PINSTID, "common");
////				if (0 == reRunDao.getFeeServiceSuccessCount1(PINSTID)) {
////					reRunFinalMap.putAll(feerecovery.feeRecovery(PINSTID, "common"));
////				}
//				if (reRunDao.checkNonExecutedFeeRecovery(PINSTID) > 0
//						|| reRunDao.checkFailedFeeRecovery(PINSTID) == true) {
//					logger.info("ReRunService.reRunService() : Entered fee recovery for listofrerunservice PINSTID " + PINSTID);
//					reRunFinalMap.putAll(feeRecoveryService.feeRecoveryService(PINSTID, "common"));
//				}
			}

			List<String> listofrerunservice1 = reRunDao.getRerunServiceList1(PINSTID);
			if (!listofrerunservice1.isEmpty()) {
				reRunFinalMap.putAll(executeRunService(PINSTID, listofrerunservice, req));
			}

			LeiNumberResp = leiUrccController.runLEI_URCCNumberEnquiry(PINSTID, "common");
			if (reRunDao.checkNonExecutedFeeRecovery(PINSTID) > 0 || reRunDao.checkFailedFeeRecovery(PINSTID) == true) {
				logger.info("ReRunService.reRunService() : Entered fee recovery for PINSTID "
						+ PINSTID);
				reRunFinalMap.putAll(feeRecoveryService.feeRecoveryService(PINSTID, "common"));
			}

			if (RevisedServiceSequence.getFlagOfLevelTwoServices(PINSTID)) {
				try {
					String processName = PINSTID.contains("LSM") ? "Limit_Setup" : "Monitoring";
					LCController.lodgeCollateralCtrl(PINSTID, "ALL", "ALL", "ALL", "ALL", processName, req);
				} catch (Exception ex) {
					logger.info("reRunService.executeRunService.executelodgeCollateral(ALL)-->"
							+ OperationUtillity.traceException(PINSTID, ex));
				}
			}

			logger.info("Exiting from reRunService for PINSTID --> [" + PINSTID + "] reRunFinalMap [" + reRunFinalMap
					+ "]");
			return reRunFinalMap;

		} catch (Exception e) {
			logger.info("reRunService.(PINSTID )-->" + PINSTID + OperationUtillity.traceException(PINSTID, e));
		}
		return reRunFinalMap;
	}

	public Map<String, String> executeRunService(String PINSTID, List<String> listofrerunservice,
			HttpServletRequest req) {

		logger.info("Entering into reRunService.executeRunService  for --> [" + PINSTID + "]");

		Map<String, String> reRunServiceMap = new LinkedHashMap<String, String>();
		List<Map<String, String>> childFacilityList = new LinkedList<>();

		try {

			for (String lstofser : listofrerunservice) {
				logger.info("inside into reRunService.executeRunService.listofrerunservice  for --> [" + PINSTID
						+ "] SERVICE NAME :: [" + lstofser + "]");

				if (lstofser.contains("DRAWING POWER CHECK")) {

					parentnodecreation.parentLimitNode(PINSTID, req);

				} else if (lstofser.contains("PARENT LIMIT NODE CREATION")) {

					parentnodecreation.parentLimitNode(PINSTID, req);

				} else if (lstofser.contains("PARENT LIMIT NODE MODIFICATION")) {

					parentnodemodify.parentLimitNodeModification(PINSTID, req);

				} else if (lstofser.contains("CHILD LIMIT NODE CREATION")) {

					rss.executeAllChildServices(PINSTID, req);

				} else if (lstofser.contains("CHILD LIMIT NODE MODIFICATION")) {

					rss.executeAllChildServices(PINSTID, req);

				} else if (lstofser.contains("SANCTION LIMIT NODE")) {
					childFacilityList = createFacilityLimitList.createChildList(PINSTID);
					for (Map<String, String> individualFacilityDataMap : childFacilityList) {
						rss.executeServicesSanctionOnwards(PINSTID, individualFacilityDataMap);
					}

				} else if (lstofser.contains("ACCOUNT AND LIMIT NODE LINKAGE")) {
					childFacilityList = createFacilityLimitList.createChildList(PINSTID);
					for (Map<String, String> individualFacilityDataMap : childFacilityList) {
						rss.executeServicesSanctionOnwards(PINSTID, individualFacilityDataMap);
					}

				} else if (lstofser.contains("DRAWING POWER UPDATE")) {

					childFacilityList = createFacilityLimitList.createChildList(PINSTID);
					for (Map<String, String> individualFacilityDataMap : childFacilityList) {
						rss.executeServicesSanctionOnwards(PINSTID, individualFacilityDataMap);
					}

				} else if (lstofser.contains("PSL")) {
					childFacilityList = createFacilityLimitList.createChildList(PINSTID);
					for (Map<String, String> individualFacilityDataMap : childFacilityList) {
						rss.executeServicesSanctionOnwards(PINSTID, individualFacilityDataMap);
					}

				} else if (lstofser.contains("RATE OF INTEREST")) {
					childFacilityList = createFacilityLimitList.createChildList(PINSTID);
					for (Map<String, String> individualFacilityDataMap : childFacilityList) {
						rss.executeServicesSanctionOnwards(PINSTID, individualFacilityDataMap);
					}

				} else if (lstofser.contains("LODGE COLLATERAL") || lstofser.contains("LODGE COLLATERAL LINKAGE")
						|| (lstofser.contains("SVT INQUIRY") || lstofser.contains("SVT DELINK")
								|| lstofser.contains("SVT WITHDRAWAL"))) {
					if (RevisedServiceSequence.getFlagOfLevelTwoServices(PINSTID)) {
						try {
							String processName = PINSTID.contains("LSM") ? "Limit_Setup" : "Monitoring";
							LCController.lodgeCollateralCtrl(PINSTID, "ALL", "ALL", "ALL", "ALL", processName, req);
						} catch (Exception ex) {
							logger.info("reRunService.executeRunService.executelodgeCollateral(ALL)-->"
									+ OperationUtillity.traceException(PINSTID, ex));
						}
					}
				}
			}

		} catch (Exception e) {
			logger.info("reRunService.executeRunService.(PINSTID )-->" + PINSTID
					+ OperationUtillity.traceException(PINSTID, e));
		}

		return reRunServiceMap;

	}

}
