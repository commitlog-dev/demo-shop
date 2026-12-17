package com.demo.member;

/** member 테이블 한 행. 비밀번호는 해시만 둔다. */
public class Member {

    private Long id;
    private String loginId;
    private String passwordHash;
    private String name;
    private String phone;

    Member() {
    }

    public Member(String loginId, String passwordHash, String name, String phone) {
        this.loginId = loginId;
        this.passwordHash = passwordHash;
        this.name = name;
        this.phone = phone;
    }

    public Long getId() {
        return id;
    }

    public String getLoginId() {
        return loginId;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }
}
