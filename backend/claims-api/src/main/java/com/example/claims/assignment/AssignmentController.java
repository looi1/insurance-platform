package com.example.claims.assignment;

import com.example.claims.assignment.dto.AssignmentResponse;
import com.example.claims.assignment.dto.QueueClaimResponse;
import jakarta.validation.constraints.PositiveOrZero;
import java.util.UUID;
import org.springframework.data.web.PagedModel;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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

    @PostMapping("/claims/{id}/pickup")
    public AssignmentResponse pickUp(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return assignmentService.pickUp(UUID.fromString(jwt.getSubject()), id);
    }
}
