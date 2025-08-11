package com.LsmFiServices.FiLsmController;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.xml.soap.SOAPException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.LsmFiServices.FiLsmService.LimitBalanceInquiryService;
import com.LsmFiServices.Utility.OperationUtillity;
import com.LsmFiServices.Utility.ServiceDetails;
import com.LsmFiServices.Utility.ServicesSequenceLogics;

@RestController
public class LimitBalanceInquiryController {
	
	private static final Logger logger = LoggerFactory.getLogger(LimitBalanceInquiryController.class);
	
	   @Autowired
	    private LimitBalanceInquiryService limitBalInqService;
	
	@GetMapping("/limitBalanceInquiry")
	 public Map<String, String> limitBalanceInquiry(@RequestParam(value = "PINSTID") String pinstId,
			    @RequestParam(value = "AccountNo") String accno) throws SOAPException, SQLException {
		
			Map<String, String> limitBalanceInquiryresult = new LinkedHashMap<>();
			logger.info("Limit Balance Inquiry Service CALLED FOR PINSTID->" + pinstId + "and AccountNo Type -->" + accno);
			try {
			    if (ServicesSequenceLogics.checkStatusOfIndividualServiceFlag(pinstId,accno)) {
			    	limitBalanceInquiryresult = limitBalInqService.limitBalanceInquiryService(pinstId,accno);
			    } else {
			    	limitBalanceInquiryresult.put("Status", "limitBalanceInquiry Service Already Executed");
			    }
			} catch (Exception e) {
			    logger.error("Exception.LimitBalanceInquiryController.limitBalanceInquiry()-->\n"+OperationUtillity.traceException(e));
			} 
			return limitBalanceInquiryresult;
		    }

}
