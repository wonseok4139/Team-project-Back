package org.kosmo.kbookprojbe.payment.service;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.kosmo.kbookprojbe.payment.dto.CartUpdateRequestDTO;
import org.kosmo.kbookprojbe.payment.dto.OrderDTO;
import org.kosmo.kbookprojbe.payment.dto.PaymentDTO;
import org.kosmo.kbookprojbe.payment.dto.PaymentRequestDTO;
import org.kosmo.kbookprojbe.payment.dto.PaymentResponseDTO;
import org.kosmo.kbookprojbe.payment.mapper.PaymentMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentMapper paymentMapper;
    private final RestTemplate restTemplate = new RestTemplate();
    // 카카오페이 Admin Key
    private String adminKey = "6edbb69ac0b04f7a34d4c6a78b658447";

    private static final String HOST = "https://kapi.kakao.com";

    // kakao 결제 준비
    //@Transactional
    public PaymentResponseDTO readyToPay(PaymentRequestDTO dto) {

        HttpHeaders headers = new HttpHeaders();
        headers.add("Authorization", "KakaoAK " + adminKey);
        headers.add("Content-type", "application/x-www-form-urlencoded;charset=utf-8");

        // orderId 생성
        // 오늘 날짜를 yyyyMM 형식으로 변환
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        // 4자리 랜덤 숫자 생성 (1000 ~ 9999)
        int randomNum = new Random().nextInt(9000) + 1000;
        String orderId = date + randomNum;
        dto.setOrderId(orderId);

        // 장바구니 상태(status=1 결제준비) 업데이트
        int updateCart = paymentMapper.readyUpdateCart(dto);

        log.info(updateCart + "개의 장바구니 상태를 결제준비(1)로 업데이트 시도");

        if (updateCart > 0) {
            log.info("장바구니 상태 업데이트 성공");
        } else {
            log.info("장바구니 상태 업데이트 실패");
        }

        // kakao 요청 파라미터 설정
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("cid", "TC0ONETIME");
        params.add("partner_order_id", dto.getOrderId());
        params.add("partner_user_id", dto.getUserId());
        params.add("item_name", dto.getItemName());
        params.add("quantity", String.valueOf(dto.getQuantity()));
        params.add("total_amount", String.valueOf(dto.getTotalAmount()));
        params.add("tax_free_amount", "0");
        params.add("approval_url", "http://localhost:8080/pay/success?orderId=" + dto.getOrderId() + "&userId=" + dto.getUserId());
        params.add("cancel_url", "http://localhost:8080/pay/cancel");
        params.add("fail_url", "http://localhost:8080/pay/fail");

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(params, headers);
        
        // 결제 준비 결과 선언및 초기화
        PaymentResponseDTO response = null;
        try {
            response = restTemplate.postForObject(
                HOST + "/v1/payment/ready",
                request,
                PaymentResponseDTO.class);

                String tid = response.getTid();
                dto.setTid(tid);
                // DB에 tid 저장 (상태는 READY=1)
                paymentMapper.insertTid(dto);

        } catch (Exception e) {
            throw new RuntimeException("카카오페이 결제 준비 실패", e);
        }


        return response;
    }

    // kakao 결제 승인
    public PaymentResponseDTO payApprove(PaymentRequestDTO dto) {

        // DB에서 tid 조회
        PaymentResponseDTO tid = paymentMapper.selectTid(dto);

        if (tid == null) {
            throw new IllegalStateException("유효한 결제 준비건이 없습니다.");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.add("Authorization", "KakaoAK " + adminKey);
        headers.add("Content-type", "application/x-www-form-urlencoded;charset=utf-8");


        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("cid", "TC0ONETIME");
        params.add("tid", tid.getTid());
        params.add("partner_order_id", dto.getOrderId());
        params.add("partner_user_id", dto.getUserId());
        params.add("pg_token", dto.getPgToken());

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(params, headers);

        PaymentResponseDTO response = restTemplate.postForObject(
                HOST + "/v1/payment/approve",
                request,
                PaymentResponseDTO.class);

        // DB에 tid 상태를 APPROVED=2로 업데이트(밑에서 진행해서 불필요)
        //paymentMapper.updateTidStatus(orderId, userId);

        // 결제건 메타정보 조회
        PaymentRequestDTO orderInfo = paymentMapper.selectPaymentOrder(dto);

        // 장바구니에서 status=1(결제준비)인 항목 가져오기
        List<PaymentDTO> cartItems = paymentMapper.selectCartItems(dto.getUserId());

        log.info("cartItems: " + cartItems);

        if(cartItems.isEmpty()) {
            throw new IllegalStateException("결제할 장바구니 항목이 없습니다.");
        }

        // 대표 상품명 구성
        String itemName = cartItems.size() > 1
            ? cartItems.get(0).getTitle() + " 외 " + (cartItems.size() - 1) + "건"
            : cartItems.get(0).getTitle();


        log.info("============================itemName: " + itemName);

        
        // payment_order 업데이트
        PaymentRequestDTO paymentRequestDTO = new PaymentRequestDTO();
        paymentRequestDTO.setOrderId(dto.getOrderId());
        paymentRequestDTO.setUserId(dto.getUserId());
        paymentRequestDTO.setTid(tid.getTid());
        paymentRequestDTO.setItemName(itemName);
        paymentRequestDTO.setTotalAmount(orderInfo.getTotalAmount());

        // 결제 승인 - tid 상태 업데이트
        paymentMapper.updateOrderApproved(paymentRequestDTO);
        

        
        // Orders 주문내역 테이블 insert
        paymentMapper.insertOrder(
            orderInfo.getOrderId(),
            orderInfo.getUserId(),
            orderInfo.getTotalAmount(),
            "KAKAOPAY");
            
        // OrderAddress 주문 배송지 테이블 insert
        paymentMapper.insertOrderAddress(orderInfo);
            
        // 장바구니 결제완료건에 한해 삭제처리
        paymentMapper.deleteCartItemsAfterPayment(dto.getUserId());

        return response;
    }

    // 주문내역 조회
    public List<OrderDTO> getOrders(String userId) {
        // 필요하면 비즈니스 로직 추가 가능
        return paymentMapper.selectOrders(userId);
    }


    // 장바구니 정보 조회
    public List<PaymentDTO> getCart(PaymentDTO paymentDTO) {

        List<PaymentDTO> result =  paymentMapper.selectCart(paymentDTO);

        return result;
    }

    // 장바구니 추가
    public int addCart(PaymentDTO paymentDTO) {

        int result = paymentMapper.insertCart(paymentDTO);

        return result; // 성공적으로 추가되었음을 나타내는 값
    }

    // 장바구니 상세 추가 (수량 반영)
    public int addCartDetail(PaymentDTO paymentDTO) {
        return paymentMapper.insertCartDetail(paymentDTO);
    }

    // 장바구니 수량 변경
    public int updateCartQuantity(CartUpdateRequestDTO dto) {

        int result = paymentMapper.updateCartQuantity(dto);

        return result; // 성공적으로 추가되었음을 나타내는 값
    }

    // 장바구니 삭제
    public int deleteCartItem(CartUpdateRequestDTO dto) {

    int result = paymentMapper.deleteCartItem(dto);

    return result; // 성공적으로 삭제되었음을 나타내는 값

    }

    // Product 테이블에 책 정보 추가
    public int addProduct(PaymentDTO paymentDTO) {

        int result = paymentMapper.addProduct(paymentDTO);

        return result; // 성공적으로 추가되었음을 나타내는 값
    }

    // 결제 취소
    public void cancelPayment(PaymentRequestDTO dto) {

        int result = paymentMapper.cancelStatus(dto);
        if (result == 0) {
        throw new IllegalStateException("취소할 수 없는 주문이거나 이미 취소된 건입니다.");
        } else {
        log.info("주문 취소 처리 완료: " + result + "건");
        }
    }

    // 현금 결제 승인
    public PaymentResponseDTO approveCashPayment(PaymentRequestDTO dto) {

        // orderId 생성
        // 오늘 날짜를 yyyyMM 형식으로 변환
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        // 4자리 랜덤 숫자 생성 (1000 ~ 9999)
        int randomNum = new Random().nextInt(9000) + 1000;
        String orderId = date + randomNum;
        dto.setOrderId(orderId);
        dto.setTid("CASH"); // 현금 결제는 tid가 없으므로 "CASH"로 설정

        // DB에 tid 저장 (상태는 READY=1)
        paymentMapper.insertTid(dto);

        // 결제건 메타정보 조회
        PaymentRequestDTO orderInfo = paymentMapper.selectPaymentOrder(dto);

        // payment_order 업데이트
        PaymentRequestDTO paymentRequestDTO = new PaymentRequestDTO();
        paymentRequestDTO.setOrderId(dto.getOrderId());
        paymentRequestDTO.setUserId(dto.getUserId());
        paymentRequestDTO.setTid("CASH"); // 현금결제는 tid가 없으므로 "cash"로 설정
        paymentRequestDTO.setItemName(dto.getItemName());
        paymentRequestDTO.setTotalAmount(orderInfo.getTotalAmount());

        // 결제 승인 - tid 상태 업데이트
        paymentMapper.updateOrderApproved(paymentRequestDTO);
        
        // Orders 주문내역 테이블 insert
        paymentMapper.insertOrder(
            orderInfo.getOrderId(),
            orderInfo.getUserId(),
            orderInfo.getTotalAmount(),
            "CASH");
            
        // OrderAddress 주문 배송지 테이블 insert
        paymentMapper.insertOrderAddress(orderInfo);
            
        return null;
    }

    
}
