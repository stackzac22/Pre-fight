package com.evilfleet.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Sensor data from Evil devices
 */
@Entity(tableName = "sensor_data")
public class SensorData {
    @PrimaryKey
    public long id;
    
    public String deviceId;
    public long timestamp;
    
    public float temperature;
    public float humidity;
    public float pressure;
    
    public boolean gpsValid;
    public double latitude;
    public double longitude;
    public float gpsAccuracy;
    
    public SensorData() {}
}
