package org.kosmo.kbookprojbe.payment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema(description = "Kakao 결제 응답 정보 DTO")
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponseDTO {

    @Schema(description = "결제 고유번호")
    private String tid;                    // 결제 고유번호

    @Schema(description = "배송지")
    private String toAddress;              // 배송지

    @Schema(description = "PC 웹 브라우저용 결제 페이지")
    private String next_redirect_pc_url;   // PC 웹 브라우저용 결제 페이지

    @Schema(description = "모바일 웹 브라우저용 결제 페이지")
    private String next_redirect_mobile_url; // 모바일 웹 브라우저용

    @Schema(description = "모바일 앱용 결제 페이지")
    private String next_redirect_app_url;  // 모바일 앱용

    @Schema(description = "요청 시간")
    private String created_at;             // 요청 시간
}
