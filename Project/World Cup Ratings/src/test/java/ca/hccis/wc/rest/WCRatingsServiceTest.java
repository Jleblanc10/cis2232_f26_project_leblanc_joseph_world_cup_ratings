package ca.hccis.wc.rest;

import ca.hccis.wc.bo.WCRatingsBO;
import ca.hccis.wc.entity.Player;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for World Cup player effectiveness REST services.
 *
 * @author LeBlanc Joseph
 * @since 2026-12-05
 */
@ExtendWith(MockitoExtension.class)
class WCRatingsServiceTest {

    @Mock
    private WCRatingsBO wcRatingsBO;

    @InjectMocks
    private WCRatingsService service;

    /**
     * Tests retrieving all players through the REST service.
     */
    @Test
    void getAll_returnsPlayers() {

        Player player = new Player();
        player.setId(1);
        player.setPlayerName("Test Player");
        player.setCountry("Canada");
        player.setPosition("Forward");

        // Simulate retrieving players from the business object.
        when(wcRatingsBO.processSelectAll())
                .thenReturn(List.of(player));

        ResponseEntity<List<Player>> response = service.getAll();

        // Verify the response status and returned data.
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals(1, response.getBody().get(0).getId());
        assertEquals("Test Player",
                response.getBody().get(0).getPlayerName());

        verify(wcRatingsBO).processSelectAll();
    }

    /**
     * Tests creating a player through the REST service.
     */
    @Test
    void create_returnsSavedPlayer() {

        Player input = new Player();

        input.setAssessmentDate("2026-12-05");
        input.setPlayerName("Test Player");
        input.setCountry("Canada");
        input.setPosition("Forward");
        input.setMinutesPlayed(90);
        input.setGoals(3);
        input.setAssists(2);
        input.setDefensiveActions(4);
        input.setYellowCards(1);
        input.setRedCards(0);

        // Simulate saving the player through the business object.
        when(wcRatingsBO.processSave(any(Player.class)))
                .thenAnswer(invocation -> {

                    Player saved = invocation.getArgument(0);
                    saved.setId(1);

                    return saved;
                });

        ResponseEntity<Player> response = service.create(input);

        // Verify the response status and saved player.
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getId());
        assertEquals("Test Player",
                response.getBody().getPlayerName());

        // Verify the location of the newly created resource.
        assertNotNull(response.getHeaders().getLocation());

        assertEquals(
                "/api/WCRatingsService/v1/players/1",
                response.getHeaders().getLocation().toString());

        // Verify the player was passed to the business object.
        ArgumentCaptor<Player> captor =
                ArgumentCaptor.forClass(Player.class);

        verify(wcRatingsBO).processSave(captor.capture());

        assertEquals("Test Player",
                captor.getValue().getPlayerName());
    }
}