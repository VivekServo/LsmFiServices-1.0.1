package com.LsmFiServices.pojo.svt;

public class SVTOtherDetails {

    private String securityType;
    private String typeSecurityCreation;
    private String ceilingLimit;
    private String referenceDescription;
    private String referenceCode;
    private String derivedValue;
    private String securityId;

    public String getSecurityId() {
        return securityId;
    }

    public void setSecurityId(String securityId) {
        this.securityId = securityId;
    }

    public String getSecurityType() {
	return securityType;
    }

    public void setSecurityType(String securityType) {
	this.securityType = securityType;
    }

    public String getTypeSecurityCreation() {
	return typeSecurityCreation;
    }

    public void setTypeSecurityCreation(String typeSecurityCreation) {
	this.typeSecurityCreation = typeSecurityCreation;
    }

    public String getCeilingLimit() {
	return ceilingLimit;
    }

    public void setCeilingLimit(String ceilingLimit) {
	this.ceilingLimit = ceilingLimit;
    }

    public String getReferenceDescription() {
	return referenceDescription;
    }

    public void setReferenceDescription(String referenceDescription) {
	this.referenceDescription = referenceDescription;
    }

    public String getReferenceCode() {
	return referenceCode;
    }

    public void setReferenceCode(String referenceCode) {
	this.referenceCode = referenceCode;
    }

    public String getDerivedValue() {
	return derivedValue;
    }

    public void setDerivedValue(String derivedValue) {
	this.derivedValue = derivedValue;
    }

    @Override
    public String toString() {
	return "SVTOtherDetails [securityType=" + securityType + ", typeSecurityCreation=" + typeSecurityCreation
		+ ", ceilingLimit=" + ceilingLimit + ", referenceDescription=" + referenceDescription
		+ ", referenceCode=" + referenceCode + ", derivedValue=" + derivedValue + ", securityId=" + securityId
		+ "]";
    }

}
