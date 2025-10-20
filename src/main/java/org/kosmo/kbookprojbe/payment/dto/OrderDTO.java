package org.kosmo.kbookprojbe.payment.dto;

import java.util.Date;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "결제 주문 정보 DTO")
public class OrderDTO {

    @Schema(description = "주문 번호")
    private String orderId;

    @Schema(description = "상품명")
    private String itemName;

    @Schema(description = "총 금액")
    private int totalAmount;

    @Schema(description = "결제수단", example = "KAKAO")
    private String paymentMethod;

    @Schema(description = "주문 상태 1=준비, 2=승인, 3=취소")
    private int status;       
    
    @Schema(description = "사용자 ID")
    private String userId;

    @Schema(description = "수신자 명(배송받을)")
    private String receiverName;

    @Schema(description = "수신자 전화번호")
    private String phone;

    @Schema(description = "수신자 주소")
    private String address;

    @Schema(description = "수신자 상세주소")
    private String subAddress;

    @Schema(description = "결제 승인 시간")
    private Date approvedAt;

    @Schema(description = "주문 생성 시간")
    private Date createdAt;
}
