package com.evilfleet.api;

import android.content.Context;
import android.net.wifi.WifiManager;
import android.net.nsd.NsdManager;
import android.net.nsd.NsdServiceInfo;

import com.evilfleet.models.Device;

import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

/**
 * WiFi device discovery - scans local network for Evil devices
 */
public class WiFiDeviceDiscovery {
    
    private Context context;
    private WifiManager wifiManager;
    private NsdManager nsdManager;
    private DiscoveryListener discoveryListener;
    private boolean isDiscovering = false;
    
    private static final String SERVICE_TYPE = "_evil-fleet._tcp";
    private static final int DEFAULT_PORT = 80;
    private static final int SCAN_TIMEOUT = 2000;  // 2 seconds per IP
    
    public WiFiDeviceDiscovery(Context context) {
        this.context = context;
        this.wifiManager = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
        this.nsdManager = (NsdManager) context.getSystemService(Context.NSD_SERVICE);
    }
    
    /**
     * Start discovery using NSD (Bonjour/mDNS)
     */
    public void startNSDDiscovery(DiscoveryListener listener) {
        this.discoveryListener = listener;
        this.isDiscovering = true;
        
        NsdManager.DiscoveryListener discoveryListener = new NsdManager.DiscoveryListener() {
            @Override
            public void onStartDiscoveryFailed(String serviceType, int errorCode) {
                WiFiDeviceDiscovery.this.discoveryListener.onDiscoveryError("NSD discovery failed: " + errorCode);
                isDiscovering = false;
            }
            
            @Override
            public void onStopDiscoveryFailed(String serviceType, int errorCode) {}
            
            @Override
            public void onDiscoveryStarted(String serviceType) {
                WiFiDeviceDiscovery.this.discoveryListener.onDiscoveryStarted();
            }
            
            @Override
            public void onDiscoveryStopped(String serviceType) {
                isDiscovering = false;
            }
            
            @Override
            public void onServiceFound(NsdServiceInfo serviceInfo) {
                if (serviceInfo.getServiceName().toLowerCase().contains("evil")) {
                    resolveService(serviceInfo);
                }
            }
            
            @Override
            public void onServiceLost(NsdServiceInfo serviceInfo) {
                WiFiDeviceDiscovery.this.discoveryListener.onDeviceLost(serviceInfo.getServiceName());
            }
        };
        
        nsdManager.discoverServices(SERVICE_TYPE, NsdManager.PROTOCOL_DNS_SD, discoveryListener);
    }
    
    private void resolveService(NsdServiceInfo serviceInfo) {
        NsdManager.ResolveListener resolveListener = new NsdManager.ResolveListener() {
            @Override
            public void onResolveFailed(NsdServiceInfo serviceInfo, int errorCode) {
                discoveryListener.onDiscoveryError("Resolve failed: " + errorCode);
            }
            
            @Override
            public void onServiceResolved(NsdServiceInfo serviceInfo) {
                Device device = new Device();
                device.deviceId = serviceInfo.getServiceName();
                device.friendlyName = serviceInfo.getServiceName();
                device.lastKnownIP = serviceInfo.getHost().getHostAddress();
                device.port = serviceInfo.getPort();
                device.connectionType = 0;  // WiFi
                device.lastSeenTimestamp = System.currentTimeMillis();
                device.isOnline = true;
                
                discoveryListener.onDeviceDiscovered(device);
            }
        };
        
        nsdManager.resolveService(serviceInfo, resolveListener);
    }
    
    /**
     * Scan network range for Evil devices (fallback if NSD doesn't work)
     */
    public void startNetworkScan(DiscoveryListener listener) {
        this.discoveryListener = listener;
        this.isDiscovering = true;
        discoveryListener.onDiscoveryStarted();
        
        new Thread(() -> {
            try {
                String wifiIp = getWifiIpAddress();
                if (wifiIp == null) {
                    discoveryListener.onDiscoveryError("Not connected to WiFi");
                    return;
                }
                
                String[] parts = wifiIp.split("\\.");
                String subnet = parts[0] + "." + parts[1] + "." + parts[2];
                
                for (int i = 1; i < 255; i++) {
                    if (!isDiscovering) break;
                    
                    String ip = subnet + "." + i;
                    if (isDeviceReachable(ip)) {
                        probeDevice(ip);
                    }
                }
                
                discoveryListener.onDiscoveryComplete();
            } catch (Exception e) {
                discoveryListener.onDiscoveryError(e.getMessage());
            }
        }).start();
    }
    
    private String getWifiIpAddress() {
        try {
            int ipAddress = wifiManager.getConnectionInfo().getIpAddress();
            if (ipAddress == 0) return null;
            
            return (ipAddress & 0xff) + "." +
                   ((ipAddress >> 8) & 0xff) + "." +
                   ((ipAddress >> 16) & 0xff) + "." +
                   ((ipAddress >> 24) & 0xff);
        } catch (Exception e) {
            return null;
        }
    }
    
    private boolean isDeviceReachable(String ip) {
        try {
            Socket socket = new Socket();
            socket.connect(new java.net.InetSocketAddress(ip, DEFAULT_PORT), SCAN_TIMEOUT);
            socket.close();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    private void probeDevice(String ip) {
        new Thread(() -> {
            try {
                WiFiDeviceClient client = new WiFiDeviceClient(createTempDevice(ip));
                client.getStatus(new WiFiDeviceClient.WiFiCallback<com.google.gson.JsonObject>() {
                    @Override
                    public void onSuccess(com.google.gson.JsonObject result) {
                        Device device = createTempDevice(ip);
                        device.deviceId = result.get("device_id").getAsString();
                        device.deviceType = result.get("device_type").getAsString();
                        device.firmwareVersion = result.get("firmware_version").getAsString();
                        device.batteryPercent = result.get("battery_percent").getAsInt();
                        device.lastSeenTimestamp = System.currentTimeMillis();
                        device.isOnline = true;
                        
                        discoveryListener.onDeviceDiscovered(device);
                    }
                    
                    @Override
                    public void onError(String error) {
                        // Device not responding or not an Evil device
                    }
                });
            } catch (Exception e) {
                // Silently ignore
            }
        }).start();
    }
    
    private Device createTempDevice(String ip) {
        Device device = new Device();
        device.lastKnownIP = ip;
        device.port = DEFAULT_PORT;
        device.connectionType = 0;
        return device;
    }
    
    public void stopDiscovery() {
        isDiscovering = false;
    }
    
    public interface DiscoveryListener {
        void onDiscoveryStarted();
        void onDeviceDiscovered(Device device);
        void onDeviceLost(String deviceId);
        void onDiscoveryComplete();
        void onDiscoveryError(String error);
    }
}
