package ca.hccis.wc.rest;

import ca.hccis.wc.bo.WCRatingsBO;
import ca.hccis.wc.entity.Player;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

/**
 * REST service for accessing World Cup player effectiveness ratings.
 *
 * Provides functionality to retrieve, add, update and delete
 * player ratings using HTTP requests.
 *
 * @author LeBlanc Joseph
 * @since 2026-12-04
 */
@RestController
@RequestMapping("/api/WCRatingsService/v1/players")
public class WCRatingsService {

    private final WCRatingsBO wcRatingsBO;

    /**
     * Constructor used for dependency injection.
     */
    public WCRatingsService(WCRatingsBO wcRatingsBO) {
        this.wcRatingsBO = wcRatingsBO;
    }

    /**
     * Returns all player ratings.
     */
    @GetMapping
    public ResponseEntity<List<Player>> getAll() {

        List<Player> players = wcRatingsBO.processSelectAll();

        if (players.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(players);
    }

    /**
     * Returns an individual player rating by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Player> getById(
            @PathVariable int id) {

        Player player = wcRatingsBO.processFindById(id);

        if (player == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(player);
    }

    /**
     * Creates a new player rating.
     *
     * Invalid data returns HTTP 400 Bad Request.
     */
    @PostMapping
    public ResponseEntity<Player> create(
            @Valid @RequestBody Player player) {

        // Ensure a new record is created.
        player.setId(0);

        // Calculate effectiveness and save the player.
        Player saved = wcRatingsBO.processSave(player);

        // Location of the newly created record.
        URI location = URI.create(
                "/api/WCRatingsService/v1/players/"
                        + saved.getId()
        );

        return ResponseEntity.created(location).body(saved);
    }

    /**
     * Updates an existing player rating.
     */
    @PutMapping("/{id}")
    public ResponseEntity<Player> update(
            @PathVariable int id,
            @Valid @RequestBody Player player) {

        Player existing = wcRatingsBO.processFindById(id);

        // Prevent updating a nonexistent record.
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }

        // Use the ID supplied in the URL.
        player.setId(id);

        // Preserve the original creation date.
        player.setCreatedDateTime(
                existing.getCreatedDateTime()
        );

        // Recalculate effectiveness and save changes.
        Player saved = wcRatingsBO.processSave(player);

        return ResponseEntity.ok(saved);
    }

    /**
     * Deletes an existing player rating.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable int id) {

        Player player = wcRatingsBO.processFindById(id);

        if (player == null) {
            return ResponseEntity.notFound().build();
        }

        wcRatingsBO.processDelete(id);

        return ResponseEntity.noContent().build();
    }
}