package com.homedecor.io;
import com.homedecor.model.DecorationProject;
import java.io.*;

public class ProjectFileHandler {
    public static void saveProject(DecorationProject project) throws IOException {
        String filename = "project_" + project.getProjectId() + ".txt";
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            writer.write(project.toString() + ", Cost: " + project.calculateCost());
        }
    }
}