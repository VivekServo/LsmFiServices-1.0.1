package com.LsmFiServices.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.StringJoiner;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import com.LsmFiServices.Utility.DBConnect;
import com.LsmFiServices.Utility.OperationUtillity;
import com.LsmFiServices.pojo.svtModuleCommon.InnerPojo;
import com.LsmFiServices.pojo.svtModuleCommon.MainPojo;

@Component
public class SvtMonitoringDao {
    private static final Logger logger = LoggerFactory.getLogger(SvtMonitoringDao.class);

    public List<MainPojo> getSvtModuleCommonDataList(String pinstId, String processName) throws SQLException {

	ArrayList<MainPojo> securityDetailsList = new ArrayList<>();
	try (Connection con = DBConnect.getConnection()) {

	    Map<String, String[]> limitData = fetchLimitPrefixSuffix(pinstId, con,processName);
	    logger.info("SvtMonitoringDao.getSvtModuleCommonDataList().limitData--->"+limitData);
	    String lsmNumber = getSVTCommonData(pinstId, con).get("LSM_NUMBER");
	    String uccBasedCustId = getUCCBasedCustId(pinstId, con);
	    String securityDetailsQuery = "";
	    String SubTypeSecurityData = "";
	    
	    Double dou = 0.0;
		StringJoiner joinstr = new StringJoiner(",");
		try (PreparedStatement pstSvt = con.prepareStatement("SELECT ANSWER, FACILITY_NAME FROM LSM_LIMIT_ANSWERS WHERE PINSTID = ? AND QUESTION_ID  = '127'");) {
			pstSvt.setString(1, pinstId);
			try (ResultSet rsSvt = pstSvt.executeQuery()) {
				while (rsSvt.next()) {
					dou =  rsSvt.getString("ANSWER") !=  null ? Double.parseDouble(rsSvt.getString("ANSWER")) : 0;
					if(dou > 0) {
						joinstr = joinstr.add("'"+rsSvt.getString("FACILITY_NAME")+"'") ;
					}
				}
			}
		} catch (SQLException e1) {
			 logger.info("SvtMonitoringDao.getSvtModuleCommonDataList()" + OperationUtillity.traceException(pinstId, e1));
			e1.printStackTrace();
		}
		
	    switch (processName) {

	    case "Monitoring":
		securityDetailsQuery = "SELECT * FROM (SELECT SECURITY.QUESTION_ID AS SECURITY_QUESTION, SECURITY.ANSWER AS SECURITY_ANSWER, SECURITY.SECURITY_PROVIDER_NAME AS SECURITY_NAME,SECURITY.SECURITY_PROVIDER_ID AS SECURITY_PROVIDER_ID FROM LSM_SECU_MONTY_ANS SECURITY WHERE SECURITY.PINSTID = ? AND SECURITY.QUESTION_ID IN ('76','78','79','87','91','92','93','94','186','189','190','191','192','193','194', '195','196','197','84','186','89')) PIVOT ( MAX (SECURITY_ANSWER)  FOR SECURITY_QUESTION IN ('76' AS SECURITY,'78' AS OWNERSHIP_STATUS,'79' AS VALUATION_DATE,'87' AS SECURITY_CREATED , '91' AS SECURITY_CREATED_DATE ,'92' AS SECURITY_SUBMISSION_DATE, '93' AS APPORTIONED_VALUE, '94' AS SECURITY_PROVIDER_NAME, '186' AS REVIEW_DATE,'189' AS ADDRESS_LINE,'190' AS AREA,'191' AS ROAD, '192' AS LANDMARK,'193' AS PINCODE,'194' AS DISTRICT , '195' AS CITY,'196' AS STATE,'197' AS COUNTRY , '84' AS SECURITY_DUE_DATE, '186' AS SECURITY_REVIEW_DATE,'89' AS REASON_FOR_CLOSURE )) ORDER BY SECURITY_NAME";
                SubTypeSecurityData = "SELECT * FROM (SELECT SECURITY_PROVIDER_NAME, CASE WHEN INSTR(QUESTION_ID,'_') > 0 THEN TO_NUMBER(SUBSTR(QUESTION_ID,INSTR(QUESTION_ID,'_')+1)) ELSE TO_NUMBER('0') END QUESTION_INDEX,QUESTION, ANSWER from LSM_SECU_MONTY_ANS where PINSTID = ?  AND SECURITY_PROVIDER_NAME= ? and (QUESTION in ('Sub Type Security','Type Of Security (SVT)','Products','Type of charge','Value of Sub Type Security in Million','Security Value in Million','FDR NO','Amount of FDR in Million','Policy Number','Amount of Policy in Million','Mutual Fund Units','Amount of Mutual Fund Units in Million'))) PIVOT (MAX(ANSWER) FOR QUESTION IN ('Sub Type Security' AS \"SUB_TYPE_SEC\",'Type Of Security (SVT)' AS \"TYPE_OF_SEC\",'Products'AS \"PRODUCT\",'Type of charge' AS \"TYPE_OF_CHARGE\",'Value of Sub Type Security in Million' AS \"VAL_OF_SUB_TYPE_SEC_IN_MN\",'Security Value in Million' AS \"SEC_VAL_IN_MN\",'FDR NO' AS \"FDR_NO\",'Amount of FDR in Million' AS \"FDR_AMOUNT\",'Policy Number' AS \"POLICY_NO\", 'Amount of Policy in Million' AS \"POLICY_AMOUNT\",'Mutual Fund Units' as \"MUTUAL_FUND_UNIT\",'Amount of Mutual Fund Units in Million' AS \"MUTUAL_FUND_AMOUNT\")) WHERE PRODUCT IN ("+joinstr+") ORDER BY QUESTION_INDEX";
		break;

	    case "Limit_Setup":
		securityDetailsQuery = "SELECT * FROM (SELECT SECURITY.QUESTION_ID AS SECURITY_QUESTION, SECURITY.ANSWER AS SECURITY_ANSWER, SECURITY.SECURITY_PROVIDER_NAME AS SECURITY_NAME,SECURITY.SECURITY_PROVIDER_ID AS SECURITY_PROVIDER_ID FROM LSM_SECURITY_ANSWERS SECURITY WHERE SECURITY.PINSTID = ? AND SECURITY.QUESTION_ID IN ('76','78','79','87','91','92','93','94','186','189','190','191','192','193','194', '195','196','197','84','186','89')) PIVOT ( MAX (SECURITY_ANSWER)  FOR SECURITY_QUESTION IN ('76' AS SECURITY,'78' AS OWNERSHIP_STATUS,'79' AS VALUATION_DATE,'87' AS SECURITY_CREATED , '91' AS SECURITY_CREATED_DATE ,'92' AS SECURITY_SUBMISSION_DATE, '93' AS APPORTIONED_VALUE, '94' AS SECURITY_PROVIDER_NAME, '186' AS REVIEW_DATE,'189' AS ADDRESS_LINE,'190' AS AREA,'191' AS ROAD, '192' AS LANDMARK,'193' AS PINCODE,'194' AS DISTRICT , '195' AS CITY,'196' AS STATE,'197' AS COUNTRY , '84' AS SECURITY_DUE_DATE, '186' AS SECURITY_REVIEW_DATE,'89' AS REASON_FOR_CLOSURE )) ORDER BY SECURITY_NAME";
                SubTypeSecurityData = "SELECT * FROM (SELECT SECURITY_PROVIDER_NAME, CASE WHEN INSTR(QUESTION_ID,'_') > 0 THEN TO_NUMBER(SUBSTR(QUESTION_ID,INSTR(QUESTION_ID,'_')+1)) ELSE TO_NUMBER('0') END QUESTION_INDEX,QUESTION, ANSWER from lsm_security_answers where PINSTID = ?  AND SECURITY_PROVIDER_NAME= ? and (QUESTION in ('Sub Type Security','Type Of Security (SVT)','Products','Type of charge','Value of Sub Type Security in Million','Security Value in Million','FDR NO','Amount of FDR in Million','Policy Number','Amount of Policy in Million','Mutual Fund Units','Amount of Mutual Fund Units in Million'))) PIVOT (MAX(ANSWER) FOR QUESTION IN ('Sub Type Security' AS \"SUB_TYPE_SEC\",'Type Of Security (SVT)' AS \"TYPE_OF_SEC\",'Products'AS \"PRODUCT\",'Type of charge' AS \"TYPE_OF_CHARGE\",'Value of Sub Type Security in Million' AS \"VAL_OF_SUB_TYPE_SEC_IN_MN\",'Security Value in Million' AS \"SEC_VAL_IN_MN\",'FDR NO' AS \"FDR_NO\",'Amount of FDR in Million' AS \"FDR_AMOUNT\",'Policy Number' AS \"POLICY_NO\", 'Amount of Policy in Million' AS \"POLICY_AMOUNT\",'Mutual Fund Units' as \"MUTUAL_FUND_UNIT\",'Amount of Mutual Fund Units in Million' AS \"MUTUAL_FUND_AMOUNT\"))  WHERE PRODUCT IN ("+joinstr+") ORDER BY QUESTION_INDEX";
		break;
	    }
	    PreparedStatement pst = con.prepareStatement(securityDetailsQuery);
	    pst.setString(1, pinstId);
	    try (ResultSet rs = pst.executeQuery()) {
		while (rs.next()) {
		    MainPojo svtMainReqPj = new MainPojo();
		    svtMainReqPj.setSecurityId(rs.getString("SECURITY_PROVIDER_ID"));
		    svtMainReqPj.setSecurityName(rs.getString("SECURITY_NAME"));
		    svtMainReqPj.setSecurityCreated(rs.getString("SECURITY_CREATED"));
		    // lodge collateral req data
		    svtMainReqPj.setCeiling_Limit(OperationUtillity.NullReplace(rs.getString("APPORTIONED_VALUE")));
		    String ownershipStatus = OperationUtillity.NullReplace(rs.getString("OWNERSHIP_STATUS"));
		    svtMainReqPj.setCollateral_Class(fetchCollateralClass(ownershipStatus.toUpperCase(), con));
		    svtMainReqPj.setGross_Val(OperationUtillity.NullReplace(rs.getString("APPORTIONED_VALUE")));
		    svtMainReqPj.setDue_Dt(OperationUtillity.NullReplace(rs.getString("SECURITY_CREATED_DATE")));
		    svtMainReqPj.setSecurity_Created(OperationUtillity.NullReplace(rs.getString("SECURITY_CREATED")));
		    svtMainReqPj.setLast_Val_Date(OperationUtillity.NullReplace(rs.getString("VALUATION_DATE")));
//					svtMainReqPj.setNatureOfCharge(OperationUtillity.NullReplace(rs.getString("NatureOfCharge")));
		    svtMainReqPj.setNotes(OperationUtillity.NullReplace(lsmNumber));
		    svtMainReqPj.setNotes1(OperationUtillity.NullReplace(lsmNumber));
		    svtMainReqPj.setNotes2(OperationUtillity.NullReplace(lsmNumber));
		    svtMainReqPj.setReview_Dt(OperationUtillity.NullReplace(rs.getString("REVIEW_DATE")));
		    svtMainReqPj.setReceive_Dt(OperationUtillity.NullReplace(rs.getString("REVIEW_DATE")));
//					svtMainReqPj.setFromDeriveVal(OperationUtillity.NullReplace(rs.getString("FromDeriveVal")));
		    svtMainReqPj.setValue(OperationUtillity.NullReplace(rs.getString("APPORTIONED_VALUE")));
		    svtMainReqPj.setCollateral_Value(OperationUtillity.NullReplace(rs.getString("APPORTIONED_VALUE")));
		    svtMainReqPj.setSecurity_Id(OperationUtillity.NullReplace(rs.getString("SECURITY_PROVIDER_ID")));
		    svtMainReqPj.setSecurity_Name(OperationUtillity.NullReplace(rs.getString("SECURITY_NAME")));
		    svtMainReqPj.setSecurity_Type(OperationUtillity.NullReplace(rs.getString("SECURITY")));
		    svtMainReqPj.setReasonForClosure(Optional.ofNullable(rs.getString("Reason_For_Closure")).orElse(""));
		    svtMainReqPj.setUcc_Based_CustId(OperationUtillity.NullReplace(uccBasedCustId));
		    // list of products
		    svtMainReqPj.setInnerPojo(
			    fectListOfProducts(pinstId, svtMainReqPj, SubTypeSecurityData, limitData, con));
		    securityDetailsList.add(svtMainReqPj);

		}

	    }

	    if (pst != null) {
		pst = null;
	    }

	} catch (Exception ex) {
	    ex.printStackTrace();
	    logger.info("SvtMonitoringDao.getSvtModuleCommonDataList()" + OperationUtillity.traceException(pinstId, ex));
	}
	logger.info("SvtMonitoringDao.fectListOfProducts().securityDetailsList--->"+securityDetailsList);
	return securityDetailsList;
    }
    
