package com.example.cokerthon1.global.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;

import java.io.IOException;
import java.io.InputStream;

@Configuration
public class GoogleCloudStorageConfig {

    // .env.prod나 application.yml에서 값을 가져옵니다.
    // 환경변수가 없으면(로컬 등) 기본값으로 classpath 안의 파일을 찾습니다.
    @Value("${GCS_CREDENTIALS_PATH:classpath:cokerthon_gcs.json}")
    private String gcsPath;

    private final ResourceLoader resourceLoader;

    // 생성자 주입을 통해 ResourceLoader를 가져옵니다.
    public GoogleCloudStorageConfig(ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }

    @Bean
    public Storage storage() throws IOException {
        // resourceLoader는 "file:" 접두사가 있으면 외부 파일을,
        // "classpath:" 접두사가 있으면 리소스 폴더 내부를 뒤집니다.
        Resource resource = resourceLoader.getResource(gcsPath);

        try (InputStream is = resource.getInputStream()) {
            GoogleCredentials credentials = GoogleCredentials.fromStream(is);
            String projectId = "cokerthon";

            return StorageOptions.newBuilder()
                    .setProjectId(projectId)
                    .setCredentials(credentials)
                    .build()
                    .getService();
        }
    }
}