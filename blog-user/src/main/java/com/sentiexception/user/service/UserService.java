package com.sentiexception.user.service;

import com.sentiexception.user.dto.UpdateUserProfileRequest;
import com.sentiexception.user.vo.AvatarUploadVO;
import com.sentiexception.user.vo.BackgroundImageUploadVO;
import com.sentiexception.user.vo.CurrentUserProfileVO;
import com.sentiexception.user.vo.PublicUserProfileVO;
import org.springframework.web.multipart.MultipartFile;

public interface UserService {
    CurrentUserProfileVO getCurrentUserProfile();

    CurrentUserProfileVO updateCurrentUserProfile(UpdateUserProfileRequest request);

    PublicUserProfileVO getPublicUserProfile(Long userId);

    AvatarUploadVO updateAvatar(MultipartFile avatar);

    BackgroundImageUploadVO updateBackgroundImage(MultipartFile backgroundImage);
}
