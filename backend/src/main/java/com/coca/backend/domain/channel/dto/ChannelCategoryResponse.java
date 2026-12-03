
package com.coca.backend.domain.channel.dto;

import lombok.Getter;
import lombok.Setter;

//채널 카테고리 조회 응답
@Getter
@Setter
public class ChannelCategoryResponse {

    private Long categoryNo;
    private String categoryName;
    private String isAdminOnly;
    private Integer displayOrder;
}