	public static Map<String, String[]> fetchLimitPrefixSuffix(String pinstid, Connection con,String processName) {
		
		
		String pinstidnew = "";
		if("Monitoring".equalsIgnoreCase(processName)) {
			pinstidnew =pinstid.replace("MON","LSM");
		} else if("Limit_Setup".equalsIgnoreCase(processName)){  
			pinstidnew =pinstid;
		}
		logger.info("SvtMonitoringDao.fetchLimitPrefixSuffix() pinstidnew ["+pinstidnew+"]" );
		Map<String, String[]> limitData = new HashMap<String, String[]>();
		Double LM = 0.0, ELAPS = 0.0;
	//	StringJoiner joinstr = new StringJoiner("','");
		List<String> facilityNames = new ArrayList<String>();
			try (PreparedStatement pstmt = con.prepareStatement("SELECT FACILITY_NAME, MAX(CASE WHEN QUESTION = 'Limit Amount (in Mn.)' THEN ANSWER END) AS LIMIT_AMOUNT,MAX(CASE WHEN QUESTION = 'Existing Limit As Per Sanction (in Mn.)' THEN ANSWER END) AS EXISTING_LIMIT_AS_PER_SANCTION FROM LSM_LIMIT_ANSWERS where PINSTID = ? AND FACILITY_NAME NOT IN ('Default Interest Rate','Parent Limit') AND FACILITY_NAME IN (select FACILITY_NAME FROM LSM_LIMIT_ANSWERS where PINSTID = ? AND QUESTION_ID = '125' AND ANSWER = '2') GROUP BY FACILITY_NAME ");) {
				pstmt.setString(1, pinstidnew);
				pstmt.setString(2, pinstidnew);
				try (ResultSet rs = pstmt.executeQuery()) {
					while (rs.next()) {
						LM =  rs.getString("LIMIT_AMOUNT") !=  null ? Double.parseDouble(rs.getString("LIMIT_AMOUNT")) : 0;
						ELAPS =  rs.getString("EXISTING_LIMIT_AS_PER_SANCTION") !=  null ? Double.parseDouble(rs.getString("EXISTING_LIMIT_AS_PER_SANCTION")) : 0;
						logger.info("SvtMonitoringDao.fetchLimitPrefixSuffix() LM " + LM +"] ELAPS ["+ELAPS+"]" );
						if(LM > 0 || ELAPS > 0) {
						facilityNames.add(rs.getString("FACILITY_NAME")) ;
						}
						}
					}
			} catch (Exception e) {
				e.printStackTrace();
				logger.info("SvtMonitoringDao.fetchLimitPrefixSuffix() pp "+ OperationUtillity.traceException(pinstid, e));
			}
			
			logger.info("SvtMonitoringDao.fetchLimitPrefixSuffix() facilityNames "+facilityNames);

//		try (PreparedStatement pstmt = con.prepareStatement(
//				"SELECT listagg(ANSWER,',' ) within group (order by question) AS PREFIX_SUFFIX ,FACILITY_NAME"
//						+ " FROM LSM_LIMIT_ANSWERS where PINSTID = ? "
//						+ "and QUESTION in ('Limit Prefix','Limit Suffix' ) AND FACILITY_NAME IN (?) group by facility_name ");) {
//			pstmt.setString(1, pinstidnew);
//			pstmt.setString(2, joinstr.toString());
//			try (ResultSet rs = pstmt.executeQuery()) {
//				while (rs.next()) {
//					String[] prfxSffx = null;
//					if (OperationUtillity.NullReplace(rs.getString("PREFIX_SUFFIX")) != "" && OperationUtillity.NullReplace(rs.getString("PREFIX_SUFFIX")).contains(",")) {
//						logger.info("SvtMonitoringDao.fetchLimitPrefixSuffix() inside if  " );
//						prfxSffx = OperationUtillity.NullReplace(rs.getString("PREFIX_SUFFIX")).split(",");
//						logger.info("SvtMonitoringDao.fetchLimitPrefixSuffix().prfxSffx  " +prfxSffx);
//						limitData.put(OperationUtillity.NullReplace(rs.getString("FACILITY_NAME")), prfxSffx);
//					}
//				}
//			}
//		} catch (Exception e) {
//			e.printStackTrace();
//			logger.info("SvtMonitoringDao.fetchLimitPrefixSuffix() pp "+ OperationUtillity.traceException(pinstid, e));
//		}
		
		//new code starts
		
		String placeholders = String.join(",", Collections.nCopies(facilityNames.size(), "?"));

		String sql = "SELECT listagg(ANSWER,',' ) within group (order by question) AS PREFIX_SUFFIX, FACILITY_NAME " +
		             "FROM LSM_LIMIT_ANSWERS WHERE PINSTID = ? " +
		             "AND QUESTION IN ('Limit Prefix','Limit Suffix') " +
		             "AND FACILITY_NAME IN (" + placeholders + ") GROUP BY FACILITY_NAME";

		try (PreparedStatement pstmt = con.prepareStatement(sql)) {
		    pstmt.setString(1, pinstidnew);

		    // Set facility name parameters starting from index 2
		    for (int i = 0; i < facilityNames.size(); i++) {
		        pstmt.setString(i + 2, facilityNames.get(i));
		    }

		    try (ResultSet rs = pstmt.executeQuery()) {
		        while (rs.next()) {
		            String[] prfxSffx = null;
		            if (!OperationUtillity.NullReplace(rs.getString("PREFIX_SUFFIX")).isEmpty()
		                && OperationUtillity.NullReplace(rs.getString("PREFIX_SUFFIX")).contains(",")) {

		                logger.info("SvtMonitoringDao.fetchLimitPrefixSuffix() inside if");
		                prfxSffx = OperationUtillity.NullReplace(rs.getString("PREFIX_SUFFIX")).split(",");
		                logger.info("SvtMonitoringDao.fetchLimitPrefixSuffix().prfxSffx  " + Arrays.toString(prfxSffx));
		                limitData.put(OperationUtillity.NullReplace(rs.getString("FACILITY_NAME")), prfxSffx);
		            }
		        }
		    }
		} catch (Exception e) {
		    e.printStackTrace();
		    logger.info("SvtMonitoringDao.fetchLimitPrefixSuffix() pp " + OperationUtillity.traceException(pinstid, e));
		}
		
		logger.info("SvtMonitoringDao.fetchLimitPrefixSuffix().limitData  " +limitData);
		return limitData;
	}

