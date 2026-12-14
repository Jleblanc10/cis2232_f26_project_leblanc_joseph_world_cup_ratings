package ca.hccis.wc.controllers;

import ca.hccis.wc.bo.WCRatingsBO;
import ca.hccis.wc.entity.Player;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

/**
 * Handles requests for displaying, adding, editing,
 * and deleting World Cup player assessments.
 * Date 2026/12/13
 * @author Joseph LeBlanc
 */
@Controller
@RequestMapping("/wcratings")
public class WCRatingsController {

    private final WCRatingsBO wcRatingsBO;

    /**
     * Constructs the controller with the player ratings business object.
     *
     * @param wcRatingsBO the player ratings business object
     */
    public WCRatingsController(WCRatingsBO wcRatingsBO) {
        this.wcRatingsBO = wcRatingsBO;
    }

    /**
     * Displays all player ratings.
     *
     * @param model the model containing the player ratings
     * @return the player ratings list page
     */
    @GetMapping
    public String list(Model model) {

        model.addAttribute("players", wcRatingsBO.processSelectAll());

        return "wcratings/list";
    }

    /**
     * Displays the add-player form.
     *
     * @param model the model containing the new player assessment
     * @return the add-player page
     */
    @GetMapping("/add")
    public String add(Model model) {

        model.addAttribute("player", new Player());

        return "wcratings/add";
    }

    /**
     * Validates and saves a new player assessment.
     *
     * @param player the player assessment submitted by the user
     * @param bindingResult the validation results
     * @return the add-player page if validation fails,
     *         otherwise redirects to the player ratings list
     */
    @PostMapping("/add")
    public String addSubmit(
            @Valid @ModelAttribute("player") Player player,
            BindingResult bindingResult) {

        // Check Spring validation results
        if (bindingResult.hasErrors()) {
            return "wcratings/add";
        }

        // Validate business rules and save the player assessment
        try {

            wcRatingsBO.processSave(player);

        } catch (IllegalArgumentException e) {

            bindingResult.reject(
                    "businessValidation",
                    e.getMessage()
            );

            return "wcratings/add";
        }

        return "redirect:/wcratings";
    }

    /**
     * Displays the edit-player form for an existing assessment.
     *
     * @param id the player assessment ID
     * @param model the model containing the player assessment
     * @return the edit-player page or the player ratings list
     *         if the assessment does not exist
     */
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable int id, Model model) {

        Player player = wcRatingsBO.processFindById(id);

        // Return to the list if the assessment does not exist
        if (player == null) {
            return "redirect:/wcratings";
        }

        model.addAttribute("player", player);

        return "wcratings/edit";
    }

    /**
     * Validates and saves changes to an existing player assessment.
     *
     * @param id the player assessment ID
     * @param player the updated player assessment
     * @param bindingResult the validation results
     * @return the edit-player page if validation fails,
     *         otherwise redirects to the player ratings list
     */
    @PostMapping("/edit/{id}")
    public String editSubmit(
            @PathVariable int id,
            @Valid @ModelAttribute("player") Player player,
            BindingResult bindingResult) {

        player.setId(id);

        // Check Spring validation results
        if (bindingResult.hasErrors()) {
            return "wcratings/edit";
        }

        // Validate business rules and save the updated assessment
        try {

            wcRatingsBO.processSave(player);

        } catch (IllegalArgumentException e) {

            bindingResult.reject(
                    "businessValidation",
                    e.getMessage()
            );

            return "wcratings/edit";
        }

        return "redirect:/wcratings";
    }

    /**
     * Deletes an existing player assessment.
     *
     * @param id the player assessment ID
     * @return redirects to the player ratings list
     */
    @PostMapping("/delete/{id}")
    public String delete(@PathVariable int id) {

        wcRatingsBO.processDelete(id);

        return "redirect:/wcratings";
    }
}