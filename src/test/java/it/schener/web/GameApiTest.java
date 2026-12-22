package it.schener.web;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
class GameApiTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void remote_match_starts_when_the_last_player_joins() throws Exception {
        String created = body(create("REMOTE", 2, player("Anna", "GREEN")).andExpect(status().isCreated()));
        String id = JsonPath.read(created, "$.gameId");
        String anna = JsonPath.read(created, "$.token");

        view(id, anna).andExpect(jsonPath("$.table").value(nullValue()));
        join(id, player("Bruno", "GREEN")).andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("COLOR_TAKEN"));
        String bruno = JsonPath.read(body(join(id.toLowerCase(), player("Bruno", "PURPLE"))), "$.token");
        join(id, player("Carla", "ORANGE")).andExpect(jsonPath("$.code").value("GAME_FULL"));
        mvc.perform(get("/api/games/" + id + "/lobby")).andExpect(jsonPath("$.started").value(true));

        boolean annaActs = JsonPath.read(body(view(id, anna)), "$.table.myTurn");
        boolean brunoActs = JsonPath.read(body(view(id, bruno)), "$.table.myTurn");
        assertNotEquals(annaActs, brunoActs);
        String active = annaActs ? anna : bruno;
        String waiting = annaActs ? bruno : anna;
        view(id, waiting).andExpect(jsonPath("$.table.actions").value(nullValue()));
        act(id, waiting, "{\"type\":\"END_TURN\"}").andExpect(jsonPath("$.code").value("NOT_YOUR_TURN"));
        act(id, active, "{\"type\":\"END_TURN\"}").andExpect(jsonPath("$.code").value("MUST_MOVE_FIRST"));
        act(id, active, "{\"type\":\"MOVE\"}").andExpect(status().isBadRequest());
        act(id, active, "{\"type\":\"ROTATE_CARD\",\"position\":{\"row\":0,\"column\":0}}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.table.roadChanged").value(true));
    }

    @Test
    void local_match_gives_all_the_seats_to_one_browser() throws Exception {
        String created = body(create("LOCAL", 3, player("A", "GREEN"), player("B", "PURPLE"), player("C", "YELLOW")));
        view(JsonPath.read(created, "$.gameId"), JsonPath.read(created, "$.token"))
                .andExpect(jsonPath("$.table.myTurn").value(true))
                .andExpect(jsonPath("$.table.cells", hasSize(30)))
                .andExpect(jsonPath("$.table.cargo", hasSize(3)));
    }

    @Test
    void the_view_tells_where_each_cargo_must_be_delivered() throws Exception {
        String created = body(create("REMOTE", 2, player("Anna", "GREEN")));
        view(JsonPath.read(created, "$.gameId"), JsonPath.read(created, "$.token"))
                .andExpect(jsonPath("$.destinations.TIMBER").value("FELTRE"))
                .andExpect(jsonPath("$.destinations.TEXTILES").value("PRIMIERO"))
                .andExpect(jsonPath("$.destinations.FOOD", hasSize(2)));
    }

    @Test
    void strangers_and_wrong_requests_are_refused() throws Exception {
        String id = JsonPath.read(body(create("REMOTE", 2, player("Anna", "GREEN"))), "$.gameId");
        view(id, "wrong").andExpect(status().isForbidden());
        mvc.perform(get("/api/games/NOPE0/lobby")).andExpect(status().isNotFound());
        mvc.perform(get("/api/games/AAAAA/events").accept(MediaType.TEXT_EVENT_STREAM))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("GAME_NOT_FOUND"));
        create("REMOTE", 5, player("Anna", "GREEN")).andExpect(status().isBadRequest());
        create("LOCAL", 2, player("A", "GREEN"), player("B", "GREEN")).andExpect(status().isConflict());
        create("REMOTE", 2, player("  ", "GREEN")).andExpect(status().isBadRequest());
        create("REMOTE", 2, player("Anna", "PINK")).andExpect(status().isBadRequest());
    }

    private static String player(String name, String color) {
        return "{\"name\":\"%s\",\"color\":\"%s\",\"figure\":\"FEMALE\"}".formatted(name, color);
    }

    private ResultActions create(String playMode, int size, String... players) throws Exception {
        return mvc.perform(post("/api/games").contentType(MediaType.APPLICATION_JSON).content(
                "{\"playMode\":\"%s\",\"gameMode\":\"ADVANCED\",\"size\":%d,\"players\":[%s]}"
                        .formatted(playMode, size, String.join(",", players))));
    }

    private ResultActions join(String id, String player) throws Exception {
        return mvc.perform(post("/api/games/" + id + "/players").contentType(MediaType.APPLICATION_JSON)
                .content(player));
    }

    private ResultActions view(String id, String token) throws Exception {
        return mvc.perform(get("/api/games/" + id).header("X-Player-Token", token));
    }

    private ResultActions act(String id, String token, String action) throws Exception {
        return mvc.perform(post("/api/games/" + id + "/actions").header("X-Player-Token", token)
                .contentType(MediaType.APPLICATION_JSON).content(action));
    }

    private static String body(ResultActions result) throws Exception {
        return result.andReturn().getResponse().getContentAsString();
    }
}
