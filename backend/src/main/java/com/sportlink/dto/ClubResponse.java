package com.sportlink.dto;

import com.sportlink.model.Club;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ClubResponse {
    private Long id;
    private String name;
    private String location;
    private String sport;
    private Long leagueId;

    public static ClubResponse from(Club c) {
        return new ClubResponse(c.getId(), c.getName(), c.getLocation(), c.getSport(), c.getLeague() == null ? null : c.getLeague().getId());
    }
}
