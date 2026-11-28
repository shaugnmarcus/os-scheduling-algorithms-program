/*
 * File: ScanScheduler.java
 * Author: Shaugn Marcus Concepcion
 * Description: SCAN (elevator) algorithm.
 * Rules used:
 *   - The head starts moving in the chosen direction and serves requests on the way.
 *   - It always goes all the way to the physical end of the disk (track 0 or the last track),
 *     even if there are no more requests i9kn that direction.
 *   - Then it reverses and serves the remaining requests.
 */
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ScanScheduler {

    public DiskResult run(int startingHead, List<Integer> requests, int lastTrack, boolean movingUp) {
        DiskResult result = new DiskResult(startingHead);

        List<Integer> sortedRequests = new ArrayList<>(requests);
        Collections.sort(sortedRequests);

        if (movingUp) {
            // 1. go up. serve requests at or above the starting head (smallest first)
            for (int i = 0; i < sortedRequests.size(); i++) {
                int track = sortedRequests.get(i);
                if (track >= startingHead) {
                    result.addMove(track, true);
                }
            }

            // 2. continue to the last track of the disk
            if (result.getCurrentPosition() != lastTrack) {
                result.addMove(lastTrack, false);
            }

            // 3. go back down. serve requests below the starting head (biggest first)
            for (int i = sortedRequests.size() - 1; i >= 0; i--) {
                int track = sortedRequests.get(i);
                if (track < startingHead) {
                    result.addMove(track, true);
                }
            }
        } else {
            // 1. go down. serve requests at or below the starting head (biggest first)
            for (int i = sortedRequests.size() - 1; i >= 0; i--) {
                int track = sortedRequests.get(i);
                if (track <= startingHead) {
                    result.addMove(track, true);
                }
            }

            // 2. continue to track 0
            if (result.getCurrentPosition() != 0) {
                result.addMove(0, false);
            }

            // 3. go back up. serve requests above the starting head (smallest first)
            for (int i = 0; i < sortedRequests.size(); i++) {
                int track = sortedRequests.get(i);
                if (track > startingHead) {
                    result.addMove(track, true);
                }
            }
        }

        result.calculateAverage();
        return result;
    }
}