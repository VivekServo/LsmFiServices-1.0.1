package com.LsmFiServices.FiLsmController;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.LsmFiServices.FiLsmService.SchemeAndGLCodeUpdationService;
import com.LsmFiServices.Utility.CaseRouting;
import com.LsmFiServices.Utility.OperationUtillity;
import com.LsmFiServices.Utility.StatusCodeServiceUtility;

@RestController
public class SchemeAndGLCodeController {
	private static final Logger logger = LoggerFactory.getLogger(SchemeAndGLCodeController.class);

	@Autowired
	private SchemeAndGLCodeUpdationService service;

	@Autowired
	private StatusCodeServiceUtility statusUtils;
	@Autowired
	private CaseRouting route;

	@GetMapping("/schemcode")
	public ResponseEntity<String> executeSchemeCodeUpdation(@RequestParam(name = "PINSTID") String pinstId,
			@RequestParam(name = "FACILITY") String requesttype) {
		String response = null;
		try {
//		 "STATUS CODE UPDATION :: "+"ACCOUNT NUMBER :: "+mapData.get("Account_Id")+"STATUS CODE :: "+OutPut_SC;
			String accountNum = requesttype.split("::")[2].split(",")[0].trim();
			Map<String, Map<String, String>> finalInputMap = statusUtils.finalMapIndividual(pinstId, accountNum);
			response = service.executeSchemeCode(pinstId, finalInputMap.get(accountNum));
			logger.info("SchemeAndGLCodeController.consumeFinacle() :: " + response);
		} catch (Exception e) {
			logger.error(OperationUtillity.traceException(e));
		} finally {
			route.updateFIStatusInEXT(pinstId);
		}
		if (response.equalsIgnoreCase("SUCCESS"))
			return ResponseEntity.ok(response);
		else
			return ResponseEntity.badRequest().body(response);
	}
}
