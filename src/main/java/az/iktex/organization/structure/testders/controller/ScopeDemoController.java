package az.iktex.organization.structure.testders.controller;

import az.iktex.organization.structure.testders.component.RequestContext;
import az.iktex.organization.structure.testders.component.UserAuditLog;
import az.iktex.organization.structure.testders.component.UserStatistics;
import az.iktex.organization.structure.testders.dto.response.ScopeDemoResponse;
import az.iktex.organization.structure.testders.dto.response.StatsResponse;
import az.iktex.organization.structure.testders.service.UserInfoService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class ScopeDemoController {

    private final UserInfoService userInfoService;
    private final ObjectProvider<UserAuditLog> userAuditLogProvider;
    private final RequestContext requestContext;
    private final UserStatistics userStatistics;

    public ScopeDemoController(UserInfoService userInfoService,
                               ObjectProvider<UserAuditLog> userAuditLogProvider,
                               RequestContext requestContext,
                               UserStatistics userStatistics) {
        this.userInfoService = userInfoService;
        this.userAuditLogProvider = userAuditLogProvider;
        this.requestContext = requestContext;
        this.userStatistics = userStatistics;
    }

    @GetMapping("/scope-demo")
    public ScopeDemoResponse getScopeDemo() {
        return new ScopeDemoResponse(
                userInfoService.hashCode(),
                userAuditLogProvider.getObject().getAuditId(),
                userAuditLogProvider.getObject().getAuditId(),
                requestContext.getRequestId()
        );
    }

    @GetMapping("/stats")
    public StatsResponse getStats() {
        return new StatsResponse(userStatistics.getCreatedCount(), userStatistics.getViewedCount());
    }
}
