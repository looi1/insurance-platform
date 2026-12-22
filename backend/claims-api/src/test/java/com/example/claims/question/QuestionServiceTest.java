package com.example.claims.question;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.example.claims.assignment.AssignmentService;
import com.example.claims.assignment.NotAssignedException;
import com.example.claims.claim.ClaimNotFoundException;
import com.example.claims.claim.ClaimService;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class QuestionServiceTest {

    private static final UUID USER_ID = UUID.randomUUID();
    private static final UUID CLAIM_ID = UUID.randomUUID();
    private static final UUID QUESTION_ID = UUID.randomUUID();

    @Mock
    private ClaimQuestionRepository questionRepository;

    @Mock
    private AssignmentService assignmentService;

    @Mock
    private ClaimService claimService;

    @InjectMocks
    private QuestionService questionService;

    @Test
    void askingSavesTheQuestionAndChangesTheStatus() {
        when(questionRepository.save(any(ClaimQuestion.class))).then(returnsFirstArg());

        var response = questionService.ask(USER_ID, CLAIM_ID, "Was anyone hurt?");

        assertThat(response.question()).isEqualTo("Was anyone hurt?");
        assertThat(response.answer()).isNull();
        verify(assignmentService).recordProgress(USER_ID, CLAIM_ID);
        verify(claimService).requestInformation(CLAIM_ID, USER_ID);
    }

    @Test
    void officerCannotAskAboutAClaimThatIsNotTheirs() {
        when(assignmentService.recordProgress(USER_ID, CLAIM_ID)).thenThrow(new NotAssignedException());

        assertThatThrownBy(() -> questionService.ask(USER_ID, CLAIM_ID, "Was anyone hurt?"))
                .isInstanceOf(NotAssignedException.class);
        verifyNoInteractions(claimService, questionRepository);
    }

    @Test
    void answeringSavesTheAnswerAndReturnsTheClaimToReview() {
        when(questionRepository.findByIdAndClaimIdAndAnsweredAtIsNull(QUESTION_ID, CLAIM_ID))
                .thenReturn(Optional.of(new ClaimQuestion(CLAIM_ID, "Was anyone hurt?")));

        var response = questionService.answer(USER_ID, CLAIM_ID, QUESTION_ID, "No");

        assertThat(response.answer()).isEqualTo("No");
        assertThat(response.answeredAt()).isNotNull();
        verify(claimService).provideInformation(USER_ID, CLAIM_ID);
    }

    @Test
    void unknownOrAnsweredQuestionIsNotFound() {
        when(questionRepository.findByIdAndClaimIdAndAnsweredAtIsNull(QUESTION_ID, CLAIM_ID))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> questionService.answer(USER_ID, CLAIM_ID, QUESTION_ID, "No"))
                .isInstanceOf(QuestionNotFoundException.class);
    }

    @Test
    void claimantCannotReadQuestionsOnSomeoneElsesClaim() {
        when(claimService.getOwnClaim(USER_ID, CLAIM_ID)).thenThrow(new ClaimNotFoundException(CLAIM_ID));

        assertThatThrownBy(() -> questionService.getQuestionsAsClaimant(USER_ID, CLAIM_ID))
                .isInstanceOf(ClaimNotFoundException.class);
        verifyNoInteractions(questionRepository);
    }
}
