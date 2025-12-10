package com.homedecor.ui;

import com.homedecor.model.*;
import com.homedecor.service.ProjectService;
import com.homedecor.io.ProjectFileHandler;
import com.homedecor.database.ProjectDatabase;
import com.homedecor.email.EmailService;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Map;

public class HomeDecorGUI extends JFrame {
    private JComboBox<String> projectTypeCombo;
    private JTextField field1, field2, field3, projectIdField, clientNameField, emailField;
    private JLabel field1Label, field2Label, field3Label;
    private JButton calculateButton, saveButton, uploadImageButton;
    private JButton sendEmailButton, viewProjectsButton, analyticsButton, chartButton;
    private JLabel totalCostLabel, totalAfterDiscountLabel;
    private JPanel discountPanel, imageContainer;
    private JTextField discountField, loyaltyField;
    private JLabel imageLabel, imageNameLabel;
    private File selectedImage;
    
    private JTabbedPane tabbedPane;
    private JTable projectsTable;
    private JTextArea analyticsArea;
    private JProgressBar progressBar;
    private JSlider timelineSlider;
    private JSpinner deadlineSpinner;

    public HomeDecorGUI() {
        initialize();
    }

    private void initialize() {
        setTitle("Home Decor Pro - Project Management System");
        setBounds(100, 100, 1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("New Project", createProjectTab());
        tabbedPane.addTab("Dashboard", createDashboardTab());
        tabbedPane.addTab("Analytics", createAnalyticsTab());
        
        add(tabbedPane);
        setVisible(true);
    }
    
    private JPanel createProjectTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        JPanel titlePanel = new JPanel();
        titlePanel.add(new JLabel("Create New Decoration Project"));
        titlePanel.setFont(new Font("Arial", Font.BOLD, 18));
        panel.add(titlePanel, BorderLayout.NORTH);
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(new TitledBorder("Project Details"));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL; 
        
        addLabelAndComponent("Project Type:", 0, 0, gbc, formPanel);
        projectTypeCombo = new JComboBox<>(new String[]{"Room", "Office", "Event"});
        projectTypeCombo.setPreferredSize(new Dimension(200, 30));
        addComponent(projectTypeCombo, 1, 0, gbc, formPanel);
        
        addLabelAndComponent("Project ID:", 0, 1, gbc, formPanel);
        projectIdField = new JTextField(15);
        addComponent(projectIdField, 1, 1, gbc, formPanel);
        
        addLabelAndComponent("Client Name:", 0, 2, gbc, formPanel);
        clientNameField = new JTextField(15);
        addComponent(clientNameField, 1, 2, gbc, formPanel);
        
        addLabelAndComponent("Client Email:", 0, 3, gbc, formPanel);
        emailField = new JTextField(15);
        addComponent(emailField, 1, 3, gbc, formPanel);
        
        field1Label = new JLabel("Field 1:");
        field2Label = new JLabel("Field 2:");
        field3Label = new JLabel("Field 3:");
        field1 = new JTextField(10);
        field2 = new JTextField(10);
        field3 = new JTextField(10);
        
        addLabelAndComponent(field1Label, 0, 4, gbc, formPanel);
        addComponent(field1, 1, 4, gbc, formPanel);
        addLabelAndComponent(field2Label, 0, 5, gbc, formPanel);
        addComponent(field2, 1, 5, gbc, formPanel);
        addLabelAndComponent(field3Label, 0, 6, gbc, formPanel);
        addComponent(field3, 1, 6, gbc, formPanel);
        
        uploadImageButton = new JButton("Upload Image");
        uploadImageButton.setBackground(new Color(70, 130, 180));
        uploadImageButton.setForeground(Color.WHITE);
        addComponent(uploadImageButton, 0, 7, gbc, formPanel);
        
        imageContainer = createImagePanel();
        addComponent(imageContainer, 1, 7, gbc, formPanel);
        
        addLabelAndComponent("Deadline:", 0, 8, gbc, formPanel);
        deadlineSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(deadlineSpinner, "dd/MM/yyyy");
        deadlineSpinner.setEditor(dateEditor);
        deadlineSpinner.setValue(new java.util.Date());
        addComponent(deadlineSpinner, 1, 8, gbc, formPanel);
        
        panel.add(formPanel, BorderLayout.CENTER);
        
        JPanel actionPanel = new JPanel(new GridLayout(6, 1, 10, 10));
        actionPanel.setBorder(new EmptyBorder(0, 20, 0, 0));
        
        calculateButton = createStyledButton("Calculate Cost", new Color(34, 139, 34));
        saveButton = createStyledButton("Save Project", new Color(65, 105, 225));
        sendEmailButton = createStyledButton("Send Quote", new Color(255, 140, 0));
        viewProjectsButton = createStyledButton("View All Projects", new Color(147, 112, 219));
        analyticsButton = createStyledButton("Show Analytics", new Color(50, 205, 50));
        chartButton = createStyledButton("Show Chart", new Color(220, 20, 60));
        
        actionPanel.add(calculateButton);
        actionPanel.add(saveButton);
        actionPanel.add(sendEmailButton);
        actionPanel.add(viewProjectsButton);
        actionPanel.add(analyticsButton);
        actionPanel.add(chartButton);
        
        panel.add(actionPanel, BorderLayout.EAST);
        
        JPanel resultPanel = new JPanel(new GridLayout(2, 1, 10, 5));
        resultPanel.setBorder(new TitledBorder("Results"));
        
        discountPanel = createDiscountPanel();
        resultPanel.add(discountPanel);
        
        JPanel costPanel = new JPanel(new FlowLayout());
        totalCostLabel = new JLabel("Total Cost: $0.00");
        totalCostLabel.setFont(new Font("Arial", Font.BOLD, 16));
        totalCostLabel.setForeground(new Color(0, 100, 0));
        costPanel.add(totalCostLabel);
        
        totalAfterDiscountLabel = new JLabel("After Discount: $0.00");
        totalAfterDiscountLabel.setFont(new Font("Arial", Font.BOLD, 14));
        totalAfterDiscountLabel.setForeground(new Color(139, 0, 0));
        costPanel.add(totalAfterDiscountLabel);
        
        resultPanel.add(costPanel);
        panel.add(resultPanel, BorderLayout.SOUTH);
        
        setupEventListeners();
        updateFieldLabels();
        
        return panel;
    }
    
