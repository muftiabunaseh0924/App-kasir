/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


package view;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import config.Koneksi;
import javax.swing.border.EmptyBorder;

public class LoginForm extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin, btnCancel;

    public LoginForm() {
        setTitle("Login My Kasir");
        setSize(800, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Panel Utama dengan Layout 1 Baris 2 Kolom (Split Screen)
        JPanel mainPanel = new JPanel(new GridLayout(1, 2));
        mainPanel.setBackground(Color.WHITE);
        add(mainPanel);

        // ==========================================
        // 1. SISI KIRI (Branding Logo)
        // ==========================================
        JPanel leftPanel = new JPanel(new GridBagLayout());
        leftPanel.setBackground(Color.WHITE);
        
        // Label Logo dengan perpaduan warna Biru dan Oranye
        JLabel lblLogo = new JLabel("<html><font color='#0096a6'>My</font> <font color='#ff7000'>Kasir</font></html>");
        lblLogo.setFont(new Font("SansSerif", Font.BOLD, 60));
        leftPanel.add(lblLogo);
        
        mainPanel.add(leftPanel);

        // ==========================================
        // 2. SISI KANAN (Form Login Teal)
        // ==========================================
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(Color.WHITE);
        
        // Panel Kotak Login (Warna Teal)
        JPanel loginCard = new JPanel();
        loginCard.setPreferredSize(new Dimension(350, 300));
        loginCard.setBackground(new Color(0, 150, 166)); // Warna Teal sesuai gambar
        loginCard.setLayout(null); // Menggunakan Absolute Layout untuk presisi posisi
        loginCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Label & Input Username
        JLabel lblUser = new JLabel("Username");
        lblUser.setForeground(Color.BLACK);
        lblUser.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblUser.setBounds(30, 40, 100, 20);
        loginCard.add(lblUser);

        txtUsername = new JTextField();
        txtUsername.setBounds(30, 65, 290, 35);
        txtUsername.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        loginCard.add(txtUsername);

        // Label & Input Password
        JLabel lblPass = new JLabel("password");
        lblPass.setForeground(Color.BLACK);
        lblPass.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblPass.setBounds(30, 120, 100, 20);
        loginCard.add(lblPass);

        txtPassword = new JPasswordField();
        txtPassword.setBounds(30, 145, 290, 35);
        txtPassword.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        loginCard.add(txtPassword);

        // Tombol Login
        btnLogin = new JButton("Login");
        btnLogin.setBounds(30, 205, 135, 35);
        btnLogin.setBackground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setBorder(null);
        loginCard.add(btnLogin);

        // Tombol Cancel
        btnCancel = new JButton("Cancel");
        btnCancel.setBounds(185, 205, 135, 35);
        btnCancel.setBackground(Color.WHITE);
        btnCancel.setFocusPainted(false);
        btnCancel.setBorder(null);
        loginCard.add(btnCancel);

        rightPanel.add(loginCard);
        mainPanel.add(rightPanel);

        // Event tombol login (Fungsi tetap sama)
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