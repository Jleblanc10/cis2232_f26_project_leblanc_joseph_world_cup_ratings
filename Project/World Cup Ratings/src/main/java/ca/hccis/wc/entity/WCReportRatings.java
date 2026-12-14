package ca.hccis.wc.entity;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the parameters and results of a World Cup player
 * effectiveness ratings report.
 * Stores the requested player limit and the resulting list
 * of player assessments.
 * Date: 2026/12/14
 * @author Joseph LeBlanc
 */
public class WCReportRatings {

    // Default number of players to display
    private int limit = 10;

    // Player assessments included in the report
    private List<Player> players = new ArrayList<>();

    /**
     * Constructs an empty report with a default player limit of 10.
     */
    public WCReportRatings() {
    }

    /**
     * Returns the maximum number of players to display in the report.
     *
     * @return the requested player limit
     */
    public int getLimit() {
        return limit;
    }

    /**
     * Sets the maximum number of players to display in the report.
     *
     * @param limit the requested player limit
     */
    public void setLimit(int limit) {
        this.limit = limit;
    }

    /**
     * Returns the player assessments included in the report.
     *
     * @return the list of player assessments
     */
    public List<Player> getPlayers() {
        return players;
    }

    /**
     * Sets the player assessments included in the report.
     *
     * @param players the list of player assessments
     */
    public void setPlayers(List<Player> players) {
        this.players = players;
    }
}