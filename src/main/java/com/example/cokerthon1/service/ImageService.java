package com.example.cokerthon1.service;

import com.example.cokerthon1.global.exception.AppException;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

import static com.example.cokerthon1.global.exception.CommonErrorCode.IMAGE_UPLOAD_FAILED;

@Service
@RequiredArgsConstructor
@Transactional
public class ImageService {
    private final Storage storage;

    @Value("${spring.cloud.gcp.storage.bucket}")
    private String bucketName;

    public String updateProfileImage(MultipartFile input) {

        String fileName = "profiles/" + UUID.randomUUID().toString();
        String ext = input.getContentType();
        BlobInfo blobInfo = BlobInfo.newBuilder(bucketName, fileName)
                .setContentType(ext)
                .build();
        try {
            storage.create(blobInfo, input.getInputStream());
            String imageUrl = "https://storage.googleapis.com/" + bucketName + "/" + fileName;
            return imageUrl;
        } catch (IOException e) {
            throw new AppException(IMAGE_UPLOAD_FAILED);
        }
    }
}
