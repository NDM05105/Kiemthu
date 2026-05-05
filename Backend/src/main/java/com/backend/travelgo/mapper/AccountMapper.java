package com.backend.travelgo.mapper;

import com.backend.travelgo.dto.response.LoginResponse;
import com.backend.travelgo.dto.response.ProfileResponse;
import com.backend.travelgo.entity.Account;
import com.backend.travelgo.entity.User;
import org.springframework.stereotype.Component;

@Component
public class AccountMapper {

    //login response
    public LoginResponse toLoginResponse(Account account, User user) {
        String fullName = user.getFullname();

        return LoginResponse.builder()
                .accountId(account.getId())
                .fullName(fullName)
                .build();
    }

    //profile response
    public ProfileResponse toProfileResponse(Account account, User user){
        return ProfileResponse.builder()
                .imageUrl(account.getImageURL())
                .username(user.getUsername())
                .fullname(user.getFullname())
                .phoneNumber(user.getPhoneNumber())
                .dateOfBirth(user.getDateOfBirth())
                .rankDescription(
                        user.getRank() != null ? user.getRank().getDescription() : null
                )
                .build();
    }

    //profile update response
    public ProfileResponse toProfileResponse1(User user) {
        return ProfileResponse.builder()
                .username(user.getUsername())
                .fullname(user.getFullname())
                .phoneNumber(user.getPhoneNumber())
                .dateOfBirth(user.getDateOfBirth())
                .rankDescription(
                        user.getRank() != null ? user.getRank().getDescription() : null
                )
                .build();
    }
}
