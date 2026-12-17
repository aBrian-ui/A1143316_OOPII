import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class DiceSimulator extends JFrame implements ActionListener {

    JLabel diceLabel;
    JLabel infoLabel;
    JButton button;

    int count = 0;
    int sum = 0;
    double average = 0;

    Random random = new Random();

    public DiceSimulator() {

        // 設定視窗
        setTitle("骰子模擬器");
        setSize(400, 320);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // 上方：顯示統計資訊
        infoLabel = new JLabel("已擲 0 次，總和 0，平均 0.00");
        infoLabel.setHorizontalAlignment(JLabel.CENTER);
        add(infoLabel, BorderLayout.NORTH);

        // 中央：顯示骰子點數
        diceLabel = new JLabel("0");
        diceLabel.setFont(new Font("Arial", Font.BOLD, 60));
        diceLabel.setHorizontalAlignment(JLabel.CENTER);
        add(diceLabel, BorderLayout.CENTER);

        // 下方：擲骰子按鈕
        button = new JButton("擲骰子");
        add(button, BorderLayout.SOUTH);

        // 註冊事件監聽器
        button.addActionListener(this);

        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {

        // 隨機產生 1～6 的點數
        int dice = random.nextInt(6) + 1;

        // 更新骰子點數
        diceLabel.setText(String.valueOf(dice));

        // 計算次數、總和及平均
        count++;
        sum += dice;
        average = (double) sum / count;

        // 更新上方統計資訊
        infoLabel.setText(
            String.format("已擲 %d 次，總和 %d，平均 %.2f",
                          count, sum, average)
        );

        // 根據點數改變文字顏色
        if (dice == 6) {
            diceLabel.setForeground(Color.GREEN);
        }
        else if (dice == 1) {
            diceLabel.setForeground(Color.RED);
        }
        else {
            diceLabel.setForeground(Color.BLACK);
        }
    }

    public static void main(String[] args) {
        new DiceSimulator();
    }
}