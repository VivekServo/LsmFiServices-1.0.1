package com.LsmFiServices.pojo.svt;

public class SVTProductDetails {

    private String securityName;
    private String product;
    private String productAmount;

    public SVTProductDetails() {
    }

    public String getSecurityName() {
	return securityName;
    }

    public void setSecurityName(String securityName) {
	this.securityName = securityName;
    }

    public String getProduct() {
	return product;
    }

    public void setProduct(String product) {
	this.product = product;
    }

    public String getProductAmount() {
	return productAmount;
    }

    public void setProductAmount(String productAmount) {
	this.productAmount = productAmount;
    }

    @Override
    public String toString() {
	return "SVTProductDetails [securityName=" + securityName + ", product=" + product + ", productAmount="+ productAmount + "]";
    }

}
