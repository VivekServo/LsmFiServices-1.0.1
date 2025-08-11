package com.LsmFiServices.FiLsmController;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.LsmFiServices.Utility.SVTFIServiceUtility;

@RestController
public class MyController {

    @Autowired
    private SVTFIServiceUtility svtFIServiceUtility;

    
//    @GetMapping("/getTimeStamp")
//    public String getTimeStamp() {
//	return LsmFiServicesApplication.appStartTimeStamp.toString();
//    }
    @GetMapping("/hostname")
    public String getHostName(HttpServletRequest request) {
	StringBuffer sb = new StringBuffer();
	sb.append(" HostName :: " + request.getServerName());
	sb.append(" Protocol :: " + request.getProtocol());
	sb.append(" Method :: " + request.getMethod());
	sb.append(" Locale :: " + request.getLocale());

	return sb.toString();
    }
    
    @GetMapping("/security")
    public void getSecurityInfo(@RequestParam String pinstid) {
	svtFIServiceUtility.getSecurities(pinstid);
    }
}