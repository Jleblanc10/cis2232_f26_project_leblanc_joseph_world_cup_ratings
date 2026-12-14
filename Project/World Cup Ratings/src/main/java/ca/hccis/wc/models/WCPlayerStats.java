package ca.hccis.wc.models;

/**
 * Represents World Cup player statistics retrieved from external
 * JSON and CSV data sources.
 * Stores player information, playing statistics, disciplinary
 * statistics, and the calculated Mini Effectiveness Rating.
 * Date: 2026/12/14
 * @author Joseph LeBlanc
 */
public class WCPlayerStats {

    // Player information
    private String playerName;
    private String country;
    private String position;

    // Player statistics
    private int minutesPlayed;
    private int goals;
    private int assists;
    private int yellowCards;
    private int redCards;

    // Calculated effectiveness rating
    private double effectivenessRating;

    /**
     * Constructs an empty player statistics object.
     */
    public WCPlayerStats() {
    }

    /**
     * Constructs a player statistics object using the supplied
     * player information and statistical values.
     *
     * @param playerName the player's name
     * @param country the country represented by the player
     * @param position the player's playing position
     * @param minutesPlayed the total number of minutes played
     * @param goals the number of goals scored
     * @param assists the number of assists recorded
     * @param yellowCards the number of yellow cards received
     * @param redCards the number of red cards received
     */
    public WCPlayerStats(
            String playerName,
            String country,
            String position,
            int minutesPlayed,
            int goals,
            int assists,
            int yellowCards,
            int redCards) {

        this.playerName = playerName;
        this.country = country;
        this.position = position;
        this.minutesPlayed = minutesPlayed;
        this.goals = goals;
        this.assists = assists;
        this.yellowCards = yellowCards;
        this.redCards = redCards;
    }

    /**
     * Returns the player's name.
     *
     * @return the player name
     */
    public String getPlayerName() {
        return playerName;
    }

    /**
     * Sets the player's name.
     *
     * @param playerName the player name
     */
    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    /**
     * Returns the country represented by the player.
     *
     * @return the player's country
     */
    public String getCountry() {
        return country;
    }

    /**
     * Sets the country represented by the player.
     *
     * @param country the player's country
     */
    public void setCountry(String country) {
        this.country = country;
    }

    /**
     * Returns the player's playing position.
     *
     * @return the player's position
     */
    public String getPosition() {
        return position;
    }

    /**
     * Sets the player's playing position.
     *
     * @param position the player's position
     */
    public void setPosition(String position) {
        this.position = position;
    }

    /**
     * Returns the total number of minutes played.
     *
     * @return the minutes played
     */
    public int getMinutesPlayed() {
        return minutesPlayed;
    }

    /**
     * Sets the total number of minutes played.
     *
     * @param minutesPlayed the minutes played
     */
    public void setMinutesPlayed(int minutesPlayed) {
        this.minutesPlayed = minutesPlayed;
    }

    /**
     * Returns the number of goals scored.
     *
     * @return the number of goals
     */
    public int getGoals() {
        return goals;
    }

    /**
     * Sets the number of goals scored.
     *
     * @param goals the number of goals
     */
    public void setGoals(int goals) {
        this.goals = goals;
    }

    /**
     * Returns the number of assists recorded.
     *
     * @return the number of assists
     */
    public int getAssists() {
        return assists;
    }

    /**
     * Sets the number of assists recorded.
     *
     * @param assists the number of assists
     */
    public void setAssists(int assists) {
        this.assists = assists;
    }

    /**
     * Returns the number of yellow cards received.
     *
     * @return the number of yellow cards
     */
    public int getYellowCards() {
        return yellowCards;
    }

    /**
     * Sets the number of yellow cards received.
     *
     * @param yellowCards the number of yellow cards
     */
    public void setYellowCards(int yellowCards) {
        this.yellowCards = yellowCards;
    }

    /**
     * Returns the number of red cards received.
     *
     * @return the number of red cards
     */
    public int getRedCards() {
        return redCards;
    }

    /**
     * Sets the number of red cards received.
     *
     * @param redCards the number of red cards
     */
    public void setRedCards(int redCards) {
        this.redCards = redCards;
    }

    /**
     * Returns the calculated Mini Effectiveness Rating
     * normalized per 90 minutes.
     *
     * @return the calculated effectiveness rating
     */
    public double getEffectivenessRating() {
        return effectivenessRating;
    }

    /**
     * Sets the calculated Mini Effectiveness Rating
     * normalized per 90 minutes.
     *
     * @param effectivenessRating the calculated effectiveness rating
     */
    public void setEffectivenessRating(double effectivenessRating) {
        this.effectivenessRating = effectivenessRating;
    }
}