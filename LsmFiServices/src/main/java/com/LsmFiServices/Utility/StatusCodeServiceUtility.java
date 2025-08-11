
package com.LsmFiServices.Utility;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class StatusCodeServiceUtility {

    private static final Logger logger = LoggerFactory.getLogger(StatusCodeServiceUtility.class);

    public List<String> getAccountNumber(String pinstid) {

	List<String> acNoList = new ArrayList<>();
	try (Connection con = DBConnect.getConnection();
		PreparedStatement pst = con.prepareStatement(
			"SELECT ANSWER AS ACCOUNT_NUMBER FROM LSM_LIMIT_ANSWERS WHERE PINSTID = ? AND QUESTION = ?");) {
	    pst.setString(1, pinstid);
	    pst.setString(2, "Account No");
	    try (ResultSet rs = pst.executeQuery()) {
		while (rs.next()) {
		    acNoList.add(rs.getString("ACCOUNT_NUMBER"));
		}
	    }
	} catch (SQLException e) {
	    logger.error("StatusCodeServiceUtility.getAccountNumber(): " + OperationUtillity.traceException(e));
	}
	return acNoList;
    }

    public Map<String, Map<String, String>> getResponse(String pinstid) {
	Map<String, Map<String, String>> responseMap = new HashMap<>();
	try (Connection con = DBConnect.getConnection();
		PreparedStatement pst = con.prepareStatement(Queries.GET_ACCOUNT_INQ_RESPONSE)) {
	    pst.setString(1, pinstid);
	    pst.setString(2, pinstid);
	    pst.setString(3, "ACCOUNT INQUIRY");
	    pst.setString(4, "SUCCESS");
	    try (ResultSet rs = pst.executeQuery()) {
		while (rs.next()) {
		    xmlToMap xmlToMap = new xmlToMap();
		    Map<String, String> tempMap = xmlToMap.successPacketDataToMapAccInq(pinstid,rs.getString("RESPONSE"));
		    responseMap.put(tempMap.get("Account_Id"), tempMap);
		}
	    }
	} catch (SQLException e) {
	    logger.error("StatusCodeServiceUtility.getAccountNumber() {}", OperationUtillity.traceException(e));
	}
	logger.info("StatusCodeServiceUtility.getResponse().responseMap ::{} " + responseMap);
	return responseMap;
    }

    public Map<String, Map<String, String>> finalMap(String pinstid) {
	Map<String, Map<String, String>> finalMap = new HashMap<>();
	try {
	    Map<String, Map<String, String>> responseMap = getResponse(pinstid);//
	    List<String> acNoList = getAccountNumber(pinstid);//
	    if (!responseMap.isEmpty()) {
		for (String acNo : acNoList) {
		    if (responseMap.containsKey(acNo)) {
			finalMap.put(acNo, responseMap.get(acNo));
		    }
		}
	    }
	} catch (Exception e) {
	    logger.error(OperationUtillity.traceException(e, pinstid));
	}
	logger.info("StatusCodeServiceUtility.finalMap() :: " + finalMap);
	return finalMap;
    }

    public Map<String, Map<String, String>> finalMapIndividual(String pinstid, String accountNum) {
	Map<String, Map<String, String>> individualMap = new HashMap<>();
	try {
	    Map<String, Map<String, String>> responseMap = getResponse(pinstid);//
	    if (!responseMap.isEmpty()) {
		individualMap.put(accountNum, responseMap.get(accountNum));
	    }
	} catch (Exception e) {
	    logger.error(OperationUtillity.traceException(e, pinstid));
	}
	return individualMap;
    }

}
