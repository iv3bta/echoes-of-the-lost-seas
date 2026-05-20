package PaooGame.level;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * @brief Descrie zonele inclinate folosite la coliziuni si deplasare pe rampa
 */
public class RampConfig {
    private final Set<Integer> rampLeftIds;
    private final Set<Integer> rampRightIds;

    private final Set<Integer> longRampRightLowerIds;
    private final Set<Integer> longRampRightUpperIds;

    private final Set<Integer> longRampLeftUpperIds;
    private final Set<Integer> longRampLeftLowerIds;

    public RampConfig(Set<Integer> rampLeftIds,
                      Set<Integer> rampRightIds,
                      Set<Integer> longRampRightLowerIds,
                      Set<Integer> longRampRightUpperIds,
                      Set<Integer> longRampLeftUpperIds,
                      Set<Integer> longRampLeftLowerIds) {
        this.rampLeftIds = safeCopy(rampLeftIds);
        this.rampRightIds = safeCopy(rampRightIds);
        this.longRampRightLowerIds = safeCopy(longRampRightLowerIds);
        this.longRampRightUpperIds = safeCopy(longRampRightUpperIds);
        this.longRampLeftUpperIds = safeCopy(longRampLeftUpperIds);
        this.longRampLeftLowerIds = safeCopy(longRampLeftLowerIds);
    }

    public static RampConfig empty() {
        return new RampConfig(
                Collections.emptySet(),
                Collections.emptySet(),
                Collections.emptySet(),
                Collections.emptySet(),
                Collections.emptySet(),
                Collections.emptySet()
        );
    }

    private Set<Integer> safeCopy(Set<Integer> ids) {
        if (ids == null) {
            return Collections.emptySet();
        }

        return new HashSet<>(ids);
    }

    public boolean isRamp(int id) {
        return isRampLeft(id)
                || isRampRight(id)
                || isLongRampRightLower(id)
                || isLongRampRightUpper(id)
                || isLongRampLeftUpper(id)
                || isLongRampLeftLower(id);
    }

    public boolean isRampLeft(int id) {
        return rampLeftIds.contains(id);
    }

    public boolean isRampRight(int id) {
        return rampRightIds.contains(id);
    }

    public boolean isLongRampRightLower(int id) {
        return longRampRightLowerIds.contains(id);
    }

    public boolean isLongRampRightUpper(int id) {
        return longRampRightUpperIds.contains(id);
    }

    public boolean isLongRampLeftUpper(int id) {
        return longRampLeftUpperIds.contains(id);
    }

    public boolean isLongRampLeftLower(int id) {
        return longRampLeftLowerIds.contains(id);
    }
}