package com.coca.backend.domain.channel.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.coca.backend.domain.channel.dto.ChannelCreateRequest;
import com.coca.backend.domain.channel.dto.ChannelCreateResponse;
import com.coca.backend.domain.channel.dto.ChannelDetailResponse;
import com.coca.backend.domain.channel.dto.ChannelListResponse;
import com.coca.backend.domain.channel.service.ChannelService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/channels")
@RequiredArgsConstructor
public class ChannelController {
	
	private final ChannelService channelService;
	
	@PostMapping
    public ResponseEntity<ChannelCreateResponse> createChannel(
            @RequestBody ChannelCreateRequest request,
            Authentication authentication) {

        // 현재 로그인한 회원의 아이디 가져오기
        String userId = authentication.getName();

        // 채널 생성 Service 호출
        ChannelCreateResponse response =
                channelService.createChannel(request, userId);

        // 채널 생성 성공 시 HTTP 201 반환
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
	
	// 이건 별로 중요 하지 않으니 get으로 하고... 뭐 어쩌라고
	// 이거 그리고 그 채널 조회야
	@GetMapping
	public ResponseEntity<List<ChannelListResponse>> selectChannelList() {

	    // Service에서 채널 목록 조회
	    List<ChannelListResponse> channelList =
	            channelService.selectChannelList();

	    // 조회한 채널 목록 반환 (HTTP 200 OK)
	    return ResponseEntity.ok(channelList);
	}
	
	// 지금여기는 그 뭐야 상세 조회여 채널
	@GetMapping("/{channelNo}")
	public ResponseEntity<ChannelDetailResponse> selectChannelDetail(
	        @PathVariable("channelNo") Long channelNo) {

	    // 채널 번호로 상세 정보 및 카테고리 조회
	    ChannelDetailResponse channelDetail =
	            channelService.selectChannelDetail(channelNo);

	    // 조회 결과 반환
	    return ResponseEntity.ok(channelDetail);
	}
	
}
