package com.sqa.simplyrugby.controller;

import com.sqa.simplyrugby.common.Result;
import com.sqa.simplyrugby.dto.MembershipChangeRequestApplyDTO;
import com.sqa.simplyrugby.service.MembershipChangeRequestService;
import com.sqa.simplyrugby.vo.MembershipChangeRequestVO;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/membership-change-request")
public class MembershipChangeRequestController {

    @Resource
    private MembershipChangeRequestService membershipChangeRequestService;

    @PostMapping("/apply")
    public Result<Boolean> apply(MembershipChangeRequestApplyDTO dto) {
        Integer status = membershipChangeRequestService.apply(dto);
        if (status == 0) {
            return Result.success();
        }
        if (status == 3) {
            return Result.failed("Target member role is invalid.");
        }
        if (status == 4) {
            return Result.failed("You are already in this member role.");
        }
        if (status == 5) {
            return Result.failed("You already have a pending request.");
        }
        if (status == 8) {
            return Result.failed("Required fields for the selected member category are missing.");
        }
        if (status == 9) {
            return Result.failed("Junior players must be at least 18 years old before applying to become a player.");
        }
        if (status == 10) {
            return Result.failed("Only members with Non-player category can apply to become a junior player.");
        }
        if (status == 11) {
            return Result.failed("Only members under 18 years old can apply to become a junior player.");
        }
        if (status == 12) {
            return Result.failed("Date of birth cannot be later than today.");
        }
        return Result.failed("Unable to submit the request.");
    }

    @GetMapping("/mine")
    public Result<List<MembershipChangeRequestVO>> mine() {
        return Result.success(membershipChangeRequestService.getMyRequests());
    }

    @GetMapping("/pending")
    public Result<List<MembershipChangeRequestVO>> pending() {
        return Result.success(membershipChangeRequestService.getPendingRequests());
    }

    @PostMapping("/approve")
    public Result<Boolean> approve(Long id, String reviewNote) {
        Integer status = membershipChangeRequestService.approve(id, reviewNote);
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
            return Result.failed("No permission to approve requests.");
        }
        return Result.failed("Unable to approve the request.");
    }

    @PostMapping("/reject")
    public Result<Boolean> reject(Long id, String reviewNote) {
        Integer status = membershipChangeRequestService.reject(id, reviewNote);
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
            return Result.failed("No permission to reject requests.");
        }
        return Result.failed("Unable to reject the request.");
    }
}
