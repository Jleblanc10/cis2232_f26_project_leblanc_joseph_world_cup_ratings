package ca.hccis.wc.bo;

import ca.hccis.wc.entity.Player;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for World Cup player effectiveness calculations.
 *
 * @author LeBlanc Joseph
 * @since 2026-12-05
 */
class WCRatingsBOTest {

    /**
     * Tests the effectiveness calculation using mixed values.
     */
    @Test
    void calculatePlayerEffectiveness_mixedValues() {

        WCRatingsBO bo = new WCRatingsBO(null);

        Player player = new Player();

        player.setMinutesPlayed(90);
        player.setGoals(3);
        player.setAssists(2);
        player.setDefensiveActions(4);
        player.setYellowCards(1);
        player.setRedCards(0);

        bo.calculatePlayerEffectiveness(player);

        Assertions.assertEquals(
                4.5, player.getOffensiveContribution(), 0.0001);

        Assertions.assertEquals(
                2.0, player.getDefensiveContribution(), 0.0001);

        Assertions.assertEquals(
                0.5, player.getPenalties(), 0.0001);

        Assertions.assertEquals(
                6.0, player.getPlayerEffectiveness(), 0.0001);
    }

    /**
     * Tests that zero minutes played does not cause
     * a division-by-zero calculation.
     */
    @Test
    void calculatePlayerEffectiveness_zeroMinutesReturnsZero() {

        WCRatingsBO bo = new WCRatingsBO(null);

        Player player = new Player();

        player.setMinutesPlayed(0);
        player.setGoals(3);
        player.setAssists(2);
        player.setDefensiveActions(4);
        player.setYellowCards(1);
        player.setRedCards(0);

        bo.calculatePlayerEffectiveness(player);

        Assertions.assertEquals(
                0.0, player.getOffensiveContribution(), 0.0001);

        Assertions.assertEquals(
                0.0, player.getDefensiveContribution(), 0.0001);

        Assertions.assertEquals(
                0.0, player.getPenalties(), 0.0001);

        Assertions.assertEquals(
                0.0, player.getPlayerEffectiveness(), 0.0001);
    }
}