import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class KMPVisualization extends JFrame {
    private JTextField mainTextField, patternTextField;
    private JButton startButton, nextButton;
    private VisualizationPanel visualizationPanel;
    private JTextArea infoTextArea;
    private String mainText, pattern;
    private char[] s_arr, t_arr;
    private int[] next;
    private int i = 0, j = 0;
    private boolean isMatching = false;

    public KMPVisualization() {
        setTitle("KMP 字符串匹配可视化");
        setSize(800, 600); // 增大窗口高度以容纳新的文本框
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // 创建输入面板
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new FlowLayout());

        JLabel mainTextLabel = new JLabel("主串:");
        mainTextField = new JTextField(20);
        // 设置主串默认值
        mainTextField.setText("abcabaabaabcacb"); 
        JLabel patternLabel = new JLabel("模式串:");
        patternTextField = new JTextField(10);
        // 设置模式串默认值
        patternTextField.setText("abaabcac"); 
        startButton = new JButton("开始匹配");
        nextButton = new JButton("下一步");
        nextButton.setEnabled(false);

        inputPanel.add(mainTextLabel);
        inputPanel.add(mainTextField);
        inputPanel.add(patternLabel);
        inputPanel.add(patternTextField);
        inputPanel.add(startButton);
        inputPanel.add(nextButton);

        // 创建可视化面板
        visualizationPanel = new VisualizationPanel();

        // 创建信息文本框
        infoTextArea = new JTextArea(10, 50);
        // 设置字体为 Microsoft YaHei，大小为 16 并加粗
        Font infoFont = new Font("Microsoft YaHei", Font.BOLD, 16); 
        infoTextArea.setFont(infoFont);
        infoTextArea.setEditable(false);
        JScrollPane infoScrollPane = new JScrollPane(infoTextArea);

        add(inputPanel, BorderLayout.NORTH);
        add(visualizationPanel, BorderLayout.CENTER);
        add(infoScrollPane, BorderLayout.SOUTH);

        // 添加开始按钮点击事件监听器
        startButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mainText = mainTextField.getText();
                pattern = patternTextField.getText();
                s_arr = mainText.toCharArray();
                t_arr = pattern.toCharArray();
                next = getNextArray(t_arr);
                i = 0;
                j = 0;
                isMatching = true;
                nextButton.setEnabled(true);
                startButton.setEnabled(false);
                visualizationPanel.updateState(i, j);
                infoTextArea.setText("开始匹配...\n");
            }
        });

        // 添加下一步按钮点击事件监听器
        nextButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (isMatching && i < s_arr.length && j < t_arr.length) {
                    if (j == -1 || s_arr[i] == t_arr[j]) {
                        infoTextArea.append("当前匹配位置: 主串 " + i + ", 模式串 " + j + "\n");
                        i++;
                        j++;
                    } else {
                        infoTextArea.append("不匹配，移动模式串到位置: " + next[j] + "\n");
                        j = next[j];
                    }
                    visualizationPanel.updateState(i, j);
                }

                if (j == t_arr.length) {
                    infoTextArea.append("匹配成功，模式串起始位置: " + (i - j) + "\n");
                    isMatching = false;
                    nextButton.setEnabled(false);
                    startButton.setEnabled(true);
                } else if (i >= s_arr.length) {
                    infoTextArea.append("匹配失败\n");
                    isMatching = false;
                    nextButton.setEnabled(false);
                    startButton.setEnabled(true);
                }
            }
        });
    }

    /**
     * 求出一个字符数组的next数组
     * @param t 字符数组
     * @return next数组
     */
    public static int[] getNextArray(char[] t) {
        int[] next = new int[t.length];
        next[0] = -1;
        next[1] = 0;
        int k;
        for (int j = 2; j < t.length; j++) {
            k = next[j - 1];
            while (k != -1) {
                if (t[j - 1] == t[k]) {
                    next[j] = k + 1;
                    break;
                } else {
                    k = next[k];
                }
            }
            if (k == -1) {
                next[j] = 0;
            }
        }
        return next;
    }

    private class VisualizationPanel extends JPanel {
        private int mainIndex = 0;
        private int patternIndex = 0;
    
        public void updateState(int mainIndex, int patternIndex) {
            this.mainIndex = mainIndex;
            this.patternIndex = patternIndex;
            repaint();
        }
    
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (mainText == null || pattern == null || next == null) return;
    
            // 进一步增大字体
            Font largerFont = new Font("Arial", Font.PLAIN, 40); 
            g.setFont(largerFont);
    
            int x = 50;
            int y = 50;
            int charWidth = 50; // 加大字符间距以适应更大的字体
    
            // 绘制主串
            for (int k = 0; k < mainText.length(); k++) {
                if (k >= mainIndex - patternIndex && k < mainIndex) {
                    g.setColor(Color.GREEN);
                } else if (k == mainIndex) {
                    g.setColor(Color.RED);
                    Font boldFont = new Font(largerFont.getName(), Font.BOLD, largerFont.getSize());
                    g.setFont(boldFont);
                } else {
                    g.setColor(Color.BLACK);
                }
                g.drawString(String.valueOf(mainText.charAt(k)), x + k * charWidth, y);
                if (k == mainIndex) {
                    g.setFont(largerFont);
                }
            }
    
            // 绘制模式串，使其与主串对应字符对齐
            y += 70; // 加大模式串与主串的垂直间距
            int patternStartX = x + (mainIndex - patternIndex) * charWidth;
            for (int k = 0; k < pattern.length(); k++) {
                if (k < patternIndex) {
                    g.setColor(Color.GREEN);
                } else if (k == patternIndex) {
                    g.setColor(Color.RED);
                    Font boldFont = new Font(largerFont.getName(), Font.BOLD, largerFont.getSize());
                    g.setFont(boldFont);
                } else {
                    g.setColor(Color.BLACK);
                }
                g.drawString(String.valueOf(pattern.charAt(k)), patternStartX + k * charWidth, y);
                if (k == patternIndex) {
                    g.setFont(largerFont);
                }
            }
    
            // 绘制 next 数组的值
            y += 70; // 加大 next 数组与模式串的垂直间距
            for (int k = 0; k < next.length; k++) {
                g.setColor(Color.BLUE);
                g.drawString(String.valueOf(next[k]), patternStartX + k * charWidth, y);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                KMPVisualization visualization = new KMPVisualization();
                visualization.setVisible(true);
            }
        });
    }
}