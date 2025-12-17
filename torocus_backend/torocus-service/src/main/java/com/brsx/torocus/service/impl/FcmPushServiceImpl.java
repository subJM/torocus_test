package com.brsx.torocus.service.impl;

import com.brsx.torocus.service.IFcmPushService;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Service("fcmPushService")
public class FcmPushServiceImpl implements IFcmPushService {

    private static final Logger log = LoggerFactory.getLogger(FcmPushServiceImpl.class);

    @Value("${fcm.server.key:}")
    private String fcmServerKey;

    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");

    @Override
    public void sendToToken(String token, String title, String body, Map<String, String> data) {
        if (data == null) data = new HashMap<>();
        try {
            OkHttpClient client = new OkHttpClient();
            StringBuilder sb = new StringBuilder();
            sb.append("{");
            sb.append("\"to\":\"").append(token).append("\",");
            sb.append("\"notification\":{\"title\":\"").append(escape(title)).append("\",\"body\":\"").append(escape(body)).append("\"},");
            sb.append("\"data\":{");
            boolean first = true;
            for (Map.Entry<String, String> e : data.entrySet()) {
                if (!first) sb.append(",");
                sb.append("\"").append(escape(e.getKey())).append("\":\"").append(escape(e.getValue())).append("\"");
                first = false;
            }
            sb.append("}");
            sb.append("}");

            RequestBody bodyJson = RequestBody.create(JSON, sb.toString());
            Request request = new Request.Builder()
                    .url("https://fcm.googleapis.com/fcm/send")
                    .post(bodyJson)
                    .addHeader("Authorization", "key=" + fcmServerKey)
                    .addHeader("Content-Type", "application/json")
                    .build();
            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    log.error("FCM send failed: {}", response);
                }
            }
        } catch (IOException e) {
            log.error("FCM send exception", e);
        }
    }

    private String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}


