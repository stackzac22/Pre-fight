package com.evilfleet.api;

import com.google.gson.JsonObject;
import com.evilfleet.models.Device;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

/**
 * Retrofit API interface for Evil device REST endpoints
 */
public interface EvilDeviceAPI {
    
    @GET("/api/status")
    Call<JsonObject> getStatus();
    
    @GET("/api/battery")
    Call<JsonObject> getBattery();
    
    @GET("/api/sensors")
    Call<JsonObject> getSensors();
    
    @POST("/api/payload")
    Call<JsonObject> executePayload(@Body JsonObject payload);
    
    @POST("/api/command")
    Call<JsonObject> executeCommand(@Body JsonObject command);
    
    @GET("/api/logs")
    Call<JsonObject> getLogs();
}
