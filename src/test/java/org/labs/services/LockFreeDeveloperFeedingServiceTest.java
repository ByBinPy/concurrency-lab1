package org.labs.services;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class LockFreeDeveloperFeedingServiceTest {
    @Test
    public void testRightServiceConstructionResult() {
        int developersCount = 10;
        int waitersCount = 2;
        long bowlCount = 100;
        assertDoesNotThrow(() -> new LockFreeDeveloperFeedingService(developersCount, waitersCount, bowlCount));
        LockFreeDeveloperFeedingService feedingService = new LockFreeDeveloperFeedingService(developersCount, waitersCount, bowlCount);
        assertEquals(developersCount, feedingService.getBowlsEaten().length);
    }
    @Test
    public void testServiceConstructionResult_withInvalidConstructParams() {
        int developersCount = 10;
        int waitersCount = 5;
        long bowlCount = 100;
        assertThrows(IllegalArgumentException.class, () -> new LockFreeDeveloperFeedingService(developersCount, waitersCount, bowlCount));
    }
}
