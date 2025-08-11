package com.LsmFiServices.IndividualController;

import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.LsmFiServices.FiLsmService.ParentLimitNodeModificationService;
import com.LsmFiServices.Utility.CaseRouting;
import com.LsmFiServices.Utility.DrawingPowerUtility;
import com.LsmFiServices.Utility.ESMUtils;
import com.LsmFiServices.Utility.OperationUtillity;
import com.LsmFiServices.Utility.ParentLimitNodeModificationUtility;
import com.LsmFiServices.Utility.ServicesSequenceLogics;
import com.LsmFiServices.dao.ParentLimitNodeCreationDao;

@RestController
public class ParentCreationIndController {

	private static final Logger logger = LoggerFactory.getLogger(ParentCreationIndController.class);

	@Autowired
	private ParentLimitNodeCreationDao parentLimitNodeCreationDao;

	@Autowired
	private ParentLimitNodeModificationUtility parentLimitNodeModificationUtility;

	@Autowired
	private OperationUtillity utility;

	@Autowired
	private ParentLimitNodeModificationService service;

	@Autowired
	private CaseRouting route;

	@Autowired
	private ESMUtils esmUtils;

	@Autowired
	private DrawingPowerUtility drgPwrUtils;

	@GetMapping("/parentNodeCreationInd")
	public String parentLimitNode(@RequestParam(value = "PINSTID") String pinstId, HttpServletRequest req)
			throws Exception {
		logger.info("Entered into Parent Creation Individual Controller for PINSTID :: " + pinstId);
		String status = "Parent Limit Node Creation Is Not Executed Due To Some Problem Occured..!";
		String proposalType = parentLimitNodeModificationUtility.getProposalType(pinstId);
		String limitType = parentLimitNodeModificationUtility.getLimitType(pinstId);
		logger.info("Entered into Parent Limit Node Controller for --->" + pinstId);
		int DPCheckCount = drgPwrUtils.getDPFlagCheckToProceed(pinstId);
		if (DPCheckCount > 0) {
			status = "Parent Limit Node Creation Is Not Executed Due To DP Check is not Success for all Accounts..!";
		} else {
			Map<String, String> GetEXTData = utility.GetParentLimitNodeData(pinstId);

			try {
				logger.info("if check :: " + esmUtils.caseTypeIsESM(pinstId) + " pinstid :: " + pinstId);
				logger.info("else if check :: " + esmUtils.getESMFlagForLSM(pinstId) + " pinstid :: " + pinstId);
				logger.info("else check  pinstid :: " + pinstId);
				if (esmUtils.caseTypeIsESM(pinstId)) {
					if (ServicesSequenceLogics.checkStatusOfIndividualServiceFlag("PARENT LIMIT NODE CREATION",
							pinstId)) {

						if (!("First Limit setup".toUpperCase().equalsIgnoreCase(limitType))
								&& !("First Limit set up".toUpperCase().equalsIgnoreCase(limitType))) {
							status = service.parentLimitNodeModificationService(pinstId, GetEXTData);

						} else {
							status = parentLimitNodeCreationDao.parentLimitNodeCreationService(pinstId, GetEXTData);
						}
					}
				} else if (esmUtils.getESMFlagForLSM(pinstId)) {
					if (ServicesSequenceLogics.checkStatusOfIndividualServiceFlag("PARENT LIMIT NODE MODIFICATION",
							pinstId)) {
						status = service.parentLimitNodeModificationService(pinstId, GetEXTData);

					}
				} else {
					logger.info("Into the else of parent " + pinstId);
					logger.info("Into the else of parent limit type" + limitType);
					if (!("First Limit setup".toUpperCase().equalsIgnoreCase(limitType))
							&& !("First Limit set up".toUpperCase().equalsIgnoreCase(limitType))) {
						status = service.parentLimitNodeModificationService(pinstId, GetEXTData);

					} else {
						status = parentLimitNodeCreationDao.parentLimitNodeCreationService(pinstId, GetEXTData);
					}
				}
			} catch (Exception e) {
				logger.info(OperationUtillity.traceException(e, pinstId));
			} finally {
				route.updateFIStatusInEXT(pinstId);
			}
		}
		return status;
	}

}
