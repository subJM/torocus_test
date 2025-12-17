package com.brsx.torocus.service;

import java.util.Map;

public interface IFcmPushService {
    void sendToToken(String token, String title, String body, Map<String, String> data);
}


