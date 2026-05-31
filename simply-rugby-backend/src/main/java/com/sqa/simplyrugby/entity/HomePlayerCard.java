package com.sqa.simplyrugby.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("home_player_cards")
public class HomePlayerCard {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long playerId;

    private String tagline;

    private Integer sort;

    private Integer active;

    private Long createUser;
}
