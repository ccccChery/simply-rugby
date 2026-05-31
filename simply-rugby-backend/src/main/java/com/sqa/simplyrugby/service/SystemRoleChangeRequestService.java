package com.sqa.simplyrugby.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sqa.simplyrugby.dto.SystemRoleChangeRequestApplyDTO;
import com.sqa.simplyrugby.entity.SystemRoleChangeRequest;
import com.sqa.simplyrugby.vo.SystemRoleChangeRequestVO;

import java.util.List;

public interface SystemRoleChangeRequestService extends IService<SystemRoleChangeRequest> {

    Integer apply(SystemRoleChangeRequestApplyDTO dto);

    Integer approve(Long id, String reviewNote);

    Integer reject(Long id, String reviewNote);

    List<SystemRoleChangeRequestVO> getPendingRequests();

    List<SystemRoleChangeRequestVO> getMyRequests();
}
