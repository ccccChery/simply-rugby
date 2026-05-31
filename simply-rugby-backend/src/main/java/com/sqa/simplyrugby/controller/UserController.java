package com.sqa.simplyrugby.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqa.simplyrugby.common.Result;
import com.sqa.simplyrugby.dto.UserManageDTO;
import com.sqa.simplyrugby.entity.User;
import com.sqa.simplyrugby.service.UserService;
import com.sqa.simplyrugby.vo.UserManageVO;
import com.sqa.simplyrugby.vo.UserProfileVO;
import org.sqa.simplyrugby.common.ResultCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public Result<User> register(@RequestBody User user) {
        Integer status = userService.register(user);
        if (status == 0) {
            return Result.success();
        }
        if (status == 1) {
            return Result.failed(ResultCode.USER_HAS_EXISTED);
        }
        if (status == 2) {
            return Result.failed("SRU number already exists.");
        }
        if (status == 3) {
            return Result.failed("Date of birth cannot be later than today.");
        }
        if (status == 11) {
            return Result.failed("Email format is invalid.");
        }
        if (status == 12) {
            return Result.failed("Password must be at least 6 characters long and cannot contain spaces.");
        }
        if (status == 13) {
            return Result.failed("SRU number format is invalid.");
        }
        if (status == 14) {
            return Result.failed("Mobile number format is invalid.");
        }
        if (status == 15) {
            return Result.failed("Telephone format is invalid.");
        }
        if (status == 16) {
            return Result.failed("Postcode format is invalid.");
        }
        return Result.failed("Unable to register right now.");
    }

    @PostMapping("/login")
    public Result<String> login(@RequestBody User user) {
        String status = userService.login(user);
        if (status.equals("6")) {
            return Result.failed(ResultCode.USER_PASSWORD_ERROR);
        }
        if (status.equals("4")) {
            return Result.failed(ResultCode.USER_NOT_EXIST);
        }
        if (status.equals("9")) {
            return Result.failed("Your account has been suspended. Please contact the club.");
        }
        if (status.equals("10")) {
            return Result.failed("Email format is invalid.");
        }
        if (status.equals("11")) {
            return Result.failed("Password cannot be blank or contain spaces.");
        }
        return Result.success(status);
    }

    @GetMapping("/getUserInfo")
    public Result<UserProfileVO> getUserInfo() {
        UserProfileVO user = userService.getUserInfo();
        return Result.success(user);
    }

    @GetMapping("/page")
    public Result<IPage<UserManageVO>> getPage(@RequestParam(defaultValue = "1") Integer pageNum,
                                               @RequestParam(defaultValue = "10") Integer pageSize,
                                               @RequestParam(required = false) String keyWord) {
        return Result.success(userService.getUserManagePage(pageNum, pageSize, keyWord));
    }

    @GetMapping("/detail")
    public Result<UserManageVO> getDetail(@RequestParam Long id) {
        UserManageVO user = userService.getUserManageDetail(id);
        if (user == null) {
            return Result.failed("No permission or user not found.");
        }
        return Result.success(user);
    }

    @PostMapping("/add")
    public Result<Boolean> add(UserManageDTO userManageDTO) {
        Integer status = userService.addManagedUser(userManageDTO);
        if (status == 0) {
            return Result.success();
        }
        if (status == 7) {
            return Result.failed("No permission.");
        }
        if (status == 1) {
            return Result.failed("Email already exists.");
        }
        if (status == 2) {
            return Result.failed("SRU number already exists.");
        }
        if (status == 8) {
            return Result.failed("Date of birth cannot be later than today.");
        }
        if (status == 11) {
            return Result.failed("Email format is invalid.");
        }
        if (status == 12) {
            return Result.failed("Password must be at least 6 characters long and cannot contain spaces.");
        }
        if (status == 13) {
            return Result.failed("SRU number format is invalid.");
        }
        if (status == 14) {
            return Result.failed("Mobile number format is invalid.");
        }
        if (status == 15) {
            return Result.failed("Telephone format is invalid.");
        }
        if (status == 16) {
            return Result.failed("Postcode format is invalid.");
        }
        return Result.failed();
    }

    @PostMapping("/update")
    public Result<Boolean> update(UserManageDTO userManageDTO) {
        Integer status = userService.updateManagedUser(userManageDTO);
        if (status == 0) {
            return Result.success();
        }
        if (status == 7) {
            return Result.failed("No permission.");
        }
        if (status == 1) {
            return Result.failed("Email already exists.");
        }
        if (status == 2) {
            return Result.failed("SRU number already exists.");
        }
        if (status == 4) {
            return Result.failed("User not found.");
        }
        if (status == 8) {
            return Result.failed("Date of birth cannot be later than today.");
        }
        if (status == 9) {
            return Result.failed("User management editing is disabled. Members can only update their own profile.");
        }
        if (status == 11) {
            return Result.failed("Email format is invalid.");
        }
        if (status == 12) {
            return Result.failed("Password must be at least 6 characters long and cannot contain spaces.");
        }
        if (status == 13) {
            return Result.failed("SRU number format is invalid.");
        }
        if (status == 14) {
            return Result.failed("Mobile number format is invalid.");
        }
        if (status == 15) {
            return Result.failed("Telephone format is invalid.");
        }
        if (status == 16) {
            return Result.failed("Postcode format is invalid.");
        }
        return Result.failed();
    }

    @PostMapping("/freeze")
    public Result<Boolean> freeze(@RequestParam Long id) {
        Integer status = userService.freezeManagedUser(id);
        if (status == 0) {
            return Result.success();
        }
        if (status == 7) {
            return Result.failed("No permission.");
        }
        if (status == 4) {
            return Result.failed("User not found.");
        }
        if (status == 10) {
            return Result.failed("You cannot freeze your own account.");
        }
        return Result.failed();
    }

    @PostMapping("/unfreeze")
    public Result<Boolean> unfreeze(@RequestParam Long id) {
        Integer status = userService.unfreezeManagedUser(id);
        if (status == 0) {
            return Result.success();
        }
        if (status == 7) {
            return Result.failed("No permission.");
        }
        if (status == 4) {
            return Result.failed("User not found.");
        }
        return Result.failed();
    }
}
