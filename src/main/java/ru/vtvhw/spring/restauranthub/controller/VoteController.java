package ru.vtvhw.spring.restauranthub.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.vtvhw.spring.restauranthub.dto.CreateVoteRequest;
import ru.vtvhw.spring.restauranthub.dto.VoteDto;
import ru.vtvhw.spring.restauranthub.service.VoteService;

import java.util.List;
import java.util.UUID;

import static org.springframework.http.HttpStatus.CREATED;
import static org.springframework.http.HttpStatus.NO_CONTENT;

@RestController
@RequestMapping("/api/v1/votes")
@RequiredArgsConstructor
public class VoteController {
    private final VoteService voteService;

    @GetMapping
    public List<VoteDto> getAllVotes() {
        return voteService.getAllVotes();
    }

    @GetMapping("/{id}")
    public VoteDto getVoteById(@PathVariable UUID id) {
        return voteService.getVoteById(id);
    }

    @PostMapping("/restaurant/{restaurantId}/add")
    @ResponseStatus(CREATED)
    public VoteDto addVote(@PathVariable UUID restaurantId, @Valid @RequestBody CreateVoteRequest request) {
        return voteService.createVote(restaurantId, request);
    }

    @PutMapping("/{id}")
    public VoteDto updateVote(@PathVariable UUID id, @Valid @RequestBody CreateVoteRequest request) {
        return voteService.updateVote(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(NO_CONTENT)
    public void deleteVote(@PathVariable UUID id) {
        voteService.deleteVote(id);
    }
}
