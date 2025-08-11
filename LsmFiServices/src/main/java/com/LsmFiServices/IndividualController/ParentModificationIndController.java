package com.LsmFiServices.IndividualController;

import java.sql.SQLException;
import java.util.Map;
import java.util.concurrent.ExecutionException;

import javax.servlet.http.HttpServletRequest;
import javax.xml.soap.SOAPException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.LsmFiServices.FiLsmController.LEI_URCC_NumberEnquiryController;
import com.LsmFiServices.FiLsmController.ParentLimitNodeModificationController;
import com.LsmFiServices.FiLsmService.ParentLimitNodeModificationService;
import com.LsmFiServices.Utility.CaseRouting;
import com.LsmFiServices.Utility.ESMUtils;
import com.LsmFiServices.Utility.OperationUtillity;
import com.LsmFiServices.Utility.RevisedServiceSequence;
import com.LsmFiServices.Utility.ServicesSequenceLogics;

@RestController
public class ParentModificationIndController {
	@Autowired
	private ParentLimitNodeModificationService service;

	@Autowired
	private OperationUtillity utility;

	@Autowired
	private CaseRouting route;

	@Autowired
	private ESMUtils esmUtils;

	private static final Logger logger = LoggerFactory.getLogger(ParentModificationIndController.class);

	@GetMapping("/parentNodeModificationInd")
	public String parentLimitNodeModification(@RequestParam(value = "PINSTID") String pinstid, HttpServletRequest req)
			throws SQLException, InterruptedException, ExecutionException, SOAPException {
		logger.info("Entered into Parent Modification Individual Controller for PINSTID :: " + pinstid);
		String status = "Parent Limit Node Creation Is Not Executed Due To Some Problem Occured..!";
		try {
			Map<String, String> parentModInputMap = utility.GetParentLimitNodeData(pinstid);

			logger.info("if check :: " + esmUtils.caseTypeIsESM(pinstid) + " pinstid :: " + pinstid);
			logger.info("else if check :: " + esmUtils.getESMFlagForLSM(pinstid) + " pinstid :: " + pinstid);
			logger.info("else check  pinstid :: " + pinstid);
			if (esmUtils.getESMFlagForLSM(pinstid)) {
				if (ServicesSequenceLogics.checkStatusOfIndividualServiceFlag("PARENT LIMIT NODE MODIFICATION",
						pinstid)) {
					status = service.parentLimitNodeModificationService(pinstid, parentModInputMap);
				}
			} else {
				logger.info("ParentLimitNodeModificationController.parentLimitNodeModification() else " + pinstid);
				status = service.parentLimitNodeModificationService(pinstid, parentModInputMap);
			}
		} catch (Exception e) {
			logger.info(OperationUtillity.traceException(e, pinstid));
		} finally {
			route.updateFIStatusInEXT(pinstid);
		}
		return status;
	}

}
