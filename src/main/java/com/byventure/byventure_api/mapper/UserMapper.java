package com.byventure.byventure_api.mapper;

import com.byventure.byventure_api.dto.response.UserResponse;
import com.byventure.byventure_api.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getContact(),
                user.getAvatarUrl()
        );
    }
}
