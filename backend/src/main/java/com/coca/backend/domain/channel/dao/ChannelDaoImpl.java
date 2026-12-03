
package com.coca.backend.domain.channel.dao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.stereotype.Repository;

import com.coca.backend.domain.channel.dto.ChannelCategoryResponse;
import com.coca.backend.domain.channel.dto.ChannelDetailResponse;
import com.coca.backend.domain.channel.dto.ChannelListResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

// 채널 관련 DB 작업을 담당하는 DAO 구현체
@Repository
@Slf4j
@RequiredArgsConstructor
public class ChannelDaoImpl implements ChannelDao {

    // MyBatis SQL 실행 객체
    private final SqlSessionTemplate session;

    // 회원의 포인트가 충분한 경우에만 차감
    @Override
    public int updateDeductPointsIfEnough(
            Long userNo, long channelCreateCost) {

        Map<String, Object> params = new HashMap<>();

        params.put("userNo", userNo);
        params.put("cost", channelCreateCost);

        return session.update(
                "channel.updateDeductPointsIfEnough",
                params
        );
    }

    // 새로운 채널 생성 및 생성된 채널 번호 반환
    @Override
    public Long insertChannel(
            Long userNo,
            String channelName,
            String channelDescription) {

        Map<String, Object> params = new HashMap<>();

        params.put("userNo", userNo);
        params.put("channelName", channelName);
        params.put("channelDescription", channelDescription);

        // 채널 생성
        session.insert("channel.insertChannel", params);

        // Mapper의 selectKey가 생성한 채널 번호 가져오기
        Number channelNo = (Number) params.get("channelNo");

        if (channelNo == null) {
            throw new IllegalStateException(
                    "생성된 채널 번호를 가져오지 못했습니다."
            );
        }

        return channelNo.longValue();
    }

    // 채널 생성자를 OWNER 권한으로 등록
    @Override
    public void insertChannelOwner(Long channelNo, Long userNo) {

        Map<String, Object> params = new HashMap<>();

        params.put("channelNo", channelNo);
        params.put("userNo", userNo);

        session.insert("channel.insertChannelOwner", params);
    }

    // 채널에 게시글 카테고리 등록
    @Override
    public void insertBoardCategory(
            Long channelNo,
            String categoryName,
            int displayOrder) {

        Map<String, Object> params = new HashMap<>();

        params.put("channelNo", channelNo);
        params.put("categoryName", categoryName);
        params.put("displayOrder", displayOrder);

        session.insert("channel.insertBoardCategory", params);
    }

    // 채널 생성 시 포인트 사용 내역 저장
    @Override
    public void insertPointHistory(
            Long userNo,
            long amount,
            String pointType) {

        Map<String, Object> params = new HashMap<>();

        params.put("userNo", userNo);
        params.put("amount", amount);
        params.put("pointType", pointType);

        session.insert("channel.insertPointHistory", params);
    }

	@Override
	public List<ChannelListResponse> selectChannelList() {
		// TODO Auto-generated method stub
		return session.selectList("channel.selectChannelList");
	}

	@Override
	public ChannelDetailResponse selectChannelByChannelNo(Long channelNo) {
	    return session.selectOne("channel.selectChannelByChannelNo", channelNo);
	}

	@Override
	public List<ChannelCategoryResponse> selectChannelCategoriesByChannelNo(Long channelNo) {
	    return session.selectList("channel.selectChannelCategoriesByChannelNo", channelNo);
	}
}
