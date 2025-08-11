package com.LsmFiServices.IndividualController;

import java.sql.SQLException;
import java.util.HashMap;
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

import com.LsmFiServices.Utility.CaseRouting;
import com.LsmFiServices.Utility.ESMUtils;
import com.LsmFiServices.Utility.OperationUtillity;
import com.LsmFiServices.Utility.RevisedServiceSequence;
import com.LsmFiServices.Utility.IndividualServices;

@RestController
public class ChildCreationIndController {

	private static final Logger logger = LoggerFactory.getLogger(ChildCreationIndController.class);

	@Autowired
	private RevisedServiceSequence newSequence;

	@Autowired
	private IndividualServices individualServices;

	@Autowired
	private CaseRouting route;

	@Autowired
	private ESMUtils esmUtils;

	@GetMapping("/childNodeCreationInd")
	public String ChildLimitNodeCreation(@RequestParam(value = "PINSTID") String pinstId,
			@RequestParam(value = "FACILITY") String facility, HttpServletRequest req)
			throws SOAPException, SQLException, InterruptedException, ExecutionException {
		logger.info("Entered into Child Creation Individual Controller for PINSTID :: " + pinstId);
		Map<String, Map<String, String>> executeChildServiceIndividually = new HashMap<>();
		try {
			if (esmUtils.caseTypeIsESM(pinstId)) {
				return newSequence.executeESMChildIndividually(pinstId, facility).get(facility).get("Status");
			} else if (esmUtils.getESMFlagForLSM(pinstId)) {
				return individualServices.executeChildServiceIndividually(pinstId, facility, req).get(facility)
						.get("Status");
			} else {
				executeChildServiceIndividually = individualServices.executeChildServiceIndividually(pinstId, facility,
						req);
				logger.info("ChildCreationIndController.ChildLimitNodeCreation(){}", executeChildServiceIndividually);
			}
		} catch (Exception e) {
			logger.info("ChildCreationIndController.ChildLimitNodeCreation(){}", OperationUtillity.traceException(e));
		} finally {
			route.updateFIStatusInEXT(pinstId);
		}
		return String.valueOf(executeChildServiceIndividually);
	}

}
