package az.iktex.organization.structure.testders.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class StatsResponse {
    private long createdUserCount;
    private long getUserByIdCount;
}
