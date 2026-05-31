package com.sqa.simplyrugby.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sqa.simplyrugby.entity.Player;
import com.sqa.simplyrugby.vo.PlayerPublicVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PlayerMapper extends BaseMapper<Player> {

    @Select("SELECT p.id, p.position, p.squad_group, " +
            "u.sru_number, u.nick_name " +
            "FROM players p " +
            "INNER JOIN users u ON p.user_id = u.id " +
            "WHERE u.member_category IN ('Player', 'Junior Player')")
    List<PlayerPublicVO> selectPublicPlayerVOs();

    @Select("SELECT * FROM players WHERE user_id = #{userId} LIMIT 1")
    Player selectByUserId(Long userId);

    @Delete("DELETE FROM players WHERE user_id = #{userId}")
    int deleteByUserId(Long userId);
}
