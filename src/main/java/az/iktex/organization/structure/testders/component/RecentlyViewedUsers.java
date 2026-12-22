package az.iktex.organization.structure.testders.component;

import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Component
@SessionScope
public class RecentlyViewedUsers implements Serializable {

    private static final int MAX_SIZE = 5;

    private final List<Long> userIds = new ArrayList<>();

    public synchronized void addUser(Long userId) {
        userIds.remove(userId);
        userIds.add(0, userId);
        if (userIds.size() > MAX_SIZE) {
            userIds.remove(MAX_SIZE);
        }
    }

    public synchronized List<Long> getUserIds() {
        return new ArrayList<>(userIds);
    }

    @PreDestroy
    public void destroy() {
        System.out.println("RecentlyViewedUsers mehv edildi, session bitdi: " + userIds);
    }
}
