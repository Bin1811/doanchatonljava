package chatonl;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ServerForm extends JFrame {

    private JPanel chatPanel;
    private JTextField txtInput;
    private JButton btnSend, btnEmoji, btnDelete, btnSave;
    private PrintWriter out;
    private BufferedReader in;

    public ServerForm() {
        setTitle("SERVER CHAT");
        setSize(420, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // TOP
        JPanel top = new JPanel();
        btnDelete = new JButton("Xóa chat");
        btnSave = new JButton("Lưu chat");
        JButton btnExit = new JButton("Thoát");
        top.add(btnDelete);
        top.add(btnSave);
        top.add(btnExit);
        add(top, BorderLayout.NORTH);

        // CHAT
        chatPanel = new JPanel();
        chatPanel.setLayout(new BoxLayout(chatPanel, BoxLayout.Y_AXIS));
        add(new JScrollPane(chatPanel), BorderLayout.CENTER);

        // INPUT
        JPanel bottom = new JPanel(new BorderLayout());
        btnEmoji = new JButton("😀");
        txtInput = new JTextField();
        btnSend = new JButton("Gửi");
        bottom.add(btnEmoji, BorderLayout.WEST);
        bottom.add(txtInput, BorderLayout.CENTER);
        bottom.add(btnSend, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);

        new Thread(this::startServer).start();

        btnSend.addActionListener(e -> sendMessage());
        btnEmoji.addActionListener(e -> showEmojiPopup());
        btnDelete.addActionListener(e -> deleteServerMessages());
        btnSave.addActionListener(e -> saveChat());
        btnExit.addActionListener(e -> System.exit(0));

        setVisible(true);
    }

    private void startServer() {
        try {
            ServerSocket serverSocket = new ServerSocket(1234);
            addBubble("Server", now(), "Đang chờ client...", false);

            Socket socket = serverSocket.accept();
            addBubble("Server", now(), "Client đã kết nối!", false);

            in = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);

            String msg;
            while ((msg = in.readLine()) != null) {
                if (msg.equals("__DELETE_CLIENT__")) {
                    deleteClientMessages();
                } else {
                    addBubble("Client", now(), msg, false);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void sendMessage() {
        String msg = txtInput.getText().trim();
        if (msg.isEmpty()) return;
        out.println(msg);
        addBubble("Server", now(), msg, true);
        txtInput.setText("");
    }

    private void addBubble(String sender, String time, String msg, boolean isMine) {
        chatPanel.add(new ChatBubble(sender, time, msg, isMine));
        chatPanel.revalidate();
    }

    // XÓA TIN SERVER (chỉ server)
    private void deleteServerMessages() {
        for (Component c : chatPanel.getComponents()) {
            if (c instanceof ChatBubble && ((ChatBubble) c).isMine()) {
                chatPanel.remove(c);
            }
        }
        chatPanel.revalidate();
        chatPanel.repaint();
    }

    // XÓA TIN CLIENT
    private void deleteClientMessages() {
        for (Component c : chatPanel.getComponents()) {
            if (c instanceof ChatBubble && !((ChatBubble) c).isMine()) {
                chatPanel.remove(c);
            }
        }
        chatPanel.revalidate();
        chatPanel.repaint();
    }

    // LƯU CHAT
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
