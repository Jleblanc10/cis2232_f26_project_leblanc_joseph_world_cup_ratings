package ca.hccis.wc.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

/**
 * Represents a World Cup player effectiveness assessment.
 * Stores player information, assessment details, playing statistics,
 * and calculated effectiveness values.
 *
 * @author Joseph LeBlanc
 * @since 2026-11-20
 */
@Entity
@Table(name = "PlayerEffectivenessRatings")
public class Player {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotBlank(message = "Assessment date is required")
    private String assessmentDate;

    private String createdDateTime;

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

    // Calculated effectiveness values
    private double offensiveContribution;
    private double defensiveContribution;
    private double penalties;
    private double playerEffectiveness;

    /**
     * Constructs an empty player assessment.
     */
    public Player() {
    }

    /**
     * Returns the unique assessment identifier.
     *
     * @return the assessment ID
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the unique assessment identifier.
     *
     * @param id the assessment ID
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Returns the assessment date.
     *
     * @return the assessment date
     */
    public String getAssessmentDate() {
        return assessmentDate;
    }

    /**
     * Sets the assessment date.
     *
     * @param assessmentDate the assessment date
     */
    public void setAssessmentDate(String assessmentDate) {
        this.assessmentDate = assessmentDate;
    }

    /**
     * Returns the date and time the assessment was created.
     *
     * @return the creation date and time
     */
    public String getCreatedDateTime() {
        return createdDateTime;
    }

    /**
     * Sets the date and time the assessment was created.
     *
     * @param createdDateTime the creation date and time
     */
    public void setCreatedDateTime(String createdDateTime) {
        this.createdDateTime = createdDateTime;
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
     * Returns the number of defensive actions recorded.
     *
     * @return the number of defensive actions
     */
    public int getDefensiveActions() {
        return defensiveActions;
    }

    /**
     * Sets the number of defensive actions recorded.
     *
     * @param defensiveActions the number of defensive actions
     */
    public void setDefensiveActions(int defensiveActions) {
        this.defensiveActions = defensiveActions;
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
     * Returns the calculated offensive contribution per 90 minutes.
     *
     * @return the offensive contribution
     */
    public double getOffensiveContribution() {
        return offensiveContribution;
    }

    /**
     * Sets the calculated offensive contribution per 90 minutes.
     *
     * @param offensiveContribution the offensive contribution
     */
    public void setOffensiveContribution(double offensiveContribution) {
        this.offensiveContribution = offensiveContribution;
    }

    /**
     * Returns the calculated defensive contribution per 90 minutes.
     *
     * @return the defensive contribution
     */
    public double getDefensiveContribution() {
        return defensiveContribution;
    }

    /**
     * Sets the calculated defensive contribution per 90 minutes.
     *
     * @param defensiveContribution the defensive contribution
     */
    public void setDefensiveContribution(double defensiveContribution) {
        this.defensiveContribution = defensiveContribution;
    }

    /**
     * Returns the calculated disciplinary penalties per 90 minutes.
     *
     * @return the disciplinary penalties
     */
    public double getPenalties() {
        return penalties;
    }

    /**
     * Sets the calculated disciplinary penalties per 90 minutes.
     *
     * @param penalties the disciplinary penalties
     */
    public void setPenalties(double penalties) {
        this.penalties = penalties;
    }

    /**
     * Returns the calculated overall player effectiveness per 90 minutes.
     *
     * @return the player effectiveness rating
     */
    public double getPlayerEffectiveness() {
        return playerEffectiveness;
    }

    /**
     * Sets the calculated overall player effectiveness per 90 minutes.
     *
     * @param playerEffectiveness the player effectiveness rating
     */
    public void setPlayerEffectiveness(double playerEffectiveness) {
        this.playerEffectiveness = playerEffectiveness;
    }
}