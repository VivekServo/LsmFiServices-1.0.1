package com.LsmFiServices.testt.pojo;

import java.util.LinkedHashMap;
import java.util.Map;

public class Test {
    public static void main(String[] args) {
	
	
	String action = "Modification";
	action = "Creation";
	System.out.println(action);
	

//	System.out.println("Security (1)".replaceAll("[()]", "").split(" ")[1]);

//	String security = "SVTLinkageService : Security (3) : Fixed Deposit (Others) : Overdraft, ACCOUNT NUMBER :654738294783 ::: SUB_TYPE_SECURITY - Fixed Deposit/Bank Deposit";
	     String security =   "SVTLinkageService :Security (5) : Immovable Fixed Assets : Overdraft ::: SUB_TYPE_SECURITY - RESIDENTIAL REAL ESTATE";
	Map<String, String> map = new LinkedHashMap<>();
	String securityName = security.split(":")[1].trim();// Security (3)
	String securityType = security.split(":")[2].trim();// Fixed Deposit (Others)
	String faciltyName = security.split(":")[3].trim().split(",")[0].trim();// Overdraft
	String subTypeOfSecurity = security.split(":::")[1].split("-")[1].trim();
	
//	System.out.println(securityName);
//	System.out.println(securityType);
//	System.out.println(faciltyName);
//	System.out.println(subTypeOfSecurity);
    }
}
