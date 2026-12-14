package com.stayease.model;
import java.math.BigDecimal;
public class Invoice implements Payable {
 private final BigDecimal subtotal,tax;
 public Invoice(BigDecimal subtotal,BigDecimal tax){this.subtotal=subtotal;this.tax=tax;}
 public BigDecimal getSubtotal(){return subtotal;} public BigDecimal getTax(){return tax;}
 @Override public BigDecimal calculateTotal(){return subtotal.add(tax);}
}
