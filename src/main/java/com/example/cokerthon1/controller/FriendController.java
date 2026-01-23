package com.example.cokerthon1.controller;

import com.example.cokerthon1.dto.request.FriendReqDto;
import com.example.cokerthon1.dto.response.FriendResDto;
import com.example.cokerthon1.global.dto.DataResponse;
import com.example.cokerthon1.global.dto.ErrorResponse;
import com.example.cokerthon1.service.FriendService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/friends")
@RequiredArgsConstructor
@Tag(name = "Friend", description = "친구 관련 API")
public class FriendController {

    private final FriendService friendService;

    @Operation(summary = "친구 요청", description = "다른 회원에게 친구 요청을 보냅니다. (나중에 JWT에서 memberId 파싱 예정)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "친구 요청 성공",
                    content = @Content(schema = @Schema(implementation = FriendResDto.CreateResDto.class))),
            @ApiResponse(responseCode = "404", description = "멤버를 찾을 수 없습니다.",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/{memberId}")
    public ResponseEntity<DataResponse<FriendResDto.CreateResDto>> createFriend(
            @Parameter(description = "요청자 회원 ID (나중에 JWT로 대체 예정)") @PathVariable Long memberId,
            @Valid @RequestBody FriendReqDto.CreateDto dto) {
        FriendResDto.CreateResDto response = friendService.createFriend(memberId, dto);
        return ResponseEntity.ok(DataResponse.from(response));
    }

    @Operation(summary = "친구 요청 수락/거절", description = "받은 친구 요청을 수락하거나 거절합니다. (나중에 JWT에서 memberId 파싱 예정)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "친구 요청 처리 성공",
                    content = @Content(schema = @Schema(implementation = FriendResDto.UpdateResDto.class))),
            @ApiResponse(responseCode = "400", description = "이미 처리된 친구 요청입니다.",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "친구 요청을 받은 사람만 수락/거절할 수 있습니다.",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "친구 요청을 찾을 수 없습니다.",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PatchMapping("/{friendId}/status/{memberId}")
    public ResponseEntity<DataResponse<FriendResDto.UpdateResDto>> updateFriendStatus(
            @Parameter(description = "친구 관계 ID") @PathVariable Long friendId,
            @Parameter(description = "요청 처리하는 사용자 ID (나중에 JWT로 대체 예정)") @PathVariable Long memberId,
            @Valid @RequestBody FriendReqDto.UpdateDto dto) {
        FriendResDto.UpdateResDto response = friendService.updateFriendStatus(friendId, memberId, dto);
        return ResponseEntity.ok(DataResponse.from(response));
    }

    @Operation(summary = "친구 목록 조회", description = "사용자의 친구 목록을 조회합니다. PENDING 상태가 먼저 정렬됩니다. (나중에 JWT에서 memberId 파싱 예정)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "친구 목록 조회 성공",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = FriendResDto.ListResDto.class))))
    })
    @GetMapping("/{memberId}")
    public ResponseEntity<DataResponse<List<FriendResDto.ListResDto>>> getFriendList(
            @Parameter(description = "조회하는 사용자 ID (나중에 JWT로 대체 예정)") @PathVariable Long memberId) {
        List<FriendResDto.ListResDto> response = friendService.getFriendList(memberId);
        return ResponseEntity.ok(DataResponse.from(response));
    }
}
