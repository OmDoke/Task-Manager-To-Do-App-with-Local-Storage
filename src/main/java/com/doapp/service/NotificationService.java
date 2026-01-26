package com.doapp.service;

import java.awt.*;

public class NotificationService {

    private TrayIcon trayIcon;

    public NotificationService() {
        if (SystemTray.isSupported()) {
            SystemTray tray = SystemTray.getSystemTray();
            Image image = null;
            
            try {
                // Try loading from classpath first (robust for JARs)
                java.net.URL iconUrl = getClass().getResource("/icon.png");
                if (iconUrl != null) {
                    image = Toolkit.getDefaultToolkit().getImage(iconUrl);
                } else {
                    // Fallback to file system
                    java.io.File iconFile = new java.io.File("icon.png");
                    if (iconFile.exists()) {
                        image = Toolkit.getDefaultToolkit().getImage(iconFile.getAbsolutePath());
                    }
                }
            } catch (Exception e) {
                System.err.println("Error loading icon: " + e.getMessage());
            }

            if (image == null) {
                 System.err.println("icon.png not found in classpath or filesystem. Tray icon will not be created.");
                 return;
            }

            this.trayIcon = new TrayIcon(image, "Do App");
            this.trayIcon.setImageAutoSize(true);
            
            try {
                tray.add(trayIcon);
            } catch (AWTException e) {
                System.err.println("TrayIcon could not be added: " + e.getMessage());
            }
        } else {
            System.err.println("SystemTray is not supported on this system.");
        }
    }

    public void showNotification(String title, String message) {
        if (trayIcon != null) {
            trayIcon.displayMessage(title, message, TrayIcon.MessageType.INFO);
        } else {
            System.out.println("Notification: " + title + " - " + message);
        }
    }
}
