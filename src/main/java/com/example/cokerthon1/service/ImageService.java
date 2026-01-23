package com.example.cokerthon1.service;

import com.example.cokerthon1.domain.Image;
import com.example.cokerthon1.domain.Member;
import com.example.cokerthon1.domain.TimeSlot;
import com.example.cokerthon1.dto.response.DailyImageResponse;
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
import java.time.YearMonth;
import java.util.List;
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
        LocalTime currentTime = now.toLocalTime();
        TimeSlot currentTimeSlot = TimeSlot.from(currentTime);

        // 오전 6시 이전이면 전날 날짜로 저장
        LocalDate effectiveDate = currentTime.isBefore(LocalTime.of(6, 0))
                ? now.toLocalDate().minusDays(1)
                : now.toLocalDate();

        if (imageRepository.existsByMemberAndTimeSlotAndCreatedAt(member, currentTimeSlot, effectiveDate)) {
            throw new AppException(DUPLICATE_TIME_SLOT);
        }

        String whiteImageUrl = uploadToGcs("images/white/", whiteImage);
        String blackImageUrl = uploadToGcs("images/black/", blackImage);

        Image image = Image.builder()
                .member(member)
                .whiteImageUrl(whiteImageUrl)
                .blackImageUrl(blackImageUrl)
                .createdAt(effectiveDate)
                .timeSlot(currentTimeSlot)
                .build();

        imageRepository.save(image);

        return ImageUploadResponse.from(image);
    }

    public List<Integer> getImageDatesByMonth(Long memberId, int year, int month) {
        memberRepository.findById(memberId)
                .orElseThrow(() -> new AppException(MEMBER_NOT_FOUND));

        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate start = yearMonth.atDay(1);
        LocalDate end = yearMonth.atEndOfMonth();

        return imageRepository.findDistinctCreatedAtByMemberIdAndCreatedAtBetween(memberId, start, end)
                .stream()
                .map(LocalDate::getDayOfMonth)
                .toList();
    }

    public DailyImageResponse getImagesByDate(Long memberId, LocalDate date) {
        memberRepository.findById(memberId)
                .orElseThrow(() -> new AppException(MEMBER_NOT_FOUND));

        DailyImageResponse.TimeSlotImage am = imageRepository
                .findByMember_MemberIdAndCreatedAtAndTimeSlot(memberId, date, TimeSlot.AM)
                .map(img -> DailyImageResponse.TimeSlotImage.builder()
                        .whiteImageUrl(img.getWhiteImageUrl())
                        .blackImageUrl(img.getBlackImageUrl())
                        .build())
                .orElse(null);

        DailyImageResponse.TimeSlotImage pm = imageRepository
                .findByMember_MemberIdAndCreatedAtAndTimeSlot(memberId, date, TimeSlot.PM)
                .map(img -> DailyImageResponse.TimeSlotImage.builder()
                        .whiteImageUrl(img.getWhiteImageUrl())
                        .blackImageUrl(img.getBlackImageUrl())
                        .build())
                .orElse(null);

        DailyImageResponse.TimeSlotImage night = imageRepository
                .findByMember_MemberIdAndCreatedAtAndTimeSlot(memberId, date, TimeSlot.NIGHT)
                .map(img -> DailyImageResponse.TimeSlotImage.builder()
                        .whiteImageUrl(img.getWhiteImageUrl())
                        .blackImageUrl(img.getBlackImageUrl())
                        .build())
                .orElse(null);

        return DailyImageResponse.builder()
                .am(am)
                .pm(pm)
                .night(night)
                .build();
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

}
