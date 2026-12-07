import java.util.*;

public class CpuSchedulingSim {

    static class Proc {
        String id;
        int arrival = 0;
        int burst;
        int remaining;
        int completion;
        int turnaround;
        int waiting;

        Proc(String id, int burst) {
            this.id = id;
            this.burst = burst;
            this.remaining = burst;
        }
    }

    static List<Proc> createTable() {
        List<Proc> list = new ArrayList<>();
        list.add(new Proc("P1", 7));
        list.add(new Proc("P2", 4));
        list.add(new Proc("P3", 1));
        list.add(new Proc("P4", 5));
        list.add(new Proc("P5", 3));
        return list;
    }

    static void runNonPreemptive(String title, List<Proc> order, boolean showOrder) {
        System.out.println("== " + title + " ==");
        if (showOrder) printOrder(order);
        StringBuilder gantt = new StringBuilder("Gantt: 0");
        int time = 0;

        for (Proc p : order) {
            time += p.burst;
            p.completion = time;
            gantt.append("| ").append(p.id).append(" |").append(time);
        }

        System.out.println(gantt);
        printResults(order);
    }

    static void printOrder(List<Proc> order) {
        StringBuilder sb = new StringBuilder("Order: ");
        for (int i = 0; i < order.size(); i++) {
            sb.append(order.get(i).id);
            if (i < order.size() - 1) sb.append(", ");
        }
        System.out.println(sb);
    }

    static void runFCFS() {
        runNonPreemptive("FCFS", createTable(), false);
    }

    static void runSJF() {
        List<Proc> list = createTable();
        list.sort(Comparator.comparingInt(p -> p.burst));

        runNonPreemptive("SJF (non-preemptive)", list, true);
    }

    static void runRR(int q) {
        List<Proc> list = createTable();
        Queue<Proc> queue = new LinkedList<>(list);
        StringBuilder gantt = new StringBuilder("Gantt: 0");
        int time = 0;

        while (!queue.isEmpty()) {
            Proc p = queue.poll();
            int run = Math.min(q, p.remaining);
            time += run;
            p.remaining -= run;
            gantt.append("|").append(p.id).append("|").append(time);

            if (p.remaining > 0) {
                queue.add(p);
            } else {
                p.completion = time;
            }
        }

        System.out.println("== RR (q=" + q + ") ==");
        System.out.println(gantt);
        printResults(list);
        System.out.println("Total CPU Time: " + time);
    }

    static void printResults(List<Proc> list) {
        double totalW = 0, totalT = 0;

        for (Proc p : list) {
            p.turnaround = p.completion - p.arrival;
            p.waiting = p.turnaround - p.burst;
            totalW += p.waiting;
            totalT += p.turnaround;
            System.out.println(p.id + " W=" + p.waiting + " T=" + p.turnaround);
        }

        System.out.printf("AVG Waiting=%.1f AVG Turnaround=%.1f%n",
                totalW / list.size(), totalT / list.size());
        System.out.println();
    }

    public static void main(String[] args) {
        runFCFS();
        runSJF();
        runRR(3);
    }
}
