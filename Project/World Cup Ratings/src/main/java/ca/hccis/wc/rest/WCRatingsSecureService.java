package ca.hccis.wc.rest;

import ca.hccis.wc.bo.WCRatingsBO;
import ca.hccis.wc.entity.Player;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Secured REST service for accessing World Cup Player
 *
 * @author LeBlanc Joseph
 * @since 2026/12/05
 */
@RestController
@RequestMapping("/apisecure/v1/players")
public class WCRatingsSecureService {

    private final WCRatingsBO wcRatingsBO;

    /**
     * Constructor for dependency injection.
     *
     * @param wcRatingsBO World Cup Ratings business object.
     */
    public WCRatingsSecureService(WCRatingsBO wcRatingsBO) {
        this.wcRatingsBO = wcRatingsBO;
    }
    
    @GetMapping
    @PreAuthorize("@securityHelper.hasAllowedEmail(authentication.principal)")
    public ResponseEntity<List<Player>> getAll() {

        // Retrieve all player records.
        List<Player> players = wcRatingsBO.processSelectAll();

        // Return HTTP 204 if no records exist.
        if (players.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        // Return HTTP 200 with the player records.
        return ResponseEntity.ok(players);
    }
}