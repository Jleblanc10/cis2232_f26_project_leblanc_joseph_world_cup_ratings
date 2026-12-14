package ca.hccis.wc.dao;

import ca.hccis.wc.entity.Player;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.ResourceBundle;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Handles database access for World Cup player effectiveness ratings
 * using JDBC.
 * Retrieves player assessments, calculates effectiveness ratings,
 * and provides sorted report results.
 *
 * @author Joseph LeBlanc
 * Date: 2026/10/25
 */
public class WCRatingsDAO {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(WCRatingsDAO.class);

    // Player effectiveness calculation weights
    private static final double GOALS_WEIGHT = 1.0;
    private static final double ASSISTS_WEIGHT = 0.75;
    private static final double DEFENSE_WEIGHT = 0.5;
    private static final double YELLOW_CARDS_WEIGHT = 0.5;
    private static final double RED_CARDS_WEIGHT = 2.0;
    private static final double MATCH_MINUTES = 90.0;

    private Connection conn = null;

    /**
     * Constructs the data access object and establishes a database
     * connection using the application configuration properties.
     */
    public WCRatingsDAO() {

        try {

            ResourceBundle rb =
                    ResourceBundle.getBundle("application");

            String url = rb.getString("spring.datasource.url");
            String username = rb.getString("spring.datasource.username");
            String password = rb.getString("spring.datasource.password");

            conn = DriverManager.getConnection(
                    url,
                    username,
                    password
            );

        } catch (Exception e) {

            LOGGER.error("Error connecting to database", e);
        }
    }

    /**
     * Retrieves all player assessments from the database.
     *
     * @return an ArrayList containing all player assessments,
     *         or an empty list if retrieval fails
     */
    public ArrayList<Player> selectAll() {

        ArrayList<Player> players = new ArrayList<>();

        if (conn == null) {
            LOGGER.error("Database connection is not available.");
            return players;
        }

        String sql = "SELECT * FROM PlayerEffectivenessRatings";

        try (
                Statement statement = conn.createStatement();
                ResultSet rs = statement.executeQuery(sql)
        ) {

            players = loadList(rs);

        } catch (SQLException e) {

            LOGGER.error("Error selecting all player ratings", e);
        }

        return players;
    }

    /**
     * Retrieves player assessments matching the specified player name.
     * Uses a prepared statement to safely supply the search parameter.
     *
     * @param playerName the name of the player to retrieve
     * @return an ArrayList containing matching player assessments
     */
    public ArrayList<Player> selectAllByPlayerName(String playerName) {

        ArrayList<Player> players = new ArrayList<>();

        if (conn == null) {
            LOGGER.error("Database connection is not available.");
            return players;
        }

        String sql = "SELECT * FROM PlayerEffectivenessRatings "
                + "WHERE playerName = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, playerName);

            try (ResultSet rs = ps.executeQuery()) {

                players = loadList(rs);
            }

        } catch (SQLException e) {

            LOGGER.error("Error selecting player ratings by name", e);
        }

        return players;
    }

    /**
     * Retrieves the highest-rated player assessments.
     * Sorts the assessments by effectiveness in descending order
     * and restricts the requested result limit to between 1 and 50.
     *
     * @param limit the maximum number of players to return
     * @return an ArrayList containing the highest-rated players
     */
    public ArrayList<Player> selectTopPlayers(int limit) {

        ArrayList<Player> players = selectAll();

        // Validate the requested result limit
        if (limit < 1) {
            limit = 1;
        } else if (limit > 50) {
            limit = 50;
        }

        // Sort by effectiveness rating, highest first
        players.sort(
                Comparator.comparingDouble(
                        Player::getPlayerEffectiveness
                ).reversed()
        );

        // Restrict the number of returned players
        if (players.size() > limit) {

            return new ArrayList<>(
                    players.subList(0, limit)
            );
        }

        return players;
    }

    /**
     * Converts database records into Player entities.
     * Calculates offensive contribution, defensive contribution,
     * disciplinary penalties, and overall player effectiveness
     * normalized per 90 minutes.
     *
     * @param rs the ResultSet containing player assessment records
     * @return an ArrayList containing the processed player assessments
     * @throws SQLException if an error occurs reading database records
     */
    private ArrayList<Player> loadList(ResultSet rs) throws SQLException {

        ArrayList<Player> players = new ArrayList<>();

        while (rs.next()) {

            Player player = new Player();

            // Retrieve assessment information
            player.setId(rs.getInt("id"));
            player.setAssessmentDate(rs.getString("assessmentDate"));
            player.setCreatedDateTime(rs.getString("createdDateTime"));

            // Retrieve player information
            player.setPlayerName(rs.getString("playerName"));
            player.setCountry(rs.getString("country"));
            player.setPosition(rs.getString("position"));

            // Retrieve player statistics
            int minutesPlayed = rs.getInt("minutesPlayed");
            int goals = rs.getInt("goals");
            int assists = rs.getInt("assists");
            int defensiveActions = rs.getInt("defensiveActions");
            int yellowCards = rs.getInt("yellowCards");
            int redCards = rs.getInt("redCards");

            // Populate player statistics
            player.setMinutesPlayed(minutesPlayed);
            player.setGoals(goals);
            player.setAssists(assists);
            player.setDefensiveActions(defensiveActions);
            player.setYellowCards(yellowCards);
            player.setRedCards(redCards);

            double offensiveContribution = 0;
            double defensiveContribution = 0;
            double penalties = 0;
            double playerEffectiveness = 0;

            // Prevent division by zero
            if (minutesPlayed > 0) {

                // Calculate offensive contribution
                offensiveContribution =
                        ((goals * GOALS_WEIGHT)
                                + (assists * ASSISTS_WEIGHT))
                                / minutesPlayed * MATCH_MINUTES;

                // Calculate defensive contribution
                defensiveContribution =
                        (defensiveActions * DEFENSE_WEIGHT)
                                / minutesPlayed * MATCH_MINUTES;

                // Calculate disciplinary penalties
                penalties =
                        ((yellowCards * YELLOW_CARDS_WEIGHT)
                                + (redCards * RED_CARDS_WEIGHT))
                                / minutesPlayed * MATCH_MINUTES;

                // Calculate overall player effectiveness
                playerEffectiveness =
                        offensiveContribution
                                + defensiveContribution
                                - penalties;
            }

            // Populate calculated values
            player.setOffensiveContribution(offensiveContribution);
            player.setDefensiveContribution(defensiveContribution);
            player.setPenalties(penalties);
            player.setPlayerEffectiveness(playerEffectiveness);

            players.add(player);
        }

        return players;
    }

    /**
     * Closes the database connection if it is currently open.
     * Logs any errors encountered while closing the connection.
     */
    public void closeConnection() {

        try {

            if (conn != null && !conn.isClosed()) {

                conn.close();
            }

        } catch (SQLException e) {

            LOGGER.error("Error closing database connection", e);
        }
    }
}