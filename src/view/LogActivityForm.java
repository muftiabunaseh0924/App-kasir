/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import config.Koneksi;

public class LogActivityForm extends JFrame {
    private JTable tableLogin, tableBarang;

    // 🔹 Constructor tunggal
    public LogActivityForm() {
        setTitle("Log Activity");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // TabbedPane untuk 2 kategori log
        JTabbedPane tabbedPane = new JTabbedPane();

        // Tab Login/Logout
        tableLogin = new JTable(new DefaultTableModel(
            new Object[]{"Tanggal", "User", "Aktivitas", "Status", "Keterangan"}, 0
        ));
        loadLogLogin();
        tabbedPane.addTab("Log Login/Logout", new JScrollPane(tableLogin));

        // Tab Barang
        tableBarang = new JTable(new DefaultTableModel(
            new Object[]{"Tanggal", "User", "Aktivitas", "Kode Barang", "Nama Barang", "Jumlah", "Detail"}, 0
        ));
        loadLogBarang();
        tabbedPane.addTab("Log Barang", new JScrollPane(tableBarang));

        add(tabbedPane, BorderLayout.CENTER);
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
