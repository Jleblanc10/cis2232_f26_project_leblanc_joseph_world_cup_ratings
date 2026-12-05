package ca.hccis.wc.graphql;

import ca.hccis.wc.entity.Player;
import jakarta.validation.constraints.*;

/**
 * Input class for World Cup player ratings submitted through GraphQL.
 * Converts GraphQL input into a Player entity for processing.
 *
 *
 * @author LeBlanc Joseph
 * @since 2026-12-04
 */
public class PlayerInput {

    @NotBlank(message = "Assessment date is required")
    private String assessmentDate;

    @NotBlank(message = "Player name is required")
    private String playerName;

    @NotBlank(message = "Country is required")
    private String country;

    @NotBlank(message = "Position is required")
    private String position;

    @Min(value = 1, message = "Minutes played must be greater than zero")
    private int minutesPlayed;

    @Min(value = 0, message = "Goals cannot be negative")
    private int goals;

    @Min(value = 0, message = "Assists cannot be negative")
    private int assists;

    @Min(value = 0, message = "Defensive actions cannot be negative")
    private int defensiveActions;

    @Min(value = 0, message = "Yellow cards cannot be negative")
    private int yellowCards;

    @Min(value = 0, message = "Red cards cannot be negative")
    private int redCards;
    
    public PlayerInput() {
    }

    /**
     * Converts the GraphQL input into a Player entity.
     * Calculated values are assigned by WCRatingsBO.
     *
     * @return Player entity containing the submitted data
     */
    public Player toEntity() {

        Player player = new Player();

        player.setAssessmentDate(assessmentDate);
        player.setPlayerName(playerName);
        player.setCountry(country);
        player.setPosition(position);
        player.setMinutesPlayed(minutesPlayed);
        player.setGoals(goals);
        player.setAssists(assists);
        player.setDefensiveActions(defensiveActions);
        player.setYellowCards(yellowCards);
        player.setRedCards(redCards);

        return player;
    }

    // Getters and setters

    public String getAssessmentDate() {
        return assessmentDate;
    }

    public void setAssessmentDate(String assessmentDate) {
        this.assessmentDate = assessmentDate;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public int getMinutesPlayed() {
        return minutesPlayed;
    }

    public void setMinutesPlayed(int minutesPlayed) {
        this.minutesPlayed = minutesPlayed;
    }

    public int getGoals() {
        return goals;
    }

    public void setGoals(int goals) {
        this.goals = goals;
    }

    public int getAssists() {
        return assists;
    }

    public void setAssists(int assists) {
        this.assists = assists;
    }

    public int getDefensiveActions() {
        return defensiveActions;
    }

    public void setDefensiveActions(int defensiveActions) {
        this.defensiveActions = defensiveActions;
    }

    public int getYellowCards() {
        return yellowCards;
    }

    public void setYellowCards(int yellowCards) {
        this.yellowCards = yellowCards;
    }

    public int getRedCards() {
        return redCards;
    }

    public void setRedCards(int redCards) {
        this.redCards = redCards;
    }
}