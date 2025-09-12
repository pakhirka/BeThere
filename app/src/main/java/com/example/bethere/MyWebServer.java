package com.example.bethere;

import android.content.Context;
import android.content.res.AssetManager;
import android.util.Log;

import androidx.core.content.ContextCompat;
import fi.iki.elonen.NanoHTTPD;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class MyWebServer extends NanoHTTPD {
    private Context context;

    public MyWebServer(int port) {
        super(port);
    }
    public MyWebServer(int port, Context context) {
        super(port);
        this.context = context;
    }

    @Override
    public Response serve(IHTTPSession session) {
        String uri = session.getUri();
        Map<String, String> params = session.getParms();

        // Логируем запрос
        Log.i("WebServer", "Запрос: " + uri + ", Параметры: " + params.toString());

        // Обработка разных маршрутов
        if (uri.equals("/") || uri.equals("/index.html")) {
            return createHtmlResponse("<html><body>" +
                    "<h1>Android Web Server</h1>" +
                    "<p>Сервер запущен на Android устройстве</p>" +
                    "<p>Время: " + System.currentTimeMillis() + "</p>" +
                    "<p>Доступные методы:</p>" +
                    "<ul>" +
                    "<li><a href='/info'>Информация об устройстве</a></li>" +
                    "<li><a href='/data?param=test'>Тестовый метод с параметром</a></li>" +
                    "</ul>" +
                    "</body></html>");
        } else if (uri.equals("/info")) {
            return createHtmlResponse("<html><body>" +
                    "<h1>Информация об устройстве</h1>" +
                    "<p>Модель: " + android.os.Build.MODEL + "</p>" +
                    "<p>Версия Android: " + android.os.Build.VERSION.RELEASE + "</p>" +
                    "<p><a href='/'>Назад</a></p>" +
                    "</body></html>");
        } else if (uri.equals("/data")) {
            String paramValue = params.get("param");
            return createHtmlResponse("<html><body>" +
                    "<h1>Данные</h1>" +
                    "<p>Полученный параметр: " + paramValue + "</p>" +
                    "<p><a href='/'>Назад</a></p>" +
                    "</body></html>");
        } else if (uri.equals("/api/data")) {
            // Пример JSON API
            String jsonResponse = "{\"status\":\"success\",\"message\":\"Данные получены\",\"timestamp\":" +
                    System.currentTimeMillis() + "}";
            return newFixedLengthResponse(Response.Status.OK, "application/json", jsonResponse);
        } else {
            // Попытка обслужить статический файл из папки assets
            try {
                if (context != null) {
                    AssetManager assetManager = context.getAssets();
                    InputStream inputStream = assetManager.open(uri.substring(1));
                    String mimeType = getMimeType(uri);
                    return newChunkedResponse(Response.Status.OK, mimeType, inputStream);
                }
            } catch (IOException e) {
                // Файл не найден
            }
            return createHtmlResponse("<html><body><h1>404 - Страница не найдена</h1></body></html>");
        }
    }

    private Response createHtmlResponse(String html) {
        return newFixedLengthResponse(Response.Status.OK, "text/html", html);
    }

    private String getMimeType(String url) {
        if (url.endsWith(".css")) {
            return "text/css";
        } else if (url.endsWith(".js")) {
            return "application/javascript";
        } else if (url.endsWith(".png")) {
            return "image/png";
        } else if (url.endsWith(".jpg") || url.endsWith(".jpeg")) {
            return "image/jpeg";
        }
        return "text/html";
    }
}
