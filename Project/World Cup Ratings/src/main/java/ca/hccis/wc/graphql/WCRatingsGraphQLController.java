package ca.hccis.wc.graphql;

import ca.hccis.wc.bo.WCRatingsBO;
import ca.hccis.wc.entity.Player;
import jakarta.validation.Valid;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

/**
 * GraphQL controller for World Cup player effectiveness ratings.
 * Provides queries and mutations basic CRUD.
 *
 * @author LeBlanc Joseph
 * @since 2026-12-04
 */
@Controller
public class WCRatingsGraphQLController {

    private final WCRatingsBO wcRatingsBO;

    /**
     * Constructor used for dependency injection.
     */
    public WCRatingsGraphQLController(WCRatingsBO wcRatingsBO) {
        this.wcRatingsBO = wcRatingsBO;
    }

    /**
     * Returns all player ratings.
     */
    @QueryMapping
    public List<Player> players() {

        return wcRatingsBO.processSelectAll();
    }

    /**
     * Returns an individual player rating by ID.
     */
    @QueryMapping
    public Player playerById(@Argument int id) {

        return wcRatingsBO.processFindById(id);
    }

    /**
     * Creates a new player rating.
     */
    @MutationMapping
    public Player createPlayer(@Valid @Argument PlayerInput input) {

        Player player = input.toEntity();

        // Calculate effectiveness and save the player.
        return wcRatingsBO.processSave(player);
    }

    /**
     * Updates an existing player rating.
     */
    @MutationMapping
    public Player updatePlayer(
            @Argument int id,
            @Valid @Argument PlayerInput input) {

        Player existing = wcRatingsBO.processFindById(id);

        // Prevent updating a nonexistent player.
        if (existing == null) {
            return null;
        }

        Player player = input.toEntity();

        // Preserve the existing ID and creation date.
        player.setId(id);
        player.setCreatedDateTime(existing.getCreatedDateTime());

        // Recalculate effectiveness and save.
        return wcRatingsBO.processSave(player);
    }

    /**
     * Deletes an existing player rating.
     */
    @MutationMapping
    public Boolean deletePlayer(@Argument int id) {

        // Verify that the player exists.
        if (wcRatingsBO.processFindById(id) == null) {
            return false;
        }

        wcRatingsBO.processDelete(id);

        return true;
    }
}