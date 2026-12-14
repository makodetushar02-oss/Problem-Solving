import java.io.*;
import java.util.*;

public class TimeSeries {
    static final int INSP = 0, EMER = 1, LAND = 2, TAKE = 3, RES = 4;

    static class Op {
        int type, arrival, seq, remaining;
        String id;
        Op(int type, String id, int arrival, int seq, int dur) {
            this.type = type; this.id = id; this.arrival = arrival;
            this.seq = seq; this.remaining = dur;
        }
    }

    static class Cmd {
        String name, id;
        int time, dur, idx;
    }

    static int rank(int type) {
        switch (type) {
            case EMER: return 0;
            case INSP: return 1;
            case LAND: return 2;
            case TAKE: return 3;
            default:   return 4;
        }
    }

    static List<Op> waiting = new ArrayList<>();
    static Op running = null;
    static int runEnd = -1;
    static int blockEnd = -1;
    static int inspCounter = 0;

    static void startBest(int t) {
        if (running != null || blockEnd > t || waiting.isEmpty()) return;
        Op best = waiting.get(0);
        for (Op o : waiting) {
            if (rank(o.type) < rank(best.type)
                    || (rank(o.type) == rank(best.type)
                    && (o.arrival < best.arrival
                    || (o.arrival == best.arrival && o.seq < best.seq)))) {
                best = o;
            }
        }
        waiting.remove(best);
        running = best;
        runEnd = t + best.remaining;
    }

    static void pauseRunning(int t) {
        running.remaining = runEnd - t;
        waiting.add(running);
        running = null;
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        String line = br.readLine();
        while (line != null && line.trim().isEmpty()) line = br.readLine();
        int n = Integer.parseInt(line.trim());

        List<Cmd> cmds = new ArrayList<>();
        int maxT = 0;
        int read = 0;
        while (read < n && (line = br.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) continue;
            String[] p = line.split("\\s+");
            Cmd c = new Cmd();
            c.idx = read++;
            String nm = p[0].toUpperCase();

            if (nm.startsWith("LAND"))         c.name = "LAND";
            else if (nm.startsWith("TAKE"))    c.name = "TAKEOFF";
            else if (nm.startsWith("RESERVE")) c.name = "RESERVE";
            else if (nm.startsWith("EMERG"))   c.name = "EMERGENCY";
            else if (nm.startsWith("BLOCK"))   c.name = "BLOCK";
            else if (nm.startsWith("CANCEL"))  c.name = "CANCEL";
            else                               c.name = "T";

            c.time = Integer.parseInt(p[1]);
            switch (c.name) {
                case "LAND": case "TAKEOFF": case "RESERVE": case "EMERGENCY":
                    c.id = p[2]; c.dur = Integer.parseInt(p[3]); break;
                case "BLOCK":
                    c.dur = Integer.parseInt(p[2]); break;
                case "CANCEL":
                    c.id = p[2]; break;
                default: break;
            }
            if (c.name.equals("T")) maxT = Math.max(maxT, c.time);
            cmds.add(c);
        }

        String[] order = {"CANCEL", "BLOCK", "EMERGENCY", "LAND", "TAKEOFF", "RESERVE"};
        StringBuilder sb = new StringBuilder();

        for (int t = 0; t <= maxT; t++) {
            if (running != null && runEnd == t) {
                Op done = running;
                running = null;
                if (done.type == LAND || done.type == EMER) {
                    waiting.add(new Op(INSP, "#insp", t, 100000 + (inspCounter++), 2));
                }
            }
            startBest(t);

            for (String name : order) {
                for (Cmd c : cmds) {
                    if (c.time != t || !c.name.equals(name)) continue;
                    switch (name) {
                        case "CANCEL": {
                            if (running != null && running.id.equals(c.id)) {
                                running = null;
                            } else {
                                Iterator<Op> it = waiting.iterator();
                                while (it.hasNext()) {
                                    Op o = it.next();
                                    if (o.type != INSP && o.id.equals(c.id)) { it.remove(); break; }
                                }
                            }
                            break;
                        }
                        case "BLOCK": {
                            if (blockEnd > t) {
                                blockEnd = Math.max(blockEnd, t + c.dur);
                            } else {
                                if (running != null) pauseRunning(t);
                                blockEnd = t + c.dur;
                            }
                            break;
                        }
                        case "EMERGENCY": {
                            waiting.add(new Op(EMER, c.id, t, c.idx, c.dur));
                            if (blockEnd <= t && running != null && running.type != EMER) {
                                pauseRunning(t);
                                startBest(t);
                            }
                            break;
                        }
                        case "LAND":
                            waiting.add(new Op(LAND, c.id, t, c.idx, c.dur)); break;
                        case "TAKEOFF":
                            waiting.add(new Op(TAKE, c.id, t, c.idx, c.dur)); break;
                        case "RESERVE":
                            waiting.add(new Op(RES, c.id, t, c.idx, c.dur)); break;
                    }
                }
            }
            startBest(t);

            for (Cmd c : cmds) {
                if (c.time == t && c.name.equals("T")) {
                    int ans = 2;
                    if (blockEnd > t) ans = 3;
                    else if (running != null && (running.type == EMER || running.type == INSP)) ans = 3;
                    sb.append(ans).append("\n");
                }
            }
        }
        System.out.print(sb);
    }
}