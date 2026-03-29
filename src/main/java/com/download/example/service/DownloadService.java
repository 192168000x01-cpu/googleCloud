package com.download.example.service;

import com.download.example.model.DownloadToken;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class DownloadService {
    // Puedes usar un Map simple o Redis para persistencia
    private final Map<String, DownloadToken> tokenStorage = new ConcurrentHashMap<>();

    public String generateUniqueLink(String fileName) {
        return null;
    }

    public DownloadToken getToken(String token) {
        return tokenStorage.get(token);
    }

    public void removeToken(String token) {
    }
}

