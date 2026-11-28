package cz.vig.usermanagement.api;

import cz.vig.usermanagement.domain.User;

public record UserResponse(Long id, String name, String email, Long version) {

    static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getVersion());
    }
}
