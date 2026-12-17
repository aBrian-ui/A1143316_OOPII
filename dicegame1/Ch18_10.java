// 骰子遊戲伺服器：依原始 Ch18_10 擴充
import java.io.*;
import java.net.*;
import java.util.*;

public class Ch18_10 {
    private static final HashMap<String, Integer> wins = new HashMap<>();
    private static final ArrayList<PrintWriter> clients = new ArrayList<>();
    private static int nextId = 0;

    public static void main(String[] args) throws IOException {
        ServerSocket svs = new ServerSocket(2525);
        System.out.println("骰子伺服器 V2（延伸挑戰版）啟動，等候玩家連線...");
        while (true) {
            Socket s = svs.accept();
            new Thread(() -> serve(s)).start();
        }
    }

    static void serve(Socket s) {
        Random rnd = new Random();
        int chips = 100;
        PrintWriter writer = null;
        String name = "";
        try (Socket socket = s;
             BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream(), "UTF-8"));
             PrintWriter out = new PrintWriter(new OutputStreamWriter(s.getOutputStream(), "UTF-8"), true)) {
            writer = out;
            String first = in.readLine();
            if (first == null || !first.startsWith("NAME ")) return;
            synchronized (Ch18_10.class) {
                name = first.substring(5).trim() + " #" + (++nextId);
                wins.put(name, 0);
                out.println("WELCOME " + name);
                clients.add(out);
            }
            broadcast("CHAT 系統：" + name + " 加入遊戲");
            String cmd;
            while ((cmd = in.readLine()) != null) {
                if (cmd.startsWith("ROLL ")) {
                    int bet;
                    try { bet = Integer.parseInt(cmd.substring(5).trim()); }
                    catch (NumberFormatException e) { out.println("ERROR 下注金額必須為整數"); continue; }
                    if (chips == 0) { out.println("ERROR 籌碼用完，遊戲結束"); continue; }
                    if (bet < 1 || bet > chips) {
                        out.println("ERROR 籌碼不足或下注金額不合法"); continue;
                    }
                    int p1 = roll(rnd), p2 = roll(rnd);
                    int d1 = roll(rnd), d2 = roll(rnd);
                    String r = judge(p1, p2, d1, d2);
                    if (r.equals("WIN")) { chips += bet; addWin(name); }
                    else if (r.equals("LOSE")) chips -= bet;
                    out.println("RESULT " + p1 + "," + p2 + "," + d1 + "," + d2 + "," + r + "," + chips);
                } else if (cmd.equals("RANK")) {
                    out.println("RANK " + ranking());
                } else if (cmd.startsWith("SAY ")) {
                    String msg = cmd.substring(4).trim();
                    if (!msg.isEmpty()) broadcast("CHAT " + name + "：" + msg);
                } else if (cmd.equals("BYE")) break;
                else out.println("ERROR 未知指令");
            }
        } catch (IOException e) {
            System.out.println("連線中斷: " + e.getMessage());
        } finally {
            synchronized (Ch18_10.class) { clients.remove(writer); }
            if (!name.isEmpty()) broadcast("CHAT 系統：" + name + " 離開遊戲");
        }
    }

    static int roll(Random rnd) { return rnd.nextInt(6) + 1; }

    // 豹子優先；同為豹子或同為非豹子時比較總點數
    static String judge(int p1, int p2, int d1, int d2) {
        boolean p = p1 == p2, d = d1 == d2;
        if (p && !d) return "WIN";
        if (!p && d) return "LOSE";
        int a = p1 + p2, b = d1 + d2;
        return a > b ? "WIN" : a < b ? "LOSE" : "TIE";
    }

    static synchronized void addWin(String name) {
        wins.put(name, wins.get(name) + 1);
    }

    static synchronized String ranking() {
        ArrayList<String> names = new ArrayList<>(wins.keySet());
        names.sort((a, b) -> {
            int c = Integer.compare(wins.get(b), wins.get(a));
            return c != 0 ? c : a.compareTo(b);
        });
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < Math.min(3, names.size()); i++) {
            if (i > 0) result.append(" | ");
            String n = names.get(i);
            result.append(i + 1).append(". ").append(n).append("：").append(wins.get(n)).append(" 勝");
        }
        return result.toString();
    }

    static synchronized void broadcast(String msg) {
        for (PrintWriter out : clients) out.println(msg);
    }
}
