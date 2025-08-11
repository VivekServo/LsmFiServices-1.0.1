package com.LsmFiServices.FiLsmController;

import java.sql.SQLException;
import java.util.Map;

import javax.xml.soap.SOAPException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.LsmFiServices.FiLsmService.StatusUpdateService;
import com.LsmFiServices.Utility.CaseRouting;
import com.LsmFiServices.Utility.OperationUtillity;
import com.LsmFiServices.Utility.StatusCodeServiceUtility;

@RestController
public class StatusCodeControllerNew {

    private static final Logger logger = LoggerFactory.getLogger(StatusCodeControllerNew.class);

    @Autowired
    private StatusUpdateService service;

    @Autowired
    private CaseRouting route;

    @Autowired
    private StatusCodeServiceUtility statusUtils;

    @GetMapping("/v1/statusCodeUpdate")
//    public ResponseEntity<String> statusCodeUpdate(@RequestParam(value = "PINSTID") String pinstId,
    public Map<String, Object> statusCodeUpdate(@RequestParam(value = "PINSTID") String pinstId,
	    @RequestParam(value = "FACILITY") String requesttype) throws SOAPException, SQLException {
	logger.info("statusCodeUpdate ondividual Controller  PINSTID [" + pinstId + "] STATUS_CODE []"
		+ " RequestTypoe :: " + requesttype);
	//String message = "";
	Map<String, Object> response = null;
	try {
//		 "STATUS CODE UPDATION :: "+"ACCOUNT NUMBER :: "+mapData.get("Account_Id")+"STATUS CODE :: "+OutPut_SC;
	    String accountNum = requesttype.split("::")[2].split(",")[0].trim();
	    Map<String, Map<String, String>> finalInputMap = statusUtils.finalMapIndividual(pinstId, accountNum);
	    response = service.executeSatusCode(pinstId, finalInputMap.get(accountNum).get("Status_code"),finalInputMap.get(accountNum));
	} catch (Exception e) {
	    logger.info("There is  problem in Status Code Updation Service " + OperationUtillity.traceException(e));
	} finally {
	    route.updateFIStatusInEXT(pinstId);
	}
	logger.info("statusCodeUpdate Service Execution Ends");
//	return ResponseEntity.ok(response);
	return response;
    }
}
