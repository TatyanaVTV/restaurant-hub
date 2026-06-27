package ru.vtvhm.spring.restauranthub.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.vtvhw.spring.restauranthub.dto.CreateVoteRequest;
import ru.vtvhw.spring.restauranthub.dto.VoteDto;
import ru.vtvhw.spring.restauranthub.entity.City;
import ru.vtvhw.spring.restauranthub.entity.Restaurant;
import ru.vtvhw.spring.restauranthub.entity.Vote;
import ru.vtvhw.spring.restauranthub.exception.InvalidRatingException;
import ru.vtvhw.spring.restauranthub.exception.ResourceNotFoundException;
import ru.vtvhw.spring.restauranthub.mapper.VoteMapper;
import ru.vtvhw.spring.restauranthub.repository.jpa.RestaurantRepository;
import ru.vtvhw.spring.restauranthub.repository.jpa.VoteRepository;
import ru.vtvhw.spring.restauranthub.service.impl.VoteServiceImpl;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static java.lang.String.format;
import static java.math.BigDecimal.ZERO;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class VoteServiceTest {

    public static final String INVALID_STR = "Invalid";
    @Mock
    private VoteRepository voteRepository;

    @Mock
    private RestaurantRepository restaurantRepository;

    @Mock
    private VoteMapper voteMapper;

    @InjectMocks
    private VoteServiceImpl voteService;

    private static final String GOOD_STR = "Good";
    private static final String TEST_NAME = "Test";
    private static final String NEW_STR = "New";
    private static final String OLD_STR = "Old";
    private static final City MSK = City.builder().id(UUID.randomUUID()).name("Moscow").build();

    @Test
    void getAllVotes_shouldReturnListOfDtos() {
        var vote = new Vote(BigDecimal.valueOf(4.5), GOOD_STR);
        vote.setId(UUID.randomUUID());

        var dto = new VoteDto();
        dto.setId(vote.getId());
        dto.setRating(BigDecimal.valueOf(4.5));

        when(voteRepository.findAll()).thenReturn(List.of(vote));
        when(voteMapper.toDto(vote)).thenReturn(dto);

        var result = voteService.getAllVotes();

        assertThat(result).hasSize(1).containsExactly(dto);
    }

    @Test
    void getVoteById_shouldReturnDto_whenExists() {
        var id = UUID.randomUUID();
        var vote = new Vote(BigDecimal.valueOf(4.5), GOOD_STR);
        vote.setId(id);

        var dto = new VoteDto();
        dto.setId(id);

        when(voteRepository.findById(id)).thenReturn(Optional.of(vote));
        when(voteMapper.toDto(vote)).thenReturn(dto);

        var result = voteService.getVoteById(id);

        assertThat(result).isEqualTo(dto);
    }

    @Test
    void getVoteById_shouldThrowNotFound_whenMissing() {
        var id = UUID.randomUUID();
        when(voteRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> voteService.getVoteById(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(format("Отзыв с ID = %s не найден", id));
    }

    @Test
    void createVote_shouldAddVoteAndReturnDto() {
        var restaurantId = UUID.randomUUID();
        var restaurant = Restaurant.builder()
                .id(restaurantId)
                .name(TEST_NAME)
                .city(MSK)
                .build();

        var request = new CreateVoteRequest();
        request.setRating(BigDecimal.valueOf(4.5));
        request.setComment(GOOD_STR);

        var vote = Vote.builder()
                .id(UUID.randomUUID())
                .rating(BigDecimal.valueOf(4.5))
                .comment(GOOD_STR)
                .build();

        restaurant.addVote(vote);

        var dto = new VoteDto();
        dto.setId(vote.getId());
        dto.setRating(BigDecimal.valueOf(4.5));

        when(restaurantRepository.findById(restaurantId)).thenReturn(Optional.of(restaurant));
        when(restaurantRepository.save(restaurant)).thenReturn(restaurant);
        when(voteMapper.toDto(any(Vote.class))).thenReturn(dto);

        var result = voteService.createVote(restaurantId, request);

        assertThat(result).isEqualTo(dto);
        verify(restaurantRepository).save(restaurant);
    }

    @Test
    void createVote_shouldRecalculateAverageRating() {
        var restaurantId = UUID.randomUUID();
        var restaurant = Restaurant.builder()
                .id(restaurantId)
                .name("Test")
                .city(MSK)
                .averageRating(ZERO)
                .build();

        var vote1 = Vote.builder().rating(BigDecimal.valueOf(4.0)).comment(GOOD_STR).build();
        var vote2 = Vote.builder().rating(BigDecimal.valueOf(5.0)).comment(GOOD_STR).build();
        restaurant.getVotes().addAll(List.of(vote1, vote2));
        restaurant.recalculateAverageRating(); // средний рейтинг "существующих" отзывов до добавления нового

        var request = new CreateVoteRequest();
        request.setRating(BigDecimal.valueOf(3.0));
        request.setComment(GOOD_STR);

        when(restaurantRepository.findById(restaurantId)).thenReturn(Optional.of(restaurant));
        when(restaurantRepository.save(any(Restaurant.class))).thenReturn(restaurant);

        assertThat(restaurant.getAverageRating()).isEqualByComparingTo(BigDecimal.valueOf(4.5));

        voteService.createVote(restaurantId, request);

        // Ожидаемый средний после добавления нового отзыва с оценкой 3.0: (4+5+3)/3 = 4.0
        assertThat(restaurant.getAverageRating()).isEqualByComparingTo(BigDecimal.valueOf(4.0));
        verify(restaurantRepository).save(restaurant);
    }

    @Test
    void createVote_shouldThrowNotFound_whenRestaurantMissing() {
        var restaurantId = UUID.randomUUID();
        var request = new CreateVoteRequest();
        request.setRating(BigDecimal.valueOf(4.5));

        when(restaurantRepository.findById(restaurantId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> voteService.createVote(restaurantId, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(format("Ресторан с ID = %s не найден", restaurantId));
    }

    @Test
    void createVote_shouldThrowInvalidRatingException_whenRatingIsBelowZero() {
        var restaurantId = UUID.randomUUID();
        var request = new CreateVoteRequest();
        request.setRating(BigDecimal.valueOf(-1.0));
        request.setComment(INVALID_STR);

        assertThatThrownBy(() -> voteService.createVote(restaurantId, request))
                .isInstanceOf(InvalidRatingException.class)
                .hasMessageContaining("Значение рейтинга должно быть между 0.0 и 5.0, получено: -1.0");

        verifyNoInteractions(restaurantRepository);
        verifyNoInteractions(voteRepository);
    }

    @Test
    void createVote_shouldThrowInvalidRatingException_whenRatingIsOutOfRange() {
        var restaurantId = UUID.randomUUID();
        var request = new CreateVoteRequest();
        request.setRating(BigDecimal.valueOf(5.5));
        request.setComment(INVALID_STR);

        assertThatThrownBy(() -> voteService.createVote(restaurantId, request))
                .isInstanceOf(InvalidRatingException.class)
                .hasMessageContaining("Значение рейтинга должно быть между 0.0 и 5.0, получено: 5.5");

        verifyNoInteractions(restaurantRepository);
        verifyNoInteractions(voteRepository);
    }

    @Test
    void updateVote_shouldThrowInvalidRatingException_whenRatingIsBelowZero() {
        var voteId = UUID.randomUUID();
        var request = new CreateVoteRequest();
        request.setRating(BigDecimal.valueOf(-1.0));
        request.setComment(INVALID_STR);

        assertThatThrownBy(() -> voteService.updateVote(voteId, request))
                .isInstanceOf(InvalidRatingException.class)
                .hasMessageContaining("Значение рейтинга должно быть между 0.0 и 5.0, получено: -1.0");

        verifyNoInteractions(voteRepository);
        verifyNoInteractions(restaurantRepository);
    }

    @Test
    void updateVote_shouldThrowInvalidRatingException_whenRatingIsOutOfRange() {
        var voteId = UUID.randomUUID();
        var request = new CreateVoteRequest();
        request.setRating(BigDecimal.valueOf(6.0));
        request.setComment(INVALID_STR);

        assertThatThrownBy(() -> voteService.updateVote(voteId, request))
                .isInstanceOf(InvalidRatingException.class)
                .hasMessageContaining("Значение рейтинга должно быть между 0.0 и 5.0, получено: 6.0");

        verifyNoInteractions(voteRepository);
        verifyNoInteractions(restaurantRepository);
    }

    @Test
    void updateVote_shouldUpdateAndReturnDto_whenExists() {
        var id = UUID.randomUUID();

        var restaurant = Restaurant.builder()
                .id(UUID.randomUUID())
                .name(TEST_NAME)
                .city(MSK)
                .build();

        var existingVote = Vote.builder()
                .id(id)
                .rating(BigDecimal.valueOf(3.0))
                .comment(OLD_STR)
                .restaurant(restaurant)
                .build();
        restaurant.getVotes().add(existingVote);

        var request = new CreateVoteRequest();
        request.setRating(BigDecimal.valueOf(5.0));
        request.setComment(NEW_STR);

        var updatedVote = Vote.builder()
                .id(id)
                .rating(BigDecimal.valueOf(5.0))
                .comment(NEW_STR)
                .restaurant(restaurant)
                .build();

        var dto = new VoteDto();
        dto.setId(id);
        dto.setComment(NEW_STR);
        dto.setRating(BigDecimal.valueOf(5.0));

        when(voteRepository.findById(id)).thenReturn(Optional.of(existingVote));
        when(voteRepository.save(existingVote)).thenReturn(updatedVote);
        when(restaurantRepository.save(restaurant)).thenReturn(restaurant);
        when(voteMapper.toDto(any(Vote.class))).thenReturn(dto);

        var result = voteService.updateVote(id, request);

        assertThat(result).isEqualTo(dto);
        assertThat(existingVote.getRating()).isEqualTo(BigDecimal.valueOf(5.0));
        assertThat(existingVote.getComment()).isEqualTo(NEW_STR);
        verify(voteRepository).save(existingVote);
        verify(restaurantRepository).save(restaurant);
    }

    @Test
    void updateReview_shouldRecalculateAverageRating() {
        var reviewId = UUID.randomUUID();

        var restaurant = Restaurant.builder()
                .id(UUID.randomUUID())
                .name(TEST_NAME)
                .city(MSK)
                .build();

        var existingVote = Vote.builder()
                .id(reviewId)
                .rating(BigDecimal.valueOf(4.0))
                .comment(OLD_STR)
                .restaurant(restaurant)
                .build();
        restaurant.getVotes().add(existingVote);

        var anotherReview = Vote.builder()
                .rating(BigDecimal.valueOf(5.0))
                .comment("Another")
                .restaurant(restaurant)
                .build();
        restaurant.getVotes().add(anotherReview);

        restaurant.recalculateAverageRating(); // средний рейтинг до обновления отзыва

        var request = new CreateVoteRequest();
        request.setRating(BigDecimal.valueOf(3.0));
        request.setComment(NEW_STR);

        when(voteRepository.findById(reviewId)).thenReturn(Optional.of(existingVote));
        when(voteRepository.save(existingVote)).thenReturn(existingVote);
        when(restaurantRepository.save(restaurant)).thenReturn(restaurant);

        assertThat(restaurant.getAverageRating()).isEqualByComparingTo(BigDecimal.valueOf(4.5));

        voteService.updateVote(reviewId, request);

        assertThat(restaurant.getAverageRating()).isEqualByComparingTo(BigDecimal.valueOf(4.0));
        verify(restaurantRepository).save(restaurant);
    }

    @Test
    void updateVote_shouldThrowNotFound_whenMissing() {
        var id = UUID.randomUUID();
        var request = new CreateVoteRequest();
        request.setRating(BigDecimal.valueOf(4.5));

        when(voteRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> voteService.updateVote(id, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(format("Отзыв с ID = %s не найден", id));
    }

    @Test
    void deleteVote_shouldRemoveAndRecalculate_whenExists() {
        var id = UUID.randomUUID();

        var restaurant = Restaurant.builder()
                .id(UUID.randomUUID())
                .name(TEST_NAME)
                .city(MSK)
                .build();

        var vote = new Vote(BigDecimal.valueOf(4.0), GOOD_STR);
        vote.setId(id);
        vote.setRestaurant(restaurant);
        restaurant.getVotes().add(vote);

        when(voteRepository.findById(id)).thenReturn(Optional.of(vote));
        doNothing().when(voteRepository).delete(vote);
        when(restaurantRepository.save(restaurant)).thenReturn(restaurant);

        voteService.deleteVote(id);

        assertThat(restaurant.getVotes()).doesNotContain(vote);
        verify(voteRepository).delete(vote);
        verify(restaurantRepository).save(restaurant);
    }

    @Test
    void deleteVote_shouldThrowNotFound_whenMissing() {
        var id = UUID.randomUUID();
        when(voteRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> voteService.deleteVote(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(format("Отзыв с ID = %s не найден", id));
    }
}
