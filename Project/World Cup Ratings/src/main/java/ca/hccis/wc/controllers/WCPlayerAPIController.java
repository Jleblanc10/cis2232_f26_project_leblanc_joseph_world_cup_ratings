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

@Controller
public class WCPlayerAPIController {

    private final WCPlayerAPIBO wcPlayerAPIBO;

    // Constructor
    public WCPlayerAPIController(WCPlayerAPIBO wcPlayerAPIBO) {
        this.wcPlayerAPIBO = wcPlayerAPIBO;
    }

    // Display the World Cup API effectiveness report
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

    // Import API player statistics into the database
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

        }

        // Preserve the report filters
        redirectAttributes.addAttribute("limit", limit);
        redirectAttributes.addAttribute("country", country);

        // Return to the report
        return "redirect:/report/reportWCPlayerAPI";
    }
}