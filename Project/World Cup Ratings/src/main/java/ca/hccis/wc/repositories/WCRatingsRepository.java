package ca.hccis.wc.repositories;

import ca.hccis.wc.entity.Player;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Handles database operations for player assessments
 * through Spring Data JPA.
 * Date: 2026/12/13
 * @author Joseph LeBlanc
 */
@Repository
public interface WCRatingsRepository extends CrudRepository<Player, Integer> {

    /**
     * Checks whether an identical statistical assessment already exists.
     *
     * @param playerName the player's name
     * @param country the player's country
     * @param minutesPlayed the number of minutes played
     * @param goals the number of goals scored
     * @param assists the number of assists
     * @param defensiveActions the number of defensive actions
     * @param yellowCards the number of yellow cards
     * @param redCards the number of red cards
     * @return true if an identical assessment exists
     */
    boolean existsByPlayerNameIgnoreCaseAndCountryIgnoreCaseAndMinutesPlayedAndGoalsAndAssistsAndDefensiveActionsAndYellowCardsAndRedCards(
            String playerName,
            String country,
            int minutesPlayed,
            int goals,
            int assists,
            int defensiveActions,
            int yellowCards,
            int redCards
    );

    /**
     * Retrieves player assessments containing the specified player name,
     * ignoring differences in letter case.
     *
     * @param playerName the player name or partial name to search for
     * @return a list of matching player assessments
     */
    List<Player> findByPlayerNameContainingIgnoreCase(String playerName);
}