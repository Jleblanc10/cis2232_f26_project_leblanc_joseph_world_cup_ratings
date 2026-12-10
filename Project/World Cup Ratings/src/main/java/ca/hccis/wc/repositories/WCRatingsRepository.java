package ca.hccis.wc.repositories;

import ca.hccis.wc.entity.Player;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

// Handles database operations through Spring Data JPA

@Repository
public interface WCRatingsRepository extends CrudRepository<Player, Integer> {

    // Checks whether an identical statistical assessment already exists.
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
}