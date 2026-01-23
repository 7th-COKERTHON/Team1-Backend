package com.example.cokerthon1.global.config;

import com.google.cloud.storage.Storage;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.storage.StorageOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;

import java.io.IOException;

@Configuration
public class GoogleCloudStorageConfig {

    @Value("${gcs.credentials.path:classpath:cokerthon_gcs.json}")
    private String credentialsPath;

    @Bean
    public Storage storage() throws IOException {
        Resource resource;
        if (credentialsPath.startsWith("classpath:")) {
            resource = new ClassPathResource(credentialsPath.substring("classpath:".length()));
        } else {
            resource = new FileSystemResource(credentialsPath);
        }

        GoogleCredentials credentials = GoogleCredentials.fromStream(resource.getInputStream());
        String projectId = "cokerthon";
        return StorageOptions.newBuilder()
                .setProjectId(projectId)
                .setCredentials(credentials)
                .build()
                .getService();
    }
}
