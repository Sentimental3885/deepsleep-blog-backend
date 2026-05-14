package com.sentiexception.user.controller;

import com.sentiexception.common.result.Result;
import com.sentiexception.framework.security.anno.PublicApi;
import com.sentiexception.user.dto.UpdateUserProfileRequest;
import com.sentiexception.user.service.UserService;
import com.sentiexception.user.vo.AvatarUploadVO;
import com.sentiexception.user.vo.CurrentUserProfileVO;
import com.sentiexception.user.vo.PublicUserProfileVO;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public Result<CurrentUserProfileVO> getMyProfile() {
        return Result.success(userService.getCurrentUserProfile());
    }

    @PublicApi
    @GetMapping("/{userId}")
    public Result<PublicUserProfileVO> getPublicProfile(@PathVariable Long userId) {
        return Result.success(userService.getPublicUserProfile(userId));
    }

    @PutMapping("/me/profile")
    public Result<CurrentUserProfileVO> updateMyProfile(@Validated @RequestBody UpdateUserProfileRequest request) {
        return Result.success(userService.updateCurrentUserProfile(request));
    }

    @PutMapping("/me/avatar")
    public Result<AvatarUploadVO> updateMyProfile(@RequestParam("avatar") MultipartFile avatar) {
        return Result.success(userService.updateAvatar(avatar));
    }
}
