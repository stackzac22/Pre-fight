package com.evilfleet.ui;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.evilfleet.R;
import com.evilfleet.models.Device;

import java.util.List;

public class DeviceListAdapter extends RecyclerView.Adapter<DeviceListAdapter.DeviceViewHolder> {
    
    private List<Device> devices;
    private OnDeviceClickListener clickListener;
    
    public DeviceListAdapter(List<Device> devices, OnDeviceClickListener clickListener) {
        this.devices = devices;
        this.clickListener = clickListener;
    }
    
    @NonNull
    @Override
    public DeviceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        CardView cardView = new CardView(parent.getContext());
        cardView.setLayoutParams(new ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        return new DeviceViewHolder(cardView);
    }
    
    @Override
    public void onBindViewHolder(@NonNull DeviceViewHolder holder, int position) {
        Device device = devices.get(position);
        holder.bind(device, clickListener);
    }
    
    @Override
    public int getItemCount() {
        return devices.size();
    }
    
    static class DeviceViewHolder extends RecyclerView.ViewHolder {
        
        private CardView cardView;
        
        DeviceViewHolder(CardView cardView) {
            super(cardView);
            this.cardView = cardView;
        }
        
        void bind(Device device, OnDeviceClickListener listener) {
            // This is a simplified version - in production use proper layout inflation
            cardView.setOnClickListener(v -> listener.onDeviceClick(device));
        }
    }
    
    public interface OnDeviceClickListener {
        void onDeviceClick(Device device);
    }
}
