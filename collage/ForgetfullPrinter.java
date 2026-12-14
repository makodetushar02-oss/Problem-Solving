import java.io.*;
import java.util.*;

public class ForgetfullPrinter {
    static final class Rope {
        Rope l, r;
        final char c;
        Rope(char c) { this.c = c; }
        Rope(Rope l, Rope r) { this.l = l; this.r = r; this.c = 0; }
    }
    static Rope cat(Rope a, Rope b) {
        if (a == null) return b;
        if (b == null) return a;
        return new Rope(a, b);
    }
    static final class Node {
        final Node prev, jump;
        final int depth;
        final char ch;
        final Rope gap;     
        final Rope jumpGap; 
        final Rope text;    

        Node(Node prev, char ch, Rope gap) {
            this.prev = prev;
            this.ch = ch;
            this.gap = gap;
            this.depth = depth(prev) + 1;
            this.text = cat(prev == null ? null : prev.text, cat(gap, new Rope(ch)));
            Node j = prev == null ? null : prev.jump;
            if (j != null && prev.depth - j.depth == j.depth - depth(j.jump)) {
                this.jump = j.jump;
                this.jumpGap = cat(j.jumpGap, cat(prev.jumpGap, gap));
            } else {
                this.jump = prev;
                this.jumpGap = gap;
            }
        }
    }
    static int depth(Node n) {
        return n == null ? 0 : n.depth;
    }
    static final class State {
        final Rope closed; 
        final Node top;    
        final Rope tail;  
        State(Rope closed, Node top, Rope tail) {
            this.closed = closed;
            this.top = top;
            this.tail = tail;
        }
    }
    static Rope segment(State s) {
        return cat(s.top == null ? null : s.top.text, s.tail);
    }
    static State erase(State s, int k) {
        if (s.top == null) return null; 
        int target = Math.max(0, s.top.depth - k);
        Node u = s.top;
        Rope kept = null;
        while (depth(u) > target) {
            if (depth(u.jump) >= target) {
                kept = cat(u.jumpGap, kept);
                u = u.jump;
            } else {
                kept = cat(u.gap, kept);
                u = u.prev;
            }
        }
        return new State(s.closed, u, cat(kept, s.tail));
    }
    static State lock(State s) {
        if (s.tail != null) { 
            Rope t = s.tail;
            if (t.l == null) {
                return new State(s.closed, new Node(s.top, t.c, null), null);
            }
            while (t.r.l != null) {
                Rope r = t.r;
                t.l = new Rope(t.l, r.l);
                t.r = r.r;
            }
            return new State(s.closed, new Node(s.top, t.r.c, t.l), null);
        }
        if (s.top != null) { 
            Node n = s.top;
            return new State(s.closed, n.prev, cat(n.gap, new Rope(n.ch)));
        }
        return null;
    }
    static State print(State s, char c) {
        if (c == '~') return erase(s, 1);
        if (c == '#') return new State(cat(s.closed, segment(s)), null, null);
        if (Character.isUpperCase(c) && s.top != null) s = erase(s, 1);
        // new char is unprotected, protected chars before it become its gap
        return new State(s.closed, new Node(s.top, c, s.tail), null);
    }
    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        String first = br.readLine();
        int n = first == null ? 0 : Integer.parseInt(first.trim());
        State cur = new State(null, null, null);
        ArrayDeque<State> history = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            String line = br.readLine();
            if (line == null) break;
            line = line.trim();
            State next = null;
            if (line.startsWith("PRINT")) {
                next = print(cur, line.charAt(line.length() - 1));
            } else if (line.equals("BACKSPACE")) {
                next = erase(cur, 1);
            } else if (line.equals("LOCK")) {
                next = lock(cur);
            } else if (line.startsWith("ERASE")) {
                next = erase(cur, Integer.parseInt(line.substring(6).trim()));
            } else if (line.equals("UNDO")) {
                if (!history.isEmpty()) cur = history.pop();
            }
            if (next != null) { 
                history.push(cur);
                cur = next;
            }
        }
        StringBuilder out = new StringBuilder();
        ArrayDeque<Rope> stack = new ArrayDeque<>();
        Rope all = cat(cur.closed, segment(cur));
        if (all != null) stack.push(all);
        while (!stack.isEmpty()) {
            Rope x = stack.pop();
            if (x.l == null) {
                out.append(x.c);
            } else {
                stack.push(x.r);
                stack.push(x.l);
            }
        }
        System.out.println(out);
    }
}