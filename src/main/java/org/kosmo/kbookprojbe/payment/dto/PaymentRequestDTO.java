package org.kosmo.kbookprojbe.payment.dto;

import java.util.ArrayList;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema(description = "Kakao 결제 요청 정보 DTO")
@NoArgsConstructor
@AllArgsConstructor
public class PaymentRequestDTO {

    @Schema(description = "주문 번호 (partner_order_id)")
    private String orderId;     

    @Schema(description = "사용자 ID (partner_user_id)", example = "user123@naver.com")
    private String userId;      

    @Schema(description = "상품명", example = "돈키호테")
    private String itemName;    

    @Schema(description = "상품 개수", example = "1")
    private int quantity;       

    @Schema(description = "총 결제 금액", example = "10000")
    private int totalAmount;   

    @Schema(description = "선택된 상품 book_id 리스트")
    private List<String> bookIds = new ArrayList<>();   

    @Schema(description = "tid값")
    private String tid;

    @Schema(description = "pg_token값")
    private String pgToken;

    @Schema(description = "결제수단", example = "KAKAO")
    private String paymentMethod;

    @Schema(description = "수신자 이름", example = "홍길동")
    private String receiverName;

    @Schema(description = "수신자 연락처", example = "010-1234-5678")
    private String phone;
    
    @Schema(description = "배송지", example = "서울시 강남구 역삼동 123-45")
    private String address;

    @Schema(description = "배송지 추가입력 정보", example = "105동 101호")
    private String subAddress;
}
