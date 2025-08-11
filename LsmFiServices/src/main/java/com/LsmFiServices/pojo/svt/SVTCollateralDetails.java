package com.LsmFiServices.pojo.svt;

public class SVTCollateralDetails {

    private String securityName;
    private String subTypeSecuritySVT;
    private String valueOfSubTypeOfSecurity;
    private String collateralCode;

    public SVTCollateralDetails() {
    }

    public String getSecurityName() {
	return securityName;
    }

    public void setSecurityName(String securityName) {
	this.securityName = securityName;
    }

    public String getSubTypeSecuritySVT() {
	return subTypeSecuritySVT;
    }

    public void setSubTypeSecuritySVT(String subTypeSecuritySVT) {
	this.subTypeSecuritySVT = subTypeSecuritySVT;
    }

    public String getValueOfSubTypeOfSecurity() {
	return valueOfSubTypeOfSecurity;
    }

    public void setValueOfSubTypeOfSecurity(String valueOfSubTypeOfSecurity) {
	this.valueOfSubTypeOfSecurity = valueOfSubTypeOfSecurity;
    }

    public String getCollateralCode() {
	return collateralCode;
    }

    public void setCollateralCode(String collateralCode) {
	this.collateralCode = collateralCode;
    }

    @Override
    public String toString() {
	return "SVTCollateralDetails [securityName=" + securityName + ", subTypeSecuritySVT=" + subTypeSecuritySVT
		+ ", valueOfSubTypeOfSecurity=" + valueOfSubTypeOfSecurity + ", collateralCode=" + collateralCode + "]";
    }
}
