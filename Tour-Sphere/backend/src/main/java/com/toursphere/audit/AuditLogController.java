package com.toursphere.audit;

import com.toursphere.common.dto.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Audit", description = "Security and operations audit trail")
@RestController
@RequestMapping("/api/audit-logs")
@PreAuthorize("hasRole('ADMIN')")
public class AuditLogController {

    private final AuditLogRepository auditLogRepository;

    public AuditLogController(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Operation(summary = "List audit logs")
    @GetMapping
    public PageResponse<AuditLogDto> list(
            @RequestParam(defaultValue = "") String actor,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "25") int size) {
        var pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        var result = actor.isBlank()
                ? auditLogRepository.findAll(pageable)
                : auditLogRepository.findByActorEmailContainingIgnoreCase(actor, pageable);
        return PageResponse.of(result, AuditLogDto::from);
    }

    public record AuditLogDto(Long id, String actorEmail, String action, String entityType,
                              String httpMethod, String path, Integer statusCode, String ipAddress,
                              String details, java.time.Instant createdAt) {
        static AuditLogDto from(AuditLog a) {
            return new AuditLogDto(a.getId(), a.getActorEmail(), a.getAction(), a.getEntityType(),
                    a.getHttpMethod(), a.getPath(), a.getStatusCode(), a.getIpAddress(),
                    a.getDetails(), a.getCreatedAt());
        }
    }
}
