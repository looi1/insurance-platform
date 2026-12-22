package com.example.claims.assessment;

import com.example.claims.assessment.dto.ManagerApproveRequest;
import com.example.claims.assessment.dto.PendingApprovalResponse;
import com.example.claims.assessment.dto.SendBackRequest;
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

@RestController
@RequestMapping("/api/staff")
@PreAuthorize("hasRole('MANAGER')")
public class ApprovalController {

    private final ApprovalService approvalService;

    public ApprovalController(ApprovalService approvalService) {
        this.approvalService = approvalService;
    }

    @GetMapping("/approvals")
    public List<PendingApprovalResponse> getPendingApprovals() {
        return approvalService.getPendingApprovals();
    }

    @PostMapping("/claims/{id}/manager-approve")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void approve(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            @Valid @RequestBody ManagerApproveRequest request) {
        approvalService.approve(managerId(jwt), id, request.approvedAmount());
    }

    @PostMapping("/claims/{id}/send-back")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sendBack(
            @AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @Valid @RequestBody SendBackRequest request) {
        approvalService.sendBack(managerId(jwt), id, request.reason());
    }

    private static UUID managerId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
