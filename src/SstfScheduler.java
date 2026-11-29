/*
 * File: SstfScheduler.java
 * Author: TUMBAGA, GRACIELA ANNE F.
 * Description: Shortest Seek Time First.
 *   Rules used:
 *   - Always go to the unserved request closest to the current head position.
 *   - If two requests are the same distance away, pick the lower track number.
 */
import java.util.ArrayList;
import java.util.List;

public class SstfScheduler {

    public DiskResult run(int startingHead, List<Integer> requests) {
        DiskResult result = new DiskResult(startingHead);
        List<Integer> notServedYet = new ArrayList<>(requests);

        while (notServedYet.size() > 0) {
            int headPosition = result.getCurrentPosition();

            // find the closest request
            int closestIndex = 0;
            for (int i = 1; i < notServedYet.size(); i++) {
                int distanceOfThis = Math.abs(notServedYet.get(i) - headPosition);
                int distanceOfClosest = Math.abs(notServedYet.get(closestIndex) - headPosition);

                if (distanceOfThis < distanceOfClosest) {
                    closestIndex = i;
                } else if (distanceOfThis == distanceOfClosest) {
                    // tie: choose the lower track number
                    if (notServedYet.get(i) < notServedYet.get(closestIndex)) {
                        closestIndex = i;
                    }
                }
            }

            int nextTrack = notServedYet.get(closestIndex);
            result.addMove(nextTrack, true);
            notServedYet.remove(closestIndex);
        }

        result.calculateAverage();
        return result;
    }
}