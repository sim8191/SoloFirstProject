package com.coca.backend.domain.channel.dto;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

/**
 * 채널 목록 조회 응답 DTO
 * 채널 목록 화면에 표시할 정보를 담는 객체
 */
@Getter
@Setter
public class ChannelListResponse {

    private Long channelNo;
    private String channelName;
    private String description;
    private String thumbnail;
    private Long subscriberCount;
    private LocalDateTime createdAt;
}