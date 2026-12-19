package com.demo.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.demo.common.ApiException;
import com.demo.member.MemberService;
import com.demo.product.ProductService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    OrderMapper orderMapper;

    @Mock
    ProductService productService;

    @Mock
    MemberService memberService;

    @InjectMocks
    OrderService orderService;

    @Test
    void refundKeepsCouponDiscount() {
        OrderResponse order = new OrderResponse();
        order.setItems(List.of(new OrderItem(1L, 2, 12000)));
        order.setCouponAmount(1000);

        assertThat(orderService.calculateRefund(order)).isEqualTo(24000 + 3000 - 1000);
    }

    @Test
    void refundSkipsShippingFeeOverFreeShippingLine() {
        OrderResponse order = new OrderResponse();
        order.setItems(List.of(new OrderItem(1L, 3, 12000)));

        assertThat(orderService.calculateRefund(order)).isEqualTo(36000);
    }

    @Test
    void createOrderRejectsUnknownProduct() {
        when(productService.findProductsByIds(List.of(9L))).thenReturn(Map.of());
        OrderRequest request = new OrderRequest(1L, null, 0, List.of(new OrderItem(9L, 1, 0)));

        assertThatThrownBy(() -> orderService.createOrder(request)).isInstanceOf(ApiException.class);
    }

    @Test
    void findCancelableOrdersRejectsUnknownSort() {
        assertThatThrownBy(() -> orderService.findCancelableOrders(7L, "o.id; DROP TABLE orders"))
                .isInstanceOf(ApiException.class);
        verifyNoInteractions(orderMapper);
    }

    @Test
    void findCancelableOrdersPassesAllowedSort() {
        when(orderMapper.selectOrders(7L, "oldest")).thenReturn(List.of());

        assertThat(orderService.findCancelableOrders(7L, "oldest")).isEmpty();
    }
}
