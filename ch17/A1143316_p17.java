import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
public class A1143316_p17 extends JFrame {
	public A1143316_p17(){
		setTitle("單位換算器");
		setSize(480, 280);
		setLocationRelativeTo(null);
		BorderLayout border = new BorderLayout(2, 5);
        setLayout(border);
		JComboBox typeBox = new JComboBox();
		
		typeBox.addItem("長度");
        typeBox.addItem("重量");
        typeBox.addItem("溫度");
        add(typeBox, BorderLayout.NORTH);
		
		JPanel centerPanel = new JPanel(new GridLayout(2, 1, 5, 10));//(列數, 欄數, 水平間距, 垂直間距)
		JTextField inputField = new JTextField();//設定輸入欄
		JComboBox sourceBox = new JComboBox();//第一列
        sourceBox.addItem("公尺");
        sourceBox.addItem("公分");
        sourceBox.addItem("英吋");
        sourceBox.addItem("英尺");
        centerPanel.add(inputField);
        centerPanel.add(sourceBox);//移至中間
		
		
		JTextField resultField = new JTextField();//第二列
		JComboBox  targetBox = new JComboBox();
        targetBox.addItem("公尺");
        targetBox.addItem("公分");
        targetBox.addItem("英吋");
        targetBox.addItem("英尺");
        centerPanel.add(resultField);
        centerPanel.add(targetBox);//移至中間
		
		
		add(centerPanel, BorderLayout.CENTER);
		
		JButton convertButton = new JButton("換算");//建立換算按鈕
        add(convertButton, BorderLayout.SOUTH);	
        convertButton.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
             double value = Double.parseDouble(inputField.getText());// 取得使用者輸入的數值
             String type = (String) typeBox.getSelectedItem();// 取得目前選擇的換算類型
             String source = (String) sourceBox.getSelectedItem();// 取得來源單位
             String target = (String) targetBox.getSelectedItem();// 取得目標單位
             double result = 0;
            if (type.equals("長度")) {
            double meter = 0;
            
			if (source.equals("公尺")) {
                meter = value;
            }
            else if (source.equals("公分")) {
                meter = value / 100;
            }
            else if (source.equals("英吋")) {
                meter = value * 0.0254;
            }
            else if (source.equals("英尺")) {
                meter = value * 0.3048;
            }
            
            if (target.equals("公尺")) {
                result = meter;
            }
            else if (target.equals("公分")) {
                result = meter * 100;
            }
            else if (target.equals("英吋")) {
                result = meter / 0.0254;
            }
            else if (target.equals("英尺")) {
                result = meter / 0.3048;
            }
           }
		   
		   else if (type.equals("重量")) {
           double kilogram = 0;

		   if (source.equals("公斤")) {
               kilogram = value;
		   }
		   else if (source.equals("公克")) {
               kilogram = value / 1000;
		   }
		   else if (source.equals("磅")) {
               kilogram = value * 0.45359237;
		   }
		   else if (source.equals("盎司")) {
			   kilogram = value * 0.028349523125;
		  }

    
		  if (target.equals("公斤")) {
               result = kilogram;
		  }
		  else if (target.equals("公克")) {
               result = kilogram * 1000;
		  }
		  else if (target.equals("磅")) {
			   result = kilogram / 0.45359237;
		  }
		  else if (target.equals("盎司")) {
			   result = kilogram / 0.028349523125;
		  }
          }
		   
		  else if (type.equals("溫度")) {
		  double celsius = 0;

		  if (source.equals("攝氏")) {
			  celsius = value;
		  }
		  else if (source.equals("華氏")) {
			  celsius = (value - 32) * 5.0 / 9.0;
		  }
		  else if (source.equals("克氏")) {
			  celsius = value - 273.15;
		  }

         if (target.equals("攝氏")) {
			  result = celsius;
		 }
		 else if (target.equals("華氏")) {
			  result = celsius * 9.0 / 5.0 + 32;
		 }
		 else if (target.equals("克氏")) {
			  result = celsius + 273.15;
		 }

}
        resultField.setText(String.valueOf(result));
       }
    });		
		
		typeBox.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                sourceBox.removeAllItems();// 清除原本的單位選項
                targetBox.removeAllItems();
		if (typeBox.getSelectedItem().equals("長度")) {
            sourceBox.addItem("公尺");
            sourceBox.addItem("公分");
            sourceBox.addItem("英吋");
            sourceBox.addItem("英尺");

            targetBox.addItem("公尺");
            targetBox.addItem("公分");
            targetBox.addItem("英吋");
            targetBox.addItem("英尺");
        }

        // 選擇重量
        else if (typeBox.getSelectedItem().equals("重量")) {
            sourceBox.addItem("公斤");
            sourceBox.addItem("公克");
            sourceBox.addItem("磅");
            sourceBox.addItem("盎司");

            targetBox.addItem("公斤");
            targetBox.addItem("公克");
            targetBox.addItem("磅");
            targetBox.addItem("盎司");
        }

        // 選擇溫度
        else if (typeBox.getSelectedItem().equals("溫度")) {
            sourceBox.addItem("攝氏");
            sourceBox.addItem("華氏");
            sourceBox.addItem("克氏");

            targetBox.addItem("攝氏");
            targetBox.addItem("華氏");
            targetBox.addItem("克氏");
        }
	  }
	});
	
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
	}
	 public static void main(String[] args) {

        A1143316_p17 frame = new A1143316_p17();
        frame.setVisible(true);
    }
}