package com.example.project;

import android.content.Context;
import android.graphics.Color;
import android.net.wifi.ScanResult;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import java.util.List;

public class WifiAdapter extends ArrayAdapter<ScanResult> {

    private final Context context;

    public WifiAdapter(Context context, List<ScanResult> wifiList) {
        super(context, 0, wifiList);
        this.context = context;
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ScanResult wifi = getItem(position);

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.list_item, parent, false);
        }

        TextView txtSSID = convertView.findViewById(R.id.txtSSID);
        TextView txtSignal = convertView.findViewById(R.id.txtSignal);
        TextView txtDbm = convertView.findViewById(R.id.txtDbm);
        TextView txtSecurity = convertView.findViewById(R.id.txtSecurity);
        ImageView imgWifi = convertView.findViewById(R.id.imgWifi);

        // SSID
        txtSSID.setText(wifi.SSID);

        // dBm
        txtDbm.setText(wifi.level + " dBm");

        // Security
        String securityType = getSecurityType(wifi.capabilities);
        String securityText = context.getString(R.string.security_label) + ": " + securityType;
        txtSecurity.setText(securityText);

        switch (securityType) {
            case "WPA3":
            case "WPA2":
                txtSecurity.setTextColor(Color.parseColor("#4CAF50"));
                break;
            case "WPA":
            case "WEP":
                txtSecurity.setTextColor(Color.parseColor("#FFC107"));
                break;
            default:
                txtSecurity.setTextColor(Color.parseColor("#F44336"));
                break;
        }

        // Signal quality
        if (wifi.level >= -50) {
            txtSignal.setText(context.getString(R.string.signal_very_strong));
            txtSignal.setTextColor(Color.parseColor("#4CAF50"));
            imgWifi.setImageResource(R.drawable.ic_wifi_strong);
        } else if (wifi.level >= -70) {
            txtSignal.setText(context.getString(R.string.signal_good));
            txtSignal.setTextColor(Color.parseColor("#FFC107"));
            imgWifi.setImageResource(R.drawable.ic_wifi_medium);
        } else {
            txtSignal.setText(context.getString(R.string.signal_weak));
            txtSignal.setTextColor(Color.parseColor("#F44336"));
            imgWifi.setImageResource(R.drawable.ic_wifi_weak);
        }

        return convertView;
    }

    private String getSecurityType(String capabilities) {
        if (capabilities.contains("WPA3")) return "WPA3";
        else if (capabilities.contains("WPA2")) return "WPA2";
        else if (capabilities.contains("WPA")) return "WPA";
        else if (capabilities.contains("WEP")) return "WEP";
        else return context.getString(R.string.open_network);
    }
}
