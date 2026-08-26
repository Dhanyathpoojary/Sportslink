package com.sportlink.controller;

import com.sportlink.dto.PostRequest;
import com.sportlink.dto.PostResponse;
import com.sportlink.model.Post;
import com.sportlink.model.User;
import com.sportlink.repository.UserRepository;
import com.sportlink.service.PostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {
    private final PostService postService;
    private final UserRepository userRepository;

    @GetMapping("/feed")
    public ResponseEntity<List<PostResponse>> feed(@RequestParam(defaultValue = "30") int limit) {
        return ResponseEntity.ok(postService.feed(limit).stream().map(PostResponse::from).toList());
    }

    @PostMapping(value = "/with-media", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PostResponse> create(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
            @RequestPart("content") String content,
            @RequestPart(value = "files", required = false) MultipartFile[] files) {
        PostRequest request = new PostRequest();
        request.setContent(content);
        Post post = postService.create(currentUser(principal), request, files);
        return ResponseEntity.ok(PostResponse.from(post));
    }

    @PostMapping
    public ResponseEntity<PostResponse> createJson(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
            @Valid @RequestBody PostRequest request) {
        return ResponseEntity.ok(PostResponse.from(postService.create(currentUser(principal), request, null)));
    }

    private User currentUser(org.springframework.security.core.userdetails.User principal) {
        return userRepository.findByEmail(principal.getUsername()).orElseThrow(() -> new IllegalArgumentException("User not found"));
    }
}
