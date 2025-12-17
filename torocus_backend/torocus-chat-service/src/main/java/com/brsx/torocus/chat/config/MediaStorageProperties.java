package com.brsx.torocus.chat.config;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class MediaStorageProperties {
    private String provider = "s3";
    private String bucket;
    private String region;
    private String endpoint;
    private String baseUrl;
    private long presignTtlSeconds = 600;
    private long maxSizeBytes = 20 * 1024 * 1024;
    private List<String> allowedContentTypes = new ArrayList<>(List.of("image/jpeg", "image/png", "image/gif", "video/mp4", "application/pdf"));
}
