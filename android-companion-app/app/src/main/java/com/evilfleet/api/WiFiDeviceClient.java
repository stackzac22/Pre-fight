package com.evilfleet.api;

import android.content.Context;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.evilfleet.models.Device;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * WiFi API client for communicating with Evil devices via REST API
 */
public class WiFiDeviceClient {
    
    private static final int TIMEOUT_SECONDS = 10;
    private EvilDeviceAPI apiService;
    private Device device;
    private Gson gson;
    
    public WiFiDeviceClient(Device device) {
        this.device = device;
        this.gson = new Gson();
        initializeRetrofit();
    }
    
    private void initializeRetrofit() {
        OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build();
        
        String baseUrl = "http://" + device.lastKnownIP + ":" + device.port;
        
        Retrofit retrofit = new Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build();
        
        apiService = retrofit.create(EvilDeviceAPI.class);
    }
    
    public void getStatus(WiFiCallback<JsonObject> callback) {
        apiService.getStatus().enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Status: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }
    
    public void getBattery(WiFiCallback<JsonObject> callback) {
        apiService.getBattery().enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Status: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }
    
    public void getSensors(WiFiCallback<JsonObject> callback) {
        apiService.getSensors().enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Status: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }
    
    public void executePayload(String name, String params, WiFiCallback<JsonObject> callback) {
        JsonObject payload = new JsonObject();
        payload.addProperty("name", name);
        payload.addProperty("params", params);
        
        apiService.executePayload(payload).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Status: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }
    
    public void executeCommand(String id, String type, String target, String params,
                              WiFiCallback<JsonObject> callback) {
        JsonObject command = new JsonObject();
        command.addProperty("id", id);
        command.addProperty("type", type);
        command.addProperty("target", target);
        command.addProperty("params", params);
        
        apiService.executeCommand(command).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Status: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }
    
    public interface WiFiCallback<T> {
        void onSuccess(T result);
        void onError(String error);
    }
}
