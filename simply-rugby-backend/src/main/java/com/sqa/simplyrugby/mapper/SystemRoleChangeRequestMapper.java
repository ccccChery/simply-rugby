package com.sqa.simplyrugby.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sqa.simplyrugby.entity.SystemRoleChangeRequest;
import com.sqa.simplyrugby.vo.SystemRoleChangeRequestVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SystemRoleChangeRequestMapper extends BaseMapper<SystemRoleChangeRequest> {

    @Select("SELECT COUNT(*) FROM system_role_change_requests WHERE user_id = #{userId} AND status = 'PENDING'")
    Integer countPendingByUserId(@Param("userId") Long userId);

    @Select("SELECT r.id, r.user_id, u.nick_name, u.email, r.current_role_name, r.target_role_name, r.member_category_context, r.status, r.reason, r.review_note, r.requested_at, r.reviewed_at " +
            "FROM system_role_change_requests r " +
            "INNER JOIN users u ON u.id = r.user_id " +
            "WHERE r.status = 'PENDING' " +
            "ORDER BY r.requested_at DESC")
    List<SystemRoleChangeRequestVO> selectPendingRequests();

    @Select("SELECT r.id, r.user_id, u.nick_name, u.email, r.current_role_name, r.target_role_name, r.member_category_context, r.status, r.reason, r.review_note, r.requested_at, r.reviewed_at " +
            "FROM system_role_change_requests r " +
            "INNER JOIN users u ON u.id = r.user_id " +
            "WHERE r.user_id = #{userId} " +
            "ORDER BY r.requested_at DESC")
    List<SystemRoleChangeRequestVO> selectRequestsByUserId(@Param("userId") Long userId);
}
