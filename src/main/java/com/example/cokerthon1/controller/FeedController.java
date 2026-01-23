package com.example.cokerthon1.controller;

import com.example.cokerthon1.dto.response.FeedResponse;
import com.example.cokerthon1.global.dto.DataResponse;
import com.example.cokerthon1.global.dto.ErrorResponse;
import com.example.cokerthon1.service.FeedService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/feeds")
@RequiredArgsConstructor
@Tag(name = "FeedController", description = "피드 관련 API")
public class FeedController {
    private final FeedService feedService;

    @Operation(summary = "피드 리스트 조회", description = "모든 사용자의 이미지를 최신순으로 조회합니다. 친구인 경우 blackImageUrl도 함께 반환됩니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "피드 조회 성공"),
            @ApiResponse(responseCode = "404", description = "멤버를 찾을 수 없음",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{memberId}")
    public ResponseEntity<DataResponse<List<FeedResponse>>> getFeeds(
            @Parameter(description = "조회 요청자 회원 ID") @PathVariable Long memberId) {
        List<FeedResponse> response = feedService.getFeeds(memberId);
        return ResponseEntity.ok(DataResponse.from(response));
    }
}
