package com.demo.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.demo.common.ApiException;
import com.demo.member.MemberResponse;
import com.demo.member.MemberService;
import com.demo.product.ProductResponse;
import com.demo.product.ProductService;
import com.demo.product.StockChange;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderCancelControllerTest {

    @Mock
    OrderService orderService;

    @Mock
    OrderMapper orderMapper;

    @Mock
    ProductService productService;

    @Mock
    MemberService memberService;

    @InjectMocks
    OrderCancelController controller;

    private static OrderResponse paidOrder(int couponAmount) {
        OrderResponse order = new OrderResponse();
        order.setId(1L);
        order.setMemberId(7L);
        order.setStatus("PAID");
        order.setCouponAmount(couponAmount);
        order.setItems(List.of(new OrderItem(3L, 2, 12000)));
        return order;
    }

    private static MemberResponse owner() {
        MemberResponse member = new MemberResponse();
        member.setId(7L);
        return member;
    }

    @Test
    void rejectsAlreadyCanceledOrder() {
        OrderResponse order = paidOrder(0);
        order.setStatus("CANCELED");
        when(orderMapper.selectOrder(1L)).thenReturn(order);
        when(memberService.findMember(7L)).thenReturn(owner());

        assertThatThrownBy(() -> controller.cancelOrder(1L, new CancelRequest(7L, "단순 변심")))
                .isInstanceOf(ApiException.class);
    }

    @Test
    void refundMatchesOrderServiceForCouponOrder() {
        OrderResponse order = paidOrder(1000);
        when(orderMapper.selectOrder(1L)).thenReturn(order);
        when(memberService.findMember(7L)).thenReturn(owner());
        ProductResponse product = new ProductResponse();
        product.setId(3L);
        when(productService.findProductsByIds(List.of(3L))).thenReturn(Map.of(3L, product));
        when(orderService.calculateRefund(order)).thenReturn(26000);
        when(orderService.findOrder(1L)).thenReturn(order);

        Map<String, Object> result = controller.cancelOrder(1L, new CancelRequest(7L, "단순 변심"));

        assertThat(result.get("refundAmount")).isEqualTo(24000 + 3000 - 1000);
    }

    @Test
    void restoresMultipleProductsWithOneBatchLookup() {
        OrderResponse order = paidOrder(0);
        order.setItems(List.of(new OrderItem(3L, 2, 12000), new OrderItem(4L, 1, 8000)));
        ProductResponse first = new ProductResponse();
        first.setId(3L);
        ProductResponse second = new ProductResponse();
        second.setId(4L);
        when(orderMapper.selectOrder(1L)).thenReturn(order);
        when(memberService.findMember(7L)).thenReturn(owner());
        when(productService.findProductsByIds(List.of(3L, 4L)))
                .thenReturn(Map.of(3L, first, 4L, second));
        when(orderService.findOrder(1L)).thenReturn(order);

        controller.cancelOrder(1L, new CancelRequest(7L, "단순 변심"));

        verify(productService).findProductsByIds(List.of(3L, 4L));
        verify(productService).changeStocks(List.of(new StockChange(3L, 2), new StockChange(4L, 1)));
    }
}
