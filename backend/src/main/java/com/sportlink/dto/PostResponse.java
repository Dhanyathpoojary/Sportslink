package com.sportlink.dto;

import com.sportlink.model.Post;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;
import java.util.List;

@Data
@AllArgsConstructor
public class PostResponse {
    private Long id;
    private Long authorId;
    private String authorName;
    private List<String> roles;
    private List<String> sports;
    private String location;
    private String content;
    private Instant createdAt;
    private List<MediaResponse> media;

    public static PostResponse from(Post p) {
        return new PostResponse(
                p.getId(),
                p.getAuthor().getId(),
                p.getAuthor().getFullName(),
                p.getAuthor().getRoles().stream().map(Enum::name).toList(),
                List.copyOf(p.getAuthor().getSports()),
                p.getAuthor().getLocation(),
                p.getContent(),
                p.getCreatedAt(),
                p.getMedia().stream().map(MediaResponse::from).toList()
        );
    }
}
