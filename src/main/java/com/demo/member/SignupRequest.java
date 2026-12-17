package com.demo.member;

public record SignupRequest(String loginId, String password, String name, String phone) {
}
