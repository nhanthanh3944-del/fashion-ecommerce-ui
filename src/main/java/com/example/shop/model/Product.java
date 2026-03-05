package com.example.shop.model;
import java.math.BigDecimal;

public class Product {
private String id;
private String name;
private String brand;
private String imageUrl; // relative to /assets/img/
private double price;
private double oldPrice; // optional (0 if none)
private boolean newArrival;

//private String category = "unisex";
//public String getCategory() { return category; }
//public void setCategory(String category) { this.category = category; }

public Product(String id, String name, String brand, String imageUrl, double price, double oldPrice, 
		boolean newArrival) {
	this.id = id;
	this.name = name;
	this.brand = brand;
	this.imageUrl = imageUrl;
	this.price = price;
	this.oldPrice = oldPrice;
	this.newArrival = newArrival;

}


public String getId() { return id; }
public String getName() { return name; }
public String getBrand() { return brand; }
public String getImageUrl() { return imageUrl; }
public double getPrice() { return price; }
public double getOldPrice() { return oldPrice; }
public boolean isNewArrival() { return newArrival; }
}