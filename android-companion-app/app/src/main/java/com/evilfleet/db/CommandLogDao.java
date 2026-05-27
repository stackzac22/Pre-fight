package com.evilfleet.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Delete;

import com.evilfleet.models.CommandLog;

import java.util.List;

@Dao
public interface CommandLogDao {
    
    @Insert
    void insert(CommandLog log);
    
    @Delete
    void delete(CommandLog log);
    
    @Query("SELECT * FROM command_logs WHERE deviceId = :deviceId ORDER BY timestamp DESC LIMIT :limit")
    List<CommandLog> getDeviceCommandLogs(String deviceId, int limit);
    
    @Query("SELECT * FROM command_logs WHERE success = 0 ORDER BY timestamp DESC LIMIT :limit")
    List<CommandLog> getFailedCommands(int limit);
    
    @Query("DELETE FROM command_logs WHERE timestamp < :timestamp")
    int deleteOldLogs(long timestamp);
    
    @Query("SELECT COUNT(*) FROM command_logs WHERE deviceId = :deviceId")
    int getCommandCountForDevice(String deviceId);
}
