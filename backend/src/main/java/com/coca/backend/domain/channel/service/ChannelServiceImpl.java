
package com.coca.backend.domain.channel.service;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.coca.backend.domain.channel.dao.ChannelDao;
import com.coca.backend.domain.channel.dto.BoardCategoryRequest;
import com.coca.backend.domain.channel.dto.ChannelCategoryResponse;
import com.coca.backend.domain.channel.dto.ChannelCreateRequest;
import com.coca.backend.domain.channel.dto.ChannelCreateResponse;
import com.coca.backend.domain.channel.dto.ChannelDetailResponse;
import com.coca.backend.domain.channel.dto.ChannelListResponse;
import com.coca.backend.domain.member.dao.MemberDao;
import com.coca.backend.domain.member.vo.Member;

import lombok.RequiredArgsConstructor;

// 채널 관련 비즈니스 로직 구현 클래스
@Service
@RequiredArgsConstructor
public class ChannelServiceImpl implements ChannelService {

    // 회원 정보를 조회하기 위한 DAO
    private final MemberDao memberDao;

    // 채널 및 포인트 관련 DB 작업을 위한 DAO
    private final ChannelDao channelDao;

    // 채널 생성 비용
    private static final long CHANNEL_CREATE_COST = 10L;

    // 채널 생성 시 입력값 제한
    private static final int MAX_CHANNEL_NAME = 50;
    private static final int MAX_CHANNEL_DESCRIPTION = 500;
    private static final int MAX_CATEGORY_NAME = 30;
    private static final int MAX_CATEGORY_COUNT = 20;

