package com.example.claims.question;

import com.example.claims.question.dto.AnswerRequest;
import com.example.claims.question.dto.AskRequest;
import com.example.claims.question.dto.QuestionResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Officers ask and claimants answer, so every method states its own role. */
@RestController
@RequestMapping("/api")
public class QuestionController {

    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @PostMapping("/staff/claims/{id}/questions")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('OFFICER')")
    public QuestionResponse ask(
            @AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @Valid @RequestBody AskRequest request) {
        return questionService.ask(userId(jwt), id, request.question());
    }

    /** Managers can view any claim's questions, and officers only those on their own claims. */
    @GetMapping("/staff/claims/{id}/questions")
    @PreAuthorize("hasAnyRole('OFFICER', 'MANAGER')")
    public List<QuestionResponse> getQuestionsAsStaff(
            @AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, HttpServletRequest request) {
        return request.isUserInRole("MANAGER")
                ? questionService.getQuestionsAsManager(id)
                : questionService.getQuestionsAsOfficer(userId(jwt), id);
    }

    @GetMapping("/claims/{id}/questions")
    @PreAuthorize("hasRole('CLAIMANT')")
    public List<QuestionResponse> getQuestionsAsClaimant(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return questionService.getQuestionsAsClaimant(userId(jwt), id);
    }

    @PostMapping("/claims/{id}/questions/{questionId}/answer")
    @PreAuthorize("hasRole('CLAIMANT')")
    public QuestionResponse answer(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            @PathVariable UUID questionId,
            @Valid @RequestBody AnswerRequest request) {
        return questionService.answer(userId(jwt), id, questionId, request.answer());
    }

    private static UUID userId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
