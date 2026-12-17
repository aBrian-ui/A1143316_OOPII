// Ch18_11, 骰子遊戲客戶端（Swing 視窗 + Socket）
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import javax.swing.*;

public class Ch18_11 extends JFrame {
    private DicePanel[] dice = new DicePanel[4];  // 0,1 玩家; 2,3 莊家
    private JLabel lblMsg = new JLabel("按「擲骰子」開始", JLabel.CENTER);
    private JLabel lblScore = new JLabel("勝0 敗0 和0", JLabel.CENTER);
    private JButton btnRoll = new JButton("擲骰子");
    private int win, lose, tie;
    private int chips = 100;
    private boolean connected = true;
    private JLabel lblChips = new JLabel("籌碼：100", JLabel.CENTER);
    private JSpinner bet = new JSpinner(new SpinnerNumberModel(10, 1, 100, 1));
    private JButton btnRank = new JButton("排行榜");
    private JTextArea chat = new JTextArea(8, 30);
    private JTextField txtChat = new JTextField(20);
    private JButton btnSend = new JButton("送出");
    private Socket s;
    private BufferedReader in;
    private PrintWriter out;

    public Ch18_11(String host, String name) throws IOException {
        super("網路骰子對戰 - 延伸挑戰版 V2");
        s = new Socket(host, 2525);            // 連上伺服器
        in = new BufferedReader(
                 new InputStreamReader(s.getInputStream(), "UTF-8"));
        out = new PrintWriter(new OutputStreamWriter(
                 s.getOutputStream(), "UTF-8"), true);   // 自動 flush

        JPanel board = new JPanel(new GridLayout(2, 3, 12, 12));
        board.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        Color blue = new Color(30, 110, 200);
        Color red = new Color(210, 60, 50);
        board.add(new JLabel("玩家", JLabel.CENTER));
        board.add(dice[0] = new DicePanel(blue));
        board.add(dice[1] = new DicePanel(blue));
        board.add(new JLabel("莊家", JLabel.CENTER));
        board.add(dice[2] = new DicePanel(red));
        board.add(dice[3] = new DicePanel(red));

        lblMsg.setFont(new Font(Font.DIALOG, Font.BOLD, 20));
        JPanel bottom = new JPanel(new GridLayout(5, 1, 5, 5));
        bottom.setBorder(BorderFactory.createEmptyBorder(0, 15, 15, 15));
        bottom.add(lblMsg);
        bottom.add(lblScore);
        bottom.add(lblChips);
        JPanel controls = new JPanel();
        controls.add(new JLabel("下注："));
        controls.add(bet);
        controls.add(btnRoll);
        controls.add(btnRank);
        bottom.add(controls);
        bottom.add(new JLabel("豹子優先，籌碼用完即結束", JLabel.CENTER));
        add(board, BorderLayout.CENTER);
        JPanel chatPanel = new JPanel(new BorderLayout(5, 5));
        chatPanel.setBorder(BorderFactory.createTitledBorder("聊天室"));
        chat.setEditable(false);
        chat.setLineWrap(true);
        chatPanel.add(new JScrollPane(chat), BorderLayout.CENTER);
        JPanel input = new JPanel();
        input.add(txtChat);
        input.add(btnSend);
        chatPanel.add(input, BorderLayout.SOUTH);
        add(chatPanel, BorderLayout.EAST);
        btnRank.addActionListener(e -> out.println("RANK"));
        btnSend.addActionListener(e -> sendChat());
        txtChat.addActionListener(e -> sendChat());
        add(bottom, BorderLayout.SOUTH);

        btnRoll.addActionListener(e -> roll());
        addWindowListener(new WindowAdapter() {   // 關窗時通知伺服器
            public void windowClosing(WindowEvent e) {
                out.println("BYE");
                try { s.close(); } catch (IOException ex) {}
            }
        });
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setMinimumSize(new Dimension(780, 420));
        setSize(Math.max(getWidth(), 820), Math.max(getHeight(), 460));
        setLocationRelativeTo(null);
        out.println("NAME " + name);
        // 唯一的接收執行緒，避免聊天訊息被當成骰子結果
        new Thread(() -> receive()).start();
    }

    private void roll() {
        try { bet.commitEdit(); }
        catch (java.text.ParseException e) { lblMsg.setText("請輸入有效下注金額"); return; }
        btnRoll.setEnabled(false);
        bet.setEnabled(false);
        lblMsg.setText("擲骰子中...");
        out.println("ROLL " + bet.getValue());
    }

    private void sendChat() {
        String msg = txtChat.getText().trim();
        if (!msg.isEmpty()) {
            out.println("SAY " + msg);
            txtChat.setText("");
        }
    }

    private void receive() {
        try {
            String line;
            while ((line = in.readLine()) != null) {
                final String msg = line;
                SwingUtilities.invokeLater(() -> handle(msg));
            }
        } catch (IOException e) {
            // 斷線後統一更新畫面
        } finally {
            SwingUtilities.invokeLater(() -> {
                connected = false;
                lblMsg.setText("與伺服器的連線中斷");
                btnRoll.setEnabled(false);
                bet.setEnabled(false);
                btnRank.setEnabled(false);
                btnSend.setEnabled(false);
                txtChat.setEnabled(false);
            });
        }
    }

