package ru.vtvhw.spring.restauranthub.service.impl;

import lombok.RequiredArgsConstructor;
import ru.vtvhw.spring.restauranthub.dto.CreateVoteRequest;
import ru.vtvhw.spring.restauranthub.dto.VoteDto;
import ru.vtvhw.spring.restauranthub.entity.Vote;
import ru.vtvhw.spring.restauranthub.mapper.VoteMapper;
import ru.vtvhw.spring.restauranthub.repository.jpa.RestaurantRepository;
import ru.vtvhw.spring.restauranthub.repository.jpa.VoteRepository;
import ru.vtvhw.spring.restauranthub.service.VoteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static java.math.BigDecimal.ZERO;
import static ru.vtvhw.spring.restauranthub.exception.InvalidRatingException.ratingOutOfRange;
import static ru.vtvhw.spring.restauranthub.exception.ResourceNotFoundException.restaurantNotFound;
import static ru.vtvhw.spring.restauranthub.exception.ResourceNotFoundException.voteNotFound;

@Service
@Transactional
@RequiredArgsConstructor
public class VoteServiceImpl implements VoteService {
    private final VoteRepository voteRepository;
    private final RestaurantRepository restaurantRepository;
    private final VoteMapper mapper;

    @Override
    public List<VoteDto> getAllVotes() {
        return voteRepository.findAll().stream().map(mapper::toDto).toList();
    }

    @Override
    public VoteDto getVoteById(UUID id) {
        var vote = voteRepository.findById(id)
                .orElseThrow(() -> voteNotFound(id));
        return mapper.toDto(vote);
    }

    @Override
    public VoteDto createVote(UUID restaurantId, CreateVoteRequest request) {
        checkRatingValue(request.getRating());

        var restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> restaurantNotFound(restaurantId));

        var vote = new Vote(request.getRating(), request.getComment());
        restaurant.addVote(vote);
        var savedRestaurant = restaurantRepository.save(restaurant);

        var votes = savedRestaurant.getVotes();
        var lastVote = votes.get(votes.size() - 1);
        return mapper.toDto(lastVote);
    }

    @Override
    public VoteDto updateVote(UUID id, CreateVoteRequest request) {
        checkRatingValue(request.getRating());

        var vote = voteRepository.findById(id)
                .orElseThrow(() -> voteNotFound(id));

        vote.setRating(request.getRating());
        vote.setComment(request.getComment());

        var restaurant = vote.getRestaurant();
        restaurant.recalculateAverageRating();

        voteRepository.save(vote);
        restaurantRepository.save(restaurant);

        return mapper.toDto(vote);
    }

    @Override
    public void deleteVote(UUID id) {
        var vote = voteRepository.findById(id)
                .orElseThrow(() -> voteNotFound(id));
        var restaurant = vote.getRestaurant();
        restaurant.getVotes().remove(vote);
        restaurant.recalculateAverageRating();
        voteRepository.delete(vote);
        restaurantRepository.save(restaurant);
    }

    private void checkRatingValue(BigDecimal rating) {
        if (rating.compareTo(ZERO) < 0 || rating.compareTo(BigDecimal.valueOf(5)) > 0) {
            throw ratingOutOfRange(rating);
        }
    }
}
