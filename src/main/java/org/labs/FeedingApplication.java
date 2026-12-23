package org.labs;

import org.labs.services.BlockedDeveloperFeedingService;

public class FeedingApplication {
    public static void main(String[] args) throws InterruptedException {
        BlockedDeveloperFeedingService lockFreeDeveloperFeedingService = new BlockedDeveloperFeedingService(4, 3, 1_000);
        lockFreeDeveloperFeedingService.startLunch();
    }
}