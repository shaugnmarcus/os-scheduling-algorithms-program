/*
 * File: SjfScheduler.java
 * Author: <Theodore Sam Serrano>
 * Description: Shortest Job First (non-preemptive).
 *   Rules used:
 *   - Among the processes that already arrived, pick the smallest burst time.
 *   - If burst times are tied, pick the earlier arrival time.
 *   - If still tied, pick the lower process number.
 *   - If nobody has arrived yet, the CPU is idle until the next arrival.
 */
import java.util.ArrayList;
import java.util.List;

public class SjfScheduler {

    public CpuResult run(List<ProcessInfo> processList) {
        CpuResult result = new CpuResult();
        result.processList = processList;

        List<ProcessInfo> notFinished = new ArrayList<>(processList);
        int currentTime = 0;

        while (notFinished.size() > 0) {

            // find the best process among those that already arrived
            ProcessInfo chosen = null;
            for (ProcessInfo process : notFinished) {
                if (process.arrivalTime <= currentTime) {
                    if (chosen == null) {
                        chosen = process;
                    } else if (process.burstTime < chosen.burstTime) {
                        chosen = process;
                    } else if (process.burstTime == chosen.burstTime) {
                        if (process.arrivalTime < chosen.arrivalTime) {
                            chosen = process;
                        } else if (process.arrivalTime == chosen.arrivalTime && process.id < chosen.id) {
                            chosen = process;
                        }
                    }
                }
            }

            if (chosen == null) {
                // nobody arrived yet, so the CPU is idle until the earliest next arrival
                int nextArrival = notFinished.get(0).arrivalTime;
                for (ProcessInfo process : notFinished) {
                    if (process.arrivalTime < nextArrival) {
                        nextArrival = process.arrivalTime;
                    }
                }
                result.ganttBlocks.add(new GanttBlock("Idle", currentTime, nextArrival));
                currentTime = nextArrival;
            } else {
                chosen.startTime = currentTime;
                chosen.responseTime = currentTime - chosen.arrivalTime;

                int endTime = currentTime + chosen.burstTime;
                result.ganttBlocks.add(new GanttBlock("P" + chosen.id, currentTime, endTime));

                chosen.completionTime = endTime;
                currentTime = endTime;
                notFinished.remove(chosen);
            }
        }

        result.calculateTotals();
        return result;
    }
}