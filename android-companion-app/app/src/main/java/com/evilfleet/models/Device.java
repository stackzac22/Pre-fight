package com.evilfleet.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;

import com.evilfleet.db.Converters;

/**
 * Device model for tracking Evil firmware devices in the fleet
 */
@Entity(tableName = "devices")
@TypeConverters(Converters.class)
public class Device {
    @PrimaryKey
    public String deviceId;
    
    public String deviceType;          // CARDPUTER-ADV, ATOM-S3, ESP32-C5
    public String friendlyName;        // User-assigned name
    public String firmwareVersion;
    public String apiVersion;
    
    public boolean wifiConnected;
    public String wifiSSID;
    public int wifiRSSI;
    
    public float batteryVoltage;
    public int batteryPercent;
    public float cpuTemp;
    
    public long uptimeMs;
    public long freeHeap;
    public long totalHeap;
    
    public String lastKnownIP;
    public int port;                   // Default 80 for HTTP
    
    public long connectionType;        // 0=WiFi, 1=Bluetooth, 2=USB
    public String bleAddress;
    public String usbDevicePath;
    
    public long lastSeenTimestamp;
    public long lastSyncTimestamp;
    public boolean isOnline;
    
    public Device() {
        this.wifiConnected = false;
        this.isOnline = false;
        this.port = 80;
        this.connectionType = 0;
    }
}
