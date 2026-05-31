package com.sqa.simplyrugby.dto;

import lombok.Data;

@Data
public class FixtureSquadMemberSaveItemDTO {
    private Long playerId;
    private String squadStatus;
    private String position;
    private Integer minutesPlayed;
}
