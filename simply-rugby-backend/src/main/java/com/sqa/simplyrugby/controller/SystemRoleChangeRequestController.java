package com.sqa.simplyrugby.controller;

import com.sqa.simplyrugby.common.Result;
import com.sqa.simplyrugby.dto.SystemRoleChangeRequestApplyDTO;
import com.sqa.simplyrugby.service.SystemRoleChangeRequestService;
import com.sqa.simplyrugby.vo.SystemRoleChangeRequestVO;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/system-role-change-request")
public class SystemRoleChangeRequestController {

    @Resource
    private SystemRoleChangeRequestService systemRoleChangeRequestService;

    @PostMapping("/apply")
    public Result<Boolean> apply(SystemRoleChangeRequestApplyDTO dto) {
        Integer status = systemRoleChangeRequestService.apply(dto);
        if (status == 0) {
            return Result.success();
        }
        if (status == 3) {
            return Result.failed("Target system role is invalid.");
        }
        if (status == 4) {
            return Result.failed("You are already in this system role.");
        }
        if (status == 5) {
            return Result.failed("You already have a pending request awaiting review.");
        }
        if (status == 8) {
            return Result.failed("Only members with Non-player category can request a non-member system role.");
        }
        return Result.failed("Unable to submit the system role request.");
    }

    @GetMapping("/mine")
    public Result<List<SystemRoleChangeRequestVO>> mine() {
        return Result.success(systemRoleChangeRequestService.getMyRequests());
    }

    @GetMapping("/pending")
    public Result<List<SystemRoleChangeRequestVO>> pending() {
        return Result.success(systemRoleChangeRequestService.getPendingRequests());
    }

    @PostMapping("/approve")
    public Result<Boolean> approve(Long id, String reviewNote) {
        Integer status = systemRoleChangeRequestService.approve(id, reviewNote);
        if (status == 0) {
            return Result.success();
        }
        if (status == 1) {
            return Result.failed("Request not found.");
        }
        if (status == 2) {
            return Result.failed("This request has already been processed.");
        }
        if (status == 3) {
            return Result.failed("Member not found.");
        }
        if (status == 7) {
            return Result.failed("No permission to approve system role requests.");
        }
        if (status == 8) {
            return Result.failed("The member must currently be Non-player before this system role can be approved.");
        }
        return Result.failed("Unable to approve the system role request.");
    }

    @PostMapping("/reject")
    public Result<Boolean> reject(Long id, String reviewNote) {
        Integer status = systemRoleChangeRequestService.reject(id, reviewNote);
        if (status == 0) {
            return Result.success();
        }
        if (status == 1) {
            return Result.failed("Request not found.");
        }
        if (status == 2) {
            return Result.failed("This request has already been processed.");
        }
        if (status == 7) {
            return Result.failed("No permission to reject system role requests.");
        }
        return Result.failed("Unable to reject the system role request.");
    }
}
