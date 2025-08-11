package com.LsmFiServices.pojo.svt;

public class SVTDetails {
    private String securityName;
    private String securityType;
    private String valuationDate;
    private String isSecurityCreated;
    private String securitySubmissionDate;
    private String securityDueDate;
    private String securityReviewDate;
    private String apportionedValue;
    private String reviewDate;
    private String addressLine1;
    private String area;
    private String road;
    private String landmark;
    private String pincode;
    private String district;
    private String city;
    private String state;
    private String country;
    private String collateralClass;
    private String uccBasedCustId;
    private String propertyOwner;
    private String lsmNumber;
    private AddressCodes addressCode;
//    private SVTProductDetails svtProducts;
    private SVTCollateralDetails svtCollateralDetails;
    private String securityProviderId;
    private String collateralCode;
    private SVTOtherDetails svtOtherDetails;
    private SVTProductWiseData svtProductWiseSecurityDetails;
    private String securityCreationDate;
    private String limitPrefix;
    private String limitSuffix;

    public SVTDetails() {
    }

    public String getLimitPrefix() {
	return limitPrefix;
    }

    public void setLimitPrefix(String limitPrefix) {
	this.limitPrefix = limitPrefix;
    }

    public String getLimitSuffix() {
	return limitSuffix;
    }

    public void setLimitSuffix(String limitSuffix) {
	this.limitSuffix = limitSuffix;
    }

    public String getSecurityCreationDate() {
	return securityCreationDate;
    }

    public void setSecurityCreationDate(String securityCreationDate) {
	this.securityCreationDate = securityCreationDate;
    }

    public SVTProductWiseData getSvtProductWiseSecurityDetails() {
	return svtProductWiseSecurityDetails;
    }

    public void setSvtProductWiseSecurityDetails(SVTProductWiseData svtProductWiseSecurityDetails) {
	this.svtProductWiseSecurityDetails = svtProductWiseSecurityDetails;
    }

    public SVTOtherDetails getSvtOtherDetails() {
	return svtOtherDetails;
    }

    public void setSvtOtherDetails(SVTOtherDetails svtOtherDetails) {
	this.svtOtherDetails = svtOtherDetails;
    }

    public String getSecurityProviderId() {
	return securityProviderId;
    }

    public void setSecurityProviderId(String securityProviderId) {
	this.securityProviderId = securityProviderId;
    }

    public SVTCollateralDetails getSvtCollateralDetails() {
	return svtCollateralDetails;
    }

    public void setSvtCollateralDetails(SVTCollateralDetails svtCollateralDetails) {
	this.svtCollateralDetails = svtCollateralDetails;
    }

//    public SVTProductDetails getSvtProducts() {
//	return svtProducts;
//    }
//
//    public void setSvtProducts(SVTProductDetails svtProducts) {
//	this.svtProducts = svtProducts;
//    }

    public AddressCodes getAddressCode() {
	return addressCode;
    }

    public void setAddressCode(AddressCodes addressCode) {
	this.addressCode = addressCode;
    }

    public String getLsmNumber() {
	return lsmNumber;
    }

    public void setLsmNumber(String lsmNumber) {
	this.lsmNumber = lsmNumber;
    }

    public String getPropertyOwner() {
	return propertyOwner;
    }

    public void setPropertyOwner(String propertyOwner) {
	this.propertyOwner = propertyOwner;
    }

    public String getSecurityName() {
	return securityName;
    }

    public void setSecurityName(String securityName) {
	this.securityName = securityName;
    }

    public String getSecurityType() {
	return securityType;
    }

    public void setSecurityType(String securityType) {
	this.securityType = securityType;
    }

    public String getValuationDate() {
	return valuationDate;
    }

    public void setValuationDate(String valuationDate) {
	this.valuationDate = valuationDate;
    }

    public String getIsSecurityCreated() {
	return isSecurityCreated;
    }

