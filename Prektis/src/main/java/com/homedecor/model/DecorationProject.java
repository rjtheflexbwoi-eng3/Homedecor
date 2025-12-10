package com.homedecor.model;
public abstract class DecorationProject implements CostCalculable {
    private String projectId;
    private String clientName;

    public DecorationProject(String projectId, String clientName) {
        this.projectId = projectId;
        this.clientName = clientName;
    }
    public String getProjectId() { return projectId; }
    public void setProjectId(String projectId) { this.projectId = projectId; }

    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }

    @Override
    public String toString() {
        return "Project ID: " + projectId + ", Client: " + clientName;
    }
}