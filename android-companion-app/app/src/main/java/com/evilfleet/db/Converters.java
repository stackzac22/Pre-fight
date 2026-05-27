package com.evilfleet.db;

import androidx.room.TypeConverter;

import com.google.gson.Gson;

public class Converters {
    
    @TypeConverter
    public static String fromList(java.util.List<String> value) {
        return new Gson().toJson(value);
    }
    
    @TypeConverter
    public static java.util.List<String> toList(String value) {
        if (value == null) return null;
        java.lang.reflect.Type listType = new com.google.gson.reflect.TypeToken<java.util.List<String>>(){}.getType();
        return new Gson().fromJson(value, listType);
    }
}
