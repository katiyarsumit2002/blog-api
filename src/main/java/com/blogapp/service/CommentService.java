package com.blogapp.service;

import com.blogapp.dto.CommentRequest;
import com.blogapp.dto.CommentResponse;
import com.blogapp.dto.PagedResponse;
import com.blogapp.dto.UserResponse;
import com.blogapp.entity.Comment;
import com.blogapp.entity.Post;
import com.blogapp.entity.User;
import com.blogapp.repository.CommentRepository;
import com.blogapp.util.PageUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final UserService userService;
    private final PostService postService;

    public CommentService(CommentRepository commentRepository, UserService userService, PostService postService) {
        this.commentRepository = commentRepository;
        this.userService = userService;
        this.postService = postService;
    }

    public CommentResponse createComment(CommentRequest request) {
        User user = userService.findById(request.getUserId());
        Post post = postService.findById(request.getPostId());

        Comment comment = new Comment();
        comment.setContent(request.getContent());
        comment.setUser(user);
        comment.setPost(post);

        Comment savedComment = commentRepository.save(comment);
        return toCommentResponse(savedComment);
    }

    public PagedResponse<CommentResponse> getCommentsByPost(Long postId, int page, int size) {
        postService.findById(postId);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Comment> comments = commentRepository.findByPostId(postId, pageable);
        List<CommentResponse> content = comments.getContent().stream().map(this::toCommentResponse).toList();
        return PageUtil.toPagedResponse(comments, content);
    }

    private CommentResponse toCommentResponse(Comment comment) {
        CommentResponse response = new CommentResponse();
        response.setId(comment.getId());
        response.setContent(comment.getContent());
        response.setCreatedAt(comment.getCreatedAt());
        response.setUser(toUserResponse(comment.getUser()));
        response.setPostId(comment.getPost().getId());
        return response;
    }

    private UserResponse toUserResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        return response;
    }
}
