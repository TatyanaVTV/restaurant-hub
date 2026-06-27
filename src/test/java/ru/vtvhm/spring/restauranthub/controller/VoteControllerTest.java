package ru.vtvhm.spring.restauranthub.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.vtvhw.spring.restauranthub.RestaurantApplication;
import ru.vtvhw.spring.restauranthub.controller.VoteController;
import ru.vtvhw.spring.restauranthub.dto.CreateVoteRequest;
import ru.vtvhw.spring.restauranthub.dto.VoteDto;
import ru.vtvhw.spring.restauranthub.service.VoteService;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static ru.vtvhw.spring.restauranthub.exception.ResourceNotFoundException.restaurantNotFound;
import static ru.vtvhw.spring.restauranthub.exception.ResourceNotFoundException.voteNotFound;

@ContextConfiguration(classes = RestaurantApplication.class)
@WebMvcTest(VoteController.class)
public class VoteControllerTest {
    private static final String BASE_URL = "/api/v1/votes";
    private static final UUID VOTE_ID = UUID.randomUUID();
    private static final UUID RESTAURANT_ID = UUID.randomUUID();
    private static final String RESTAURANT_NAME = "Tasty";
    private static final BigDecimal RATING = BigDecimal.valueOf(4.0);
    private static final String COMMENT = "Great place!";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private VoteService voteService;

    private VoteDto voteDto;
    private CreateVoteRequest createRequest;

    @BeforeEach
    void setUp() {
        voteDto = VoteDto.builder()
                .id(VOTE_ID)
                .rating(RATING)
                .comment(COMMENT)
                .restaurantId(RESTAURANT_ID)
                .restaurantName(RESTAURANT_NAME)
                .build();

        createRequest = new CreateVoteRequest();
        createRequest.setRating(RATING);
        createRequest.setComment(COMMENT);
    }

    @Test
    void getAllVotes_shouldReturnList() throws Exception {
        when(voteService.getAllVotes()).thenReturn(List.of(voteDto));

        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(VOTE_ID.toString()))
                .andExpect(jsonPath("$[0].rating").value(RATING.doubleValue()))
                .andExpect(jsonPath("$[0].comment").value(COMMENT));
    }

    @Test
    void getVoteById_shouldReturnVote_whenExists() throws Exception {
        when(voteService.getVoteById(VOTE_ID)).thenReturn(voteDto);

        mockMvc.perform(get(BASE_URL + "/{id}", VOTE_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(VOTE_ID.toString()))
                .andExpect(jsonPath("$.rating").value(RATING.doubleValue()));
    }

    @Test
    void getVoteById_shouldReturn404_whenNotFound() throws Exception {
        when(voteService.getVoteById(VOTE_ID))
                .thenThrow(voteNotFound(VOTE_ID));

        mockMvc.perform(get(BASE_URL + "/{id}", VOTE_ID))
                .andExpect(status().isNotFound());
    }

    @Test
    void addVote_shouldReturnCreated() throws Exception {
        when(voteService.createVote(eq(RESTAURANT_ID), any(CreateVoteRequest.class)))
                .thenReturn(voteDto);

        mockMvc.perform(post(BASE_URL + "/restaurant/{restaurantId}/add", RESTAURANT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(VOTE_ID.toString()))
                .andExpect(jsonPath("$.rating").value(RATING.doubleValue()));
    }

    @Test
    void addVote_shouldReturn400_whenRatingIsNull() throws Exception {
        createRequest.setRating(null);
        mockMvc.perform(post(BASE_URL + "/restaurant/{restaurantId}/add", RESTAURANT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addVote_shouldReturn400_whenRatingOutOfRange() throws Exception {
        createRequest.setRating(BigDecimal.valueOf(6.0));
        mockMvc.perform(post(BASE_URL + "/restaurant/{restaurantId}/add", RESTAURANT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addVote_shouldReturn404_whenRestaurantNotFound() throws Exception {
        when(voteService.createVote(eq(RESTAURANT_ID), any(CreateVoteRequest.class)))
                .thenThrow(restaurantNotFound(RESTAURANT_ID));

        mockMvc.perform(post(BASE_URL + "/restaurant/{restaurantId}/add", RESTAURANT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateVote_shouldReturnUpdated() throws Exception {
        when(voteService.updateVote(eq(VOTE_ID), any(CreateVoteRequest.class)))
                .thenReturn(voteDto);

        mockMvc.perform(put(BASE_URL + "/{id}", VOTE_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(VOTE_ID.toString()))
                .andExpect(jsonPath("$.rating").value(RATING.doubleValue()));
    }

    @Test
    void updateVote_shouldReturn404_whenVoteNotFound() throws Exception {
        when(voteService.updateVote(eq(VOTE_ID), any(CreateVoteRequest.class)))
                .thenThrow(voteNotFound(VOTE_ID));

        mockMvc.perform(put(BASE_URL + "/{id}", VOTE_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteVote_shouldReturnNoContent() throws Exception {
        doNothing().when(voteService).deleteVote(VOTE_ID);

        mockMvc.perform(delete(BASE_URL + "/{id}", VOTE_ID))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteVote_shouldReturn404_whenNotFound() throws Exception {
        doThrow(voteNotFound(VOTE_ID))
                .when(voteService).deleteVote(VOTE_ID);

        mockMvc.perform(delete(BASE_URL + "/{id}", VOTE_ID))
                .andExpect(status().isNotFound());
    }
}
