package ca.hccis.wc.bo;

import ca.hccis.wc.dataaccess.WCPlayerAPI;
import ca.hccis.wc.entity.Player;
import ca.hccis.wc.models.WCPlayerStats;
import ca.hccis.wc.repositories.WCRatingsRepository;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class WCPlayerAPIBO {

    // Effectiveness rating weights
    private static final double GOALS_WEIGHT = 1.0;
    private static final double ASSISTS_WEIGHT = 0.75;
    private static final double YELLOW_CARDS_WEIGHT = 0.5;
    private static final double RED_CARDS_WEIGHT = 2.0;

    // Country naming differences
    private static final Map<String, String> COUNTRY_ALIASES =
            Map.of(
                    "czech republic", "czechia",
                    "bosnia herzegovina", "bosnia and herzegovina",
                    "turkey", "turkiye",
                    "ivory coast", "cote divoire",
                    "iran", "ir iran",
                    "cape verde", "cabo verde",
                    "dr congo", "congo dr"
            );

    private final WCPlayerAPI wcPlayerAPI;
    private final WCRatingsBO wcRatingsBO;
    private final WCRatingsRepository repository;

    // Constructor
    public WCPlayerAPIBO(
            WCPlayerAPI wcPlayerAPI,
            WCRatingsBO wcRatingsBO,
            WCRatingsRepository repository
    ) {
        this.wcPlayerAPI = wcPlayerAPI;
        this.wcRatingsBO = wcRatingsBO;
        this.repository = repository;
    }

    // Retrieve and process external player statistics
    public List<WCPlayerStats> processSelectAll()
            throws IOException, InterruptedException {

        List<WCPlayerStats> scorers =
                wcPlayerAPI.retrieveScorers();

        List<WCPlayerStats> playerStats =
                wcPlayerAPI.retrievePlayerStats();

        List<WCPlayerStats> results = new ArrayList<>();

        for (WCPlayerStats scorer : scorers) {

            WCPlayerStats match = findPlayer(
                    scorer,
                    playerStats
            );

            if (match == null || match.getMinutesPlayed() <= 0) {
                continue;
            }

            // Combine JSON and CSV statistics
            WCPlayerStats player = new WCPlayerStats(
                    scorer.getPlayerName(),
                    scorer.getCountry(),
                    match.getPosition(),
                    match.getMinutesPlayed(),
                    scorer.getGoals(),
                    match.getAssists(),
                    match.getYellowCards(),
                    match.getRedCards()
            );

            // Calculate effectiveness rating
            player.setEffectivenessRating(
                    calculateEffectiveness(player)
            );

            results.add(player);
        }

        // Sort by effectiveness rating, highest first
        results.sort(
                Comparator.comparingDouble(
                        WCPlayerStats::getEffectivenessRating
                ).reversed()
        );

        return results;
    }

    // Retrieve filtered top players
    public List<WCPlayerStats> processSelectTopPlayers(
            int limit,
            String country
    ) throws IOException, InterruptedException {

        List<WCPlayerStats> players = processSelectAll();

        // Validate result limit
        if (limit < 1) {
            limit = 1;
        }

        if (limit > 50) {
            limit = 50;
        }

        // Filter by country
        if (country != null
                && !country.isBlank()
                && !country.equalsIgnoreCase("All")) {

            players.removeIf(player ->
                    !normalizeCountry(player.getCountry())
                            .equals(normalizeCountry(country))
            );
        }

        // Limit the number of results
        return new ArrayList<>(
                players.subList(
                        0,
                        Math.min(limit, players.size())
                )
        );
    }

    // Import player statistics into the existing database
    public int processImportPlayers(List<WCPlayerStats> players) {

        int importedCount = 0;

        String assessmentDate = LocalDate.now().toString();
        String createdDateTime = LocalDateTime.now().toString();

        for (WCPlayerStats stats : players) {

            // Skip invalid playing times
            if (stats.getMinutesPlayed() <= 0) {
                continue;
            }

            // Skip duplicate assessments
            if (isDuplicate(stats)) {
                continue;
            }

            // Convert external statistics into a Player entity
            Player player = new Player();

            player.setAssessmentDate(assessmentDate);
            player.setCreatedDateTime(createdDateTime);

            player.setPlayerName(stats.getPlayerName());
            player.setCountry(stats.getCountry());
            player.setPosition(stats.getPosition());
            player.setMinutesPlayed(stats.getMinutesPlayed());
            player.setGoals(stats.getGoals());
            player.setAssists(stats.getAssists());

            // Defensive statistics are unavailable
            player.setDefensiveActions(0);

            player.setYellowCards(stats.getYellowCards());
            player.setRedCards(stats.getRedCards());

            // Calculate effectiveness and save the assessment
            wcRatingsBO.processSave(player);

            importedCount++;
        }

        return importedCount;
    }

    // Check whether an identical assessment already exists
    private boolean isDuplicate(WCPlayerStats player) {

        return repository
                .existsByPlayerNameIgnoreCaseAndCountryIgnoreCaseAndMinutesPlayedAndGoalsAndAssistsAndDefensiveActionsAndYellowCardsAndRedCards(
                        player.getPlayerName(),
                        player.getCountry(),
                        player.getMinutesPlayed(),
                        player.getGoals(),
                        player.getAssists(),
                        0,
                        player.getYellowCards(),
                        player.getRedCards()
                );
    }

    // Find a matching player
    private WCPlayerStats findPlayer(
            WCPlayerStats scorer,
            List<WCPlayerStats> players) {

        String scorerName =
                normalizeName(scorer.getPlayerName());

        String scorerCountry =
                normalizeCountry(scorer.getCountry());

        // Attempt full name matching
        List<WCPlayerStats> matches = new ArrayList<>();

        for (WCPlayerStats player : players) {

            if (normalizeCountry(player.getCountry())
                    .equals(scorerCountry)
                    && normalizeName(player.getPlayerName())
                    .equals(scorerName)) {

                matches.add(player);
            }
        }

        if (matches.size() == 1) {
            return matches.get(0);
        }

        if (matches.size() > 1) {
            return null;
        }

        // Attempt first and last name matching
        String shortName = getFirstAndLastName(scorerName);

        for (WCPlayerStats player : players) {

            String playerName = getFirstAndLastName(
                    normalizeName(player.getPlayerName())
            );

            if (normalizeCountry(player.getCountry())
                    .equals(scorerCountry)
                    && playerName.equals(shortName)) {

                matches.add(player);
            }
        }

        // Return only unique matches
        if (matches.size() == 1) {
            return matches.get(0);
        }

        return null;
    }

    // Normalize player and country names
    private String normalizeName(String name) {

        if (name == null) {
            return "";
        }

        return Normalizer.normalize(
                        name,
                        Normalizer.Form.NFD
                )
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("['’]", "")
                .replaceAll("[^\\p{L}\\p{N}\\s]", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    // Normalize country naming differences
    private String normalizeCountry(String country) {

        String normalizedCountry = normalizeName(country);

        return COUNTRY_ALIASES.getOrDefault(
                normalizedCountry,
                normalizedCountry
        );
    }

    // Remove middle names
    private String getFirstAndLastName(String name) {

        String[] names = name.split("\\s+");

        if (names.length <= 2) {
            return name;
        }

        return names[0] + " " + names[names.length - 1];
    }

    // Calculate Mini Effectiveness Rating per 90 minutes
    private double calculateEffectivenessInternal(WCPlayerStats player) {

        if (player.getMinutesPlayed() <= 0) {
            return 0.0;
        }

        double score =
                (player.getGoals() * GOALS_WEIGHT)
                        + (player.getAssists() * ASSISTS_WEIGHT)
                        - (player.getYellowCards() * YELLOW_CARDS_WEIGHT)
                        - (player.getRedCards() * RED_CARDS_WEIGHT);

        return (score * 90.0) / player.getMinutesPlayed();
    }

    public double calculateEffectiveness(WCPlayerStats player) {
        return calculateEffectivenessInternal(player);
    }
}