    public String getUCCBasedCustId(String pinstid, Connection con) {

	String uccBasedCustId = "";

	try (PreparedStatement pst = con.prepareStatement(
		"SELECT ANSWER AS UCC_BASED_CUST_ID FROM LSM_LIMIT_ANSWERS  WHERE PINSTID = ? AND QUESTION_ID='54'")) {

	    pst.setString(1, pinstid);
	    try (ResultSet rs = pst.executeQuery()) {
		while (rs.next()) {
		    uccBasedCustId = OperationUtillity.NullReplace(rs.getString("UCC_BASED_CUST_ID"));
		}
	    }

	} catch (Exception e) {
	    logger.info(OperationUtillity.traceException(pinstid, e));
	}
	return uccBasedCustId;
    }

    public static List<InnerPojo> fectListOfProducts(String pinstId, MainPojo svtMainReqPj, String SubTypeSecurityData,

	    Map<String, String[]> limitData, Connection con) {
    	Double secValInMN = 0.0, ValOfSubSecValInMN = 0.0;  // ICO-12372
	List<InnerPojo> svtSecurityDtlsList = new ArrayList<InnerPojo>();

	try (PreparedStatement pstSvt = con.prepareStatement(SubTypeSecurityData);) {

	    List<String> subTypeSecList = Arrays.asList("LIFE_INSURANCE", "Tradable_Securities", "Other",
		    "Mutual_funds_Units", "MACHINERIES", "STOCK", "BOOK_DEBTS", "Others","IMMOVABLE_PROPERTIES","DEPOSITS");

	    pstSvt.setString(1, pinstId);
	    pstSvt.setString(2, svtMainReqPj.getSecurityName());

	    try (ResultSet rsSvt = pstSvt.executeQuery()) {

		while (rsSvt.next()) {
			secValInMN =  rsSvt.getString("SEC_VAL_IN_MN") !=  null ? Double.parseDouble(rsSvt.getString("SEC_VAL_IN_MN")) : 0;
			ValOfSubSecValInMN =  rsSvt.getString("VAL_OF_SUB_TYPE_SEC_IN_MN") !=  null ? Double.parseDouble(rsSvt.getString("VAL_OF_SUB_TYPE_SEC_IN_MN")) : 0;
			
			if(secValInMN > 0 && ValOfSubSecValInMN > 0) {
		    InnerPojo innerPojo = new InnerPojo();
		    if (subTypeSecList.contains(OperationUtillity.NullReplace(rsSvt.getString("SUB_TYPE_SEC")))) {
			
			innerPojo.setSub_Type_Security(OperationUtillity.NullReplace(rsSvt.getString("SUB_TYPE_SEC")));
			innerPojo.setType_Of_Security(OperationUtillity.NullReplace(rsSvt.getString("TYPE_OF_SEC")));
			innerPojo.setProduct(OperationUtillity.NullReplace(rsSvt.getString("PRODUCT")));
			innerPojo.setVal_Sub_Type_Sec_Mn(OperationUtillity.NullReplace(rsSvt.getString("VAL_OF_SUB_TYPE_SEC_IN_MN")));
			innerPojo.setType_Of_Charge(OperationUtillity.NullReplace(rsSvt.getString("TYPE_OF_CHARGE")));
			innerPojo.setSecurity_Value_Mn(OperationUtillity.NullReplace(rsSvt.getString("SEC_VAL_IN_MN")));

			if (!OperationUtillity.NullReplace(rsSvt.getString("POLICY_NO")).equals("")
				||OperationUtillity.NullReplace(rsSvt.getString("POLICY_NO")) !="" ) {
			    innerPojo.setPolicy_Number(OperationUtillity.NullReplace(rsSvt.getString("POLICY_NO")));
			    innerPojo.setPolicy_Amount(OperationUtillity.NullReplace(rsSvt.getString("POLICY_AMOUNT")));
			} else if (!OperationUtillity.NullReplace(rsSvt.getString("FDR_NO")).equals("")
				||OperationUtillity.NullReplace(rsSvt.getString("FDR_NO")) !="") {
			    innerPojo.setPolicy_Number(OperationUtillity.NullReplace(rsSvt.getString("FDR_NO")));
			    innerPojo.setPolicy_Amount(OperationUtillity.NullReplace(rsSvt.getString("FDR_AMOUNT")));
			} else if (!OperationUtillity.NullReplace(rsSvt.getString("MUTUAL_FUND_UNIT")).equals("")
				||OperationUtillity.NullReplace(rsSvt.getString("MUTUAL_FUND_UNIT")) !="") {
			    innerPojo.setPolicy_Number(OperationUtillity.NullReplace(rsSvt.getString("MUTUAL_FUND_UNIT")));
			    innerPojo.setPolicy_Amount(OperationUtillity.NullReplace(rsSvt.getString("MUTUAL_FUND_AMOUNT")));
			}
            
			logger.info(
					"\nCommonDaoForInqDlnkWtdrwl.fectListOfProducts().limitData--->"+limitData);
			logger.info(
					"\nCommonDaoForInqDlnkWtdrwl.fectListOfProducts().innerPojo.getProduct()--->"+innerPojo.getProduct());
			logger.info(
					"\nCommonDaoForInqDlnkWtdrwl.fectListOfProducts().limitData.get(innerPojo.getProduct())--->"+limitData.get(innerPojo.getProduct()));
			int len = limitData.get(innerPojo.getProduct()) != null ? limitData.get(innerPojo.getProduct()).length : 0;
			logger.info(
					"\nCommonDaoForInqDlnkWtdrwl.limitData.containsKey().len--->"+len);
			if (limitData.containsKey(innerPojo.getProduct()) &&  len == 2) {
				logger.info(
						"\nCommonDaoForInqDlnkWtdrwl.limitData.containsKey().Inside  IF--->");
				innerPojo.setLimit_Prefix(
						Optional.ofNullable(limitData.get(innerPojo.getProduct())[0]).orElse(""));
				innerPojo.setLimit_Suffix(
						Optional.ofNullable(limitData.get(innerPojo.getProduct())[1]).orElse(""));
			}

			svtSecurityDtlsList.add(innerPojo);
		    }
		}
		}
	    }

	} catch (Exception e) {
	    e.printStackTrace();
	    logger.info(
		    "SvtMonitoringDao.fectListOfProducts()" + OperationUtillity.traceException(pinstId, e));
	}
	logger.info("SvtMonitoringDao.fectListOfProducts().svtSecurityDtlsList--->"+svtSecurityDtlsList);
	return svtSecurityDtlsList;
    }

