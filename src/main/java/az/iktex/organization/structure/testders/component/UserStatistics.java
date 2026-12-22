package az.iktex.organization.structure.testders.component;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.ApplicationScope;

import java.util.concurrent.atomic.AtomicLong;

@Component
@ApplicationScope
public class UserStatistics {

    private final AtomicLong createdCount = new AtomicLong();
    private final AtomicLong viewedCount = new AtomicLong();

    public void incrementCreated() {
        createdCount.incrementAndGet();
    }

    public void incrementViewed() {
        viewedCount.incrementAndGet();
    }

    public long getCreatedCount() {
        return createdCount.get();
    }

    public long getViewedCount() {
        return viewedCount.get();
    }
}
