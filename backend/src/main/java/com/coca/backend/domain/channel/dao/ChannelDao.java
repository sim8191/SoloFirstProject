package com.coca.backend.domain.channel.dao;

import java.util.List;

import com.coca.backend.domain.channel.dto.ChannelCategoryResponse;
import com.coca.backend.domain.channel.dto.ChannelDetailResponse;
import com.coca.backend.domain.channel.dto.ChannelListResponse;

public interface ChannelDao {

	int updateDeductPointsIfEnough(Long userNo, long channelCreateCost);

	Long insertChannel(Long userNo, String trim, String trim2);

	void insertChannelOwner(Long channelNo, Long userNo);

	void insertBoardCategory(Long channelNo, String trim, int i);

	void insertPointHistory(Long userNo, long l, String string);

	List<ChannelListResponse> selectChannelList();

	ChannelDetailResponse selectChannelByChannelNo(Long channelNo);

	List<ChannelCategoryResponse> selectChannelCategoriesByChannelNo(Long channelNo);


}
