package com.example.claims.question;

import com.example.claims.assignment.AssignmentService;
import com.example.claims.claim.ClaimService;
import com.example.claims.question.dto.QuestionResponse;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The claim's status allows only one unanswered question at a time. */
@Service
public class QuestionService {

    private final ClaimQuestionRepository questionRepository;
    private final AssignmentService assignmentService;
    private final ClaimService claimService;

    public QuestionService(
            ClaimQuestionRepository questionRepository,
            AssignmentService assignmentService,
            ClaimService claimService) {
        this.questionRepository = questionRepository;
        this.assignmentService = assignmentService;
        this.claimService = claimService;
    }

    @Transactional
    public QuestionResponse ask(UUID officerId, UUID claimId, String question) {
        assignmentService.recordProgress(officerId, claimId);
        claimService.requestInformation(claimId, officerId);
        return QuestionResponse.from(questionRepository.save(new ClaimQuestion(claimId, question)));
    }

    @Transactional
    public QuestionResponse answer(UUID claimantId, UUID claimId, UUID questionId, String answer) {
        claimService.provideInformation(claimantId, claimId);
        ClaimQuestion question = questionRepository.findByIdAndClaimIdAndAnsweredAtIsNull(questionId, claimId)
                .orElseThrow(QuestionNotFoundException::new);
        question.answer(answer);
        return QuestionResponse.from(question);
    }

    @Transactional(readOnly = true)
    public List<QuestionResponse> getQuestionsAsClaimant(UUID claimantId, UUID claimId) {
        claimService.getOwnClaim(claimantId, claimId);
        return findQuestions(claimId);
    }

    @Transactional(readOnly = true)
    public List<QuestionResponse> getQuestionsAsOfficer(UUID officerId, UUID claimId) {
        assignmentService.requireAssigned(officerId, claimId);
        return findQuestions(claimId);
    }

    @Transactional(readOnly = true)
    public List<QuestionResponse> getQuestionsAsManager(UUID claimId) {
        return findQuestions(claimId);
    }

    private List<QuestionResponse> findQuestions(UUID claimId) {
        return questionRepository.findByClaimIdOrderByAskedAt(claimId).stream()
                .map(QuestionResponse::from)
                .toList();
    }
}
