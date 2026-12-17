package com.demo.order;

import java.util.List;

public record OrderRequest(Long memberId, String phone, int couponAmount, List<OrderItem> items) {
}
