package org.kosmo.kbookprojbe.payment.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@Schema(description = "PaymentDTO - 결제 정보 DTO")
@NoArgsConstructor
@AllArgsConstructor
public class PaymentDTO {
    @Schema(description = "장바구니 ID")
    private Integer cartId;             

    @Schema(description = "회원 이메일(ID)", example = "user12@naver.com")
    private String userId;            

    @Schema(description = "책 ID")
    private String bookId;              

    @Schema(description = "책 제목")
    private String title;               

    @Schema(description = "책 저자")
    private String author;              

    @Schema(description = "책 가격")
    private Integer price;              

    @Schema(description = "담은 수량 (기본 1)", example = "1")
    private Integer quantity;           

    @Schema(description = "총 가격")
    private Integer totalPrice;         

    @Schema(description = "책 이미지url")
    private String coverImg;            

    @Schema(description = "책 출판사")
    private String publisher;           

    @Schema(description = "책 출판일")
    private LocalDate pubdate;         

    @Schema(description = "책 상태(결제전)", example = "0")
    private Integer status;            

    @Schema(description = "생성일")
    private LocalDateTime createdAt;   

    @Schema(description = "수정일")
    private LocalDateTime updateAt;    

}