    public void setIsSecurityCreated(String isSecurityCreated) {
	this.isSecurityCreated = isSecurityCreated;
    }

    public String getSecuritySubmissionDate() {
	return securitySubmissionDate;
    }

    public void setSecuritySubmissionDate(String securitySubmissionDate) {
	this.securitySubmissionDate = securitySubmissionDate;
    }

    public String getSecurityDueDate() {
	return securityDueDate;
    }

    public void setSecurityDueDate(String securityDueDate) {
	this.securityDueDate = securityDueDate;
    }

    public String getSecurityReviewDate() {
	return securityReviewDate;
    }

    public void setSecurityReviewDate(String securityReviewDate) {
	this.securityReviewDate = securityReviewDate;
    }

    public String getApportionedValue() {
	return apportionedValue;
    }

    public void setApportionedValue(String apportionedValue) {
	this.apportionedValue = apportionedValue;
    }

    public String getReviewDate() {
	return reviewDate;
    }

    public void setReviewDate(String reviewDate) {
	this.reviewDate = reviewDate;
    }

    public String getAddressLine1() {
	return addressLine1;
    }

    public void setAddressLine1(String addressLine1) {
	this.addressLine1 = addressLine1;
    }

    public String getArea() {
	return area;
    }

    public void setArea(String area) {
	this.area = area;
    }

    public String getRoad() {
	return road;
    }

    public void setRoad(String road) {
	this.road = road;
    }

    public String getLandmark() {
	return landmark;
    }

    public void setLandmark(String landmark) {
	this.landmark = landmark;
    }

    public String getPincode() {
	return pincode;
    }

    public void setPincode(String pincode) {
	this.pincode = pincode;
    }

    public String getDistrict() {
	return district;
    }

    public void setDistrict(String district) {
	this.district = district;
    }

    public String getCity() {
	return city;
    }

    public void setCity(String city) {
	this.city = city;
    }

    public String getState() {
	return state;
    }

    public void setState(String state) {
	this.state = state;
    }

    public String getCountry() {
	return country;
    }

    public void setCountry(String country) {
	this.country = country;
    }

    public String getCollateralClass() {
	return collateralClass;
    }

    public void setCollateralClass(String collateralClass) {
	this.collateralClass = collateralClass;
    }

    public String getUccBasedCustId() {
	return uccBasedCustId;
    }

    public void setUccBasedCustId(String uccBasedCustId) {
	this.uccBasedCustId = uccBasedCustId;
    }

    public String getCollateralCode() {
	return collateralCode;
    }

    public void setCollateralCode(String collateralCode) {
	this.collateralCode = collateralCode;
    }

    @Override
    public String toString() {
	return "SVTDetails [securityName=" + securityName + ", securityType=" + securityType + ", valuationDate="
		+ valuationDate + ", isSecurityCreated=" + isSecurityCreated + ", securitySubmissionDate="
		+ securitySubmissionDate + ", securityDueDate=" + securityDueDate + ", securityReviewDate="
		+ securityReviewDate + ", apportionedValue=" + apportionedValue + ", reviewDate=" + reviewDate
		+ ", addressLine1=" + addressLine1 + ", area=" + area + ", road=" + road + ", landmark=" + landmark
		+ ", pincode=" + pincode + ", district=" + district + ", city=" + city + ", state=" + state
		+ ", country=" + country + ", collateralClass=" + collateralClass + ", uccBasedCustId=" + uccBasedCustId
		+ ", propertyOwner=" + propertyOwner + ", lsmNumber=" + lsmNumber + ", addressCode=" + addressCode
		+ ", svtCollateralDetails=" + svtCollateralDetails + ", securityProviderId=" + securityProviderId
		+ ", collateralCode=" + collateralCode + ", svtOtherDetails=" + svtOtherDetails
		+ ", svtProductWiseSecurityDetails=" + svtProductWiseSecurityDetails + ", securityCreationDate="
		+ securityCreationDate + "]";
    }

}
