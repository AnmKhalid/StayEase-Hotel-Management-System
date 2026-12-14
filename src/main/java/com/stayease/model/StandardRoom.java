package com.stayease.model;
import java.math.BigDecimal;
public final class StandardRoom extends Room {
 public StandardRoom(int id,String n,int f,BigDecimal r){super(id,n,f,r);}
 public String getType(){return "STANDARD";} public String getDescription(){return "Comfortable essentials";}
}
