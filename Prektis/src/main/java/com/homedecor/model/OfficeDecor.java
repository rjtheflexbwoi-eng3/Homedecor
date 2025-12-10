package com.homedecor.model;
public class OfficeDecor extends DecorationProject {
    private double spaceSqFt;
    private double costPerSqFt;
    private double complexityFactor;

    public OfficeDecor(String projectId, String clientName, double spaceSqFt, double costPerSqFt, double complexityFactor) {
        super(projectId, clientName);
        this.spaceSqFt = spaceSqFt;
        this.costPerSqFt = costPerSqFt;
        this.complexityFactor = complexityFactor;
    }
    @Override
    public double calculateCost() {
        return (spaceSqFt * costPerSqFt) + complexityFactor;
    }
}