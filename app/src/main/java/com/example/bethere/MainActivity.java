package com.example.bethere;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.content.Intent;
import android.net.wifi.WifiManager;
import android.text.format.Formatter;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;


public class MainActivity extends AppCompatActivity {
    private TextView statusTextView;
    private TextView ipAddressTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        statusTextView = findViewById(R.id.status_text);
        ipAddressTextView = findViewById(R.id.ip_address_text);

        // Получаем IP-адрес устройства в локальной сети
        WifiManager wm = (WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE);
        String ipAddress = Formatter.formatIpAddress(wm.getConnectionInfo().getIpAddress());

        ipAddressTextView.setText("IP-адрес: " + ipAddress);
        statusTextView.setText("Статус: Сервер не запущен");

        // Запуск сервера
        findViewById(R.id.start_button).setOnClickListener(v -> startServer());

        // Остановка сервера
        findViewById(R.id.stop_button).setOnClickListener(v -> stopServer());
    }
    private void startServer() {
        try {
            Intent serviceIntent = new Intent(this, WebServerService.class);
            startService(serviceIntent);
            statusTextView.setText("Статус: Сервер запущен");
            Toast.makeText(this, "Сервер запущен", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            statusTextView.setText("Ошибка запуска: " + e.getMessage());
        }
    }

    private void stopServer() {
        try {
            Intent serviceIntent = new Intent(this, WebServerService.class);
            stopService(serviceIntent);
            statusTextView.setText("Статус: Сервер остановлен");
            Toast.makeText(this, "Сервер остановлен", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            statusTextView.setText("Ошибка остановки: " + e.getMessage());
        }
    }
}