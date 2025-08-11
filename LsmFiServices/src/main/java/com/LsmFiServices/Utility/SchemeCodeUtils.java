package com.LsmFiServices.Utility;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.LsmFiServices.pojo.schemecode.ProposedSchemeCodeDetails;
@Component
public class SchemeCodeUtils {
    private static final Logger log = LoggerFactory.getLogger(SchemeCodeUtils.class);

    public ProposedSchemeCodeDetails getDetails(Map<String, String> inputMap) {
	ProposedSchemeCodeDetails proposedSchemeCodeDetails = new ProposedSchemeCodeDetails();
	try (Connection con = DBConnect.getConnection();
		PreparedStatement pst = con.prepareStatement(Queries.GET_SCHEME_GL_CODE);) {
	    pst.setString(1, inputMap.get("Constitution_Code").split("")[0].trim());
	    pst.setString(2, inputMap.get("Schm_code"));
	    try (ResultSet rs = pst.executeQuery()) {
		while (rs.next()) {
		    proposedSchemeCodeDetails.setProposedSchemeCode(Optional.ofNullable(rs.getString("PROPOSED_SCHEME_CODE")).orElse(""));
		    proposedSchemeCodeDetails.setProposedGLCode(Optional.ofNullable(rs.getString("PROPOSED_GL_CODE")).orElse(""));
		}
	    }
	} catch (Exception e) {
	    log.error("SchemeCodeUtils.getDetails() {}", OperationUtillity.traceException(e));
	}
	log.info("SchemeCodeUtils.getDetails(){}",proposedSchemeCodeDetails);
	return proposedSchemeCodeDetails;
    }
}
