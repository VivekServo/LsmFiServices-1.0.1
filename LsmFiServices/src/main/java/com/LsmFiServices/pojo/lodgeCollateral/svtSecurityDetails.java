package com.LsmFiServices.pojo.lodgeCollateral;

public class svtSecurityDetails {

    String Sub_Type_Security;
    String Type_Of_Security;
    String Products;
    String Type_Of_Charge;
    String Value_Of_SubTypeSecuirty;
    String Security_value_In_Mn;
    String Policy_Number;
    String Policy_Amount;
    String Limit_Prefix;

    public String getPolicy_Number() {
	return Policy_Number;
    }

    public void setPolicy_Number(String policy_Number) {
	Policy_Number = policy_Number;
    }

    public String getPolicy_Amount() {
	return Policy_Amount;
    }

    public void setPolicy_Amount(String policy_Amount) {
	Policy_Amount = policy_Amount;
    }

    public String getLimit_Prefix() {
	return Limit_Prefix;
    }

    public void setLimit_Prefix(String limit_Prefix) {
	Limit_Prefix = limit_Prefix;
    }

    public String getLimit_Suffix() {
	return Limit_Suffix;
    }

    public void setLimit_Suffix(String limit_Suffix) {
	Limit_Suffix = limit_Suffix;
    }

    String Limit_Suffix;

    public String getSub_Type_Security() {
	return Sub_Type_Security;
    }

    public void setSub_Type_Security(String sub_Type_Security) {
	Sub_Type_Security = sub_Type_Security;
    }

    public String getType_Of_Security() {
	return Type_Of_Security;
    }

    public void setType_Of_Security(String type_Of_Security) {
	Type_Of_Security = type_Of_Security;
    }

    public String getProducts() {
	return Products;
    }

    public void setProducts(String products) {
	Products = products;
    }

    public String getType_Of_Charge() {
	return Type_Of_Charge;
    }

    public void setType_Of_Charge(String type_Of_Charge) {
	Type_Of_Charge = type_Of_Charge;
    }

    public String getValue_Of_SubTypeSecuirty() {
	return Value_Of_SubTypeSecuirty;
    }

    public void setValue_Of_SubTypeSecuirty(String value_Of_SubTypeSecuirty) {
	Value_Of_SubTypeSecuirty = value_Of_SubTypeSecuirty;
    }

    public String getSecurity_value_In_Mn() {
	return Security_value_In_Mn;
    }

    public void setSecurity_value_In_Mn(String security_value_In_Mn) {
	Security_value_In_Mn = security_value_In_Mn;
    }

    @Override
    public String toString() {
	return "svtSecurityDetails [Sub_Type_Security=" + Sub_Type_Security + ", Type_Of_Security=" + Type_Of_Security
		+ ", Products=" + Products + ", Type_Of_Charge=" + Type_Of_Charge + ", Value_Of_SubTypeSecuirty="
		+ Value_Of_SubTypeSecuirty + ", Security_value_In_Mn=" + Security_value_In_Mn + ", Policy_Number="
		+ Policy_Number + ", Policy_Amount=" + Policy_Amount + ", Limit_Prefix=" + Limit_Prefix
		+ ", Limit_Suffix=" + Limit_Suffix + "]";
    }

}
