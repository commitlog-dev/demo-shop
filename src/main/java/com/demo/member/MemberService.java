package com.demo.member;

import com.demo.common.ApiException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class MemberService {

    private final MemberMapper memberMapper;

    public MemberService(MemberMapper memberMapper) {
        this.memberMapper = memberMapper;
    }

    public MemberResponse signup(SignupRequest request) {
        if (memberMapper.selectMemberByLoginId(request.loginId()) != null) {
            throw new ApiException(HttpStatus.CONFLICT, "이미 사용 중인 아이디입니다.");
        }
        Member member = new Member(request.loginId(), hash(request.password()), request.name(), request.phone());
        memberMapper.insertMember(member);
        return findMember(member.getId());
    }

    public MemberResponse login(LoginRequest request) {
        Member member = memberMapper.selectMemberByLoginId(request.loginId());
        if (member == null || !member.getPasswordHash().equals(hash(request.password()))) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "아이디 또는 비밀번호가 맞지 않습니다.");
        }
        return findMember(member.getId());
    }

    public MemberResponse findMember(Long id) {
        MemberResponse member = memberMapper.selectMember(id);
        if (member == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "회원을 찾을 수 없습니다.");
        }
        return member;
    }

    private static String hash(String raw) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
