package com.demo.order;

/** orders 테이블에 넣을 한 행. */
public class Order {

    private Long id;
    private Long memberId;
    private String status;
    private int totalPrice;
    private int couponAmount;
    private String phone;

    public Order(Long memberId, String status, int totalPrice, int couponAmount, String phone) {
        this.memberId = memberId;
        this.status = status;
        this.totalPrice = totalPrice;
        this.couponAmount = couponAmount;
        this.phone = phone;
    }

    public Long getId() {
        return id;
    }

    public Long getMemberId() {
        return memberId;
    }

    public String getStatus() {
        return status;
    }

    public int getTotalPrice() {
        return totalPrice;
    }

    public int getCouponAmount() {
        return couponAmount;
    }

    public String getPhone() {
        return phone;
    }
}
