package com.sqa.simplyrugby.vo;

import lombok.Data;

import java.util.List;

@Data
public class MessageComposeMetaVO {
    private List<String> allowedMessageTypes;
    private List<MessageTargetOptionVO> trainingTargets;
    private List<MessageTargetOptionVO> fixtureTargets;
}
