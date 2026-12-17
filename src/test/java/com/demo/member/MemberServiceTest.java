package com.demo.member;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.demo.common.ApiException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    @Mock
    MemberMapper memberMapper;

    @InjectMocks
    MemberService memberService;

    @Test
    void signupRejectsDuplicateLoginId() {
        when(memberMapper.selectMemberByLoginId("jiwoo")).thenReturn(new Member("jiwoo", "x", "지우", null));

        assertThatThrownBy(() -> memberService.signup(new SignupRequest("jiwoo", "pw-1234", "지우", null)))
                .isInstanceOf(ApiException.class);
    }

    @Test
    void loginRejectsWrongPassword() {
        when(memberMapper.selectMemberByLoginId("jiwoo")).thenReturn(new Member("jiwoo", "not-a-hash", "지우", null));

        assertThatThrownBy(() -> memberService.login(new LoginRequest("jiwoo", "pw-1234")))
                .isInstanceOf(ApiException.class);
    }

    @Test
    void findMemberFailsWhenMissing() {
        assertThatThrownBy(() -> memberService.findMember(99L)).isInstanceOf(ApiException.class);
    }
}