    // 채널 생성 요청 데이터 검증
    private void validateCreateRequest(ChannelCreateRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "채널 생성 정보가 없습니다."
            );
        }

        // 채널 이름 검사
        if (request.getChannelName() == null
                || request.getChannelName().isBlank()) {
            throw new IllegalArgumentException(
                    "채널 이름을 입력해 주세요."
            );
        }

        if (request.getChannelName().trim().length()
                > MAX_CHANNEL_NAME) {
            throw new IllegalArgumentException(
                    "채널 이름은 최대 50자까지 입력할 수 있습니다."
            );
        }

        // 채널 소개 검사
        if (request.getChannelDescription() == null
                || request.getChannelDescription().isBlank()) {
            throw new IllegalArgumentException(
                    "채널 소개를 입력해 주세요."
            );
        }

        if (request.getChannelDescription().trim().length()
                > MAX_CHANNEL_DESCRIPTION) {
            throw new IllegalArgumentException(
                    "채널 소개는 최대 500자까지 입력할 수 있습니다."
            );
        }

        // 게시글 카테고리 검사
        List<BoardCategoryRequest> categories = request.getCategories();

        // 게시글에는 카테고리가 반드시 필요함
        if (categories == null || categories.isEmpty()) {
            throw new IllegalArgumentException(
                    "게시글 카테고리를 최소 1개 추가해 주세요."
            );
        }

        if (categories.size() > MAX_CATEGORY_COUNT) {
            throw new IllegalArgumentException(
                    "카테고리는 최대 20개까지 추가할 수 있습니다."
            );
        }

        // 같은 카테고리 이름이 중복되는지 확인
        Set<String> categoryNames = new HashSet<>();

        for (BoardCategoryRequest category : categories) {

            if (category == null
                    || category.getCategoryName() == null
                    || category.getCategoryName().isBlank()) {
                throw new IllegalArgumentException(
                        "카테고리 이름을 입력해 주세요."
                );
            }

            String name = category.getCategoryName().trim();

            if (name.length() > MAX_CATEGORY_NAME) {
                throw new IllegalArgumentException(
                        "카테고리 이름은 최대 30자입니다."
                );
            }

            // '전체'는 조회용 고정 메뉴
            if ("전체".equals(name)) {
                throw new IllegalArgumentException(
                        "'전체'는 카테고리로 등록할 수 없습니다."
                );
            }

            if (!categoryNames.add(name.toLowerCase(Locale.ROOT))) {
                throw new IllegalArgumentException(
                        "중복된 카테고리 이름이 있습니다."
                );
            }
        }
    }

    // 채널 생성 처리
    @Override
    @Transactional
    public ChannelCreateResponse createChannel(
            ChannelCreateRequest request,
            String userId) {

        // 1. 채널 생성 요청 데이터 검사
        validateCreateRequest(request);

        // 2. 로그인 회원 아이디 확인
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException(
                    "로그인이 필요합니다."
            );
        }

        // 3. 데이터베이스에서 회원 정보 조회
        Member member = memberDao.selectByUserId(userId);

        if (member == null
                || "Y".equalsIgnoreCase(member.getUserDeleteYn())) {
            throw new IllegalArgumentException(
                    "채널을 생성할 수 없는 회원입니다."
            );
        }

        Long userNo = member.getUserNo();

        // 4. 회원 포인트 확인
        if (member.getUserPoint() == null
                || member.getUserPoint() < CHANNEL_CREATE_COST) {
            throw new IllegalArgumentException(
                    "채널 생성에는 10포인트가 필요합니다."
            );
        }

        // 5. 채널 생성 비용 차감
        // SQL에서도 잔액을 확인해 중복 차감을 방지
        int updated = channelDao.updateDeductPointsIfEnough(
                userNo,
                CHANNEL_CREATE_COST
        );

        if (updated != 1) {
            throw new IllegalArgumentException(
                    "포인트 차감에 실패했습니다."
            );
        }

        // 6. 채널 생성
        Long channelNo = channelDao.insertChannel(
                userNo,
                request.getChannelName().trim(),
                request.getChannelDescription().trim()
        );

        // 7. 채널 생성자를 OWNER 권한으로 등록
        channelDao.insertChannelOwner(channelNo, userNo);

        // 8. 게시글 카테고리 저장
        List<BoardCategoryRequest> categories = request.getCategories();

        for (int i = 0; i < categories.size(); i++) {

            BoardCategoryRequest category = categories.get(i);

            channelDao.insertBoardCategory(
                    channelNo,
                    category.getCategoryName().trim(),
                    i + 1
            );
        }

        // 9. 포인트 사용 이력 저장
        // Mapper에서 차감 후 실제 잔액을 조회해 기록하도록 구현
        channelDao.insertPointHistory(
                userNo,
                -CHANNEL_CREATE_COST,
                "CHANNEL_CREATE"
        );

        // 10. 채널 생성 성공 정보 반환
        return ChannelCreateResponse.builder()
                .channelNo(channelNo)
                .channelName(request.getChannelName().trim())
                .userNo(userNo)
                .build();
    }
    
    // 채널 목록 조회
	@Override
	@Transactional(readOnly = true)
	public List<ChannelListResponse> selectChannelList() {

		return channelDao.selectChannelList();
	}
	
	// 첸 상세 조회
	@Override
	@Transactional(readOnly = true)
	public ChannelDetailResponse selectChannelDetail(Long channelNo) {

	    // 1. 채널 번호로 기본정보 조회
	    ChannelDetailResponse channelDetail =
	            channelDao.selectChannelByChannelNo(channelNo);

	    // 2. 채널이 존재하지 않으면 404 반환
	    if (channelDetail == null) {
	        throw new ResponseStatusException(
	                HttpStatus.NOT_FOUND,
	                "존재하지 않는 채널입니다."
	        );
	    }

	    // 3. 해당 채널의 카테고리 목록 조회
	    List<ChannelCategoryResponse> categories =
	            channelDao.selectChannelCategoriesByChannelNo(channelNo);

	    // 4. 채널 상세정보에 카테고리 목록 설정
	    channelDetail.setCategories(categories);

	    // 5. Controller에 결과 반환
	    return channelDetail;
	}
}
