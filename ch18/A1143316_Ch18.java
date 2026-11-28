import javax.swing.*;
import java.awt.*;

public class A1143316_Ch18 extends JPanel {

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // 1. 天空與草地
        // 天空：上半部
        g.setColor(new Color(135, 206, 235));
        g.fillRect(0, 0, 500, 200);

        // 草地：下半部
        g.setColor(new Color(76, 175, 80));
        g.fillRect(0, 200, 500, 200);


        // 2. 太陽
        g.setColor(Color.YELLOW);
        g.fillOval(380, 35, 80, 80);

        // 使用 for 迴圈畫出 8 條光芒
        int sunX = 420;
        int sunY = 75;

        for (int i = 0; i < 8; i++) {

            double angle = 2 * Math.PI * i / 8;

            int x1 = sunX + (int)(48 * Math.cos(angle));
            int y1 = sunY + (int)(48 * Math.sin(angle));

            int x2 = sunX + (int)(65 * Math.cos(angle));
            int y2 = sunY + (int)(65 * Math.sin(angle));

            g.drawLine(x1, y1, x2, y2);
        }


        // 3. 雲朵
        // 使用三個重疊的白色橢圓
        g.setColor(Color.WHITE);

        g.fillOval(55, 65, 80, 45);
        g.fillOval(90, 45, 85, 60);
        g.fillOval(135, 65, 75, 45);


        // 4. 房屋主體
        // 先填滿顏色
        g.setColor(new Color(255, 224, 179));
        g.fillRect(150, 185, 200, 165);

        // 再畫黑色外框
        g.setColor(Color.BLACK);
        g.drawRect(150, 185, 200, 165);


        // 5. 屋頂
        // 只能使用三條 drawLine
        g.setColor(Color.RED);

        // 左邊斜線
        g.drawLine(135, 185, 250, 105);

        // 右邊斜線
        g.drawLine(250, 105, 365, 185);

        // 底部橫線
        g.drawLine(365, 185, 135, 185);


        // 6. 門
        // 使用圓角矩形
        g.setColor(new Color(139, 69, 19));
        g.fillRoundRect(235, 265, 60, 85, 16, 16);

        // 門把
        g.setColor(Color.YELLOW);
        g.fillOval(282, 307, 9, 9);


        // 7. 左邊窗戶
        // 白色填滿
        g.setColor(Color.WHITE);
        g.fillRect(175, 220, 45, 48);

        // 黑色外框
        g.setColor(Color.BLACK);
        g.drawRect(175, 220, 45, 48);

        // 十字窗框
        g.drawLine(197, 220, 197, 268);
        g.drawLine(175, 244, 220, 244);


        // 右邊窗戶
        // 白色填滿
        g.setColor(Color.WHITE);
        g.fillRect(285, 220, 45, 48);

        // 黑色外框
        g.setColor(Color.BLACK);
        g.drawRect(285, 220, 45, 48);

        // 十字窗框
        g.drawLine(307, 220, 307, 268);
        g.drawLine(285, 244, 330, 244);


        // 8. 學號與姓名
        g.setColor(Color.BLACK);
        g.setFont(new Font("Microsoft JhengHei", Font.PLAIN, 16));

        g.drawString("A1143316 陳彥綸", 12, 385);

    }


    public static void main(String[] args) {

        JFrame frame = new JFrame("我的小房子");

        A1143316_Ch18 panel = new A1143316_Ch18();

        // 設定畫布大小 500 × 400
        panel.setPreferredSize(new Dimension(500, 400));

        frame.add(panel);

        frame.pack();

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        frame.setLocationRelativeTo(null);

        frame.setVisible(true);
    }
}