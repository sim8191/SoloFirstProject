package com.coca.backend.domain.channel.service;

import java.util.List;

import com.coca.backend.domain.channel.dto.ChannelCreateRequest;
import com.coca.backend.domain.channel.dto.ChannelCreateResponse;
import com.coca.backend.domain.channel.dto.ChannelDetailResponse;
import com.coca.backend.domain.channel.dto.ChannelListResponse;

public interface ChannelService {

	ChannelCreateResponse createChannel(ChannelCreateRequest request, String userId);
	
	List<ChannelListResponse> selectChannelList();

	ChannelDetailResponse selectChannelDetail(Long channelNo);
}
