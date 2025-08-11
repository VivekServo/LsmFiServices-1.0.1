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
import com.LsmFiServices.Utility.OperationUtillity;
import com.LsmFiServices.Utility.StatusCodeServiceUtility;

@RestController
public class StatusController {

    private static final Logger logger = LoggerFactory.getLogger(StatusController.class);

    @Autowired
    private StatusCodeServiceUtility statusUtils;

    @Autowired
    private StatusUpdateService service;

    @GetMapping("/statusUpdate")
    public Map<String, Object> statusCodeUpdate(@RequestParam(value = "PINSTID") String pinstId,
	    @RequestParam(value = "FACILITY") String requesttype) throws SOAPException, SQLException {
//	 "STATUS CODE UPDATION :: "+"ACCOUNT NUMBER :: "+mapData.get("Account_Id")+"STATUS CODE :: "+OutPut_SC;
	String accountNum = requesttype.split("::")[2].split(",")[0].trim();
	Map<String, Object> response = null;
	try {
	    Map<String, Map<String, String>> finalInputMap = statusUtils.finalMapIndividual(pinstId, accountNum);
	    response = service.executeSatusCode(pinstId, finalInputMap.get(accountNum).get("Status_code"),finalInputMap.get(accountNum));
	} catch (Exception e) {
	    logger.info(OperationUtillity.traceException(e, pinstId));
	}
	logger.info("StatusController.statusCodeUpdate() :: " + response);
	return response;
    }

}
