package com.LsmFiServices.FiLsmController;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.xml.soap.SOAPException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.LsmFiServices.FiLsmService.FeeRecoveryCGTService;
import com.LsmFiServices.Utility.OperationUtillity;
import com.LsmFiServices.Utility.ServicesSequenceLogics;

@RestController
public class FeeRecoveryCGTMSEController {
	
	private static final Logger logger = LoggerFactory.getLogger(FeeRecoveryCGTMSEController.class);
	
	@Autowired
    private FeeRecoveryCGTService feeRecoveryCGTService;
	
	@GetMapping("/feeRecoveryCGT")
	public Map<String, String> feeRecovery(@RequestParam(value = "PINSTID") String pinstId,
		    @RequestParam(value = "FEE_TYPE") String feeID) throws SOAPException, SQLException {
		
		Map<String, String> feeRecoveryServiceresult = new LinkedHashMap<>();
		logger.info("Fee Recovery CGTMSE Service  CALLED FOR PINSTID->" + pinstId + "and Fee Type -->" + feeID);
		try {
			if (ServicesSequenceLogics.checkStatusOfIndividualServiceFlag(feeID, pinstId)) {
				feeRecoveryServiceresult = feeRecoveryCGTService.feeRecoveryCGTService(pinstId, feeID);
			} else {
				feeRecoveryServiceresult.put("Status", "Service Already Executed");
			}
		} catch (Exception e) {
			logger.error("FeeRecoveryController.feeRecovery().Exception-->\n" + OperationUtillity.traceException(e));
		}
		return feeRecoveryServiceresult;
	}
}
