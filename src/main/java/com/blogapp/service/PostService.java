package com.blogapp.service;

import com.blogapp.dto.PagedResponse;
import com.blogapp.dto.PostRequest;
import com.blogapp.dto.PostResponse;
import com.blogapp.dto.UserResponse;
import com.blogapp.entity.Post;
import com.blogapp.entity.User;
import com.blogapp.exception.ResourceNotFoundException;
import com.blogapp.repository.PostRepository;
import com.blogapp.util.PageUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final UserService userService;

    public PostService(PostRepository postRepository, UserService userService) {
        this.postRepository = postRepository;
        this.userService = userService;
    }

    public PostResponse createPost(PostRequest request) {
        User author = userService.findById(request.getUserId());

        Post post = new Post();
        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setAuthor(author);

        Post savedPost = postRepository.save(post);
        return toPostResponse(savedPost);
    }

    public PostResponse getPostById(Long id) {
        Post post = findById(id);
        return toPostResponse(post);
    }

    public PagedResponse<PostResponse> getAllPosts(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Post> posts = postRepository.findAll(pageable);
        List<PostResponse> content = posts.getContent().stream().map(this::toPostResponse).toList();
        return PageUtil.toPagedResponse(posts, content);
    }

    public PagedResponse<PostResponse> getFeed(int page, int size) {
        return getAllPosts(page, size);
    }

    public PagedResponse<PostResponse> getPostsByUser(Long userId, int page, int size) {
        userService.findById(userId);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Post> posts = postRepository.findByAuthorId(userId, pageable);
        List<PostResponse> content = posts.getContent().stream().map(this::toPostResponse).toList();
        return PageUtil.toPagedResponse(posts, content);
    }

    public Post findById(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + id));
    }

    private PostResponse toPostResponse(Post post) {
        PostResponse response = new PostResponse();
        response.setId(post.getId());
        response.setTitle(post.getTitle());
        response.setContent(post.getContent());
        response.setCreatedAt(post.getCreatedAt());
        response.setUpdatedAt(post.getUpdatedAt());
        response.setAuthor(toUserResponse(post.getAuthor()));
        response.setCommentCount(post.getComments().size());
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
