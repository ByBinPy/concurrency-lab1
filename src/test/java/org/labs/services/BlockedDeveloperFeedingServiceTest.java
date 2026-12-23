package org.labs.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Timeout(10)
class BlockedDeveloperFeedingServiceTest {

    @Test
    void eatsEveryPortion() throws InterruptedException {
        var stats = new BlockedDeveloperFeedingService(7, 2, 10_001).startLunch();

        assertEquals(10_001L, stats.values().stream().mapToLong(Long::longValue).sum());
    }

    @Test
    void distributesPortionsApproximatelyEvenly() throws InterruptedException {
        var stats = new BlockedDeveloperFeedingService(7, 2, 70_000).startLunch();

        assertEquals(7, stats.size());
        stats.forEach((id, eaten) -> assertEquals(10_000.0, eaten.doubleValue(), 1_000.0, "Developer " + id));
    }

    @Test
    void twoDevelopersFinishWithOneWaiter() throws InterruptedException {
        var stats = new BlockedDeveloperFeedingService(2, 1, 100).startLunch();

        assertEquals(100L, stats.get(1) + stats.get(2));
    }

    @Test
    void onePortionFeedsOnlyOneDeveloper() throws InterruptedException {
        var stats = new BlockedDeveloperFeedingService(5, 2, 1).startLunch();

        assertEquals(1, stats.values().stream().filter(count -> count == 1).count());
        assertEquals(4, stats.values().stream().filter(count -> count == 0).count());
    }
}
