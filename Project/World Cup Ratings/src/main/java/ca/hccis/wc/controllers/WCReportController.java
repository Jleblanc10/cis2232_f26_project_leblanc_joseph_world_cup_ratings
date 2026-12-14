package ca.hccis.wc.controllers;

import ca.hccis.wc.bo.WCRatingsBO;
import ca.hccis.wc.entity.WCReportRatings;
import ca.hccis.wc.entity.Player;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Handles requests for generating World Cup player effectiveness
 * reports and exporting the report results to a text file.
 * Date 2026/12/13
 * @author Joseph LeBlanc
 */
@Controller
public class WCReportController {

    // Report export location
    private static final Path REPORT_DIRECTORY =
            Path.of("C:/cis2232");

    private static final String REPORT_FILE =
            "WorldCupPlayerEffectivenessRatings.txt";

    private final WCRatingsBO wcRatingsBO;

    /**
     * Constructs the report controller with the player ratings
     * business object.
     *
     * @param wcRatingsBO the player ratings business object
     */
    public WCReportController(WCRatingsBO wcRatingsBO) {
        this.wcRatingsBO = wcRatingsBO;
    }

    /**
     * Displays the player effectiveness report form.
     *
     * @param model the model containing the report parameters
     * @return the player effectiveness report page
     */
    @GetMapping("/report/reportWCRatings")
    public String showReport(Model model) {

        model.addAttribute(
                "wcReportRatings",
                new WCReportRatings()
        );

        return "report/reportWCRatings";
    }

    /**
     * Handles the report form submission by validating the requested
     * player limit, retrieving the highest-rated players through
     * the business object, exporting the results to a text file,
     * and returning the completed report to the Thymeleaf view.
     *
     * @param wcReportRatings the report parameters and results
     * @param model the model containing the report information
     * @return the completed player effectiveness report page
     */
    @PostMapping("/report/reportWCRatings")
    public String generateReport(
            @ModelAttribute("wcReportRatings")
            WCReportRatings wcReportRatings,
            Model model) {

        int limit = wcReportRatings.getLimit();

        // Validate the requested player limit
        if (limit < 1) {
            limit = 1;
        } else if (limit > 50) {
            limit = 50;
        }

        wcReportRatings.setLimit(limit);

        // Retrieve the highest-rated players
        wcReportRatings.setPlayers(
                wcRatingsBO.processSelectTopPlayers(limit)
        );

        try {

            // Export the report results
            writeReportToFile(wcReportRatings);

            model.addAttribute(
                    "exportMessage",
                    "Report successfully saved to "
                            + REPORT_DIRECTORY.resolve(REPORT_FILE)
            );

        } catch (IOException e) {

            model.addAttribute(
                    "exportMessage",
                    "Unable to save the report: " + e.getMessage()
            );
        }

        model.addAttribute("wcReportRatings", wcReportRatings);

        return "report/reportWCRatings";
    }

    /**
     * Writes the generated player effectiveness report to a text file.
     * Includes the generation date and time, number of players,
     * player names, countries, positions, and effectiveness ratings.
     * Creates the report directory if it does not already exist.
     *
     * @param wcReportRatings the report containing the player results
     * @throws IOException if the report directory or file
     *                     cannot be created or written
     */
    private void writeReportToFile(
            WCReportRatings wcReportRatings) throws IOException {

        // Create the report directory if required
        Files.createDirectories(REPORT_DIRECTORY);

        Path filePath = REPORT_DIRECTORY.resolve(REPORT_FILE);

        System.out.println("Working directory: "
                + System.getProperty("user.dir"));

        System.out.println("Report location: "
                + filePath.toAbsolutePath());

        StringBuilder report = new StringBuilder();

        // Report title
        report.append("WORLD CUP PLAYER EFFECTIVENESS RATINGS\n");
        report.append("=======================================\n\n");

        // Report generation date and time
        report.append("Report Generated: ");
        report.append(LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
        ));
        report.append("\n");

        // Number of players displayed
        report.append("Players Displayed: ");
        report.append(wcReportRatings.getPlayers().size());
        report.append("\n\n");

        // Report column headings
        report.append(String.format(
                "%-25s %-20s %-10s %15s%n",
                "Player Name",
                "Country",
                "Position",
                "Effectiveness"
        ));

        report.append(
                "--------------------------------------------------------------------------\n"
        );

        // Populate the report with player statistics
        for (Player player : wcReportRatings.getPlayers()) {

            report.append(String.format(
                    "%-25s %-20s %-10s %15.2f%n",
                    player.getPlayerName(),
                    player.getCountry(),
                    player.getPosition(),
                    player.getPlayerEffectiveness()
            ));
        }

        // Write the completed report to the text file
        Files.writeString(
                filePath,
                report.toString(),
                StandardCharsets.UTF_8
        );

        System.out.println("Report successfully written.");
    }
}