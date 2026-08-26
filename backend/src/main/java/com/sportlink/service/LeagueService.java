package com.sportlink.service;

import com.sportlink.model.League;
import com.sportlink.model.PlayerLevel;
import com.sportlink.model.User;
import com.sportlink.repository.LeagueRepository;
import com.sportlink.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LeagueService {
    private final LeagueRepository leagueRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public League create(League league) { return leagueRepository.save(league); }
    public List<League> findAll() { return leagueRepository.findAll(); }

    public League registerPlayer(User player, Long leagueId) {
        League league = leagueRepository.findById(leagueId).orElseThrow(() -> new IllegalArgumentException("League not found"));
        if (player.getLevel() == PlayerLevel.CLUB) player.setLevel(PlayerLevel.LEAGUE);
        userRepository.save(player);
        notificationService.notify(player, "TOURNAMENT", "You're registered for " + league.getName() + ". Good luck!");
        return league;
    }
}
