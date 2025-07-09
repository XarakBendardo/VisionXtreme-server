package com.example.visionextreme.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.embedded.tomcat.TomcatConnectorCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MultipartConfig {
    @Value("${app.multipart.max-file-count}")
    private int maxMultipartFileCount;
    @Bean
    TomcatConnectorCustomizer connectorCustomizer() {
        return (connector) -> {
            connector.setMaxPartCount(this.maxMultipartFileCount);
            connector.setMaxPartHeaderSize(1024); // default
        };
    }
}
