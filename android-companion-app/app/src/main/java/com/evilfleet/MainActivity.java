package com.evilfleet;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.evilfleet.api.WiFiDeviceDiscovery;
import com.evilfleet.db.EvilFleetDatabase;
import com.evilfleet.models.Device;
import com.evilfleet.ui.DeviceListAdapter;

import java.util.ArrayList;
import java.util.List;

/**
 * Main activity showing fleet of Evil devices
 */
public class MainActivity extends AppCompatActivity {
    
    private static final int PERMISSION_REQUEST_CODE = 1001;
    
    private RecyclerView deviceRecyclerView;
    private DeviceListAdapter deviceAdapter;
    private List<Device> devices;
    
    private EvilFleetDatabase database;
    private WiFiDeviceDiscovery deviceDiscovery;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        database = EvilFleetDatabase.getInstance(this);
        
        initializeUI();
        requestPermissions();
        startDeviceDiscovery();
    }
    
    private void initializeUI() {
        deviceRecyclerView = findViewById(R.id.deviceRecyclerView);
        devices = new ArrayList<>();
        
        deviceAdapter = new DeviceListAdapter(devices, device -> {
            // Open device detail activity
            // Intent intent = new Intent(MainActivity.this, DeviceDetailActivity.class);
            // intent.putExtra("device_id", device.deviceId);
            // startActivity(intent);
        });
        
        deviceRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        deviceRecyclerView.setAdapter(deviceAdapter);
    }
    
    private void requestPermissions() {
        List<String> permissionsNeeded = new ArrayList<>();
        
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_WIFI_STATE)
                != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.ACCESS_WIFI_STATE);
        }
        
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CHANGE_WIFI_STATE)
                != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.CHANGE_WIFI_STATE);
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_SCAN)
                    != PackageManager.PERMISSION_GRANTED) {
                permissionsNeeded.add(Manifest.permission.BLUETOOTH_SCAN);
            }
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT)
                    != PackageManager.PERMISSION_GRANTED) {
                permissionsNeeded.add(Manifest.permission.BLUETOOTH_CONNECT);
            }
        }
        
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.ACCESS_FINE_LOCATION);
        }
        
        if (!permissionsNeeded.isEmpty()) {
            ActivityCompat.requestPermissions(
                this,
                permissionsNeeded.toArray(new String[0]),
                PERMISSION_REQUEST_CODE
            );
        }
    }
    
    private void startDeviceDiscovery() {
        deviceDiscovery = new WiFiDeviceDiscovery(this);
        
        deviceDiscovery.startNetworkScan(new WiFiDeviceDiscovery.DiscoveryListener() {
            @Override
            public void onDiscoveryStarted() {
                Toast.makeText(MainActivity.this, "Scanning for devices...", Toast.LENGTH_SHORT).show();
            }
            
            @Override
            public void onDeviceDiscovered(Device device) {
                runOnUiThread(() -> {
                    // Check if device already in list
                    boolean exists = devices.stream()
                        .anyMatch(d -> d.deviceId.equals(device.deviceId));
                    
                    if (!exists) {
                        devices.add(device);
                        deviceAdapter.notifyDataSetChanged();
                        
                        // Save to database
                        new Thread(() -> {
                            database.deviceDao().insert(device);
                        }).start();
                    }
                });
            }
            
            @Override
            public void onDeviceLost(String deviceId) {
                runOnUiThread(() -> {
                    devices.removeIf(d -> d.deviceId.equals(deviceId));
                    deviceAdapter.notifyDataSetChanged();
                });
            }
            
            @Override
            public void onDiscoveryComplete() {
                Toast.makeText(MainActivity.this, "Scan complete", Toast.LENGTH_SHORT).show();
            }
            
            @Override
            public void onDiscoveryError(String error) {
                runOnUiThread(() -> {
                    Toast.makeText(MainActivity.this, "Error: " + error, Toast.LENGTH_SHORT).show();
                });
            }
        });
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (deviceDiscovery != null) {
            deviceDiscovery.stopDiscovery();
        }
    }
}
