package com.LsmFiServices.FiLsmController;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import javax.xml.soap.SOAPException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.LsmFiServices.FiLsmService.ReRunService;
import com.LsmFiServices.Utility.CaseRouting;
import com.LsmFiServices.Utility.OperationUtillity;

@RestController
public class ReRunController {

	private static final Logger logger = LoggerFactory.getLogger(ReRunController.class);

	@Autowired
	private ReRunService rerunservice;

	@Autowired
	private CaseRouting route;

	@GetMapping("/reRunService")
	public Map<String, String> retryService(@RequestParam(value = "PINSTID") String pinstId, HttpServletRequest req)
			throws SOAPException, SQLException {
		logger.info("ReRunController.retryService Service CALLED FOR PINSTID-> [" + pinstId + "]");

		Map<String, String> RerunServiceresult = new LinkedHashMap<>();

		try {

			RerunServiceresult = rerunservice.reRunService(pinstId, req);

		} catch (Exception e) {
			logger.error("ReRunController.retryService().Exception-->\n" + OperationUtillity.traceException(e));
		} finally {
			route.updateFIStatusInEXT(pinstId);
		}

		logger.info("ReRunController.retryService Service Completed Successfully FOR PINSTID-> [" + pinstId + "]");
		return RerunServiceresult;

	}
}