    public String fetchCollateralClass(String owenershipStatus, Connection con) {

	String collateralClass = "";

	try (PreparedStatement pst1 = con.prepareStatement("SELECT COLLATERAL_CLASS FROM LSM_MS_COLLATERAL_CLASS WHERE UPPER(OWNERSHIP_STATUS) = ?")) {

	    pst1.setString(1, owenershipStatus.toUpperCase());
	    try (ResultSet rs1 = pst1.executeQuery()) {

		while (rs1.next()) {
		    collateralClass = OperationUtillity.NullReplace(rs1.getString("COLLATERAL_CLASS"));
		}
	    }

	} catch (Exception e) {
	    logger.info(OperationUtillity.traceException(e));
	}

	return collateralClass;

    }

    public Map<String, String> getSVTCommonData(String pinstid, Connection con) throws SQLException, Exception {

	Map<String, String> svtCommonData = new LinkedHashMap<>();

	logger.info("SVTFIServiceUtility.getSVTCommonData() called :: " + pinstid);
	if (pinstid.contains("MON")) {
	    pinstid = pinstid.replace("MON", "LSM");
	}

	try {
	    // Query for LSM_Number
	    String lsmNumberQuery = "SELECT ANSWER FROM LSM_MS_ANSWERS WHERE pinstid = ? AND QUESTION_ID = '2'";
	    try (PreparedStatement stmt = con.prepareStatement(lsmNumberQuery)) {
		stmt.setString(1, pinstid);
		try (ResultSet rs = stmt.executeQuery()) {
		    while (rs.next()) {
			svtCommonData.put("LSM_NUMBER", OperationUtillity.NullReplace(rs.getString("ANSWER")));
		    }
		}
	    }

	} catch (Exception e) {
//		System.out.println("CommonDaoForInqDlnkWtdrwl.getSVTCommonData()");
	    logger.info(OperationUtillity.traceException(pinstid, e));
	}
	logger.info("SVT Common Data Check::: " + svtCommonData);
	return svtCommonData;
    }

