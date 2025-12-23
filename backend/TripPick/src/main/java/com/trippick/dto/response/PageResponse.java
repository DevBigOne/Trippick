package com.trippick.dto.response;

import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "페이지네이션 응답 DTO")
public class PageResponse<T> {

	@Schema(description = "데이터 목록")
    private List<T> content;
    
    @Schema(description = "현재 페이지 번호 (0부터 시작)", example = "0")
    private int currPageNum;
    
    @Schema(description = "전체 페이지 수", example = "10")
    private int totalPageCount;
    
    @Schema(description = "전체 데이터 개수", example = "100")
    private long totalElementCount;
    
    @Schema(description = "페이지 크기", example = "10")
    private int pageSize;
}
