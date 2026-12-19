package com.demo.order;

import com.demo.common.ApiException;
import com.demo.member.MemberResponse;
import com.demo.member.MemberService;
import com.demo.product.ProductResponse;
import com.demo.product.ProductService;
import com.demo.product.StockChange;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderCancelController {
    private final OrderService orderService;
    private final OrderMapper orderMapper;
    private final ProductService productService;
    private final MemberService memberService;

    public OrderCancelController(OrderService orderService, OrderMapper orderMapper,
            ProductService productService, MemberService memberService) {
        this.orderService = orderService;
        this.orderMapper = orderMapper;
        this.productService = productService;
        this.memberService = memberService;
    }

    @PostMapping("/{id}/cancel")
    @Transactional
    public Map<String, Object> cancelOrder(@PathVariable Long id, @RequestBody CancelRequest request) {
        OrderResponse order = orderMapper.selectOrder(id);
        validateCancellation(order, request);
        int refund = orderService.calculateRefund(order);
        restoreStocks(order.getItems());
        cancel(id);
        return Map.of("order", orderService.findOrder(id), "refundAmount", refund);
    }

    private void validateCancellation(OrderResponse order, CancelRequest request) {
        requireExistingOrder(order);
        requireOwner(order, request.memberId());
        requirePaidOrder(order);
        requireCancellationReason(request.reason());
    }

    private void requireExistingOrder(OrderResponse order) {
        if (order == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "주문을 찾을 수 없습니다.");
        }
    }

    private void requireOwner(OrderResponse order, Long memberId) {
        MemberResponse member = memberService.findMember(memberId);
        if (member == null || !member.getId().equals(order.getMemberId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "본인 주문만 취소할 수 있습니다.");
        }
    }

    private void requirePaidOrder(OrderResponse order) {
        if (OrderStatus.PAID.name().equals(order.getStatus())) {
            return;
        }
        if (OrderStatus.CANCELED.name().equals(order.getStatus())) {
            throw new ApiException(HttpStatus.CONFLICT, "이미 취소된 주문입니다.");
        }
        throw new ApiException(HttpStatus.BAD_REQUEST, "결제 완료 주문만 취소할 수 있습니다.");
    }

    private void requireCancellationReason(String reason) {
        if (reason == null || reason.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "취소 사유를 입력해 주세요.");
        }
    }

    private void restoreStocks(List<OrderItem> items) {
        List<Long> productIds = items.stream().map(OrderItem::getProductId).distinct().toList();
        Map<Long, ProductResponse> products = productIds.isEmpty()
                ? Map.of()
                : productService.findProductsByIds(productIds);
        List<StockChange> restocks = new ArrayList<>();
        for (OrderItem item : items) {
            ProductResponse product = products.get(item.getProductId());
            if (product != null && item.getQuantity() > 0) {
                restocks.add(new StockChange(product.getId(), item.getQuantity()));
            }
        }
        productService.changeStocks(restocks);
    }

    private void cancel(Long id) {
        orderMapper.updateStatus(id, OrderStatus.CANCELED.name());
    }

    @GetMapping("/cancelable")
    public List<OrderResponse> getCancelableOrders(@RequestParam Long memberId,
            @RequestParam(defaultValue = "latest") String sort) {
        return orderService.findCancelableOrders(memberId, sort);
    }
}
