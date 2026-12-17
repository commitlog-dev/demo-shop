package com.demo.member;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final MemberService memberService;

    public AuthController(MemberService memberService) {
        this.memberService = memberService;
    }

    @PostMapping("/signup")
    public MemberResponse signup(@RequestBody SignupRequest request) {
        return memberService.signup(request);
    }

    @PostMapping("/login")
    public MemberResponse login(@RequestBody LoginRequest request) {
        return memberService.login(request);
    }
}
