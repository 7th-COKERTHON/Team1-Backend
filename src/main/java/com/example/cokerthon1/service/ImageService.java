package com.example.cokerthon1.service;

import com.example.cokerthon1.domain.Image;
import com.example.cokerthon1.domain.Member;
import com.example.cokerthon1.domain.TimeSlot;
import com.example.cokerthon1.dto.response.ImageUploadResponse;
import com.example.cokerthon1.global.exception.AppException;
import com.example.cokerthon1.repository.ImageRepository;
import com.example.cokerthon1.repository.MemberRepository;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

import static com.example.cokerthon1.global.exception.CommonErrorCode.*;

@Service
@RequiredArgsConstructor
@Transactional
public class ImageService {
    private final Storage storage;
    private final MemberRepository memberRepository;
    private final ImageRepository imageRepository;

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
            return "https://storage.googleapis.com/" + bucketName + "/" + fileName;
        } catch (IOException e) {
            throw new AppException(IMAGE_UPLOAD_FAILED);
        }
    }

    public ImageUploadResponse uploadImages(Long memberId, MultipartFile whiteImage, MultipartFile blackImage) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new AppException(MEMBER_NOT_FOUND));

        LocalDateTime now = LocalDateTime.now();
        TimeSlot currentTimeSlot = TimeSlot.from(now.toLocalTime());

        LocalDateTime dayStart = getTimeSlotStart(now, currentTimeSlot);
        LocalDateTime dayEnd = getTimeSlotEnd(now, currentTimeSlot);

        if (imageRepository.existsByMemberAndTimeSlotAndCreatedAtBetween(member, currentTimeSlot, dayStart, dayEnd)) {
            throw new AppException(DUPLICATE_TIME_SLOT);
        }

        String whiteImageUrl = uploadToGcs("images/white/", whiteImage);
        String blackImageUrl = uploadToGcs("images/black/", blackImage);

        Image image = Image.builder()
                .member(member)
                .whiteImageUrl(whiteImageUrl)
                .blackImageUrl(blackImageUrl)
                .createdAt(now)
                .timeSlot(currentTimeSlot)
                .build();

        imageRepository.save(image);

        return ImageUploadResponse.from(image);
    }

    private String uploadToGcs(String prefix, MultipartFile file) {
        String fileName = prefix + UUID.randomUUID().toString();
        String contentType = file.getContentType();
        BlobInfo blobInfo = BlobInfo.newBuilder(bucketName, fileName)
                .setContentType(contentType)
                .build();
        try {
            storage.create(blobInfo, file.getInputStream());
            return "https://storage.googleapis.com/" + bucketName + "/" + fileName;
        } catch (IOException e) {
            throw new AppException(IMAGE_UPLOAD_FAILED);
        }
    }

    private LocalDateTime getTimeSlotStart(LocalDateTime now, TimeSlot timeSlot) {
        LocalDate today = now.toLocalDate();
        if (timeSlot == TimeSlot.NIGHT) {
            LocalTime time = now.toLocalTime();
            if (time.isBefore(LocalTime.of(6, 0))) {
                // 자정~05:59 -> 전날 18:00부터
                return today.minusDays(1).atTime(18, 0);
            } else {
                // 18:00~23:59 -> 오늘 18:00부터
                return today.atTime(18, 0);
            }
        }
        if (timeSlot == TimeSlot.AM) {
            return today.atTime(6, 0);
        }
        return today.atTime(12, 0);
    }

    private LocalDateTime getTimeSlotEnd(LocalDateTime now, TimeSlot timeSlot) {
        LocalDate today = now.toLocalDate();
        if (timeSlot == TimeSlot.NIGHT) {
            LocalTime time = now.toLocalTime();
            if (time.isBefore(LocalTime.of(6, 0))) {
                // 자정~05:59 -> 오늘 05:59:59까지
                return today.atTime(5, 59, 59);
            } else {
                // 18:00~23:59 -> 다음날 05:59:59까지
                return today.plusDays(1).atTime(5, 59, 59);
            }
        }
        if (timeSlot == TimeSlot.AM) {
            return today.atTime(11, 59, 59);
        }
        return today.atTime(17, 59, 59);
    }
}
