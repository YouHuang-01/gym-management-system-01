package com.gym.service.impl;

import com.gym.mapper.MemberMapper;
import com.gym.pojo.Member;
import com.gym.service.MemberService;
import com.gym.util.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MemberServiceImpl implements MemberService {

    @Autowired
    private MemberMapper memberMapper;

    @Override
    public List<Member> findAll() {
        return memberMapper.findAll();
    }

    @Override
    public Boolean insertMember(Member member) {
        // 加密密码
        String rawPassword = member.getMemberPassword();
        member.setMemberPassword(PasswordUtil.encode(rawPassword));
        return memberMapper.insertMember(member);
    }

    @Override
    public Boolean updateMemberByMemberAccount(Member member) {
        return memberMapper.updateMemberByMemberAccount(member);
    }

    @Override
    public Member userLogin(Member member) {
        // 先根据账号查询会员（注意：这里需要一个新的 Mapper 方法，只根据账号查询）
        Member dbMember = memberMapper.selectByMemberAccountOnly(member.getMemberAccount());
        if (dbMember == null) {
            return null;
        }
        // 比对密码
        if (PasswordUtil.matches(member.getMemberPassword(), dbMember.getMemberPassword())) {
            return dbMember;
        }
        return null;
    }
    @Override
    public Boolean deleteByMemberAccount(Integer memberAccount) {
        return memberMapper.deleteByMemberAccount(memberAccount);
    }

    @Override
    public Integer selectTotalCount() {
        return memberMapper.selectTotalCount();
    }

    @Override
    public List<Member> selectByMemberAccount(Integer memberAccount) {
        return memberMapper.selectByMemberAccount(memberAccount);
    }
}
