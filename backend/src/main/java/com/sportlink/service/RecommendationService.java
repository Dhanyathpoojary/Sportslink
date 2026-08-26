package com.sportlink.service;

import com.sportlink.dto.RecommendationResponse;
import com.sportlink.model.*;
import com.sportlink.repository.AchievementRepository;
import com.sportlink.repository.ClubRepository;
import com.sportlink.repository.LeagueRepository;
import com.sportlink.repository.RecommendationRepository;
import com.sportlink.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecommendationService {
    private final RecommendationRepository recommendationRepository;
    private final UserRepository userRepository;
    private final ClubRepository clubRepository;
    private final LeagueRepository leagueRepository;
    private final AchievementRepository achievementRepository;

    @Transactional
    public List<RecommendationResponse> refresh(User user) {
        recommendationRepository.deleteByUser(user);

        List<Recommendation> candidates = new ArrayList<>();
        long achievements = achievementRepository.countByUser(user);
        Set<String> sports = normalizeSports(user.getSports(), user.getSport());
        String location = normalizeLocation(user.getLocation());
        Set<Role> roles = user.getRoles().isEmpty() && user.getPrimaryRole() != null
                ? Set.of(user.getPrimaryRole()) : user.getRoles();

        if (roles.contains(Role.PLAYER)) {
            List<User> coaches = userRepository.findAll().stream()
                    .filter(u -> hasRole(u, Role.COACH))
                    .filter(u -> sharesSport(u, sports))
                    .sorted((a, b) -> Integer.compare(matchScore(b, user, sports, location), matchScore(a, user, sports, location)))
                    .limit(4).toList();
            for (User coach : coaches) candidates.add(buildUserRecommendation(user, coach, "COACH", "Coach match",
                    "Coach who matches your sport and location", location));

            List<Club> clubs = clubRepository.findAll().stream()
                    .filter(c -> sports.isEmpty() || sports.stream().anyMatch(s -> s.equalsIgnoreCase(c.getSport())))
                    .sorted((a, b) -> Integer.compare(clubScore(b, user, sports, location), clubScore(a, user, sports, location)))
                    .limit(4).toList();
            for (Club club : clubs) candidates.add(buildClubRecommendation(user, club));

            String level = user.getLevel() == null ? "SCHOOL" : user.getLevel().name();
            if ("SCHOOL".equals(level) || "CLUB".equals(level)) {
                String next = achievements >= 3 || (user.getPoints() != null && user.getPoints() >= 50)
                        ? "Start contacting clubs for trials and build a strong match-day portfolio."
                        : "Log meaningful achievements, add match evidence, and target club trials when you reach the next milestone.";
                candidates.add(Recommendation.builder().user(user).type("AI_TIP")
                        .title("AI career tip: next step")
                        .description(next)
                        .reason("Your current level is " + level + " with " + achievements + " achievements and " + (user.getPoints() == null ? 0 : user.getPoints()) + " points.")
                        .score(100).build());
            }
        }

        if (roles.contains(Role.COACH)) {
            List<Club> clubs = clubRepository.findAll().stream()
                    .filter(c -> sports.isEmpty() || sports.stream().anyMatch(s -> s.equalsIgnoreCase(c.getSport())))
                    .sorted((a, b) -> Integer.compare(clubScore(b, user, sports, location), clubScore(a, user, sports, location)))
                    .limit(5).toList();
            for (Club club : clubs) candidates.add(buildClubRecommendation(user, club));
            candidates.add(Recommendation.builder().user(user).type("AI_TIP")
                    .title("AI coaching growth tip")
                    .description("Publish training methods, athlete outcomes, and trial availability to improve discovery by clubs and players.")
                    .reason("Coach profiles with clear expertise, sports coverage, and local context are easier to match.")
                    .score(95).build());
        }

        if (roles.contains(Role.CLUB)) {
            List<User> coaches = userRepository.findAll().stream()
                    .filter(u -> hasRole(u, Role.COACH))
                    .filter(u -> sharesSport(u, sports))
                    .sorted((a, b) -> Integer.compare(matchScore(b, user, sports, location), matchScore(a, user, sports, location)))
                    .limit(5).toList();
            for (User coach : coaches) candidates.add(buildUserRecommendation(user, coach, "COACH", "Coach for your club",
                    "Coach with a matching sport and nearby location", location));
            candidates.add(Recommendation.builder().user(user).type("AI_TIP")
                    .title("AI club growth tip")
                    .description("Post open trials, age groups, training schedules, and tournament participation to attract the right athletes and coaches.")
                    .reason("Complete club information improves context-aware matching.")
                    .score(95).build());
        }

        if (roles.contains(Role.MANAGER)) {
            List<League> leagues = leagueRepository.findAll().stream()
                    .limit(4).toList();
            for (League league : leagues) {
                candidates.add(Recommendation.builder().user(user).type("LEAGUE")
                        .title("League opportunity")
                        .description(league.getName() + " is an active competition in " + league.getSport() + ".")
                        .reason("Useful for federation-level visibility and competition pathways.")
                        .targetType("LEAGUE").targetId(league.getId()).targetName(league.getName())
                        .score(80).build());
            }
        }

        candidates = candidates.stream().sorted(Comparator.comparing(Recommendation::getScore, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(12).collect(Collectors.toCollection(ArrayList::new));
        return recommendationRepository.saveAll(candidates).stream().map(RecommendationResponse::from).toList();
    }

    public List<RecommendationResponse> get(User user) {
        return recommendationRepository.findByUserOrderByScoreDescCreatedAtDesc(user).stream()
                .map(RecommendationResponse::from).toList();
    }

    private Recommendation buildClubRecommendation(User requester, Club club) {
        int score = clubScore(club, requester, normalizeSports(requester.getSports(), requester.getSport()), normalizeLocation(requester.getLocation()));
        return Recommendation.builder().user(requester).type("CLUB")
                .title(club.getName())
                .description("Club opportunity in " + nullSafe(club.getSport()) + ".")
                .reason(reasonForLocation(requester.getLocation(), club.getLocation()) + ". Sport match: " + nullSafe(club.getSport()) + ".")
                .targetType("CLUB").targetId(club.getId()).targetName(club.getName()).targetLocation(club.getLocation())
                .score(score).build();
    }

    private Recommendation buildUserRecommendation(User requester, User target, String type, String title, String description, String location) {
        int score = matchScore(target, requester, normalizeSports(requester.getSports(), requester.getSport()), location);
        return Recommendation.builder().user(requester).type(type).title(title + ": " + target.getFullName())
                .description(description + ".")
                .reason(reasonForLocation(requester.getLocation(), target.getLocation()) + ". Sports: " + String.join(", ", target.getSports()) + ".")
                .targetType("USER").targetId(target.getId()).targetName(target.getFullName()).targetLocation(target.getLocation())
                .score(score).build();
    }

    private int matchScore(User target, User requester, Set<String> sports, String location) {
        int score = 50;
        if (sharesSport(target, sports)) score += 30;
        if (sameLocation(target.getLocation(), requester.getLocation())) score += 30;
        return Math.min(score, 100);
    }

    private int clubScore(Club club, User requester, Set<String> sports, String location) {
        int score = 50;
        if (!sports.isEmpty() && sports.stream().anyMatch(s -> s.equalsIgnoreCase(club.getSport()))) score += 30;
        if (sameLocation(club.getLocation(), requester.getLocation())) score += 30;
        return Math.min(score, 100);
    }

    private boolean sharesSport(User user, Set<String> sports) {
        return sports.isEmpty() || user.getSports().stream().anyMatch(s -> sports.stream().anyMatch(x -> x.equalsIgnoreCase(s)));
    }

    private boolean hasRole(User u, Role role) {
        return u.getRoles().contains(role) || role == u.getPrimaryRole();
    }

    private Set<String> normalizeSports(Set<String> sports, String fallback) {
        Set<String> result = new LinkedHashSet<>();
        if (sports != null) result.addAll(sports);
        if (result.isEmpty() && fallback != null) result.add(fallback);
        return result;
    }

    private boolean sameLocation(String a, String b) {
        if (a == null || b == null || a.isBlank() || b.isBlank()) return false;
        return cityKey(a).equals(cityKey(b));
    }

    private String cityKey(String value) {
        String v = value.toLowerCase(Locale.ROOT).replaceAll("[^a-z]", " ").trim();
        v = v.replace("mangaluru", "mangalore");
        if (v.contains("mangalore")) return "mangalore";
        if (v.contains("bengaluru") || v.contains("bangalore")) return "bengaluru";
        return v.split(" ")[0];
    }

    private String normalizeLocation(String location) { return location == null ? "" : location.trim(); }
    private String reasonForLocation(String from, String to) { return sameLocation(from, to) ? "Nearby in the same city/area" : "Location-based match"; }
    private String nullSafe(String v) { return v == null ? "sports" : v; }
}
