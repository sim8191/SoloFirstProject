package com.coca.backend.domain.channel.dao;

public interface ChannelDao {

	int updateDeductPointsIfEnough(Long userNo, long channelCreateCost);

	Long insertChannel(Long userNo, String trim, String trim2);

	void insertChannelOwner(Long channelNo, Long userNo);

	void insertBoardCategory(Long channelNo, String trim, int i);

	void insertPointHistory(Long userNo, long l, String string);


}
