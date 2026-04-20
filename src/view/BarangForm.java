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

public class BarangForm extends JFrame {
    private JTextField txtKode, txtNama, txtHarga, txtStok;
    private JTable tableBarang;
    private DefaultTableModel model;

    public BarangForm() {
        setTitle("Data Barang");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // Panel input
        JPanel panelInput = new JPanel(new GridLayout(4, 2, 10, 10));
        panelInput.add(new JLabel("Kode Barang:"));
        txtKode = new JTextField();
        panelInput.add(txtKode);

        panelInput.add(new JLabel("Nama Barang:"));
        txtNama = new JTextField();
        panelInput.add(txtNama);

        panelInput.add(new JLabel("Harga:"));
        txtHarga = new JTextField();
        panelInput.add(txtHarga);

        panelInput.add(new JLabel("Stok:"));
        txtStok = new JTextField();
        panelInput.add(txtStok);

        // Tombol CRUD
        JButton btnTambah = new JButton("Tambah");
        JButton btnEdit = new JButton("Edit");
        JButton btnHapus = new JButton("Hapus");

        JPanel panelButton = new JPanel();
        panelButton.add(btnTambah);
        panelButton.add(btnEdit);
        panelButton.add(btnHapus);

        // Tabel barang
        model = new DefaultTableModel(new Object[]{"Kode", "Nama", "Harga", "Stok"}, 0);
        tableBarang = new JTable(model);
        loadData();

        // Layout utama
        setLayout(new BorderLayout());
        add(panelInput, BorderLayout.NORTH);
        add(new JScrollPane(tableBarang), BorderLayout.CENTER);
        add(panelButton, BorderLayout.SOUTH);

        // Event tombol
        btnTambah.addActionListener(e -> tambahBarang());
        btnEdit.addActionListener(e -> editBarang());
        btnHapus.addActionListener(e -> hapusBarang());

        // Event klik tabel → isi field otomatis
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

    // Load data dari database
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

    // Tambah barang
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
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error tambah: " + e.getMessage());
        }
    }

    // Edit barang
    private void editBarang() {
        if (txtKode.getText().isEmpty() || txtNama.getText().isEmpty() ||
            txtHarga.getText().isEmpty() || txtStok.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua field harus diisi!");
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

    // Hapus barang
    private void hapusBarang() {
        if (txtKode.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih barang dari tabel terlebih dahulu!");
            return;
        }
        try {
            Connection conn = Koneksi.getConnection();
            String sql = "DELETE FROM barang WHERE kode_barang=?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, txtKode.getText());
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Barang berhasil dihapus!");
            loadData();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error hapus: " + e.getMessage());
        }
    }
}
