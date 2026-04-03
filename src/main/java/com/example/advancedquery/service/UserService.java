package com.example.advancedquery.service;

import com.example.advancedquery.dto.OrderResponse;
import com.example.advancedquery.dto.UserRequest;
import com.example.advancedquery.dto.UserResponse;
import com.example.advancedquery.dto.UserSummaryResponse;
import com.example.advancedquery.entity.OrderStatus;
import com.example.advancedquery.entity.UserStatus;
import com.example.advancedquery.projection.UserOrderCountProjection;
import com.example.advancedquery.projection.UserRankingProjection;
import com.example.advancedquery.projection.UserSummaryProjection;
import org.springframework.data.domain.Page;

import java.util.List;

/*
=====================================================
SERVICE: USER SERVICE
=====================================================
*/
public interface UserService {

    UserResponse createUser(UserRequest user);

    UserResponse getUserById(Long id);

    List<UserResponse> getAllUsers();

    UserResponse updateUser(Long id, UserRequest user);

    void deleteUser(Long id);

    List<UserResponse> getUsersByName(String name);

    List<UserResponse> getUsersByStatus(UserStatus status);

    List<UserResponse> getUsersByAgeGreaterThan(Integer age);

    Page<UserResponse> getUsersPaginated(UserStatus status, int page, int size, String[] sort);

    List<UserResponse> searchUsers(String keyword);

    List<UserResponse> getUsersByOrderStatus(OrderStatus status);

    UserResponse getUserWithOrders(Long id);

    List<Object[]> countUsersByStatus();

    List<UserResponse> getUsersOlderThan(Integer age);

    List<UserResponse> getHighSpendingUsers(Double amount);

    List<UserResponse> searchUsersDynamic(String name, UserStatus status, Integer age);

    List<UserSummaryProjection> getUserSummaries();

    List<UserSummaryResponse> getUserSummaryDtos();

    List<UserOrderCountProjection> getUserOrderCounts();

    List<UserResponse> getAllUsersWithNPlusOne();

    List<UserResponse> getAllUsersOptimized();

    UserResponse getUserByEmail(String email);

    List<UserResponse> getUsersAboveAverageAge();

    List<UserResponse> getUsersWithMaxOrders();

    List<UserResponse> getUsersWithOrders();

    List<UserResponse> getUsersWithoutOrders();

    List<UserRankingProjection> getUserRanking();

    List<UserRankingProjection> getTopUsers(int limit);

    List<OrderResponse> getUserOrders(Long userId);

    List<UserResponse> getAllIncludingDeleted();
}