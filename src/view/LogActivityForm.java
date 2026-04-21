/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;
import config.Koneksi;
import javax.swing.border.EmptyBorder;

public class LogActivityForm extends JFrame {
    private JTable tableLogin, tableBarang;

    // 🎨 Definisi Warna Tema (My Kasir)
    private final Color warnaTeal = new Color(0, 150, 166);
    private final Color warnaOranye = new Color(255, 112, 0);
    private final Color warnaPutih = Color.WHITE;
    private final Color warnaAbuMuda = new Color(245, 245, 245);

    public LogActivityForm() {
        setTitle("Log Activity - MY KASIR");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // Main Panel dengan Padding
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(warnaPutih);
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        setContentPane(mainPanel);

        // Judul Form
        JLabel lblTitle = new JLabel("Riwayat Aktivitas Sistem");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblTitle.setForeground(warnaTeal);
        lblTitle.setBorder(new EmptyBorder(0, 0, 10, 0));
        mainPanel.add(lblTitle, BorderLayout.NORTH);

        // TabbedPane Styling
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.BOLD, 13));
        tabbedPane.setBackground(warnaAbuMuda);

        // --- Tab 1: Log Login/Logout ---
        tableLogin = new JTable(new DefaultTableModel(
            new Object[]{"Tanggal", "User", "Aktivitas", "Status", "Keterangan"}, 0
        ));
        styleTable(tableLogin);
        loadLogLogin();
        
        JScrollPane scrollLogin = new JScrollPane(tableLogin);
        scrollLogin.setBorder(BorderFactory.createLineBorder(warnaTeal));
        tabbedPane.addTab(" Log Login/Logout ", scrollLogin);

        // --- Tab 2: Log Barang ---
        tableBarang = new JTable(new DefaultTableModel(
            new Object[]{"Tanggal", "User", "Aktivitas", "Kode Barang", "Nama Barang", "Jumlah", "Detail"}, 0
        ));
        styleTable(tableBarang);
        loadLogBarang();
        
        JScrollPane scrollBarang = new JScrollPane(tableBarang);
        scrollBarang.setBorder(BorderFactory.createLineBorder(warnaTeal));
        tabbedPane.addTab(" Log Perubahan Barang ", scrollBarang);

        mainPanel.add(tabbedPane, BorderLayout.CENTER);
    }

    // 🔹 Helper untuk Styling Tabel agar seragam
    private void styleTable(JTable table) {
        table.setRowHeight(30);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.setSelectionBackground(warnaTeal);
        table.setSelectionForeground(Color.WHITE);
        table.setShowGrid(true);
        table.setGridColor(new Color(230, 230, 230));

        JTableHeader header = table.getTableHeader();
        header.setBackground(warnaTeal);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("SansSerif", Font.BOLD, 13));
        header.setReorderingAllowed(false);
    }

    // 🔹 Load data log login/logout
    private void loadLogLogin() {
        try {
            Connection conn = Koneksi.getConnection();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(
                "SELECT tanggal, user, aktivitas, status, keterangan " +
                "FROM log_activity_login ORDER BY tanggal DESC"
            );

            DefaultTableModel model = (DefaultTableModel) tableLogin.getModel();
            model.setRowCount(0);

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getTimestamp("tanggal"),
                    rs.getString("user"),
                    rs.getString("aktivitas"),
                    rs.getString("status"),
                    rs.getString("keterangan")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error load log login: " + e.getMessage());
        }
    }

    // 🔹 Load data log barang
    private void loadLogBarang() {
        try {
            Connection conn = Koneksi.getConnection();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(
                "SELECT tanggal, user, aktivitas, kode_barang, nama_barang, jumlah, detail " +
                "FROM log_activity_barang ORDER BY tanggal DESC"
            );

            DefaultTableModel model = (DefaultTableModel) tableBarang.getModel();
            model.setRowCount(0);

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getTimestamp("tanggal"),
                    rs.getString("user"),
                    rs.getString("aktivitas"),
                    rs.getString("kode_barang"),
                    rs.getString("nama_barang"),
                    rs.getInt("jumlah"),
                    rs.getString("detail")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error load log barang: " + e.getMessage());
        }
    }
}