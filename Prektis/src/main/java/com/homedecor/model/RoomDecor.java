package com.homedecor.model;
public class RoomDecor extends DecorationProject {
    private double spaceSqFt;
    private double costPerSqFt;
    private double materialCost;

    public RoomDecor(String projectId, String clientName, double spaceSqFt, double costPerSqFt, double materialCost) {
        super(projectId, clientName);
        this.spaceSqFt = spaceSqFt;
        this.costPerSqFt = costPerSqFt;
        this.materialCost = materialCost;
    }
    @Override
    public double calculateCost() {
        return (spaceSqFt * costPerSqFt) + materialCost;
    }
}