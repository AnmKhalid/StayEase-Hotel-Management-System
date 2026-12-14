package com.stayease.model;
import java.math.BigDecimal;
public final class SuiteRoom extends Room {
 public SuiteRoom(int id,String n,int f,BigDecimal r){super(id,n,f,r);}
 public String getType(){return "SUITE";} public String getDescription(){return "Premium suite experience";}
}
