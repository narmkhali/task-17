package az.iktex.organization.structure.testders.repository;

import az.iktex.organization.structure.testders.component.RequestContext;
import az.iktex.organization.structure.testders.dto.request.CreateUserRequest;
import az.iktex.organization.structure.testders.dto.response.UserInfoResponse;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class UserRepository {

    private final Map<Long, UserInfoResponse> storage = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong();
    private final RequestContext requestContext;

    public UserRepository(RequestContext requestContext) {
        this.requestContext = requestContext;
        System.out.println("UserRepository yaradildi: " + this.hashCode());
    }

    @PostConstruct
    public void init() {
        save("Aysel Memmedova", "aysel@example.com");
        save("Rauf Eliyev", "rauf@example.com");
        save("Nigar Huseynova", "nigar@example.com");
        System.out.println("UserRepository hazirdir, " + storage.size() + " user yuklendi");
    }

    @PreDestroy
    public void clear() {
        storage.clear();
        System.out.println("UserRepository baglanir, storage temizlendi");
    }

    public UserInfoResponse getUserById(Long id) {
        System.out.println("[Repository] requestId=" + requestContext.getRequestId());
        UserInfoResponse user = storage.get(id);
        if (user == null) {
            throw new NoSuchElementException("User tapilmadi: " + id);
        }
        return user;
    }

    public List<UserInfoResponse> getAllUsers() {
        return storage.values().stream()
                .sorted(Comparator.comparing(UserInfoResponse::getId))
                .toList();
    }

    public UserInfoResponse createUser(CreateUserRequest createUserRequest) {
        return save(createUserRequest.getFullName(), createUserRequest.getEmail());
    }

    private UserInfoResponse save(String fullName, String email) {
        long id = idCounter.incrementAndGet();
        UserInfoResponse user = new UserInfoResponse(id, fullName, email, true, LocalDateTime.now());
        storage.put(id, user);
        return user;
    }
}
