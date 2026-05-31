package com.sqa.simplyrugby.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sqa.simplyrugby.entity.MembershipChangeRequest;
import com.sqa.simplyrugby.vo.MembershipChangeRequestVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface MembershipChangeRequestMapper extends BaseMapper<MembershipChangeRequest> {

    @Select("SELECT COUNT(*) FROM membership_change_requests WHERE user_id = #{userId} AND status = 'PENDING'")
    Integer countPendingByUserId(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM membership_change_requests WHERE status = 'PENDING'")
    Integer countAllPending();

    @Select("SELECT r.id, r.user_id, u.nick_name, u.email, r.current_role, r.target_role, r.status, r.reason, r.review_note, r.requested_at, r.reviewed_at " +
            "FROM membership_change_requests r " +
            "INNER JOIN users u ON u.id = r.user_id " +
            "WHERE r.status = 'PENDING' " +
            "ORDER BY r.requested_at DESC")
    List<MembershipChangeRequestVO> selectPendingRequests();

    @Select("SELECT r.id, r.user_id, u.nick_name, u.email, r.current_role, r.target_role, r.status, r.reason, r.review_note, r.requested_at, r.reviewed_at " +
            "FROM membership_change_requests r " +
            "INNER JOIN users u ON u.id = r.user_id " +
            "WHERE r.user_id = #{userId} " +
            "ORDER BY r.requested_at DESC")
    List<MembershipChangeRequestVO> selectRequestsByUserId(@Param("userId") Long userId);
}
