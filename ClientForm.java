package chatonl;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ClientForm extends JFrame {

    private JPanel chatPanel;
    private JTextField txtInput;
    private PrintWriter out;
    private BufferedReader in;
    private JButton btnEmoji;

    public ClientForm(String name) {
        setTitle("CLIENT CHAT - " + name);
        setSize(420, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel top = new JPanel();
        JButton btnDelete = new JButton("Xóa chat");
        JButton btnSave = new JButton("Lưu chat");
        JButton btnExit = new JButton("Thoát");
        top.add(btnDelete);
        top.add(btnSave);
        top.add(btnExit);
        add(top, BorderLayout.NORTH);

        chatPanel = new JPanel();
        chatPanel.setLayout(new BoxLayout(chatPanel, BoxLayout.Y_AXIS));
        add(new JScrollPane(chatPanel), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        btnEmoji = new JButton("😀");
        txtInput = new JTextField();
        JButton btnSend = new JButton("Gửi");
        bottom.add(btnEmoji, BorderLayout.WEST);
        bottom.add(txtInput, BorderLayout.CENTER);
        bottom.add(btnSend, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);

        new Thread(this::connect).start();

        btnSend.addActionListener(e -> {
            String msg = txtInput.getText().trim();
            if (msg.isEmpty()) return;
            out.println(msg);
            addBubble(name, now(), msg, true);
            txtInput.setText("");
        });

        btnDelete.addActionListener(e -> {
            out.println("__DELETE_CLIENT__");
            deleteMyMessages();
        });

        btnSave.addActionListener(e -> saveChat());
        btnEmoji.addActionListener(e -> showEmojiPopup());
        btnExit.addActionListener(e -> System.exit(0));

        setVisible(true);
    }

    private void connect() {
        try {
            Socket socket = new Socket("localhost", 1234);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);

            addBubble("Client", now(), "Đã kết nối server!", false);

            String msg;
            while ((msg = in.readLine()) != null) {
                addBubble("Server", now(), msg, false);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void addBubble(String sender, String time, String msg, boolean isMine) {
        chatPanel.add(new ChatBubble(sender, time, msg, isMine));
        chatPanel.revalidate();
    }

    private void deleteMyMessages() {
        for (Component c : chatPanel.getComponents()) {
            if (c instanceof ChatBubble && ((ChatBubble) c).isMine()) {
                chatPanel.remove(c);
            }
        }
        chatPanel.revalidate();
        chatPanel.repaint();
    }

 private void saveChat() {
    JFileChooser chooser = new JFileChooser();
    if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
        try (PrintWriter pw = new PrintWriter(
                new OutputStreamWriter(
                        new FileOutputStream(chooser.getSelectedFile()), "UTF-8"))) {

            for (Component c : chatPanel.getComponents()) {
                if (c instanceof ChatBubble) {
                    ChatBubble cb = (ChatBubble) c;
                    pw.println(cb.toSaveString());
                }
            }

            JOptionPane.showMessageDialog(this, "Lưu chat thành công!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    }

    private void showEmojiPopup() {
        JPopupMenu popup = new JPopupMenu();
        String[] emojis = {"😀","😂","😍","😢","😡","👍","❤️","🔥","😭"};
        for (String e : emojis) {
            JMenuItem item = new JMenuItem(e);
            item.addActionListener(a -> txtInput.setText(txtInput.getText() + e));
            popup.add(item);
        }
        popup.show(btnEmoji, 0, -120);
    }

    private String now() {
        return new SimpleDateFormat("HH:mm").format(new Date());
    }
}
