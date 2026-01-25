package com.doapp.service;

import java.awt.*;

public class NotificationService {

    private TrayIcon trayIcon;

    public NotificationService() {
        if (SystemTray.isSupported()) {
            SystemTray tray = SystemTray.getSystemTray();
            Image image = Toolkit.getDefaultToolkit().createImage("icon.png"); // Placeholder icon
            
            this.trayIcon = new TrayIcon(image, "Do App");
            this.trayIcon.setImageAutoSize(true);
            
            try {
                tray.add(trayIcon);
            } catch (AWTException e) {
                System.err.println("TrayIcon could not be added.");
            }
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
