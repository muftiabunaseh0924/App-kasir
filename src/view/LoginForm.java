/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


package view;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import config.Koneksi;

public class LoginForm extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin, btnCancel;

    public LoginForm() {
        setTitle("Login Kasir");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.add(new JLabel("Username:"));
        txtUsername = new JTextField();
        panel.add(txtUsername);

        panel.add(new JLabel("Password:"));
        txtPassword = new JPasswordField();
        panel.add(txtPassword);

        btnLogin = new JButton("Login");
        btnCancel = new JButton("Cancel");
        panel.add(btnLogin);
        panel.add(btnCancel);

        add(panel);

        // Event tombol login
        btnLogin.addActionListener(e -> prosesLogin());
        btnCancel.addActionListener(e -> System.exit(0));
    }

    private void prosesLogin() {
        String username = txtUsername.getText();
        String password = new String(txtPassword.getPassword());

        try {
            Connection conn = Koneksi.getConnection();
            String sql = "SELECT * FROM users WHERE username=? AND password=?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, username);
            pst.setString(2, password);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                String role = rs.getString("role");

                // 🔹 Insert log login berhasil
                PreparedStatement pstLog = conn.prepareStatement(
                    "INSERT INTO log_activity_login(user, aktivitas, status, keterangan) VALUES (?, ?, ?, ?)"
                );
                pstLog.setString(1, username);
                pstLog.setString(2, "login");
                pstLog.setString(3, "berhasil");
                pstLog.setString(4, "Login berhasil sebagai " + role);
                pstLog.executeUpdate();

                JOptionPane.showMessageDialog(this, "Login berhasil sebagai " + role);

                // Buka MainApp
                new MainApp(username).setVisible(true);
                dispose();
            } else {
                // 🔹 Insert log login gagal
                PreparedStatement pstLog = conn.prepareStatement(
                    "INSERT INTO log_activity_login(user, aktivitas, status, keterangan) VALUES (?, ?, ?, ?)"
                );
                pstLog.setString(1, username);
                pstLog.setString(2, "login");
                pstLog.setString(3, "gagal");
                pstLog.setString(4, "Password salah atau user tidak ditemukan");
                pstLog.executeUpdate();

                JOptionPane.showMessageDialog(this, "Login gagal! Username atau password salah.");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error login: " + e.getMessage());
        }
    }
}
