package com.stayease.model;
public final class Admin extends User {
 public Admin(int id,String name,String email){super(id,name,email);}
 @Override public String getRole(){return "ADMIN";}
}
