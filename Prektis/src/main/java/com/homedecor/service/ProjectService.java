package com.homedecor.service;
public class ProjectService {
    public double applyDiscount(double cost, double discountRate) {
        return cost - (cost * discountRate / 100);
    }
    public double applyDiscount(double cost, double discountRate, double loyaltyBonus) {
        return cost - (cost * discountRate / 100) - loyaltyBonus;
    }
}