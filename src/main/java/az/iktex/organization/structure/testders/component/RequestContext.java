package az.iktex.organization.structure.testders.component;

import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Scope(value = "request", proxyMode = ScopedProxyMode.TARGET_CLASS)
public class RequestContext {

    private static final int REQUEST_ID_LENGTH = 8;

    private final String requestId = UUID.randomUUID().toString().substring(0, REQUEST_ID_LENGTH);
    private final long startTime = System.currentTimeMillis();

    public String getRequestId() {
        return requestId;
    }

    public long getStartTime() {
        return startTime;
    }
}
