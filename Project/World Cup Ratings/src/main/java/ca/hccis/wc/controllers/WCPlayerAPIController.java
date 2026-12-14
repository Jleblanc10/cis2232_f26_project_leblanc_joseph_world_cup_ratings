package ca.hccis.wc.controllers;

import ca.hccis.wc.bo.WCPlayerAPIBO;
import ca.hccis.wc.models.WCPlayerStats;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles requests for displaying external World Cup player statistics
 * and importing selected player assessments into the database.
 * Date: 2026/12/13
 * @author Joseph LeBlanc
 */
@Controller
public class WCPlayerAPIController {

    private final WCPlayerAPIBO wcPlayerAPIBO;

    /**
     * Constructs the controller with the external player
     * statistics business object.
     *
     * @param wcPlayerAPIBO the external player statistics business object
     */
    public WCPlayerAPIController(WCPlayerAPIBO wcPlayerAPIBO) {
        this.wcPlayerAPIBO = wcPlayerAPIBO;
    }

    /**
     * Displays the World Cup API effectiveness report.
     * Retrieves player statistics, populates the country dropdown,
     * and filters the results according to the selected criteria.
     *
     * @param limit the maximum number of players to display
     * @param country the selected country filter
     * @param model the model containing the report information
     * @return the World Cup API report page
     */
    @GetMapping("/report/reportWCPlayerAPI")
    public String reportWCPlayerAPI(
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "All") String country,
            Model model) {

        // Validate the result limit
        if (limit < 1) {
            limit = 1;
        }

        if (limit > 50) {
            limit = 50;
        }

        List<WCPlayerStats> players = new ArrayList<>();
        List<String> countries = new ArrayList<>();

        try {

            // Retrieve and process player statistics
            List<WCPlayerStats> allPlayers =
                    wcPlayerAPIBO.processSelectAll();

            // Populate the country dropdown
            countries = allPlayers.stream()
                    .map(WCPlayerStats::getCountry)
                    .distinct()
                    .sorted()
                    .toList();

            // Filter by country
            for (WCPlayerStats player : allPlayers) {

                if (country.equalsIgnoreCase("All")
                        || player.getCountry()
                        .equalsIgnoreCase(country)) {

                    players.add(player);
                }
            }

            // Limit the number of results
            players = new ArrayList<>(
                    players.subList(
                            0,
                            Math.min(limit, players.size())
                    )
            );

        } catch (IOException e) {

            model.addAttribute(
                    "errorMessage",
                    "Unable to retrieve World Cup API data."
            );

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            model.addAttribute(
                    "errorMessage",
                    "The API request was interrupted."
            );
        }

        // Populate the report model
        model.addAttribute("players", players);
        model.addAttribute("countries", countries);
        model.addAttribute("limit", limit);
        model.addAttribute("country", country);

        return "report/reportWCPlayerAPI";
    }

    /**
     * Imports selected or all displayed external player statistics
     * into the player ratings database.
     * Preserves the report filters and displays the import results.
     *
     * @param limit the maximum number of players displayed
     * @param country the selected country filter
     * @param importType specifies whether to import all or selected players
     * @param selectedPlayers the identifiers of the selected players
     * @param redirectAttributes the attributes and messages retained
     *                           during redirection
     * @return redirects to the World Cup API report page
     */
    @PostMapping("/report/reportWCPlayerAPI/import")
    public String importPlayers(
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "All") String country,
            @RequestParam(defaultValue = "selected") String importType,
            @RequestParam(required = false) List<String> selectedPlayers,
            RedirectAttributes redirectAttributes) {

        // Validate the result limit
        if (limit < 1) {
            limit = 1;
        }

        if (limit > 50) {
            limit = 50;
        }

        try {

            // Retrieve the filtered report results
            List<WCPlayerStats> players =
                    wcPlayerAPIBO.processSelectTopPlayers(
                            limit,
                            country
                    );

            List<WCPlayerStats> playersToImport =
                    new ArrayList<>();

            // Import all displayed results
            if (importType.equalsIgnoreCase("all")) {

                playersToImport.addAll(players);

            } else {

                // Validate player selection
                if (selectedPlayers == null
                        || selectedPlayers.isEmpty()) {

                    redirectAttributes.addFlashAttribute(
                            "errorMessage",
                            "Please select at least one player."
                    );

                    redirectAttributes.addAttribute("limit", limit);
                    redirectAttributes.addAttribute("country", country);

                    return "redirect:/report/reportWCPlayerAPI";
                }

                // Import only selected players
                for (WCPlayerStats player : players) {

                    String playerKey =
                            player.getPlayerName()
                                    + "|"
                                    + player.getCountry();

                    if (selectedPlayers.contains(playerKey)) {
                        playersToImport.add(player);
                    }
                }
            }

            // Save player assessments
            int importedCount =
                    wcPlayerAPIBO.processImportPlayers(
                            playersToImport
                    );

            int skippedCount =
                    playersToImport.size() - importedCount;

            // Display import results
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    importedCount + " player(s) imported. "
                            + skippedCount + " player(s) skipped."
            );

        } catch (IOException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Unable to retrieve player statistics for import."
            );

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "The API request was interrupted."
            );

        } catch (IllegalArgumentException e) {

            // Handle business validation errors
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Import interrupted: " + e.getMessage()
                            + " Some players may have already been imported."
            );
        }

        // Preserve the report filters
        redirectAttributes.addAttribute("limit", limit);
        redirectAttributes.addAttribute("country", country);

        // Return to the report
        return "redirect:/report/reportWCPlayerAPI";
    }
}