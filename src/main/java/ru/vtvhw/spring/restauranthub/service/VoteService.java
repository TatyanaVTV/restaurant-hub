package ru.vtvhw.spring.restauranthub.service;

import ru.vtvhw.spring.restauranthub.dto.CreateVoteRequest;
import ru.vtvhw.spring.restauranthub.dto.VoteDto;

import java.util.List;
import java.util.UUID;

public interface VoteService {
    List<VoteDto> getAllVotes();
    VoteDto getVoteById(UUID id);
    VoteDto createVote(UUID restaurantId, CreateVoteRequest request);
    VoteDto updateVote(UUID id, CreateVoteRequest request);
    void deleteVote(UUID id);
}
