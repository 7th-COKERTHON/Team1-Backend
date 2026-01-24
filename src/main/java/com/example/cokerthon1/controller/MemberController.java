package com.example.cokerthon1.controller;

import com.example.cokerthon1.dto.request.SignupRequest;
import com.example.cokerthon1.dto.response.MemberSearchResponse;
import com.example.cokerthon1.global.dto.DataResponse;
import com.example.cokerthon1.global.dto.ErrorResponse;
import com.example.cokerthon1.service.MemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
@Tag(name = "Member", description = "회원 관련 API")
public class MemberController {

    private final MemberService memberService;

    @Operation(summary = "회원가입", description = "Google 로그인 후 닉네임을 설정하여 회원가입을 완료합니다. Authorization 헤더에 임시 토큰을 포함해야 합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "회원가입 성공, 액세스 토큰 반환"),
            @ApiResponse(responseCode = "400", description = "올바른 토큰 타입이 아닙니다. (AUTH-003)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "유효하지 않은 토큰입니다. (AUTH-002)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "이미 가입된 이메일입니다. (MEMBER-002)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/signup")
    public ResponseEntity<DataResponse<String>> signup(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody SignupRequest request) {

        String token = authHeader.replace("Bearer ", "");
        String accessToken = memberService.signup(token, request);

        return ResponseEntity.ok(DataResponse.from(accessToken));
    }

    @Operation(summary = "친구 검색", description = "닉네임으로 회원을 검색하며, 나와의 친구 상태를 함께 반환합니다." +
            "\"REQUESTED\", \"PENDING_APPROVAL\", \"NONE\", \"ACCEPTED\"")
    @GetMapping("/search")
    public ResponseEntity<DataResponse<List<MemberSearchResponse>>> searchMembers(
            @RequestParam String nickname,
            @AuthenticationPrincipal Long memberId) {
        List<MemberSearchResponse> responses = memberService.searchMembers(nickname, memberId);
        return ResponseEntity.ok(DataResponse.from(responses));
    }
}
