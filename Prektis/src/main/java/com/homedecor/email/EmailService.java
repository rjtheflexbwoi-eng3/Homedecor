package com.homedecor.email;

import javax.swing.*;
import java.util.Properties;
import javax.mail.*;
import javax.mail.internet.*;

public class EmailService {
    public static boolean sendQuotation(String toEmail, String clientName, 
                                       String projectId, double cost, 
                                       double discount, double finalCost) {
        
        // For demonstration, we'll use a dialog. In real app, configure SMTP
        String message = String.format(
            "Dear %s,\n\n" +
            "Thank you for choosing our Home Decor services!\n\n" +
            "Project ID: %s\n" +
            "Original Cost: $%.2f\n" +
            "Discount Applied: $%.2f\n" +
            "Final Cost: $%.2f\n\n" +
            "We'll contact you soon for further details.\n\n" +
            "Best regards,\nHome Decor Team",
            clientName, projectId, cost, discount, finalCost
        );
        
        int choice = JOptionPane.showConfirmDialog(null, 
            "Send quotation to " + toEmail + "?\n\n" + message,
            "Send Email Quotation", JOptionPane.YES_NO_OPTION);
        
        return choice == JOptionPane.YES_OPTION;
    }
}