
package chatonl;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import connect.DatabaseConnection;

public class LoginForm extends JFrame {
    JTextField txtUser;
    JPasswordField txtPass;
    JButton btnLogin;

    public LoginForm() {
        setTitle("Đăng nhập");
        setSize(300, 200);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridLayout(3, 2, 10, 10));

        add(new JLabel("Username:"));
        txtUser = new JTextField();
        add(txtUser);

        add(new JLabel("Password:"));
        txtPass = new JPasswordField();
        add(txtPass);

        btnLogin = new JButton("Đăng nhập");
        add(new JLabel());
        add(btnLogin);

        btnLogin.addActionListener(e -> login());
    }

   private void login() {
    String username = txtUser.getText();
    String password = new String(txtPass.getPassword());

    try (Connection conn = DatabaseConnection.getConnection()) {

        String sql = "SELECT * FROM users WHERE username=? AND password=?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, username);
        ps.setString(2, password);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            JOptionPane.showMessageDialog(this, "Đăng nhập thành công!");

            // ✅ MỞ 2 FORM CHAT
            new ServerForm().setVisible(true);
            new ClientForm(username).setVisible(true);

            // Đóng form login
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Sai tài khoản hoặc mật khẩu!");
        }

    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Lỗi kết nối CSDL!");
    }
}
}