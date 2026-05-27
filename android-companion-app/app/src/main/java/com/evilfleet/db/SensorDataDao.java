package com.evilfleet.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Delete;

import com.evilfleet.models.SensorData;

import java.util.List;

@Dao
public interface SensorDataDao {
    
    @Insert
    void insert(SensorData data);
    
    @Delete
    void delete(SensorData data);
    
    @Query("SELECT * FROM sensor_data WHERE deviceId = :deviceId ORDER BY timestamp DESC LIMIT :limit")
    List<SensorData> getLatestSensorData(String deviceId, int limit);
    
    @Query("SELECT * FROM sensor_data WHERE deviceId = :deviceId AND timestamp BETWEEN :startTime AND :endTime")
    List<SensorData> getSensorDataInRange(String deviceId, long startTime, long endTime);
    
    @Query("DELETE FROM sensor_data WHERE timestamp < :timestamp")
    int deleteOldData(long timestamp);
}
