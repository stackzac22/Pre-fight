package com.evilfleet.db;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.evilfleet.models.CommandLog;
import com.evilfleet.models.Device;
import com.evilfleet.models.SensorData;

@Database(
    entities = {Device.class, SensorData.class, CommandLog.class},
    version = 1,
    exportSchema = false
)
public abstract class EvilFleetDatabase extends RoomDatabase {
    
    public abstract DeviceDao deviceDao();
    public abstract SensorDataDao sensorDataDao();
    public abstract CommandLogDao commandLogDao();
    
    private static volatile EvilFleetDatabase INSTANCE;
    
    public static EvilFleetDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (EvilFleetDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                        context.getApplicationContext(),
                        EvilFleetDatabase.class,
                        "evil_fleet.db"
                    )
                    .build();
                }
            }
        }
        return INSTANCE;
    }
}