    @SuppressWarnings("unchecked")
    public Boolean checkForRenewalCase(String pinstid, String processName) {
	Boolean flag = false;
	try (Connection con = DBConnect.getConnection()) {
	    String checkRenewalQuery = "";
	    switch (processName) {
	    case "Monitoring":
		checkRenewalQuery = "";
		break;

	    case "Limit_Setup":
		checkRenewalQuery = "SELECT PROPOSALTYPE FROM LIMIT_SETUP_EXT WHERE PINSTID = ? AND UPPER(PROPOSALTYPE) NOT LIKE 'FRESH%'";
		break;
	    }

	    PreparedStatement pst = con.prepareStatement(checkRenewalQuery);
	    pst.setString(1, pinstid);

	    try (ResultSet rs = pst.executeQuery()) {
		if (rs.next()) {
		    flag = true;
		}
	    } catch (Exception ex) {
		ex.printStackTrace();
		logger.info("SvtCommonDao.checkRenewal()" + OperationUtillity.traceException(pinstid, ex));
	    }
	} catch (Exception ex) {
	    ex.printStackTrace();
	    logger.info("SvtCommonDao.checkRenewal()" + OperationUtillity.traceException(pinstid, ex));
	}
	return flag;
    }
    
    public List<Map<String, String>> checkInquiryDetailsInMaster(String pinstid, String processName, String[] pref_suff) {
	    logger.info("SvtCommonDao.checkInquiryDetailsInMaster().pinstid()" + pinstid+ "pref ["+pref_suff[0]+"] suff ["+pref_suff[1]+"]" );

		List<Map<String, String>> list = new ArrayList<>();
		Boolean flag = false;
		try (Connection con = DBConnect.getConnection()) {
			try (PreparedStatement pstSvt = con
					.prepareStatement("SELECT SEC_TYPE AS SEC_TYPE,SEC_SRL_NUM AS COLLATERAL_ID FROM"
							+ " SVT_DELINK_MS where CHILDLIMITID = ? ");) { // SEC_TYPE = ? and SECDESC = ? and

//				pstSvt.setString(1, subTypeSecurity); // 'BOOK DEBTS'
//				pstSvt.setString(2, typeOfSvt); // 'CURRENT ASSET RECEIVABLES
				pstSvt.setString(1, pref_suff[0].trim() + "/" + pref_suff[1].trim()); // 'MAHAVIRSPIN/LC

				try (ResultSet rsSvt = pstSvt.executeQuery()) {

					while (rsSvt.next()) {
						 logger.info("SvtCommonDao.checkInquiryDetailsInMaster().pinstid() while" + pinstid+ "pref ["+pref_suff[0]+"] suff ["+pref_suff[1]+"]" );
						Map<String, String> resultMap = new HashMap<>();
						flag = true;
						resultMap.put("SEC_TYPE", rsSvt.getString("SEC_TYPE"));
						resultMap.put("COLLATERAL_ID", rsSvt.getString("COLLATERAL_ID"));
						resultMap.put("SVT INQUIRY", "SUCCESS");
						list.add(resultMap);
					}

					if (!flag) {
						Map<String, String> resultMap = new HashMap<>();
						resultMap.put("SVT INQUIRY" , "FAILED");
						list.add(resultMap);
					}
				}
			}
		} catch (Exception e) {
			logger.info("\nSvtCommonDao.checkInquiryDetailsInMaster()" + OperationUtillity.traceException( "Prefix_suff " + pref_suff[0].trim() + "/" + pref_suff[1].trim(), e));
		}
		 logger.info("SvtCommonDao.checkInquiryDetailsInMaster().pinstid() list" + pinstid+ "pref ["+pref_suff[0]+"] suff ["+pref_suff[1]+"]"  + "list" + list);
		return list;
	}


}
