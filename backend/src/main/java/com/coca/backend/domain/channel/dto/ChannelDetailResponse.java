
package com.coca.backend.domain.channel.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

/**
 * 채널 상세 조회 응답 DTO
 * 채널 기본정보와 해당 채널의
 * 카테고리 목록을 함께 반환한다.
 */
@Getter
@Setter
public class ChannelDetailResponse {

    // 채널 고유번호
    private Long channelNo;
    // 채널 이름
    private String channelName;
    // 채널 설명
    private String description;
    // 채널 썸네일 경로
    private String thumbnail;
    // 채널 생성 일시
    private LocalDateTime createdAt;
    // 해당 채널의 카테고리 목록
    private List<ChannelCategoryResponse> categories;

}
