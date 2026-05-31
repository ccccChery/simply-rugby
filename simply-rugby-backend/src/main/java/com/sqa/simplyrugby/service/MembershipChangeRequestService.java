package com.sqa.simplyrugby.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sqa.simplyrugby.dto.MembershipChangeRequestApplyDTO;
import com.sqa.simplyrugby.entity.MembershipChangeRequest;
import com.sqa.simplyrugby.vo.MembershipChangeRequestVO;

import java.util.List;

public interface MembershipChangeRequestService extends IService<MembershipChangeRequest> {

    Integer apply(MembershipChangeRequestApplyDTO dto);

    Integer approve(Long id, String reviewNote);

    Integer reject(Long id, String reviewNote);

    List<MembershipChangeRequestVO> getPendingRequests();

    List<MembershipChangeRequestVO> getMyRequests();
}
