package com.sqa.simplyrugby.dto;

import lombok.Data;

import java.util.List;

@Data
public class FixtureSquadSaveDTO {
    private Long fixtureId;
    private List<FixtureSquadMemberSaveItemDTO> members;
}
