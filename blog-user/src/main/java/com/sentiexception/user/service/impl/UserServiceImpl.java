package com.sentiexception.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sentiexception.common.exception.BizCode;
import com.sentiexception.common.exception.BizException;
import com.sentiexception.framework.security.context.CurrentUser;
import com.sentiexception.infrastructure.file.storage.FileStorage;
import com.sentiexception.user.domain.entity.User;
import com.sentiexception.user.domain.entity.UserProfile;
import com.sentiexception.user.domain.enums.UserStatus;
import com.sentiexception.user.dto.UpdateUserProfileRequest;
import com.sentiexception.user.mapper.UserMapper;
import com.sentiexception.user.mapper.UserProfileMapper;
import com.sentiexception.user.service.UserService;
import com.sentiexception.user.vo.CurrentUserProfileVO;
import com.sentiexception.user.vo.PublicUserProfileVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final UserProfileMapper userProfileMapper;
    private final FileStorage fileStorage;

    @Override
    public CurrentUserProfileVO getCurrentUserProfile() {
        Long userId = CurrentUser.id();
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(BizCode.USER_NOT_FOUND);
        }

        UserProfile profile = userProfileMapper.selectOne(
                new LambdaQueryWrapper<UserProfile>()
                        .eq(UserProfile::getUserId, userId)
        );
        if (profile == null) {
            throw new BizException(BizCode.USER_PROFILE_NOT_FOUND);
        }

        String avatarUrl = fileStorage.getUrl(profile.getAvatarKey());

        return CurrentUserProfileVO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(profile.getNickname())
                .avatarUrl(avatarUrl)
                .bio(profile.getBio())
                .role(user.getRole())
                .status(user.getStatus())
                .createdAt(user.getCreatedAt())
                .build();
    }

    @Override
    public CurrentUserProfileVO updateCurrentUserProfile(UpdateUserProfileRequest request) {
        Long userId = CurrentUser.id();

        UserProfile profile = userProfileMapper.selectOne(
                new LambdaQueryWrapper<UserProfile>()
                        .eq(UserProfile::getUserId, userId)
        );
        if (profile == null) {
            throw new BizException(BizCode.USER_PROFILE_NOT_FOUND);
        }

        boolean hasUpdate = request.nickname() != null
                || request.bio() != null
                || request.gender() != null;
        if (!hasUpdate) {
            return getCurrentUserProfile();
        }

        UserProfile updateProfile = UserProfile.builder()
                .id(profile.getId())
                .nickname(request.nickname())
                .bio(request.bio())
                .gender(request.gender())
                .updatedAt(LocalDateTime.now())
                .build();

        int updated = userProfileMapper.updateById(updateProfile);
        if (updated <= 0) {
            throw new BizException(BizCode.USER_PROFILE_UPDATE_FAILED);
        }

        return getCurrentUserProfile();
    }

    @Override
    public PublicUserProfileVO getPublicUserProfile(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null || user.getStatus() == UserStatus.DELETED) {
            throw new BizException(BizCode.USER_PROFILE_NOT_FOUND);
        }

        UserProfile profile = userProfileMapper.selectOne(
                new LambdaQueryWrapper<UserProfile>()
                        .eq(UserProfile::getUserId, userId)
        );
        if (profile == null) {
            throw new BizException(BizCode.USER_PROFILE_NOT_FOUND);
        }

        String avatarUrl = fileStorage.getUrl(profile.getAvatarKey());

        return PublicUserProfileVO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(profile.getNickname())
                .avatarUrl(avatarUrl)
                .bio(profile.getBio())
                .createdAt(user.getCreatedAt())
                .build();
    }

}
