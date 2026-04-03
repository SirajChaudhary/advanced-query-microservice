package com.example.advancedquery.specification;

import com.example.advancedquery.entity.User;
import com.example.advancedquery.entity.UserStatus;
import org.springframework.data.jpa.domain.Specification;

/*
=====================================================
SPECIFICATION: USER SPECIFICATION
=====================================================

Description:
- Builds dynamic queries using JPA Specification API
- Allows combining multiple optional filters at runtime

=====================================================
*/
public class UserSpecification {

    /*
    =====================================================
    FILTER: NAME (LIKE SEARCH)
    =====================================================

    Description:
    - Filters users by name using partial match

    Behavior:
    - Case-insensitive search
    - Ignored if name is null

    =====================================================
    */
    public static Specification<User> hasName(String name) {
        return (root, query, cb) ->
                name == null ? null :
                        cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%");
    }

    /*
    =====================================================
    FILTER: STATUS
    =====================================================

    Description:
    - Filters users by status

    Behavior:
    - Exact match
    - Ignored if status is null

    =====================================================
    */
    public static Specification<User> hasStatus(UserStatus status) {
        return (root, query, cb) ->
                status == null ? null :
                        cb.equal(root.get("status"), status);
    }

    /*
    =====================================================
    FILTER: AGE GREATER THAN
    =====================================================

    Description:
    - Filters users whose age is greater than given value

    Behavior:
    - Applies '>' condition
    - Ignored if age is null

    =====================================================
    */
    public static Specification<User> ageGreaterThan(Integer age) {
        return (root, query, cb) ->
                age == null ? null :
                        cb.greaterThan(root.get("age"), age);
    }
}