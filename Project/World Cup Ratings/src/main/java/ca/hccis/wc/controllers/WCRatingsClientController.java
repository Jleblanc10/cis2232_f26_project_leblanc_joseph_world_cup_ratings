package ca.hccis.wc.controllers;

import ca.hccis.wc.util.CisUtilityNetwork;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Client controller for accessing the World Cup Player
 * Effectiveness Ratings REST API.
 *
 * @author LeBlanc Joseph
 * @since 2026/12/05
 */
@Controller
@RequestMapping("/client/wcratings")
public class WCRatingsClientController {

    // URL of the World Cup Ratings REST service.
    private static final String API_URL =
            "http://localhost:8080/api/WCRatingsService/v1/players";

    /**
     * Display the REST client page.
     *
     * @param model Model used to pass data to the view.
     * @return REST client view.
     */
    @GetMapping
    public String home(Model model) {

        return "client/wcratings";
    }

    /**
     * Retrieve all player records through the REST API.
     *
     * @param model Model used to pass data to the view.
     * @return REST client view.
     */
    @GetMapping("/all")
    public String getAll(Model model) {

        // Connect to the REST API using the existing network utility.
        String result = CisUtilityNetwork.connectToApi(API_URL);

        // Check whether a response was received.
        if (result == null || result.isBlank()) {
            model.addAttribute("errorMessage",
                    "No player records were returned or the API request failed.");

            return "client/wcratings";
        }

        // Convert the JSON response into a JSON array.
        JSONArray jsonArray = new JSONArray(result);

        // Create a list to hold the returned player records.
        List<Map<String, Object>> players = new ArrayList<>();

        // Process each player contained in the JSON array.
        for (int i = 0; i < jsonArray.length(); i++) {

            JSONObject player = jsonArray.getJSONObject(i);

            players.add(player.toMap());
        }

        // Pass the player records and formatted JSON to the view.
        model.addAttribute("players", players);
        model.addAttribute("jsonResponse", jsonArray.toString(4));
        model.addAttribute("successMessage",
                "Player records successfully retrieved.");

        return "client/wcratings";
    }

    /**
     * Retrieve an individual player through the REST API.
     *
     * @param id Player identifier.
     * @param model Model used to pass data to the view.
     * @return REST client view.
     */
    @GetMapping("/player")
    public String getPlayer(@RequestParam int id, Model model) {

        // Validate the supplied player identifier.
        if (id < 1) {
            model.addAttribute("errorMessage",
                    "Please enter a valid player ID.");

            return "client/wcratings";
        }

        // Connect to the REST API using the supplied ID.
        String result = CisUtilityNetwork.connectToApi(
                API_URL + "/" + id);

        // Check whether a response was received.
        if (result == null || result.isBlank()) {
            model.addAttribute("errorMessage",
                    "Player record was not returned or the API request failed.");

            return "client/wcratings";
        }

        // Convert the JSON response into a JSON object.
        JSONObject player = new JSONObject(result);

        // Create a list containing the individual player.
        List<Map<String, Object>> players = new ArrayList<>();

        players.add(player.toMap());

        // Pass the player record and formatted JSON to the view.
        model.addAttribute("players", players);
        model.addAttribute("jsonResponse", player.toString(4));
        model.addAttribute("successMessage",
                "Player record successfully retrieved.");

        return "client/wcratings";
    }
}