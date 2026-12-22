package az.iktex.organization.structure.testders.service;

import az.iktex.organization.structure.testders.component.RecentlyViewedUsers;
import az.iktex.organization.structure.testders.component.RequestContext;
import az.iktex.organization.structure.testders.component.UserAuditLog;
import az.iktex.organization.structure.testders.component.UserStatistics;
import az.iktex.organization.structure.testders.dto.request.CreateUserRequest;
import az.iktex.organization.structure.testders.dto.response.UserInfoResponse;
import az.iktex.organization.structure.testders.repository.UserRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserInfoService {

    private final UserRepository userRepository;
    private final List<UserRepository> userRepositories;
    private final ObjectProvider<UserAuditLog> userAuditLogProvider;
    private final RequestContext requestContext;
    private final RecentlyViewedUsers recentlyViewedUsers;
    private final UserStatistics userStatistics;
    private NotificationService notificationService;

    public UserInfoService(UserRepository userRepository,
                           List<UserRepository> userRepositories,
                           ObjectProvider<UserAuditLog> userAuditLogProvider,
                           RequestContext requestContext,
                           RecentlyViewedUsers recentlyViewedUsers,
                           UserStatistics userStatistics) {
        this.userRepository = userRepository;
        this.userRepositories = userRepositories;
        this.userAuditLogProvider = userAuditLogProvider;
        this.requestContext = requestContext;
        this.recentlyViewedUsers = recentlyViewedUsers;
        this.userStatistics = userStatistics;
        System.out.println("UserInfoService yaradildi: " + this.hashCode());
        System.out.println("UserRepository sayi: " + this.userRepositories.size());
    }

    @Autowired(required = false)
    public void setNotificationService(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    public UserInfoResponse getUserById(Long id) {
        System.out.println("[Service] requestId=" + requestContext.getRequestId());
        UserInfoResponse user = userRepository.getUserById(id);
        recentlyViewedUsers.addUser(id);
        userStatistics.incrementViewed();
        return user;
    }

    public List<UserInfoResponse> getAllUsers() {
        return userRepository.getAllUsers();
    }

    public List<UserInfoResponse> getRecentUsers() {
        List<UserInfoResponse> users = new ArrayList<>();
        for (Long id : recentlyViewedUsers.getUserIds()) {
            users.add(userRepository.getUserById(id));
        }
        return users;
    }

    public UserInfoResponse createUser(CreateUserRequest createUserRequest) {
        UserAuditLog auditLog = userAuditLogProvider.getObject();
        auditLog.setAction("CREATE_USER");
        System.out.println("Audit: " + auditLog.getAuditId() + " " + auditLog.getAction());

        UserInfoResponse user = userRepository.createUser(createUserRequest);
        userStatistics.incrementCreated();
        if (notificationService != null) {
            notificationService.sendWelcome(user.getEmail());
        }
        return user;
    }
}
