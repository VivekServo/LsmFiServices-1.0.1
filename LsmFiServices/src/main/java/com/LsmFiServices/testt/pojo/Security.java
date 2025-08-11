package com.LsmFiServices.testt.pojo;

import java.util.List;

public class Security {
    String name;
    List<SubTypeSecurity> list;
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public List<SubTypeSecurity> getList() {
        return list;
    }
    public void setList(List<SubTypeSecurity> list) {
        this.list = list;
    }
    @Override
    public String toString() {
	return "Security [name=" + name + ", list=" + list + "]";
    }

}

class SubTypeSecurity{
    String subType;
    List<AccountNumber>list;
    
    
    
    public SubTypeSecurity(String subType, List<AccountNumber> list) {
	super();
	this.subType = subType;
	this.list = list;
    }
    public String getSubType() {
        return subType;
    }
    public void setSubType(String subType) {
        this.subType = subType;
    }
    public List<AccountNumber> getList() {
        return list;
    }
    public void setList(List<AccountNumber> list) {
        this.list = list;
    }
    @Override
    public String toString() {
	return "SubTypeSecurity [subType=" + subType + ", list=" + list + "]";
    }
    
    
}

class AccountNumber{
    String acno;

    public AccountNumber(String acno) {
	super();
	this.acno = acno;
    }

    public String getAcno() {
        return acno;
    }

    public void setAcno(String acno) {
        this.acno = acno;
    }

    @Override
    public String toString() {
	return "AccountNumber [acno=" + acno + "]";
    }
    
}