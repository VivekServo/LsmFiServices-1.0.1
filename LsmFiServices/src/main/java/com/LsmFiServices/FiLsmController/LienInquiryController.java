package com.LsmFiServices.FiLsmController;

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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.LsmFiServices.FiLsmService.LienInquiryService;
import com.LsmFiServices.Utility.OperationUtillity;

@RestController
public class LienInquiryController {

	private static final Logger logger = LoggerFactory.getLogger(LienInquiryController.class);

	@Autowired
	private LienInquiryService lienInquiryService;

	@GetMapping("/lienInquiry")
	public String lienInquiry(@RequestBody Map<String, String> mapData, HttpServletRequest req)
			throws SOAPException, SQLException, InterruptedException, ExecutionException {
		String pinstid = mapData.get("pinstid");
		String status = "";
		try {
			logger.info("Entered in LienInquiryController for PINSTID :: " + pinstid);
			status = lienInquiryService.lienInquiryService(mapData);
		} catch (Exception e) {
			logger.info("LienInquiryController.lienInquiry(){}", OperationUtillity.traceException(e));
		}
		return status;
	}

}
