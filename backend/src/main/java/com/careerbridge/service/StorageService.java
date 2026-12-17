package com.careerbridge.service;

import com.careerbridge.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.Map;

/** Talks to the Supabase Storage REST API using the service-role key (kept only on the backend, never in the browser). */
@Service
public class StorageService {
    private final RestClient client;
    private final String baseUrl;
    private final String bucket;
    private final boolean configured;

    public StorageService(@Value("${app.supabase.url}") String url,
                          @Value("${app.supabase.service-key}") String key,
                          @Value("${app.supabase.bucket}") String bucket) {
        this.baseUrl = url;
        this.bucket = bucket;
        this.configured = !url.isBlank() && !key.isBlank();
        this.client = RestClient.builder()
                .baseUrl(url + "/storage/v1")
                .defaultHeader("Authorization", "Bearer " + key)
                .defaultHeader("apikey", key)
                .build();
    }

    private void check() {
        if (!configured) throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "File storage is not configured");
    }

    public void upload(String path, MultipartFile file) {
        check();
        try {
            client.post().uri("/object/" + bucket + "/" + path)
                    .header("x-upsert", "true")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(file.getBytes())
                    .retrieve().toBodilessEntity();
        } catch (IOException e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Could not read file");
        }
    }

    /** Private bucket -> hand out a short-lived signed URL (1 hour). */
    @SuppressWarnings("unchecked")
    public String signedUrl(String path) {
        check();
        Map<String, Object> res = client.post().uri("/object/sign/" + bucket + "/" + path)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("expiresIn", 3600))
                .retrieve().body(Map.class);
        String signed = (String) res.get("signedURL");
        return baseUrl + (signed.startsWith("/storage") ? "" : "/storage/v1") + signed;
    }
}
