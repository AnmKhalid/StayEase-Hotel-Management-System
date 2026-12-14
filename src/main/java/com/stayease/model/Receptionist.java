package com.stayease.model;
public final class Receptionist extends User {
 public Receptionist(int id,String name,String email){super(id,name,email);}
 @Override public String getRole(){return "RECEPTIONIST";}
}
