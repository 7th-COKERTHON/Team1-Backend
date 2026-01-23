package com.example.cokerthon1.global.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum CommonErrorCode implements ErrorCode {
    BAD_REQUEST(HttpStatus.BAD_REQUEST, "잘못된 요청입니다.", "COMMON-001"),
    INVALID_PARAMETER(HttpStatus.BAD_REQUEST, "요청 파라미터가 잘못되었습니다.", "COMMON-002"),
    NOT_FOUND(HttpStatus.NOT_FOUND, "찾을 수 없습니다.", "COMMON-003"),
    RESOURCE_CONFLICT(HttpStatus.CONFLICT, "이미 존재하는 리소스입니다.", "COMMON-004"),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 내부에서 에러가 발생하였습니다.", "COMMON-005"),
    INVALID_INPUT_VALUE(HttpStatus.BAD_REQUEST, "잘못된 입력입니다.", "COMMON-006"),
    IMAGE_UPLOAD_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "이미지 업로드에 실패했습니다.", "IMAGE-001"),
    DUPLICATE_TIME_SLOT(HttpStatus.CONFLICT, "해당 타임슬롯에 이미 이미지가 존재합니다.", "IMAGE-002"),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "인증에 실패하였습니다.", "AUTH-001"),
    MEMBER_NOT_FOUND(HttpStatus.NOT_FOUND, "멤버를 찾을 수 없습니다.", "MEMBER-001"),

    ALREADY_FRIEND(HttpStatus.CONFLICT, "이미 친구 요청이 존재합니다.", "FRIEND-001"),
    SELF_FRIEND_REQUEST(HttpStatus.BAD_REQUEST, "자기 자신에게 친구 요청을 보낼 수 없습니다.", "FRIEND-002"),
    FRIEND_NOT_FOUND(HttpStatus.NOT_FOUND, "친구 요청을 찾을 수 없습니다.", "FRIEND-003"),
    NOT_FRIEND_REQUEST_RECEIVER(HttpStatus.FORBIDDEN, "친구 요청을 받은 사람만 수락/거절할 수 있습니다.", "FRIEND-004"),
    ALREADY_PROCESSED_REQUEST(HttpStatus.BAD_REQUEST, "이미 처리된 친구 요청입니다.", "FRIEND-005"),
    INVALID_FRIEND_STATUS(HttpStatus.BAD_REQUEST, "ACCEPTED 또는 REJECTED만 가능합니다.", "FRIEND-006"),

    INVALID_TOKEN(HttpStatus.UNAUTHORIZED, "유효하지 않은 토큰입니다.", "AUTH-002"),
    INVALID_TOKEN_TYPE(HttpStatus.BAD_REQUEST, "올바른 토큰 타입이 아닙니다.", "AUTH-003"),
    EMAIL_ALREADY_EXISTS(HttpStatus.CONFLICT, "이미 가입된 이메일입니다.", "MEMBER-002"),

    ;


    private final HttpStatus httpStatus;
    private final String message;
    private final String code;
}
