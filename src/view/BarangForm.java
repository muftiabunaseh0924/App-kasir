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
import javax.swing.border.TitledBorder;

public class BarangForm extends JFrame {
    private JTextField txtKode, txtNama, txtHarga, txtStok;
    private JTable tableBarang;
    private DefaultTableModel model;
    
    // 🎨 Definisi Warna Tema (Tema My Kasir)
    private final Color warnaTeal = new Color(0, 150, 166);
    private final Color warnaOranye = new Color(255, 112, 0);
    private final Color warnaPutih = Color.WHITE;
    private final Color warnaAbuInput = new Color(245, 245, 245);

    public BarangForm() {
        setTitle("Manajemen Data Barang - MY KASIR");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // Layout utama
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(warnaPutih);
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        add(mainPanel);

        // ==========================================
        // 1. PANEL INPUT (Bagian Atas)
        // ==========================================
        JPanel panelInput = new JPanel(new GridLayout(4, 2, 10, 15));
        panelInput.setBackground(warnaPutih);
        panelInput.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(warnaTeal), "Detail Barang", TitledBorder.LEFT, TitledBorder.TOP, 
            new Font("SansSerif", Font.BOLD, 12), warnaTeal));

        panelInput.add(new JLabel("   Kode Barang"));
        txtKode = createStyledTextField();
        panelInput.add(txtKode);

        panelInput.add(new JLabel("   Nama Barang"));
        txtNama = createStyledTextField();
        panelInput.add(txtNama);

        panelInput.add(new JLabel("   Harga (Rp)"));
        txtHarga = createStyledTextField();
        panelInput.add(txtHarga);

        panelInput.add(new JLabel("   Stok"));
        txtStok = createStyledTextField();
        panelInput.add(txtStok);

        // ==========================================
        // 2. PANEL TOMBOL (Bagian Tengah)
        // ==========================================
        JPanel panelButton = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        panelButton.setBackground(warnaPutih);

        JButton btnTambah = createStyledButton("Tambah", warnaTeal);
        JButton btnEdit = createStyledButton("Update", warnaOranye);
        JButton btnHapus = createStyledButton("Hapus", new Color(220, 53, 69)); // Merah

        panelButton.add(btnTambah);
        panelButton.add(btnEdit);
        panelButton.add(btnHapus);

        // Container untuk Input + Tombol
        JPanel northPanel = new JPanel(new BorderLayout(0, 10));
        northPanel.setBackground(warnaPutih);
        northPanel.add(panelInput, BorderLayout.NORTH);
        northPanel.add(panelButton, BorderLayout.SOUTH);
        mainPanel.add(northPanel, BorderLayout.NORTH);

        // ==========================================
        // 3. TABEL BARANG (Bagian Bawah)
        // ==========================================
        model = new DefaultTableModel(new Object[]{"Kode", "Nama Barang", "Harga", "Stok"}, 0);
        tableBarang = new JTable(model);
        
        // Styling Tabel
        tableBarang.setRowHeight(25);
        tableBarang.setSelectionBackground(warnaTeal);
        tableBarang.setSelectionForeground(Color.WHITE);
        
        JTableHeader header = tableBarang.getTableHeader();
        header.setBackground(warnaTeal);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("SansSerif", Font.BOLD, 12));

        JScrollPane scrollPane = new JScrollPane(tableBarang);
        scrollPane.setBorder(BorderFactory.createLineBorder(warnaTeal));
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Load data awal
        loadData();

        // Event tombol
        btnTambah.addActionListener(e -> tambahBarang());
        btnEdit.addActionListener(e -> editBarang());
        btnHapus.addActionListener(e -> hapusBarang());

        // Event klik tabel
        tableBarang.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = tableBarang.getSelectedRow();
                txtKode.setText(model.getValueAt(row, 0).toString());
                txtNama.setText(model.getValueAt(row, 1).toString());
                txtHarga.setText(model.getValueAt(row, 2).toString());
                txtStok.setText(model.getValueAt(row, 3).toString());
            }
        });
    }

    // --- Helper Styling ---
    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setBackground(warnaAbuInput);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        return field;
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setPreferredSize(new Dimension(100, 35));
        btn.setBorder(null);
        return btn;
    }

    // --- Fungsi Logika (Tetap Sama) ---
    private void loadData() {
        model.setRowCount(0);
        try {
            Connection conn = Koneksi.getConnection();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM barang");
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("kode_barang"),
                    rs.getString("nama_barang"),
                    rs.getInt("harga"),
                    rs.getInt("stok")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error load data: " + e.getMessage());
        }
    }

    private void tambahBarang() {
        if (txtKode.getText().isEmpty() || txtNama.getText().isEmpty() ||
            txtHarga.getText().isEmpty() || txtStok.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua field harus diisi!");
            return;
        }
        try {
            Connection conn = Koneksi.getConnection();
            String sql = "INSERT INTO barang (kode_barang, nama_barang, harga, stok) VALUES (?, ?, ?, ?)";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, txtKode.getText());
            pst.setString(2, txtNama.getText());
            pst.setInt(3, Integer.parseInt(txtHarga.getText()));
            pst.setInt(4, Integer.parseInt(txtStok.getText()));
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Barang berhasil ditambahkan!");
            loadData();
            clearFields();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error tambah: " + e.getMessage());
        }
    }

    private void editBarang() {
        if (txtKode.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih barang yang ingin diupdate!");
            return;
        }
        try {
            Connection conn = Koneksi.getConnection();
            String sql = "UPDATE barang SET nama_barang=?, harga=?, stok=? WHERE kode_barang=?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, txtNama.getText());
            pst.setInt(2, Integer.parseInt(txtHarga.getText()));
            pst.setInt(3, Integer.parseInt(txtStok.getText()));
            pst.setString(4, txtKode.getText());
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Barang berhasil diupdate!");
            loadData();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error edit: " + e.getMessage());
        }
    }

    private void hapusBarang() {
        if (txtKode.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih barang dari tabel terlebih dahulu!");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Hapus barang ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Connection conn = Koneksi.getConnection();
                String sql = "DELETE FROM barang WHERE kode_barang=?";
                PreparedStatement pst = conn.prepareStatement(sql);
                pst.setString(1, txtKode.getText());
                pst.executeUpdate();
                JOptionPane.showMessageDialog(this, "Barang berhasil dihapus!");
                loadData();
                clearFields();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error hapus: " + e.getMessage());
            }
        }
    }

    private void clearFields() {
        txtKode.setText("");
        txtNama.setText("");
        txtHarga.setText("");
        txtStok.setText("");
    }
}