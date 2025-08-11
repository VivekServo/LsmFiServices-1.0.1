package com.LsmFiServices.FiLsmController;

import java.util.Map;
import java.util.WeakHashMap;

import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import com.LsmFiServices.FiLsmService.SVTFIService;
import com.LsmFiServices.FiLsmService.lodgeCollateralService;
import com.LsmFiServices.LsmFiCommonData.childListCommonMapData;
import com.LsmFiServices.Utility.OperationUtillity;

@RestController
public class lodgeCollateralController {

    private static final Logger logger = LoggerFactory.getLogger(lodgeCollateralController.class);

    @Autowired
    private SVTFIService svtService;

    @Autowired
    private RestTemplate template;
    

    @Autowired
    private childListCommonMapData childListCommonMapData;
    

    @GetMapping("/lodgeCollateralController")
    public Map<String, String> lodgeCollateralCtrl(@RequestParam("PINSTID") String pinstId,
	    @RequestParam("securityName") String securityName, @RequestParam("subTypeSecurity") String subTypeSecurity,
	    @RequestParam("typeOfSvt") String typeOfSvt, @RequestParam("product") String product,
	    @RequestParam("processName") String processName, HttpServletRequest req) {
	Map<String, String> result = new WeakHashMap<>();
	try {

		String flag = childListCommonMapData.getIsMWFlag(pinstId);
	    logger.info("lodgeCollateralController.getStatusFromLIMITEXT().[status_flag] : ]= "+ flag);
	    
		if("Y".equalsIgnoreCase(flag)) {
			
	    String requrl[] = req.getRequestURL().toString().split("LsmFiServices");
	    String svtCommonUrl = requrl[0] + "svt-module/svt/common?PINSTID=" + pinstId + "&processName=" + processName
		    + "&securityName=" + securityName + "&subTypeSecurity=" + subTypeSecurity + "&typeOfSvt="
		    + typeOfSvt + "&product=" + product +"&dwSecType=ALL";

	    logger.info("lodgeCollateralController.lodgeCollateralCtrl().[svtCommonUrl][pinstId : " + pinstId + "]= "
		    + svtCommonUrl);

	    String repsonse = template.getForObject(svtCommonUrl, String.class);
	    result.put("response", repsonse);
	    
		} else {
			
//		    result.put("response", service
//		    .executeLodgeCollateralService(pinstId, securityName, subTypeSecurity, typeOfSvt,product, processName)
//		    .toString());
			svtService.SVTService(pinstId,"common");
		}
		
	    logger.info("lodgeCollateralController.lodgeCollateralCtrl().result pinstId : " + pinstId + "  " + result);
	} catch (Exception e) {
	    logger.info("lodgeCollateralController.lodgeCollateralCtrl().Exception :"
		    + OperationUtillity.traceException(pinstId,e));
	}
	return result;
    }

}
