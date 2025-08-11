package com.LsmFiServices.IndividualController;

import java.sql.SQLException;
import java.util.concurrent.ExecutionException;

import javax.servlet.http.HttpServletRequest;
import javax.xml.soap.SOAPException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.LsmFiServices.FiLsmController.ChildLimitNodeModificationController;
import com.LsmFiServices.Utility.CaseRouting;
import com.LsmFiServices.Utility.ESMUtils;
import com.LsmFiServices.Utility.IndividualServices;
import com.LsmFiServices.Utility.OperationUtillity;
import com.LsmFiServices.Utility.RevisedServiceSequence;

@RestController
public class ChildModificationIndController {

	@Autowired
	private RevisedServiceSequence newSequence;

	@Autowired
	private IndividualServices individualServices;

	@Autowired
	private CaseRouting route;

	@Autowired
	private ESMUtils esmUtils;

	private static final Logger logger = LoggerFactory.getLogger(ChildModificationIndController.class);

	@GetMapping("/childNodeModificationInd")
	public String childLimitNodeModification(@RequestParam(value = "PINSTID") String pinstId,
			@RequestParam(value = "FACILITY") String facility, HttpServletRequest req)
			throws SOAPException, SQLException, InterruptedException, ExecutionException {

		logger.info("Entered into Child Modification Individual Controller for PINSTID :: " + pinstId);
		String status = "";
		try {
			if (esmUtils.caseTypeIsESM(pinstId)) {
				status = newSequence.executeESMChildIndividually(pinstId, facility).get(facility).get("Status");
			} else if (esmUtils.getESMFlagForLSM(pinstId)) {
				individualServices.executeLSMChildsAfterESM(pinstId, facility, req);
			} else {
				logger.info("Modification for plain LSM::" + pinstId + " :: " + facility);
				individualServices.executeChildServiceIndividually(pinstId, facility, req);
			}
		} catch (Exception e) {
			logger.info(OperationUtillity.traceException(e, pinstId));
		} finally {
			route.updateFIStatusInEXT(pinstId);
		}
		return status;
	}

}
