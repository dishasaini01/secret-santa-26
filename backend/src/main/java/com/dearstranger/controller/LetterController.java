package com.dearstranger.controller;

import com.dearstranger.dto.ProjectStatsResponse;
import com.dearstranger.dto.ReactionRequest;
import com.dearstranger.dto.ReactionResponse;
import com.dearstranger.dto.ReceiptStatusResponse;
import com.dearstranger.dto.ReceivedLetterResponse;
import com.dearstranger.dto.SubmitLetterRequest;
import com.dearstranger.dto.SubmitLetterResponse;
import com.dearstranger.service.LetterService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class LetterController {

    private final LetterService letterService;

    public LetterController(LetterService letterService) {
        this.letterService = letterService;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }

    @GetMapping("/stats")
    public ProjectStatsResponse getStats() {
        return letterService.getStats();
    }

    @PostMapping("/letters")
    public ResponseEntity<SubmitLetterResponse> submitLetter(@Valid @RequestBody SubmitLetterRequest request) {
        SubmitLetterResponse response = letterService.submitLetter(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/letters/{deliveryToken}")
    public ReceivedLetterResponse readLetter(@PathVariable String deliveryToken) {
        return letterService.readLetter(deliveryToken);
    }

    @PostMapping("/letters/{deliveryToken}/reaction")
    public ReactionResponse reactToLetter(
            @PathVariable String deliveryToken,
            @Valid @RequestBody ReactionRequest request
    ) {
        return letterService.reactToLetter(deliveryToken, request.reaction());
    }

    @GetMapping("/receipts/{receiptToken}")
    public ReceiptStatusResponse getReceiptStatus(@PathVariable String receiptToken) {
        return letterService.getReceiptStatus(receiptToken);
    }
}
