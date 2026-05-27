package com.evilfleet.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Command/payload execution log
 */
@Entity(tableName = "command_logs")
public class CommandLog {
    @PrimaryKey(autoGenerate = true)
    public long id;
    
    public String commandId;
    public String deviceId;
    public long timestamp;
    public long executionTime;
    
    public String commandType;         // "wifi_scan", "ble_scan", "payload", etc.
    public String commandParams;
    
    public boolean success;
    public String result;
    public String errorMessage;
    
    public CommandLog() {}
}
