package com.demo.member;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MemberMapper {

    void insertMember(Member member);

    Member selectMemberByLoginId(String loginId);

    MemberResponse selectMember(Long id);
}
