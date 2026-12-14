package com.stayease.model;
import java.math.BigDecimal;
public abstract class Room {
 private final int id,floor; private final String number; private BigDecimal nightlyRate;
 protected Room(int id,String number,int floor,BigDecimal rate){this.id=id;this.number=number;this.floor=floor;this.nightlyRate=rate;}
 public int getId(){return id;} public String getNumber(){return number;} public int getFloor(){return floor;}
 public BigDecimal getNightlyRate(){return nightlyRate;} public void setNightlyRate(BigDecimal rate){nightlyRate=rate;}
 public abstract String getType(); public abstract String getDescription();
}
