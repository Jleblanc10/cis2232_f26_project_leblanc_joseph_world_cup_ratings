package ca.hccis.wc.bo;

import ca.hccis.wc.entity.Player;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for the World Cup player effectiveness calculation.
 *
 * @author Joseph LeBlanc
 */
class WCRatingsBOTest {

    private final WCRatingsBO wcRatingsBO = new WCRatingsBO(null);

    /**
     * Tests player effectiveness for a standard 90-minute match
     * without disciplinary penalties.
     */
    @Test
    void testCalculatePlayerEffectiveness() {

        // Arrange
        Player player = new Player();

        player.setMinutesPlayed(90);
        player.setGoals(2);
        player.setAssists(2);
        player.setDefensiveActions(4);
        player.setYellowCards(0);
        player.setRedCards(0);

        // Act
        wcRatingsBO.calculatePlayerEffectiveness(player);

        // Assert
        assertEquals(3.50, player.getOffensiveContribution(), 0.001);
        assertEquals(2.00, player.getDefensiveContribution(), 0.001);
        assertEquals(0.00, player.getPenalties(), 0.001);
        assertEquals(5.50, player.getPlayerEffectiveness(), 0.001);
    }

    /**
     * Tests player effectiveness with disciplinary penalties
     * and normalization of statistics per 90 minutes.
     */
    @Test
    void testCalculatePlayerEffectivenessWithPenalties() {

        // Arrange
        Player player = new Player();

        player.setMinutesPlayed(180);
        player.setGoals(4);
        player.setAssists(2);
        player.setDefensiveActions(6);
        player.setYellowCards(2);
        player.setRedCards(1);

        // Act
        wcRatingsBO.calculatePlayerEffectiveness(player);

        // Assert
        assertEquals(2.75, player.getOffensiveContribution(), 0.001);
        assertEquals(1.50, player.getDefensiveContribution(), 0.001);
        assertEquals(1.50, player.getPenalties(), 0.001);
        assertEquals(2.75, player.getPlayerEffectiveness(), 0.001);
    }
}