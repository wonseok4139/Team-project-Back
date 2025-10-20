package org.kosmo.kbookprojbe.payment.controller;

import java.util.List;

import org.kosmo.kbookprojbe.payment.dto.CartUpdateRequestDTO;
import org.kosmo.kbookprojbe.payment.dto.OrderDTO;
import org.kosmo.kbookprojbe.payment.dto.PaymentDTO;
import org.kosmo.kbookprojbe.payment.dto.PaymentRequestDTO;
import org.kosmo.kbookprojbe.payment.dto.PaymentResponseDTO;
import org.kosmo.kbookprojbe.payment.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.view.RedirectView;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Tag(name = "Payment API", description = "결제 관련 API")
@RestController
@RequestMapping("/pay")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    // kakao 결제 준비
    @Operation(summary = "Kakao 결제 준비", description = "Kakao 결제 준비를 위한 API 엔드포인트")
    @PreAuthorize("hasAnyRole('USER','ADMIN','MASTER')")
    @PostMapping("/ready")
    public ResponseEntity<?> readyToPay(@RequestBody PaymentRequestDTO dto) {

        PaymentResponseDTO response = paymentService.readyToPay(dto);

        return ResponseEntity.ok(response);
    }

    // 결제 승인 (카카오 redirect_url에서 pg_token 전달)
    @Operation(summary = "Kakao 결제 승인", description = "Kakao 결제 승인을 위한 API 엔드포인트")
    @PreAuthorize("hasAnyRole('USER','ADMIN','MASTER')")
    @GetMapping("/approve")
    public ResponseEntity<?> approvePay(
            @RequestParam("pg_token") String pgToken,
            @RequestParam("orderId") String orderId,
            @RequestParam("userId") String userId
    ) {

        PaymentRequestDTO dto = new PaymentRequestDTO();
        dto.setPgToken(pgToken);
        dto.setOrderId(orderId);
        dto.setUserId(userId);

        PaymentResponseDTO response = paymentService.payApprove(dto);
        
        return ResponseEntity.ok(response);
    }

    // 일반 결제 승인
    @Operation(summary = "무통장 결제 승인", description = "일반 결제 승인을 위한 API 엔드포인트")
    @PreAuthorize("hasAnyRole('USER','ADMIN','MASTER')")
    @PostMapping("/approveCashPayment")
    public ResponseEntity<?> approveCashPayment(@RequestBody PaymentRequestDTO dto) {

        PaymentResponseDTO response = paymentService.approveCashPayment(dto);

        return ResponseEntity.ok("일반 결제 승인 성공");
    }

    // kakao 결제 성공, 취소, 실패 엔드포인트 예시
    @Operation(summary = "Kakao 결제 성공", description = "Kakao 결제 성공 후 리다이렉트되는 엔드포인트")
    @PreAuthorize("hasAnyRole('USER','ADMIN','MASTER')")
    @GetMapping("/success")
    public RedirectView success(
        @RequestParam("pg_token") String pgToken,
        @RequestParam("orderId") String orderId,
        @RequestParam("userId") String userId) {

    String redirectUrl = "http://localhost:5173/payment/approve"
            + "?orderId=" + orderId
            + "&userId=" + userId
            + "&pg_token=" + pgToken;

    return new RedirectView(redirectUrl);
    }

    @Operation(summary = "Kakao 결제 취소", description = "Kakao 결제 취소 후 리다이렉트되는 엔드포인트")
    @PreAuthorize("hasAnyRole('USER','ADMIN','MASTER')")
    @GetMapping("/cancel")
    public String cancel() {
        return "결제 취소됨";
    }

    @Operation(summary = "Kakao 결제 실패", description = "Kakao 결제 실패 후 리다이렉트되는 엔드포인트")
    @GetMapping("/fail")
    public String fail() {
        return "결제 실패";
    }

    // 장바구니 정보 조회
    @Operation(summary = "장바구니 정보 조회", description = "사용자의 장바구니 정보를 조회하는 API 엔드포인트")
    @PreAuthorize("hasAnyRole('USER','ADMIN','MASTER')")
    @GetMapping("/cart")
    public List<PaymentDTO> cart(PaymentDTO paymentDTO) {

        log.info("조회 아이디 : "+paymentDTO.getUserId());

        List<PaymentDTO> result = paymentService.getCart(paymentDTO);
        
        return result;
    }

    // 주문내역 조회
    @Operation(summary = "주문내역 조회", description = "사용자의 주문내역을 조회하는 API 엔드포인트")
    @PreAuthorize("hasAnyRole('USER','ADMIN','MASTER')")
    @GetMapping("/orders")
    public ResponseEntity<List<OrderDTO>> getOrders(@RequestParam("userId") String userId) {

        List<OrderDTO> orders = paymentService.getOrders(userId);

        return ResponseEntity.ok(orders);
    }

    // 장바구니 추가
    @Operation(summary = "장바구니 추가", description = "사용자의 장바구니에 상품을 추가하는 API 엔드포인트")
    @PreAuthorize("hasAnyRole('USER','ADMIN','MASTER')")
    @PostMapping("/addCart")
    public String addCart(@RequestBody PaymentDTO paymentDTO) {

        log.info("장바구니 추가 및 상품 추가");


        int result = paymentService.addCart(paymentDTO);
         // result > 0 이면 장바구니 담기 성공
        if (result > 0) {
        // 장바구니 담기 성공 시 Product 테이블에 책 정보 추가
        try {

            int addProductResult = paymentService.addProduct(paymentDTO);  
            if (addProductResult > 0) {
            log.info("상품 정보 추가 완료");
            } else {
                log.warn("상품 정보 추가 실패");
            }
            
        } catch (Exception e) {
            log.error("상품 정보 추가 중 오류 발생", e);
        }
            return "장바구니 추가 성공";
        }else {
            // 장바구니 담기 실패
            return "장바구니 추가 실패";
        }
        
    }

    // 장바구니 상세 추가 (사용자가 원하는 수량 입력)
    @Operation(summary = "장바구니 상세 추가", description = "사용자가 선택한 수량만큼 장바구니에 상품을 추가하는 API 엔드포인트")
    @PreAuthorize("hasAnyRole('USER','ADMIN','MASTER')")
    @PostMapping("/cartDetail")
    public String addCartDetail(@RequestBody PaymentDTO paymentDTO) {

        log.info("장바구니 상세 추가 - 상품 수량: {}", paymentDTO.getQuantity());

        int result = paymentService.addCartDetail(paymentDTO);

        if (result > 0) {
            try {
                int addProductResult = paymentService.addProduct(paymentDTO);
                if (addProductResult > 0) {
                    log.info("상품 정보 추가 완료");
                } else {
                    log.warn("상품 정보 추가 실패");
                }
            } catch (Exception e) {
                log.error("상품 정보 추가 중 오류 발생", e);
            }
            return "장바구니 상세 추가 성공";
        } else {
            return "장바구니 상세 추가 실패";
        }
    }

    // 장바구니 수정
    @Operation(summary = "장바구니 수정", description = "사용자의 장바구니에서 상품을 수정하는 API 엔드포인트")
    @PreAuthorize("hasAnyRole('USER','ADMIN','MASTER')")
    @PostMapping("/updateCart")
    public ResponseEntity<?> updateCart(@RequestBody CartUpdateRequestDTO dto) {

        log.info("장바구니 수정");

        paymentService.updateCartQuantity(dto);
        return ResponseEntity.ok("수정 성공");
    }

    // 장바구니 삭제
    @Operation(summary = "장바구니 삭제", description = "사용자의 장바구니에서 상품을 삭제하는 API 엔드포인트")
    @PreAuthorize("hasAnyRole('USER','ADMIN','MASTER')")
    @DeleteMapping("/delCart")
    public ResponseEntity<?> deleteCartItem(@RequestBody CartUpdateRequestDTO dto) {

        log.info("장바구니 삭제");

        paymentService.deleteCartItem(dto);
        return ResponseEntity.ok("삭제 성공");
    }


    // 결제 취소
    @Operation(summary = "결제 취소", description = "사용자의 결제를 취소하는 API 엔드포인트")
    @PreAuthorize("hasAnyRole('USER','ADMIN','MASTER')")
    @PostMapping("/cancelPayment")
    public ResponseEntity<String> cancelPayment(@RequestBody PaymentRequestDTO dto) {
        // 현재는 단순히 성공 메시지를 반환
        paymentService.cancelPayment(dto);
        return ResponseEntity.ok("결제 취소 성공");
    }

}
