package com.sqa.simplyrugby.dto;

import lombok.Data;

@Data
public class FixtureRecordUpdateDTO {
    private Long id;
    private String competition;
    private String referee;
    private String weather;
    private String summary;
    private String result;
    private Integer firstHalfOurScore;
    private Integer firstHalfOpponentScore;
    private String firstHalfComments;
    private Integer secondHalfOurScore;
    private Integer secondHalfOpponentScore;
    private String secondHalfComments;
    private String status;
    private Integer ourScore;
    private Integer opponentScore;
    private String notes;
}
