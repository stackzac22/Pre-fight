package com.evilfleet.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import com.evilfleet.models.Device;

import java.util.List;

@Dao
public interface DeviceDao {
    
    @Insert
    void insert(Device device);
    
    @Update
    void update(Device device);
    
    @Delete
    void delete(Device device);
    
    @Query("SELECT * FROM devices ORDER BY lastSeenTimestamp DESC")
    List<Device> getAllDevices();
    
    @Query("SELECT * FROM devices WHERE deviceId = :deviceId")
    Device getDeviceById(String deviceId);
    
    @Query("SELECT * FROM devices WHERE isOnline = 1 ORDER BY lastSeenTimestamp DESC")
    List<Device> getOnlineDevices();
    
    @Query("SELECT COUNT(*) FROM devices")
    int getDeviceCount();
    
    @Query("DELETE FROM devices WHERE lastSeenTimestamp < :timestamp")
    int deleteOldDevices(long timestamp);
}
