package com.LsmFiServices.pojo.schemecode;

public class ProposedSchemeCodeDetails {

    private String proposedSchemeCode;
    private String proposedGLCode;

    public ProposedSchemeCodeDetails() {
	super();
    }

    public String getProposedSchemeCode() {
	return proposedSchemeCode;
    }

    public void setProposedSchemeCode(String proposedSchemeCode) {
	this.proposedSchemeCode = proposedSchemeCode;
    }

    public String getProposedGLCode() {
	return proposedGLCode;
    }

    public void setProposedGLCode(String proposedGLCode) {
	this.proposedGLCode = proposedGLCode;
    }

    @Override
    public String toString() {
	return "ProposedSchemeCode [ proposedSchemeCode=" + proposedSchemeCode + ", proposedGLCode=" + proposedGLCode
		+ "]";
    }
}
