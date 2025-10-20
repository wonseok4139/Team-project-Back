package org.kosmo.kbookprojbe.payment.dto;

import java.util.ArrayList;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "장바구니 수량 변경 요청 DTO")
public class CartUpdateRequestDTO {
    
    @Schema(description = "회원 이메일(ID)")
    private String userId;

    @Schema(description = "책수정용 ID")
    private String bookId;

    @Schema(description = "책코드 장바구니 삭제전용 bookIds 리스트")
    private List<String> bookIds = new ArrayList<>(); 

    @Schema(description = "변경할 수량 (1 증가 또는 1 감소)")
    private int change; // +1 또는 -1
    
}
