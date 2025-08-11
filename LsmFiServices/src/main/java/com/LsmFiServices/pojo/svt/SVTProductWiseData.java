package com.LsmFiServices.pojo.svt;

public class SVTProductWiseData {
    private String securityName;
    private String products;
    private String typeOfCharge;
    private String productAmount;
    private String secVal;
    private String facilityWiseApportioned;

    public SVTProductWiseData() {
	super();
    }

    public String getSecurityName() {
	return securityName;
    }

    public void setSecurityName(String securityName) {
	this.securityName = securityName;
    }

    public String getProducts() {
	return products;
    }

    public void setProducts(String products) {
	this.products = products;
    }

    public String getTypeOfCharge() {
	return typeOfCharge;
    }

    public void setTypeOfCharge(String typeOfCharge) {
	this.typeOfCharge = typeOfCharge;
    }

    public String getProductAmount() {
	return productAmount;
    }

    public void setProductAmount(String productAmount) {
	this.productAmount = productAmount;
    }

    public String getSecVal() {
	return secVal;
    }

    public void setSecVal(String secVal) {
	this.secVal = secVal;
    }

    public String getFacilityWiseApportioned() {
	return facilityWiseApportioned;
    }

    public void setFacilityWiseApportioned(String facilityWiseApportioned) {
	this.facilityWiseApportioned = facilityWiseApportioned;
    }

    @Override
    public String toString() {
	return "SVTProductWiseData [securityName=" + securityName + ", products=" + products + ", typeOfCharge="
		+ typeOfCharge + ", productAmount=" + productAmount + ", secVal=" + secVal
		+ ", facilityWiseApportioned=" + facilityWiseApportioned + "]";
    }

}
