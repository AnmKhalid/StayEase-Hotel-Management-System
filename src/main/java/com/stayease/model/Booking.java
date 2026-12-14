package com.stayease.model;
import java.time.LocalDate;
public class Booking {
 private final int id; private final String reference; private final Guest guest; private final Room room;
 private final LocalDate checkIn,checkOut; private String status;
 public Booking(int id,String ref,Guest guest,Room room,LocalDate in,LocalDate out,String status){
  this.id=id;reference=ref;this.guest=guest;this.room=room;checkIn=in;checkOut=out;this.status=status;
 }
 public int getId(){return id;} public String getReference(){return reference;} public Guest getGuest(){return guest;}
 public Room getRoom(){return room;} public LocalDate getCheckIn(){return checkIn;} public LocalDate getCheckOut(){return checkOut;}
 public String getStatus(){return status;} public void setStatus(String status){this.status=status;}
}
