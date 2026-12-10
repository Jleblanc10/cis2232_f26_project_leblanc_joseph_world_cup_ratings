package ca.hccis.wc.models;

public class WCPlayerStats {

    private String playerName;
    private String country;
    private String position;

    private int minutesPlayed;
    private int goals;
    private int assists;
    private int yellowCards;
    private int redCards;

    private double effectivenessRating;

    // Default constructor
    public WCPlayerStats() {
    }

    // Parameterized constructor
    public WCPlayerStats(String playerName,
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

    // Getters and setters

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

    public double getEffectivenessRating() {
        return effectivenessRating;
    }

    public void setEffectivenessRating(double effectivenessRating) {
        this.effectivenessRating = effectivenessRating;
    }
}