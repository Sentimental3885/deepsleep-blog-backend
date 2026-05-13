package com.sentiexception.user.service;

import com.sentiexception.user.dto.UpdateUserProfileRequest;
import com.sentiexception.user.vo.CurrentUserProfileVO;
import com.sentiexception.user.vo.PublicUserProfileVO;

public interface UserService {
    CurrentUserProfileVO getCurrentUserProfile();

    CurrentUserProfileVO updateCurrentUserProfile(UpdateUserProfileRequest request);

    PublicUserProfileVO getPublicUserProfile(Long userId);
}