    private void handle(String msg) {
        if (msg.startsWith("RESULT ")) animate(msg.substring(7).split(","));
        else if (msg.startsWith("CHAT ")) {
            chat.append(msg.substring(5) + "\n");
            chat.setCaretPosition(chat.getDocument().getLength());
        } else if (msg.startsWith("RANK ")) {
            JOptionPane.showMessageDialog(this, msg.substring(5).replace(" | ", "\n"),
                    "勝場排行榜 TOP 3", JOptionPane.INFORMATION_MESSAGE);
        } else if (msg.startsWith("WELCOME ")) {
            setTitle("網路骰子對戰 - 延伸挑戰版 V2 - " + msg.substring(8));
        } else if (msg.startsWith("ERROR ")) {
            lblMsg.setText(msg.substring(6));
            btnRoll.setEnabled(connected && chips > 0);
            bet.setEnabled(connected && chips > 0);
        }
    }

    private void animate(String[] r) {                // 骰子滾動動畫
        int[] tick = {0};
        Timer t = new Timer(60, e -> {
            for (DicePanel d : dice)
                d.setValue((int) (Math.random() * 6) + 1);
            if (++tick[0] == 12) {
                ((Timer) e.getSource()).stop();
                showResult(r);
            }
        });
        t.start();
    }

    private void showResult(String[] r) {
        for (int i = 0; i < 4; i++)
            dice[i].setValue(Integer.parseInt(r[i]));
        int p = dice[0].getValue() + dice[1].getValue();
        int d = dice[2].getValue() + dice[3].getValue();
        String msg;
        if (r[4].equals("WIN"))       { win++;  msg = "你贏了！"; }
        else if (r[4].equals("LOSE")) { lose++; msg = "莊家贏！"; }
        else                          { tie++;  msg = "平手！"; }
        boolean playerBao = dice[0].getValue() == dice[1].getValue();
        boolean dealerBao = dice[2].getValue() == dice[3].getValue();
        if (playerBao && dealerBao) msg += " 雙方豹子";
        else if (playerBao) msg += " 玩家豹子";
        else if (dealerBao) msg += " 莊家豹子";
        lblMsg.setText(msg + " " + p + " : " + d);
        lblScore.setText("勝" + win + " 敗" + lose + " 和" + tie);
        chips = Integer.parseInt(r[5]);
        lblChips.setText("籌碼：" + chips);
        if (chips > 0) {
            int old = (Integer) bet.getValue();
            bet.setModel(new SpinnerNumberModel(Math.min(old, chips), 1, chips, 1));
        } else {
            lblMsg.setText("籌碼用完，遊戲結束！");
        }
        if (!connected) lblMsg.setText("與伺服器的連線中斷");
        btnRoll.setEnabled(connected && chips > 0);
        bet.setEnabled(connected && chips > 0);
    }

    public static void main(String[] args) {
        String host = (args.length > 0) ? args[0] : "127.0.0.1";
        SwingUtilities.invokeLater(() -> {
            try {
                String name = JOptionPane.showInputDialog(null, "請輸入玩家名稱：");
                if (name == null) return;
                if (name.trim().isEmpty()) name = "玩家";
                new Ch18_11(host, name.trim()).setVisible(true);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null,
                        "無法連線，請先執行 Ch18_10 伺服器");
            }
        });
    }
}

// 骰子面板：用 Graphics 畫出 1~6 點（貼在 Ch18_11.java 最下方）
class DicePanel extends JPanel {
    private int value = 1;
    private Color color;

    DicePanel(Color color) {
        this.color = color;
        setPreferredSize(new Dimension(90, 90));
    }

    void setValue(int v) { value = v; repaint(); }   // 改點數後重畫
    int getValue() { return value; }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth() - 10, h = getHeight() - 10;
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(5, 5, w, h, 20, 20);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(3));
        g2.drawRoundRect(5, 5, w, h, 20, 20);

        int L = 5 + w / 4, M = 5 + w / 2, R = 5 + w * 3 / 4;   // 左中右
        int T = 5 + h / 4, C = 5 + h / 2, B = 5 + h * 3 / 4;   // 上中下
        int[][][] pips = {
            {},
            {{M, C}},
            {{L, T}, {R, B}},
            {{L, T}, {M, C}, {R, B}},
            {{L, T}, {R, T}, {L, B}, {R, B}},
            {{L, T}, {R, T}, {M, C}, {L, B}, {R, B}},
            {{L, T}, {R, T}, {L, C}, {R, C}, {L, B}, {R, B}}
        };
        int rad = w / 10;
        for (int[] p : pips[value])
            g2.fillOval(p[0] - rad, p[1] - rad, rad * 2, rad * 2);
    }
}
