package com.backend.travelgo.mapper;

import com.backend.travelgo.dto.response.UserInfoResponse;
import com.backend.travelgo.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public UserInfoResponse toUserInfoResponse(User user, String email) {
        UserInfoResponse response = new UserInfoResponse(user.getFullname()
                , user.getPhoneNumber()
                , email);
        return response;
    }
}