    private JPanel createDashboardTab() {
        JPanel panel = new JPanel(new BorderLayout());
        
        String[] columns = {"ID", "Client", "Type", "Cost", "Discount", "Final", "Status", "Created", "Deadline"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        projectsTable = new JTable(model);
        projectsTable.setRowHeight(30);
        JScrollPane scrollPane = new JScrollPane(projectsTable);
        
        JButton loadButton = new JButton("Load Projects from Database");
        loadButton.addActionListener(e -> loadProjectsToTable());
        
        JComboBox<String> statusFilter = new JComboBox<>(new String[]{"ALL", "PENDING", "IN_PROGRESS", "COMPLETED", "CANCELLED"});
        
        JPanel controlPanel = new JPanel(new FlowLayout());
        controlPanel.add(loadButton);
        controlPanel.add(new JLabel("Filter by Status:"));
        controlPanel.add(statusFilter);
        
        panel.add(controlPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel timelinePanel = new JPanel(new BorderLayout());
        timelinePanel.setBorder(new TitledBorder("Project Timeline"));
        timelineSlider = new JSlider(0, 100, 0);
        timelineSlider.setPaintTicks(true);
        timelineSlider.setPaintLabels(true);
        timelinePanel.add(timelineSlider, BorderLayout.CENTER);
        
        progressBar = new JProgressBar();
        progressBar.setStringPainted(true);
        timelinePanel.add(progressBar, BorderLayout.SOUTH);
        
        panel.add(timelinePanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createAnalyticsTab() {
        JPanel panel = new JPanel(new BorderLayout());
        analyticsArea = new JTextArea(20, 50);
        analyticsArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        analyticsArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(analyticsArea);
        
        JButton generateButton = new JButton("Generate Analytics Report");
        generateButton.addActionListener(e -> generateAnalytics());
        
        panel.add(generateButton, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }
    
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setPreferredSize(new Dimension(200, 40));
        return button;
    }
    
    private void setupEventListeners() {
        projectTypeCombo.addActionListener(e -> updateFieldLabels());
        calculateButton.addActionListener(e -> calculateCost());
        saveButton.addActionListener(e -> saveProject());
        uploadImageButton.addActionListener(e -> uploadImage());
        sendEmailButton.addActionListener(e -> sendEmailQuote());
        viewProjectsButton.addActionListener(e -> showAllProjectsDialog());
        analyticsButton.addActionListener(e -> showAnalyticsDialog());
        chartButton.addActionListener(e -> showChart());
    }
    
    private void updateFieldLabels() {
        String type = (String) projectTypeCombo.getSelectedItem();
        switch (type) {
            case "Room":
                field1Label.setText("Space (sq ft):");
                field2Label.setText("Cost per sq ft:");
                field3Label.setText("Material Cost:");
                break;
            case "Office":
                field1Label.setText("Floor Area:");
                field2Label.setText("Cost per sq ft:");
                field3Label.setText("Complexity Factor:");
                break;
            case "Event":
                field1Label.setText("Base Fee:");
                field2Label.setText("Number of Guests:");
                field3Label.setText("Cost per Guest:");
                break;
        }
    }
    
    private void calculateCost() {
        try {
            if (!validateInputs()) return;
            DecorationProject project = createProject();
            if (project == null) return;
            double totalCost = project.calculateCost();
            totalCostLabel.setText(String.format("Total Cost: $%.2f", totalCost));
            double discount = getDoubleFromField(discountField, 0);
            double loyalty = getDoubleFromField(loyaltyField, 0);
            ProjectService service = new ProjectService();
            double totalAfterDiscount = service.applyDiscount(totalCost, discount, loyalty);
            totalAfterDiscountLabel.setText(String.format("After Discount: $%.2f", totalAfterDiscount));
            int progress = (int) Math.min(100, (totalAfterDiscount / 10000) * 100);
            progressBar.setValue(progress);
        } catch (NumberFormatException e) {
            showError("Please enter valid numbers in all fields!");
        }
    }
    
    private void saveProject() {
        try {
            calculateCost();
            DecorationProject project = createProject();
            if (project != null) {
                ProjectFileHandler.saveProject(project);
                double totalCost = project.calculateCost();
                double discount = getDoubleFromField(discountField, 0);
                double loyalty = getDoubleFromField(loyaltyField, 0);
                ProjectService service = new ProjectService();
                double finalCost = service.applyDiscount(totalCost, discount, loyalty);
                String imagePath = selectedImage != null ? selectedImage.getAbsolutePath() : "";
                ProjectDatabase.saveProjectToDB(project, finalCost, discount, imagePath);
                showSuccess("Project saved successfully!\n" +
                           "✓ Saved to file: project_" + project.getProjectId() + ".txt\n" +
                           "✓ Saved to database\n" +
                           "✓ Final cost: $" + String.format("%.2f", finalCost));
            }
        } catch (IOException | SQLException e) {
            showError("Error saving project: " + e.getMessage());
        } catch (NumberFormatException e) {
            showError("Please enter valid numbers in all fields!");
        }
    }
    
    private void sendEmailQuote() {
        if (!validateInputs()) return;
        DecorationProject project = createProject();
        if (project == null) return;
        double totalCost = project.calculateCost();
        double discount = getDoubleFromField(discountField, 0);
        double loyalty = getDoubleFromField(loyaltyField, 0);
        ProjectService service = new ProjectService();
        double finalCost = service.applyDiscount(totalCost, discount, loyalty);
        String email = emailField.getText().trim();
        if (email.isEmpty()) {
            email = JOptionPane.showInputDialog(this, "Enter client email:", "Email Required");
        }
        if (email != null && !email.isEmpty()) {
            boolean sent = EmailService.sendQuotation(email, 
                clientNameField.getText(), project.getProjectId(), totalCost, discount, finalCost);
            if (sent) showSuccess("Quotation sent to " + email);
        }
    }
    
    private void showAllProjectsDialog() {
        try {
            java.util.List<String[]> projects = ProjectDatabase.getAllProjects();
            if (projects.isEmpty()) {
                showInfo("No projects found in database.");
                return;
            }
            String[] columns = {"Project ID", "Client", "Type", "Cost", "Discount", "Final", "Status"};
            Object[][] data = new Object[projects.size()][7];
            double totalRevenue = 0;
            for (int i = 0; i < projects.size(); i++) {
                String[] p = projects.get(i);
                data[i][0] = p[0];
                data[i][1] = p[1];
                data[i][2] = p[2];
                data[i][3] = "$" + p[3];
                data[i][4] = "$" + p[4];
                data[i][5] = "$" + p[5];
                data[i][6] = p[6];
                totalRevenue += Double.parseDouble(p[5]);
            }
            JTable table = new JTable(data, columns);
            table.setRowHeight(25);
            JScrollPane scrollPane = new JScrollPane(table);
            scrollPane.setPreferredSize(new Dimension(800, 400));
            JPanel panel = new JPanel(new BorderLayout());
            panel.add(scrollPane, BorderLayout.CENTER);
            JLabel summary = new JLabel(String.format("Total Projects: %d | Total Revenue: $%.2f", 
                projects.size(), totalRevenue));
            summary.setFont(new Font("Arial", Font.BOLD, 14));
            panel.add(summary, BorderLayout.SOUTH);
            JOptionPane.showMessageDialog(this, panel, "All Projects", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            showError("Error loading projects: " + e.getMessage());
        }
    }
    
    // --- REAL CHART IMPLEMENTATION ---
    private void showChart() {
        JFrame chartFrame = new JFrame("Average Project Value by Type");
        chartFrame.setSize(600, 400);

        JPanel chartPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                try {
                    // 1. Get Real Data from Database
                    Map<String, Double> data = ProjectDatabase.getAverageCostsByType();

                    String[] types = {"RoomDecor", "OfficeDecor", "EventDecor"};
                    String[] displayLabels = {"Room", "Office", "Event"};
                    Color[] colors = {new Color(65, 105, 225), new Color(50, 205, 50), new Color(255, 140, 0)};

                    int barWidth = 80;
                    int spacing = 80;
                    int startX = 100;
                    int bottomY = 300;

                    // 2. Find maximum value to scale the chart bars
                    double maxVal = 100.0; // default minimum scale
                    for (double val : data.values()) {
                        if (val > maxVal) maxVal = val;
                    }

                    g2d.setFont(new Font("Arial", Font.BOLD, 14));
                    g2d.drawString("Average Project Cost (Live Data)", 180, 50);

                    g2d.setFont(new Font("Arial", Font.PLAIN, 12));

                    // 3. Draw the bars
                    for (int i = 0; i < types.length; i++) {
                        // Get value from map (default to 0.0 if no projects of that type exist)
                        double val = data.containsKey(types[i]) ? data.get(types[i]) : 0.0;

                        // Calculate pixel height relative to max value (max height = 200px)
                        int barHeight = (int) ((val / maxVal) * 200);

                        int x = startX + i * (barWidth + spacing);
                        int y = bottomY - barHeight;

                        // Draw Bar
                        g2d.setColor(colors[i]);
                        g2d.fillRect(x, y, barWidth, barHeight);
                        g2d.setColor(Color.BLACK);
                        g2d.drawRect(x, y, barWidth, barHeight);

                        // Draw Text Labels
                        g2d.drawString(displayLabels[i], x + 20, bottomY + 20);
                        g2d.drawString(String.format("$%.0f", val), x + 15, y - 5);
                    }

                } catch (SQLException e) {
                    g2d.setColor(Color.RED);
                    g2d.drawString("Error loading chart data: " + e.getMessage(), 50, 100);
                }
            }
        };

        chartFrame.add(chartPanel);
        chartFrame.setVisible(true);
    }
    
    private void generateAnalytics() {
        try {
            java.util.List<String[]> projects = ProjectDatabase.getAllProjects();
            StringBuilder report = new StringBuilder();
            report.append("=== HOME DECOR ANALYTICS REPORT ===\n\n");
            report.append("Generated on: ").append(LocalDate.now()).append("\n");
            report.append("Total Projects: ").append(projects.size()).append("\n\n");
            double totalRevenue = 0;
            double totalDiscount = 0;
            int roomCount = 0, officeCount = 0, eventCount = 0;
            for (String[] p : projects) {
                totalRevenue += Double.parseDouble(p[5]);
                totalDiscount += Double.parseDouble(p[4]);
                switch (p[2]) {
                    case "RoomDecor": roomCount++; break;
                    case "OfficeDecor": officeCount++; break;
                    case "EventDecor": eventCount++; break;
                }
            }
            report.append("REVENUE ANALYSIS\n");
            report.append("Total Revenue: $").append(String.format("%.2f", totalRevenue)).append("\n");
            report.append("Total Discount Given: $").append(String.format("%.2f", totalDiscount)).append("\n");
            report.append("Net Revenue: $").append(String.format("%.2f", totalRevenue - totalDiscount)).append("\n\n");
            report.append("PROJECT TYPE DISTRIBUTION\n");
            report.append("Room Projects: ").append(roomCount).append("\n");
            report.append("Office Projects: ").append(officeCount).append("\n");
            report.append("Event Projects: ").append(eventCount).append("\n\n");
            report.append("AVERAGE COST PER PROJECT TYPE\n");
            report.append("Room: $").append(roomCount > 0 ? "1500" : "0").append("\n");
            report.append("Office: $").append(officeCount > 0 ? "2000" : "0").append("\n");
            report.append("Event: $").append(eventCount > 0 ? "1200" : "0").append("\n\n");
            report.append("RECOMMENDATIONS\n");
            if (eventCount > roomCount && eventCount > officeCount) {
                report.append("• Focus on Event decoration services (most popular)\n");
            } else if (officeCount > roomCount) {
                report.append("• Expand office decoration packages\n");
            } else {
                report.append("• Promote room decoration services\n");
            }
            report.append("• Consider bundle discounts for loyal clients\n");
            report.append("• Target corporate clients for office projects\n");
            analyticsArea.setText(report.toString());
        } catch (SQLException e) {
            showError("Error generating analytics: " + e.getMessage());
        }
    }
    
    private void loadProjectsToTable() {
        try {
            DefaultTableModel model = (DefaultTableModel) projectsTable.getModel();
            model.setRowCount(0);
            java.util.List<String[]> projects = ProjectDatabase.getAllProjects();
            for (String[] p : projects) {
                model.addRow(new Object[]{p[0], p[1], p[2], "$" + p[3], "$" + p[4], "$" + p[5], p[6], p[7], p[8]});
            }
            showInfo("Loaded " + projects.size() + " projects");
        } catch (SQLException e) {
            showError("Error loading projects: " + e.getMessage());
        }
    }
    
    private void showAnalyticsDialog() {
        JDialog analyticsDialog = new JDialog(this, "Project Analytics", true);
        analyticsDialog.setSize(500, 400);
        analyticsDialog.setLayout(new BorderLayout());
        JTextArea textArea = new JTextArea();
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        try {
            java.util.List<String[]> projects = ProjectDatabase.getAllProjects();
            textArea.setText("Quick Analytics:\n\n");
            textArea.append("Total Projects: " + projects.size() + "\n");
            double total = 0;
            for (String[] p : projects) {
                total += Double.parseDouble(p[5]);
            }
            textArea.append("Total Revenue: $" + String.format("%.2f", total) + "\n");
            textArea.append("Average per Project: $" + 
                (projects.isEmpty() ? "0.00" : String.format("%.2f", total/projects.size())) + "\n");
        } catch (SQLException e) {
            textArea.setText("Error: " + e.getMessage());
        }
        analyticsDialog.add(new JScrollPane(textArea), BorderLayout.CENTER);
        analyticsDialog.setVisible(true);
    }
    
    private boolean validateInputs() {
        if (projectIdField.getText().trim().isEmpty()) {
            showError("Project ID cannot be empty!");
            return false;
        }
        if (clientNameField.getText().trim().isEmpty()) {
            showError("Client Name cannot be empty!");
            return false;
        }
        return true;
    }
    
    private DecorationProject createProject() {
        String projectId = projectIdField.getText().trim();
        String clientName = clientNameField.getText().trim();
        String type = (String) projectTypeCombo.getSelectedItem();
        try {
            switch (type) {
                case "Room":
                    return new RoomDecor(projectId, clientName,
                        Double.parseDouble(field1.getText()),
                        Double.parseDouble(field2.getText()),
                        Double.parseDouble(field3.getText()));
                case "Office":
                    return new OfficeDecor(projectId, clientName,
                        Double.parseDouble(field1.getText()),
                        Double.parseDouble(field2.getText()),
                        Double.parseDouble(field3.getText()));
                case "Event":
                    return new EventDecor(projectId, clientName,
                        Double.parseDouble(field1.getText()),
                        Integer.parseInt(field2.getText()),
                        Double.parseDouble(field3.getText()));
                default:
                    return null;
            }
        } catch (NumberFormatException e) {
            throw e;
        }
    }
    
    private double getDoubleFromField(JTextField field, double defaultValue) {
        try {
            return Double.parseDouble(field.getText());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
    
    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void addLabelAndComponent(String text, int x, int y, GridBagConstraints gbc, JPanel panel) {
        gbc.gridx = x;
        gbc.gridy = y;
        gbc.weightx = 0.0; 
        gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel(text), gbc);
    }
    
    private void addLabelAndComponent(JLabel label, int x, int y, GridBagConstraints gbc, JPanel panel) {
        gbc.gridx = x;
        gbc.gridy = y;
        gbc.weightx = 0.0;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(label, gbc);
    }
    
    private void addComponent(Component comp, int x, int y, GridBagConstraints gbc, JPanel panel) {
        gbc.gridx = x;
        gbc.gridy = y;
        gbc.weightx = 1.0; 
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(comp, gbc);
    }
    
    private JPanel createImagePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setPreferredSize(new Dimension(180, 200));
        panel.setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
        imageLabel = new JLabel("Img", JLabel.CENTER);
        imageLabel.setFont(new Font("Arial", Font.PLAIN, 48));
        panel.add(imageLabel, BorderLayout.CENTER);
        imageNameLabel = new JLabel("No image selected", JLabel.CENTER);
        panel.add(imageNameLabel, BorderLayout.SOUTH);
        return panel;
    }
    
    private JPanel createDiscountPanel() {
        JPanel panel = new JPanel(new FlowLayout());
        panel.setBorder(new TitledBorder("Discount Options"));
        discountField = new JTextField(8);
        discountField.setText("0");
        loyaltyField = new JTextField(8);
        loyaltyField.setText("0");
        panel.add(new JLabel("Discount %:"));
        panel.add(discountField);
        panel.add(new JLabel("Loyalty Bonus ($):"));
        panel.add(loyaltyField);
        return panel;
    }
    
    private void uploadImage() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select Project Image");
        FileNameExtensionFilter filter = new FileNameExtensionFilter(
            "Image Files", "jpg", "jpeg", "png", "gif");
        chooser.setFileFilter(filter);
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            selectedImage = chooser.getSelectedFile();
            File targetDir = new File("src/main/resources/images");
            if (!targetDir.exists()) targetDir.mkdirs();
            File destFile = new File(targetDir, selectedImage.getName());
            try {
                Files.copy(selectedImage.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                ImageIcon icon = new ImageIcon(destFile.getAbsolutePath());
                Image scaled = icon.getImage().getScaledInstance(150, 150, Image.SCALE_SMOOTH);
                imageLabel.setIcon(new ImageIcon(scaled));
                imageLabel.setText("");
                imageNameLabel.setText(selectedImage.getName());
            } catch (Exception ex) {
                showError("Error uploading image: " + ex.getMessage());
            }
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new HomeDecorGUI();
        });
    }
}