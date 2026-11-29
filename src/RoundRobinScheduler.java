/*
 * File: RoundRobinScheduler.java
 * Author: Cardenas, Lucky Emmanuel B.
 * Description: Round Robin (preemptive) with a time quantum.
 *   Rules used:
 *   - The ready queue is first come first served.
 *   - If a new process arrives at the same time a running process uses up its quantum,
 *     the new process goes into the queue BEFORE the preempted process.
 *   - If the queue is empty, the CPU is idle until the next arrival.
 */
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class RoundRobinScheduler {

    public CpuResult run(List<ProcessInfo> processList, int timeQuantum) {
        CpuResult result = new CpuResult();
        result.processList = processList;

        // processes that have not arrived yet, sorted by arrival time then process number
        List<ProcessInfo> notArrivedYet = new ArrayList<>(processList);
        Collections.sort(notArrivedYet, new Comparator<ProcessInfo>() {
            public int compare(ProcessInfo first, ProcessInfo second) {
                if (first.arrivalTime != second.arrivalTime) {
                    return first.arrivalTime - second.arrivalTime;
                }
                return first.id - second.id;
            }
        });

        Queue<ProcessInfo> readyQueue = new LinkedList<>();
        int currentTime = 0;
        int finishedCount = 0;

        while (finishedCount < processList.size()) {

            // move every process that has arrived into the ready queue
            while (notArrivedYet.size() > 0 && notArrivedYet.get(0).arrivalTime <= currentTime) {
                readyQueue.add(notArrivedYet.remove(0));
            }

            if (readyQueue.isEmpty()) {
                // nothing to run, so the CPU is idle until the next process arrives
                int nextArrival = notArrivedYet.get(0).arrivalTime;
                result.ganttBlocks.add(new GanttBlock("Idle", currentTime, nextArrival));
                currentTime = nextArrival;
                continue;
            }

            ProcessInfo current = readyQueue.poll();

            // first time this process gets the CPU
            if (current.startTime == -1) {
                current.startTime = currentTime;
                current.responseTime = currentTime - current.arrivalTime;
            }

            int runTime = timeQuantum;
            if (current.remainingTime < timeQuantum) {
                runTime = current.remainingTime;
            }

            result.ganttBlocks.add(new GanttBlock("P" + current.id, currentTime, currentTime + runTime));
            currentTime = currentTime + runTime;
            current.remainingTime = current.remainingTime - runTime;

            // processes that arrived while this one was running go in first
            while (notArrivedYet.size() > 0 && notArrivedYet.get(0).arrivalTime <= currentTime) {
                readyQueue.add(notArrivedYet.remove(0));
            }

            if (current.remainingTime == 0) {
                current.completionTime = currentTime;
                finishedCount++;
            } else {
                readyQueue.add(current);   // goes to the back of the line
            }
        }

        result.calculateTotals();
        return result;
    }
}
