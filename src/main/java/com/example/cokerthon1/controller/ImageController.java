package com.example.cokerthon1.controller;

import com.example.cokerthon1.dto.response.DailyImageResponse;
import com.example.cokerthon1.dto.response.ImageUploadResponse;
import com.example.cokerthon1.global.dto.DataResponse;
import com.example.cokerthon1.global.dto.ErrorResponse;
import com.example.cokerthon1.service.ImageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/images")
@RequiredArgsConstructor
@Tag(name = "ImageController", description = "이미지 관련 API")
public class ImageController {
    private final ImageService imageService;

    @Operation(summary = "이미지 업로드 테스트", description = "이미지를 업로드하고 URL를 반환받습니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "프로필 이미지 업로드 성공"),
            @ApiResponse(responseCode = "500", description = "이미지 업로드에 실패했습니다. (IMAGE-001)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping(value = "/me/profile-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DataResponse<String>> updateProfileImage(
            @RequestPart("file") MultipartFile file) {
        String imageUrl = imageService.updateProfileImage(file);
        return ResponseEntity.ok(DataResponse.from(imageUrl));
    }

    @Operation(summary = "흑백 이미지 업로드", description = "현재 타임슬롯에 흑/백 이미지를 업로드합니다. 타임슬롯 당 1회만 가능합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "이미지 업로드 성공"),
            @ApiResponse(responseCode = "404", description = "회원을 찾을 수 없습니다. (MEMBER-001)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "해당 타임슬롯에 이미 이미지가 존재합니다. (IMAGE-002)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "이미지 업로드에 실패했습니다. (IMAGE-001)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DataResponse<ImageUploadResponse>> uploadImages(
            @AuthenticationPrincipal Long memberId,
            @RequestPart("whiteImage") MultipartFile whiteImage,
            @RequestPart("blackImage") MultipartFile blackImage) {
        ImageUploadResponse response = imageService.uploadImages(memberId, whiteImage, blackImage);
        return ResponseEntity.ok(DataResponse.created(response));
    }

    @Operation(summary = "월별 이미지 촬영 날짜 조회", description = "해당 유저가 특정 년/월에 이미지를 촬영한 날짜 목록을 반환합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "조회 성공"),
            @ApiResponse(responseCode = "404", description = "회원을 찾을 수 없습니다. (MEMBER-001)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/month")
    public ResponseEntity<DataResponse<List<Integer>>> getImageDates(
            @AuthenticationPrincipal Long memberId,
            @RequestParam("year") int year,
            @RequestParam("month") int month) {
        List<Integer> dates = imageService.getImageDatesByMonth(memberId, year, month);
        return ResponseEntity.ok(DataResponse.from(dates));
    }

    @Operation(summary = "일별 이미지 조회", description = "특정 날짜의 AM/PM/NIGHT 타임슬롯별 이미지를 조회합니다. 해당 타임슬롯에 이미지가 없으면 null을 반환합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "조회 성공"),
            @ApiResponse(responseCode = "404", description = "회원을 찾을 수 없습니다. (MEMBER-001)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/daily")
    public ResponseEntity<DataResponse<DailyImageResponse>> getImagesByDate(
            @AuthenticationPrincipal Long memberId,
            @RequestParam("date") LocalDate date) {
        DailyImageResponse response = imageService.getImagesByDate(memberId, date);
        return ResponseEntity.ok(DataResponse.from(response));
    }
}
