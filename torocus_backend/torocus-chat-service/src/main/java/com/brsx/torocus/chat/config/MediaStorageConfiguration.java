package com.brsx.torocus.chat.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.core.env.Environment;

@Configuration
public class MediaStorageConfiguration {

    @Bean
    @Primary
    public MediaStorageProperties mediaStorageProperties(Environment environment) {
        MediaStorageProperties properties = new MediaStorageProperties();
        Binder.get(environment).bind("chat.media.storage", Bindable.ofInstance(properties));
        return properties;
    }
}

