package org.kosmo.kbookprojbe.payment.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.kosmo.kbookprojbe.payment.dto.CartUpdateRequestDTO;
import org.kosmo.kbookprojbe.payment.dto.OrderDTO;
import org.kosmo.kbookprojbe.payment.dto.PaymentDTO;
import org.kosmo.kbookprojbe.payment.dto.PaymentRequestDTO;
import org.kosmo.kbookprojbe.payment.dto.PaymentResponseDTO;

@Mapper
public interface PaymentMapper {

    // 장바구니 정보 조회
    List<PaymentDTO> selectCart(PaymentDTO paymentDTO);

    // 장바구니 추가
    int insertCart(PaymentDTO paymentDTO);

    // 장바구니 삭제
    int deleteCartItem(CartUpdateRequestDTO dto);

    // Product 테이블에 책 정보 추가
    int addProduct(PaymentDTO paymentDTO);

    // 결제 준비 - tid 저장
    int insertTid(PaymentRequestDTO dto);

    // 결제 준비 - 장바구니 상태 업데이트
    int readyUpdateCart(PaymentRequestDTO dto);

    // 결제 승인 - tid 조회
    PaymentResponseDTO selectTid(PaymentRequestDTO dto);
    
    // 결제 승인 - Cart에서 결제한 항목 가져오기 (status=1만)
    List<PaymentDTO> selectCartItems(String userId);
    
    // 결제 승인 - tid 상태 업데이트
    int updateOrderApproved(PaymentRequestDTO dto);

    // 결제 승인 - 결제된 장바구니 항목 삭제
    int deleteCartItemsAfterPayment(String userId);

    // 결제 완료 - orders에 주문 정보 삽입
    void insertOrder(OrderDTO orderDTO);

    // 주문내역 조회
    List<OrderDTO> selectOrders(String userId);

    // 장바구니 수량 변경
    int updateCartQuantity(CartUpdateRequestDTO dto);

    // 결제정보 메타데이터 조회
    PaymentRequestDTO selectPaymentOrder(PaymentRequestDTO dto);

    // 주문 내역 추가
    void insertOrder(String orderId, String userId, int totalAmount, String paymentMethod);

    // 주문 배송지 추가
    void insertOrderAddress(PaymentRequestDTO orderInfo);

    // 결제 취소시 상태 변경 (status=3)
    int cancelStatus(PaymentRequestDTO dto);

    // 장바구니 상세 추가 (수량 반영)
    int insertCartDetail(PaymentDTO paymentDTO);

}
