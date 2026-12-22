package az.iktex.organization.structure.testders.repository;

import az.iktex.organization.structure.testders.dto.request.CreateUserRequest;
import az.iktex.organization.structure.testders.dto.response.UserInfoResponse;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
@ConditionalOnProperty(name = "app.repository-type", havingValue = "mock")
public class MockUserRepository implements UserRepository {

    private static final String MOCK_NAME = "Mock User";

    @Override
    public UserInfoResponse getUserById(Long id) {
        return new UserInfoResponse(id, MOCK_NAME, "mock" + id + "@example.com", true, LocalDateTime.now());
    }

    @Override
    public List<UserInfoResponse> getAllUsers() {
        return List.of(getUserById(1L), getUserById(2L));
    }

    @Override
    public UserInfoResponse createUser(CreateUserRequest createUserRequest) {
        return new UserInfoResponse(1L, MOCK_NAME, createUserRequest.getEmail(), true, LocalDateTime.now());
    }
}
