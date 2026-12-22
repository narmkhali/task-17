package az.iktex.organization.structure.testders.service;

import az.iktex.organization.structure.testders.component.RecentlyViewedUsers;
import az.iktex.organization.structure.testders.component.RequestContext;
import az.iktex.organization.structure.testders.component.UserAuditLog;
import az.iktex.organization.structure.testders.component.UserStatistics;
import az.iktex.organization.structure.testders.dto.request.CreateUserRequest;
import az.iktex.organization.structure.testders.dto.response.UserInfoResponse;
import az.iktex.organization.structure.testders.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.ObjectProvider;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UserInfoServiceTest {

    private UserRepository userRepository;
    private ObjectProvider<UserAuditLog> userAuditLogProvider;
    private UserInfoService userInfoService;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        userRepository = Mockito.mock(UserRepository.class);
        userAuditLogProvider = Mockito.mock(ObjectProvider.class);
        userInfoService = new UserInfoService(userRepository, List.of(userRepository), userAuditLogProvider,
                new RequestContext(), new RecentlyViewedUsers(), new UserStatistics());
    }

    @Test
    void getUserByIdReturnsUserAndAddsItToRecent() {
        UserInfoResponse user = user(1L);
        Mockito.when(userRepository.getUserById(1L)).thenReturn(user);

        assertEquals(user, userInfoService.getUserById(1L));
        assertEquals(List.of(user), userInfoService.getRecentUsers());
    }

    @Test
    void createUserWorksWithoutNotificationService() {
        CreateUserRequest request = new CreateUserRequest("Test User", "test@example.com");
        UserInfoResponse user = user(4L);
        Mockito.when(userAuditLogProvider.getObject()).thenReturn(new UserAuditLog());
        Mockito.when(userRepository.createUser(request)).thenReturn(user);

        assertEquals(user, userInfoService.createUser(request));
    }

    private UserInfoResponse user(Long id) {
        return new UserInfoResponse(id, "Test User", "test@example.com", true, LocalDateTime.now());
    }
}
