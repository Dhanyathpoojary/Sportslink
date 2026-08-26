package com.sportlink.dto;

import com.sportlink.model.AchievementMedia;
import com.sportlink.model.PostMedia;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MediaResponse {
    private Long id;
    private String url;
    private String mediaType;
    private String originalName;

    public static MediaResponse from(AchievementMedia m) {
        return new MediaResponse(m.getId(), m.getUrl(), m.getMediaType(), m.getOriginalName());
    }

    public static MediaResponse from(PostMedia m) {
        return new MediaResponse(m.getId(), m.getUrl(), m.getMediaType(), m.getOriginalName());
    }
}
