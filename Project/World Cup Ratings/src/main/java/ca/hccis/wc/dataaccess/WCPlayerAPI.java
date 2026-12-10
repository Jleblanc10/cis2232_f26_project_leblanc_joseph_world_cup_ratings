package ca.hccis.wc.dataaccess;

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
import ca.hccis.wc.models.WCPlayerStats;

// Import WCPlayerStats from the models package.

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

    // Constructor
    public WCPlayerAPI() {

        httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();

        objectMapper = new ObjectMapper();
    }

    // Retrieve data from an external source
    private String retrieveData(String url, String contentType)
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(20))
                .header("Accept", contentType)
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new IOException(
                    "Request failed. HTTP status: "
                            + response.statusCode()
            );
        }

        return response.body();
    }

    // Retrieve goal scorers from the JSON API
    public List<WCPlayerStats> retrieveScorers()
            throws IOException, InterruptedException {

        List<WCPlayerStats> players = new ArrayList<>();

        String response = retrieveData(
                SCORERS_URL,
                "application/json"
        );

        JsonNode root = objectMapper.readTree(response);

        if (!root.path("ok").asBoolean()
                || !root.path("scorers").isArray()) {

            throw new IOException("Invalid scorers response.");
        }

        JsonNode scorers = root.path("scorers");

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

    // Retrieve country names and their corresponding team IDs
    public Map<Integer, String> retrieveTeams()
            throws IOException, InterruptedException {

        Map<Integer, String> teams = new HashMap<>();

        String response = retrieveData(
                TEAMS_URL,
                "text/csv"
        );

        try (CSVParser parser = createCSVParser(response)) {

            for (CSVRecord record : parser) {

                int teamId = Integer.parseInt(
                        record.get("team_id")
                );

                String country = record.get("team_name");

                teams.put(teamId, country);
            }
        }

        return teams;
    }

    // Retrieve supplementary player statistics
    public List<WCPlayerStats> retrievePlayerStats()
            throws IOException, InterruptedException {

        List<WCPlayerStats> players = new ArrayList<>();

        Map<Integer, String> teams = retrieveTeams();

        String response = retrieveData(
                PLAYERS_URL,
                "text/csv"
        );

        try (CSVParser parser = createCSVParser(response)) {

            for (CSVRecord record : parser) {

                int teamId = Integer.parseInt(
                        record.get("team_id")
                );

                String country = teams.get(teamId);

                if (country == null) {
                    continue;
                }

                WCPlayerStats player = new WCPlayerStats();

                player.setPlayerName(
                        record.get("player_name")
                );

                player.setCountry(country);

                player.setPosition(
                        record.get("position")
                );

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

    // Create a CSV parser using the column headers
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