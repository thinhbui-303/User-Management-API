package com.example.usermanagement.user.repository;

import com.example.usermanagement.user.entity.User;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

/**
 * Specifications for User entity to support dynamic queries.
 */
public class UserSpecification {

    /**
     * Creates a specification to search by username or email (case-insensitive, partial match).
     * @param keyword the search term
     * @return Specification for User
     */
    public static Specification<User> searchByKeyword(String keyword) {
        return (root, query, builder) -> {
            if (!StringUtils.hasText(keyword)) {
                return null; // Return everything if keyword is empty
            }
            String likePattern = "%" + keyword.toLowerCase() + "%";
            return builder.or(
                    builder.like(builder.lower(root.get("username")), likePattern),
                    builder.like(builder.lower(root.get("email")), likePattern)
            );
        };
    }
}
