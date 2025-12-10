package com.homedecor.model;
public class EventDecor extends DecorationProject {
    private double baseFee;
    private int guests;
    private double costPerGuest;

    public EventDecor(String projectId, String clientName, double baseFee, int guests, double costPerGuest) {
        super(projectId, clientName);
        this.baseFee = baseFee;
        this.guests = guests;
        this.costPerGuest = costPerGuest;
    }
    @Override
    public double calculateCost() {
        return baseFee + (guests * costPerGuest);
    }
}