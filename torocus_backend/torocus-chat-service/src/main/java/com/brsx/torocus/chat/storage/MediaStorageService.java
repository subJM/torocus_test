package com.brsx.torocus.chat.storage;

import reactor.core.publisher.Mono;

public interface MediaStorageService {

    Mono<String> generateUploadUrl(String objectKey, String contentType, long contentLength);

    Mono<String> generateDownloadUrl(String objectKey);
}
