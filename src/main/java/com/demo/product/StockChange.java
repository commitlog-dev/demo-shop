package com.demo.product;

/** 재고 변경 한 건. quantity가 음수면 줄이고 양수면 늘린다. */
public record StockChange(Long productId, int quantity) {
}
