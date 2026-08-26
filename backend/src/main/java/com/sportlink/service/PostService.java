package com.sportlink.service;

import com.sportlink.dto.PostRequest;
import com.sportlink.model.Post;
import com.sportlink.model.PostMedia;
import com.sportlink.model.User;
import com.sportlink.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PostService {
    private final PostRepository postRepository;
    private final MediaStorageService mediaStorageService;

    public Post create(User user, PostRequest request, MultipartFile[] files) {
        Post post = Post.builder().author(user).content(request.getContent().trim()).build();
        if (files != null) {
            Arrays.stream(files).filter(f -> f != null && !f.isEmpty()).forEach(file -> {
                String url = mediaStorageService.store(file, "posts");
                post.getMedia().add(PostMedia.builder()
                        .post(post)
                        .url(url)
                        .mediaType(file.getContentType() == null ? "application/octet-stream" : file.getContentType())
                        .originalName(file.getOriginalFilename())
                        .build());
            });
        }
        return postRepository.save(post);
    }

    public List<Post> feed(int limit) {
        return postRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(0, Math.min(Math.max(limit, 1), 100))).getContent();
    }
}
