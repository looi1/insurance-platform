package com.example.claims.assignment;

import com.example.claims.assignment.dto.AssignmentResponse;
import com.example.claims.assignment.dto.MyClaimResponse;
import com.example.claims.assignment.dto.QueueClaimResponse;
import jakarta.validation.constraints.PositiveOrZero;
import java.util.List;
import java.util.UUID;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/staff")
@PreAuthorize("hasRole('OFFICER')")
public class AssignmentController {

    private final AssignmentService assignmentService;

    public AssignmentController(AssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @GetMapping("/queue")
    public PagedModel<QueueClaimResponse> getQueue(@RequestParam(defaultValue = "0") @PositiveOrZero int page) {
        return new PagedModel<>(assignmentService.getQueue(page));
    }

    @GetMapping("/claims/mine")
    public List<MyClaimResponse> getMyClaims(@AuthenticationPrincipal Jwt jwt) {
        return assignmentService.getMyClaims(officerId(jwt));
    }

    @PostMapping("/claims/{id}/pickup")
    public AssignmentResponse pickUp(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return assignmentService.pickUp(officerId(jwt), id);
    }

    @PostMapping("/claims/{id}/drop")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void drop(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        assignmentService.drop(officerId(jwt), id);
    }

    private static UUID officerId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
