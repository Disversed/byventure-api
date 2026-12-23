package com.byventure.byventure_api.mapper;

import com.byventure.byventure_api.dto.response.UserResponse;
import com.byventure.byventure_api.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        String displayName = user.getDisplayName() == null
                ? user.getUsername()
                : user.getDisplayName();
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                displayName,
                user.getContact(),
                user.getAvatarUrl()
        );
    }
}
