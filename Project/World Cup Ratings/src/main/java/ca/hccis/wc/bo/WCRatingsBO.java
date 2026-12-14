package ca.hccis.wc.bo;

import ca.hccis.wc.dao.WCRatingsDAO;
import ca.hccis.wc.entity.Player;
import ca.hccis.wc.repositories.WCRatingsRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles the business logic for World Cup player assessments,
 * including validation, effectiveness calculations, and database operations.
 * Date: 2026/12/23
 * @author Joseph LeBlanc
 */
@Service
public class WCRatingsBO {

    private final WCRatingsRepository repository;

    // Player effectiveness calculation weights
    private static final double GOALS_WEIGHT = 1.0;
    private static final double ASSISTS_WEIGHT = 0.75;
    private static final double DEFENSE_WEIGHT = 0.5;
    private static final double YELLOW_CARDS_WEIGHT = 0.5;
    private static final double RED_CARDS_WEIGHT = 2.0;
    private static final double MATCH_MINUTES = 90.0;

    /**
     * Constructs the business object with the player ratings repository.
     *
     * @param repository the player ratings repository
     */
    public WCRatingsBO(WCRatingsRepository repository) {
        this.repository = repository;
    }

    /**
     * Returns all player ratings stored in the database.
     *
     * @return a list of player ratings
     */
    public List<Player> processSelectAll() {

        List<Player> players = new ArrayList<>();

        repository.findAll().forEach(players::add);

        return players;
    }

    /**
     * Returns the highest-rated players using the JDBC data access object.
     *
     * @param limit the maximum number of players to return
     * @return a list of the highest-rated players
     */
    public List<Player> processSelectTopPlayers(int limit) {

        WCRatingsDAO dao = new WCRatingsDAO();

        try {
            return dao.selectTopPlayers(limit);
        } finally {
            dao.closeConnection();
        }
    }

    /**
     * Validates a player assessment against the application business rules.
     *
     * @param player the player assessment to validate
     * @throws IllegalArgumentException if a business rule is violated
     */
    public void validatePlayer(Player player) {

        // Validate the assessment date
        if (player.getAssessmentDate() == null
                || player.getAssessmentDate().isBlank()) {

            throw new IllegalArgumentException(
                    "Assessment date is required."
            );
        }

        LocalDate assessmentDate;

        try {
            assessmentDate = LocalDate.parse(player.getAssessmentDate());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Assessment date must be a valid date."
            );
        }
        if (assessmentDate.isAfter(LocalDate.now())) {

            throw new IllegalArgumentException(
                    "Assessment date cannot be in the future."
            );
        }

        // Validate playing time
        if (player.getMinutesPlayed() <= 0) {

            throw new IllegalArgumentException(
                    "Minutes played must be greater than zero."
            );
        }

        // Validate goals
        if (player.getGoals() < 0) {

            throw new IllegalArgumentException(
                    "Goals cannot be negative."
            );
        }

        // Validate assists
        if (player.getAssists() < 0) {

            throw new IllegalArgumentException(
                    "Assists cannot be negative."
            );
        }

        // Validate defensive actions
        if (player.getDefensiveActions() < 0) {

            throw new IllegalArgumentException(
                    "Defensive actions cannot be negative."
            );
        }

        // Validate yellow cards
        if (player.getYellowCards() < 0) {

            throw new IllegalArgumentException(
                    "Yellow cards cannot be negative."
            );
        }

        // Validate red cards
        if (player.getRedCards() < 0) {

            throw new IllegalArgumentException(
                    "Red cards cannot be negative."
            );
        }
    }

    /**
     * Calculates offensive contribution, defensive contribution,
     * penalties, and overall player effectiveness per 90 minutes.
     *
     * @param player the player assessment to calculate
     */
    public void calculatePlayerEffectiveness(Player player) {

        int minutesPlayed = player.getMinutesPlayed();

        double offensiveContribution = 0;
        double defensiveContribution = 0;
        double penalties = 0;
        double playerEffectiveness = 0;

        if (minutesPlayed > 0) {

            // Calculate offensive contribution
            offensiveContribution =
                    ((player.getGoals() * GOALS_WEIGHT)
                            + (player.getAssists() * ASSISTS_WEIGHT))
                            / minutesPlayed * MATCH_MINUTES;

            // Calculate defensive contribution
            defensiveContribution =
                    (player.getDefensiveActions() * DEFENSE_WEIGHT)
                            / minutesPlayed * MATCH_MINUTES;

            // Calculate disciplinary penalties
            penalties =
                    ((player.getYellowCards() * YELLOW_CARDS_WEIGHT)
                            + (player.getRedCards() * RED_CARDS_WEIGHT))
                            / minutesPlayed * MATCH_MINUTES;

            // Calculate overall player effectiveness
            playerEffectiveness =
                    offensiveContribution
                            + defensiveContribution
                            - penalties;
        }

        player.setOffensiveContribution(offensiveContribution);
        player.setDefensiveContribution(defensiveContribution);
        player.setPenalties(penalties);
        player.setPlayerEffectiveness(playerEffectiveness);
    }

    /**
     * Validates, calculates, and saves a player assessment.
     *
     * @param player the player assessment to save
     * @return the saved player assessment
     * @throws IllegalArgumentException if a business rule is violated
     */
    public Player processSave(Player player) {

        validatePlayer(player);

        calculatePlayerEffectiveness(player);

        return repository.save(player);
    }

    /**
     * Finds a player assessment using its unique identifier.
     *
     * @param id the player assessment ID
     * @return the matching player assessment or null if not found
     */
    public Player processFindById(int id) {

        return repository.findById(id).orElse(null);
    }

    /**
     * Deletes a player assessment using its unique identifier.
     *
     * @param id the player assessment ID
     */
    public void processDelete(int id) {

        repository.deleteById(id);
    }
}