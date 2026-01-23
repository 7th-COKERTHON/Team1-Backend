package com.example.cokerthon1.service;

import com.example.cokerthon1.domain.Image;
import com.example.cokerthon1.dto.response.FeedResponse;
import com.example.cokerthon1.global.exception.AppException;
import com.example.cokerthon1.repository.FriendRepository;
import com.example.cokerthon1.repository.ImageRepository;
import com.example.cokerthon1.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.example.cokerthon1.global.exception.CommonErrorCode.MEMBER_NOT_FOUND;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FeedService {
    private final ImageRepository imageRepository;
    private final FriendRepository friendRepository;
    private final MemberRepository memberRepository;

    public List<FeedResponse> getFeeds(Long memberId) {
        memberRepository.findById(memberId)
                .orElseThrow(() -> new AppException(MEMBER_NOT_FOUND));

        Set<Long> friendIds = new HashSet<>(friendRepository.findAcceptedFriendMemberIds(memberId));
        friendIds.add(memberId); // 본인 이미지도 blackImageUrl 볼 수 있도록

        List<Image> images = imageRepository.findAllWithMemberOrderByCreatedAtDesc();

        return images.stream()
                .map(image -> FeedResponse.from(image, friendIds.contains(image.getMember().getMemberId())))
                .toList();
    }
}
