package chatonl;

import javax.swing.*;
import java.awt.*;

public class ChatBubble extends JPanel {

    private boolean isMine;
    private String sender;
    private String time;
    private String message;

    public ChatBubble(String sender, String time, String message, boolean isMine) {
        this.sender = sender;
        this.time = time;
        this.message = message;
        this.isMine = isMine;

        setLayout(new FlowLayout(isMine ? FlowLayout.RIGHT : FlowLayout.LEFT));
        setOpaque(false);

        JLabel avatar = new JLabel("●");
        avatar.setFont(new Font("Arial", Font.BOLD, 18));
        avatar.setForeground(Color.GRAY);

        JLabel text = new JLabel("<html><b>" + sender + " · " + time + "</b><br>" + message + "</html>");
        text.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        text.setOpaque(true);
        text.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        if (isMine) {
            text.setBackground(new Color(0, 132, 255));
            text.setForeground(Color.WHITE);
        } else {
            text.setBackground(new Color(230, 230, 230));
            text.setForeground(Color.BLACK);
        }

        if (!isMine) add(avatar);
        add(text);
        if (isMine) add(avatar);
    }

    public boolean isMine() {
        return isMine;
    }

    // 👉 DÙNG ĐỂ LƯU FILE
    public String toSaveString() {
        return sender + "|" + time + "|" + message;
    }
}
