package com.example.bethere.webserver;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.util.Log;
import androidx.annotation.Nullable;

import java.io.IOException;

public class WebServerService extends Service {
    private MyWebServer server;
    private int port = 8080;

    @Override
    public void onCreate() {
        super.onCreate();
        try {
            server = new MyWebServer(port, this);
            server.start();
            Log.i("WebServer", "Сервер запущен на порту: " + port);
        } catch (IOException e) {
            Log.e("WebServer", "Ошибка запуска сервера: " + e.getMessage());
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (server != null) {
            server.stop();
            Log.i("WebServer", "Сервер остановлен");
        }
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
