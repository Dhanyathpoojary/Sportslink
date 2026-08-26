package com.sportlink.dto;

import com.sportlink.model.League;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LeagueResponse {
    private Long id;
    private String name;
    private String sport;
    private String tier;
    private Long federationId;

    public static LeagueResponse from(League l) {
        return new LeagueResponse(l.getId(), l.getName(), l.getSport(), l.getTier(), l.getFederation() == null ? null : l.getFederation().getId());
    }
}
