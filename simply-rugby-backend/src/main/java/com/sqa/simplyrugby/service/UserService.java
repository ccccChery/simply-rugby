package com.sqa.simplyrugby.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sqa.simplyrugby.dto.UserManageDTO;
import com.sqa.simplyrugby.entity.User;
import com.sqa.simplyrugby.vo.UserManageVO;
import com.sqa.simplyrugby.vo.UserProfileVO;

public interface UserService extends IService<User> {
    Integer register(User user);

    String login(User user);

    UserProfileVO getUserInfo();

    IPage<UserManageVO> getUserManagePage(Integer pageNum, Integer pageSize, String keyWord);

    UserManageVO getUserManageDetail(Long id);

    Integer addManagedUser(UserManageDTO userManageDTO);

    Integer updateManagedUser(UserManageDTO userManageDTO);

    Integer freezeManagedUser(Long id);

    Integer unfreezeManagedUser(Long id);
}
