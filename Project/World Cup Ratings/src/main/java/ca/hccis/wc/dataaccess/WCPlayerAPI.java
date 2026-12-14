package ca.hccis.wc.dataaccess;

import ca.hccis.wc.models.WCPlayerStats;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Handles external data access for World Cup player statistics.
 * Retrieves goal scorers from a JSON API and supplementary
 * player and team statistics from CSV data sources.
 * Date: 2026/12/14
 * @author Joseph LeBlanc
 */
@Component
public class WCPlayerAPI {

    // External data sources
    private static final String SCORERS_URL =
            "https://wcup2026.org/api/data.php?action=scorers";

    private static final String PLAYERS_URL =
            "https://huggingface.co/datasets/Mominullptr/"
                    + "fifa-world-cup-2026-dataset/resolve/main/player_stats.csv";

    private static final String TEAMS_URL =
            "https://huggingface.co/datasets/Mominullptr/"
                    + "fifa-world-cup-2026-dataset/resolve/main/teams.csv";

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    /**
     * Constructs the external data access object.
     * Configures the HTTP client with a connection timeout
     * and redirect handling, and initializes the JSON parser.
     */
    public WCPlayerAPI() {

        httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();

        objectMapper = new ObjectMapper();
    }

    /**
     * Retrieves data from an external source using an HTTP GET request.
     * Applies a request timeout and verifies that the response
     * has a successful HTTP status code of 200.
     *
     * @param url the URL of the external data source
     * @param contentType the expected response content type
     * @return the response body as a string
     * @throws IOException if the request fails or returns
     *                     an unexpected HTTP status code
     * @throws InterruptedException if the request is interrupted
     */
    private String retrieveData(String url, String contentType)
            throws IOException, InterruptedException {

        // Configure the HTTP request
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(20))
                .header("Accept", contentType)
                .GET()
                .build();

        // Send the request and retrieve the response
        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        // Validate the HTTP response status
        if (response.statusCode() != 200) {

            throw new IOException(
                    "Request failed. HTTP status: "
                            + response.statusCode()
            );
        }

        return response.body();
    }

    /**
     * Retrieves World Cup goal scorer statistics from the JSON API.
     * Validates the response structure and extracts player names,
     * countries, and goal counts.
     *
     * @return a list of World Cup goal scorers
     * @throws IOException if the request fails or the JSON
     *                     response is invalid
     * @throws InterruptedException if the request is interrupted
     */
    public List<WCPlayerStats> retrieveScorers()
            throws IOException, InterruptedException {

        List<WCPlayerStats> players = new ArrayList<>();

        // Retrieve the JSON response
        String response = retrieveData(
                SCORERS_URL,
                "application/json"
        );

        // Parse the JSON response
        JsonNode root = objectMapper.readTree(response);

        // Validate the expected response structure
        if (!root.path("ok").asBoolean()
                || !root.path("scorers").isArray()) {

            throw new IOException("Invalid scorers response.");
        }

        JsonNode scorers = root.path("scorers");

        // Convert JSON records into player statistics
        for (JsonNode scorer : scorers) {

            WCPlayerStats player = new WCPlayerStats();

            player.setPlayerName(
                    scorer.path("name").asText()
            );

            player.setCountry(
                    scorer.path("team").asText()
            );

            player.setGoals(
                    scorer.path("goals").asInt()
            );

            players.add(player);
        }

        return players;
    }

    /**
     * Retrieves team information from the external CSV data source.
     * Associates each team identifier with its corresponding country.
     *
     * @return a map containing team identifiers and country names
     * @throws IOException if the request or CSV parsing fails
     * @throws InterruptedException if the request is interrupted
     * @throws NumberFormatException if a team identifier is invalid
     */
    public Map<Integer, String> retrieveTeams()
            throws IOException, InterruptedException {

        Map<Integer, String> teams = new HashMap<>();

        // Retrieve the team CSV data
        String response = retrieveData(
                TEAMS_URL,
                "text/csv"
        );

        // Parse the team records
        try (CSVParser parser = createCSVParser(response)) {

            for (CSVRecord record : parser) {

                int teamId = Integer.parseInt(
                        record.get("team_id")
                );

                String country = record.get("team_name");

                // Associate the team identifier with its country
                teams.put(teamId, country);
            }
        }

        return teams;
    }

    /**
     * Retrieves supplementary World Cup player statistics
     * from the external CSV data source.
     * Associates players with their countries using team identifiers.
     * Skips records that do not have a matching team.
     *
     * @return a list of supplementary player statistics
     * @throws IOException if the request or CSV parsing fails
     * @throws InterruptedException if the request is interrupted
     * @throws NumberFormatException if a numeric CSV value is invalid
     */
    public List<WCPlayerStats> retrievePlayerStats()
            throws IOException, InterruptedException {

        List<WCPlayerStats> players = new ArrayList<>();

        // Retrieve team identifiers and country names
        Map<Integer, String> teams = retrieveTeams();

        // Retrieve the player statistics CSV data
        String response = retrieveData(
                PLAYERS_URL,
                "text/csv"
        );

        // Parse the player statistics
        try (CSVParser parser = createCSVParser(response)) {

            for (CSVRecord record : parser) {

                int teamId = Integer.parseInt(
                        record.get("team_id")
                );

                String country = teams.get(teamId);

                // Skip records without a matching country
                if (country == null) {
                    continue;
                }

                WCPlayerStats player = new WCPlayerStats();

                // Populate player information
                player.setPlayerName(
                        record.get("player_name")
                );

                player.setCountry(country);

                player.setPosition(
                        record.get("position")
                );

                // Populate playing statistics
                player.setMinutesPlayed(
                        Integer.parseInt(
                                record.get("minutes_played")
                        )
                );

                player.setGoals(
                        Integer.parseInt(
                                record.get("goals")
                        )
                );

                player.setAssists(
                        Integer.parseInt(
                                record.get("assists")
                        )
                );

                // Populate disciplinary statistics
                player.setYellowCards(
                        Integer.parseInt(
                                record.get("yellow_cards")
                        )
                );

                player.setRedCards(
                        Integer.parseInt(
                                record.get("red_cards")
                        )
                );

                players.add(player);
            }
        }

        return players;
    }

    /**
     * Creates a CSV parser configured to use the first record
     * as the column headers.
     * Ignores empty lines and removes unnecessary whitespace
     * from CSV values.
     *
     * @param response the CSV data to parse
     * @return the configured CSV parser
     * @throws IOException if the CSV parser cannot be created
     */
    private CSVParser createCSVParser(String response)
            throws IOException {

        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setIgnoreEmptyLines(true)
                .setTrim(true)
                .get();

        return format.parse(new StringReader(response));
    }
}