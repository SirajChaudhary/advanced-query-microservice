package com.example.advancedquery.service.impl;

import com.example.advancedquery.dto.OrderResponse;
import com.example.advancedquery.dto.UserRequest;
import com.example.advancedquery.dto.UserResponse;
import com.example.advancedquery.dto.UserSummaryResponse;
import com.example.advancedquery.entity.OrderStatus;
import com.example.advancedquery.entity.User;
import com.example.advancedquery.entity.UserStatus;
import com.example.advancedquery.exception.ResourceNotFoundException;
import com.example.advancedquery.projection.UserOrderCountProjection;
import com.example.advancedquery.projection.UserRankingProjection;
import com.example.advancedquery.projection.UserSummaryProjection;
import com.example.advancedquery.repository.UserRepository;
import com.example.advancedquery.service.UserService;
import com.example.advancedquery.specification.UserSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;

/*
=====================================================
SERVICE IMPLEMENTATION: USER SERVICE IMPL
=====================================================

Description:
- Contains business logic for User operations
- Interacts with repository layer
- Handles DTO ↔ Entity mapping

=====================================================
*/
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    // Mapping: Request DTO → Entity
    private User mapToEntity(UserRequest request) {
        return User.builder()
                .name(request.name())
                .email(request.email())
                .age(request.age())
                .status(request.status())
                .build();
    }

    // Mapping: Entity → Response DTO
    private UserResponse mapToResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getAge(),
                user.getStatus()
        );
    }

    @Override
    public UserResponse createUser(UserRequest user) {
        User saved = userRepository.save(mapToEntity(user));
        return mapToResponse(saved);
    }

    @Override
    public UserResponse getUserById(Long id) {
        return mapToResponse(userRepository.findById(id).orElseThrow());
    }

    @Override
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public UserResponse updateUser(Long id, UserRequest updatedUser) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        user.setName(updatedUser.name());
        user.setEmail(updatedUser.email());
        user.setAge(updatedUser.age());
        user.setStatus(updatedUser.status());

        return mapToResponse(userRepository.save(user));
    }

    @Override
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    @Override
    public List<UserResponse> getUsersByName(String name) {
        return userRepository.findByName(name)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<UserResponse> getUsersByStatus(UserStatus status) {
        return userRepository.findByStatus(status)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<UserResponse> getUsersByAgeGreaterThan(Integer age) {
        return userRepository.findByAgeGreaterThan(age)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public Page<UserResponse> getUsersPaginated(UserStatus status, int page, int size, String[] sort) {
        Sort sorting = Sort.by(Sort.Order.by(sort[0]).with(Sort.Direction.fromString(sort[1])));
        Pageable pageable = PageRequest.of(page, size, sorting);

        return userRepository.findByStatus(status, pageable)
                .map(this::mapToResponse);
    }

    @Override
    public List<UserResponse> searchUsers(String keyword) {
        return userRepository.searchByName(keyword)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<UserResponse> getUsersByOrderStatus(OrderStatus status) {
        return userRepository.findUsersByOrderStatus(status)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public UserResponse getUserWithOrders(Long id) {
        return mapToResponse(userRepository.findUserWithOrders(id).orElseThrow());
    }

    @Override
    public List<Object[]> countUsersByStatus() {
        return userRepository.countUsersByStatus();
    }

    @Override
    public List<UserResponse> getUsersOlderThan(Integer age) {
        return userRepository.findUsersOlderThan(age)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<UserResponse> getHighSpendingUsers(Double amount) {
        return userRepository.findUsersWithOrderAmountGreaterThan(amount)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<UserResponse> searchUsersDynamic(String name, UserStatus status, Integer age) {

        // Dynamic query using Specification API
        Specification<User> spec = Specification
                .where(UserSpecification.hasName(name))
                .and(UserSpecification.hasStatus(status))
                .and(UserSpecification.ageGreaterThan(age));

        return userRepository.findAll(spec)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<UserSummaryProjection> getUserSummaries() {
        return userRepository.findUserSummaries();
    }

    @Override
    public List<UserSummaryResponse> getUserSummaryDtos() {
        return userRepository.findUserSummaryDtos();
    }

    @Override
    public List<UserOrderCountProjection> getUserOrderCounts() {
        return userRepository.getUserOrderCounts();
    }

    @Override
    public List<UserResponse> getAllUsersWithNPlusOne() {
        List<User> users = userRepository.findAllUsers();

        // Triggering N+1 problem (lazy loading of orders)
        users.forEach(user -> user.getOrders().size());

        return users.stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<UserResponse> getAllUsersOptimized() {
        return userRepository.findAllUsersWithOrders()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public UserResponse getUserByEmail(String email) {
        return mapToResponse(userRepository.findByEmailFast(email));
    }

    @Override
    public List<UserResponse> getUsersAboveAverageAge() {
        return userRepository.findUsersAboveAverageAge()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<UserResponse> getUsersWithMaxOrders() {
        return userRepository.findUsersWithMaxOrders()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<UserResponse> getUsersWithOrders() {
        return userRepository.findUsersWithOrders()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<UserResponse> getUsersWithoutOrders() {
        return userRepository.findUsersWithoutOrders()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<UserRankingProjection> getUserRanking() {
        return userRepository.getUserRanking();
    }

    @Override
    public List<UserRankingProjection> getTopUsers(int limit) {
        return userRepository.getTopUsers(limit);
    }

    @Override
    public List<OrderResponse> getUserOrders(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        return user.getOrders()
                .stream()
                .map(order -> new OrderResponse(
                        order.getId(),
                        user.getId(),
                        order.getOrderDate(),
                        order.getStatus(),
                        order.getTotalAmount()
                ))
                .toList();
    }

    @Override
    public List<UserResponse> getAllIncludingDeleted() {

        // Fetch including soft deleted records
        return userRepository.findAllIncludingDeleted()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
}