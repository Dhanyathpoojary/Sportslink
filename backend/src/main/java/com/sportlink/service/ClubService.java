package com.sportlink.service;

import com.sportlink.model.Club;
import com.sportlink.model.PlayerLevel;
import com.sportlink.model.User;
import com.sportlink.repository.ClubRepository;
import com.sportlink.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClubService {
    private final ClubRepository clubRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public Club create(Club club) { return clubRepository.save(club); }
    public List<Club> findAll() { return clubRepository.findAll(); }

    public Club joinClub(User player, Long clubId) {
        Club club = clubRepository.findById(clubId).orElseThrow(() -> new IllegalArgumentException("Club not found"));
        player.setClub(club);
        if (player.getLevel() == PlayerLevel.SCHOOL) player.setLevel(PlayerLevel.CLUB);
        userRepository.save(player);
        notificationService.notify(player, "TRIAL", "You've joined " + club.getName() + ". Welcome aboard!");
        return club;
    }

    public List<User> playersOf(Long clubId) {
        Club club = clubRepository.findById(clubId).orElseThrow(() -> new IllegalArgumentException("Club not found"));
        return club.getPlayers();
    }
}
