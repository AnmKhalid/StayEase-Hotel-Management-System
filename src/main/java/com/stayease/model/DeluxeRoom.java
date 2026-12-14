package com.stayease.model;
import java.math.BigDecimal;
public final class DeluxeRoom extends Room {
 public DeluxeRoom(int id,String n,int f,BigDecimal r){super(id,n,f,r);}
 public String getType(){return "DELUXE";} public String getDescription(){return "Extra space and comfort";}
}
