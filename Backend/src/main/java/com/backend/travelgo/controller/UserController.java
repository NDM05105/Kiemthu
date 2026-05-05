package com.backend.travelgo.controller;

import com.backend.travelgo.config.APIResponse;
import com.backend.travelgo.dto.request.ChangePasswordRequest;
import com.backend.travelgo.dto.request.UpdateProfileRequest;
import com.backend.travelgo.dto.response.VoucherResponse;
import com.backend.travelgo.dto.response.UserInfoResponse;
import com.backend.travelgo.entity.Account;
import com.backend.travelgo.entity.User;
import com.backend.travelgo.security.service.LoginService;
import com.backend.travelgo.security.service.UserService;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    // profile user
    @GetMapping("/{id}/profile")
    public APIResponse<?> getProfile(@PathVariable Integer id) {
        return userService.getProfile(id);
    }

    // Cập nhật ảnh đại diện
    @PostMapping("/{id}/avatar")
    public APIResponse<?> updateAvatar(
            @PathVariable Integer id,
            @RequestParam("file") MultipartFile file) {
        return userService.updateAvatar(id, file);
    }

    // Cập nhật thông tin cá nhân
    @PutMapping("/{id}/profile")
    public APIResponse<?> updateProfile(
            @PathVariable Integer id,
            @RequestBody UpdateProfileRequest request) {
        return userService.updateProfile(id, request);
    }

    // đổi mật khẩu
    @PutMapping("/{id}/change-password")
    public APIResponse<?> changePassword(
            @PathVariable Integer id,
            @RequestBody ChangePasswordRequest request) {
        return userService.changePassword(id, request);
    }

    // lấy thông tin user để order
    @GetMapping("/account/{accountId}")
    public APIResponse<UserInfoResponse> getUserInfo(@PathVariable Integer accountId) {
        try {
            User user = userService.getUserByAccountId(accountId);
            UserInfoResponse response = new UserInfoResponse(
                    user.getFullname(), user.getAccount().getEmail(), user.getPhoneNumber());
            return APIResponse.success(response);
        } catch (Exception e) {
            return APIResponse.notFound();
        }
    }
    // @GetMapping("{id}/vouchers")
    // public APIResponse<?> getVouchers(@PathVariable Integer id){
    // List<VoucherResponse> vouchers = userService.getVoucherByUser(id);
    // return APIResponse.success(vouchers);
    // }
}
