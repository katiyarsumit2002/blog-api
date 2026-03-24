package com.blogapp.service;

import com.blogapp.dto.PagedResponse;
import com.blogapp.dto.UserRequest;
import com.blogapp.dto.UserResponse;
import com.blogapp.entity.User;
import com.blogapp.exception.DuplicateResourceException;
import com.blogapp.exception.ResourceNotFoundException;
import com.blogapp.repository.UserRepository;
import com.blogapp.util.PageUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserResponse createUser(UserRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("User already exists with email: " + request.getEmail());
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());

        User savedUser = userRepository.save(user);
        return toUserResponse(savedUser);
    }

    public UserResponse getUserById(Long id) {
        User user = findById(id);
        return toUserResponse(user);
    }

    public PagedResponse<UserResponse> getAllUsers(int page, int size) {
        Page<User> users = userRepository.findAll(PageRequest.of(page, size));
        List<UserResponse> content = users.getContent().stream().map(this::toUserResponse).toList();
        return PageUtil.toPagedResponse(users, content);
    }

    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    private UserResponse toUserResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        return response;
    }
}
