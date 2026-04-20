/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * Form Transaksi Kasir
 */
package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import config.Koneksi;

public class TransaksiForm extends JFrame {
    private JTextField txtKodeBarang, txtJumlah, txtBayar, txtKembalian;
    private JTable tableKeranjang;
    private JButton btnTambah, btnBayar, btnHapus;
    private JLabel lblTotal;
    private MainApp parent; 
    private String currentUser = "kasir1"; // 🔹 ganti sesuai user login aktif

    public TransaksiForm(MainApp parent) {
        this.parent = parent;

        setTitle("Form Transaksi");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panelInput = new JPanel(new GridLayout(2, 2, 10, 10));
        panelInput.add(new JLabel("Kode Barang:"));
        txtKodeBarang = new JTextField();
        panelInput.add(txtKodeBarang);

        panelInput.add(new JLabel("Jumlah:"));
        txtJumlah = new JTextField();
        panelInput.add(txtJumlah);

        btnTambah = new JButton("Tambah");
        btnBayar = new JButton("Bayar");
        btnHapus = new JButton("Hapus");

        tableKeranjang = new JTable(new DefaultTableModel(
            new Object[]{"Kode", "Nama", "Harga", "Jumlah", "Subtotal"}, 0
        ));

        JPanel panelBayar = new JPanel(new GridLayout(3, 2, 10, 10));
        lblTotal = new JLabel("Total: Rp 0");
        panelBayar.add(lblTotal);
        panelBayar.add(new JLabel());

        panelBayar.add(new JLabel("Jumlah Bayar:"));
        txtBayar = new JTextField();
        panelBayar.add(txtBayar);

        panelBayar.add(new JLabel("Kembalian:"));
        txtKembalian = new JTextField();
        txtKembalian.setEditable(false);
        panelBayar.add(txtKembalian);

        setLayout(new BorderLayout());
        add(panelInput, BorderLayout.NORTH);
        add(new JScrollPane(tableKeranjang), BorderLayout.CENTER);

        JPanel panelButton = new JPanel();
        panelButton.add(btnTambah);
        panelButton.add(btnHapus);
        panelButton.add(btnBayar);

        add(panelButton, BorderLayout.SOUTH);
        add(panelBayar, BorderLayout.EAST);

        btnTambah.addActionListener(e -> tambahBarang());
        btnBayar.addActionListener(e -> bayarTransaksi());
        btnHapus.addActionListener(e -> hapusBarang());
    }

    private void tambahBarang() {
        try {
            Connection conn = Koneksi.getConnection();
            String sql = "SELECT * FROM barang WHERE kode_barang=?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, txtKodeBarang.getText());
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                int stok = rs.getInt("stok");
                int harga = rs.getInt("harga");
                int jumlah = Integer.parseInt(txtJumlah.getText());

                if (jumlah > stok) {
                    JOptionPane.showMessageDialog(this, "Stok tidak cukup! Stok tersedia: " + stok);
                    return;
                }

                int subtotal = harga * jumlah;

                DefaultTableModel model = (DefaultTableModel) tableKeranjang.getModel();
                model.addRow(new Object[]{
                    rs.getString("kode_barang"),
                    rs.getString("nama_barang"),
                    harga,
                    jumlah,
                    subtotal
                });

                hitungTotal();

                // 🔹 Insert log aktivitas barang
                PreparedStatement pstLog = conn.prepareStatement(
                    "INSERT INTO log_activity_barang(user, aktivitas, kode_barang, nama_barang, jumlah, detail) VALUES (?, ?, ?, ?, ?, ?)"
                );
                pstLog.setString(1, currentUser);
                pstLog.setString(2, "tambah");
                pstLog.setString(3, rs.getString("kode_barang"));
                pstLog.setString(4, rs.getString("nama_barang"));
                pstLog.setInt(5, jumlah);
                pstLog.setString(6, "Tambah barang ke keranjang");
                pstLog.executeUpdate();

            } else {
                JOptionPane.showMessageDialog(this, "Barang tidak ditemukan!");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void hapusBarang() {
        int selectedRow = tableKeranjang.getSelectedRow();
        if (selectedRow != -1) {
            DefaultTableModel model = (DefaultTableModel) tableKeranjang.getModel();
            String kodeBarang = (String) model.getValueAt(selectedRow, 0);
            String namaBarang = (String) model.getValueAt(selectedRow, 1);
            int jumlah = (int) model.getValueAt(selectedRow, 3);

            model.removeRow(selectedRow);
            hitungTotal();

            try {
                Connection conn = Koneksi.getConnection();
                PreparedStatement pstLog = conn.prepareStatement(
                    "INSERT INTO log_activity_barang(user, aktivitas, kode_barang, nama_barang, jumlah, detail) VALUES (?, ?, ?, ?, ?, ?)"
                );
                pstLog.setString(1, currentUser);
                pstLog.setString(2, "hapus");
                pstLog.setString(3, kodeBarang);
                pstLog.setString(4, namaBarang);
                pstLog.setInt(5, jumlah);
                pstLog.setString(6, "Hapus barang dari keranjang");
                pstLog.executeUpdate();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error log hapus: " + e.getMessage());
            }

        } else {
            JOptionPane.showMessageDialog(this, "Pilih baris yang ingin dihapus!");
        }
    }

    private void hitungTotal() {
        DefaultTableModel model = (DefaultTableModel) tableKeranjang.getModel();
        int total = 0;
        for (int i = 0; i < model.getRowCount(); i++) {
            total += (int) model.getValueAt(i, 4);
        }
        lblTotal.setText("Total: Rp " + total);
    }

    private void bayarTransaksi() {
        try {
            DefaultTableModel model = (DefaultTableModel) tableKeranjang.getModel();

            int total = 0;
            for (int i = 0; i < model.getRowCount(); i++) {
                total += (int) model.getValueAt(i, 4);
            }

            int bayar = Integer.parseInt(txtBayar.getText());
            if (bayar < total) {
                JOptionPane.showMessageDialog(this, "Uang bayar kurang!");
                return;
            }

            int kembalian = bayar - total;
            txtKembalian.setText(String.valueOf(kembalian));

            Connection conn = Koneksi.getConnection();

            String sqlTransaksi = "INSERT INTO transaksi (tanggal, total_harga, uang_bayar, kembalian) VALUES (NOW(), ?, ?, ?)";
            PreparedStatement pstTransaksi = conn.prepareStatement(sqlTransaksi, Statement.RETURN_GENERATED_KEYS);
            pstTransaksi.setInt(1, total);
            pstTransaksi.setInt(2, bayar);
            pstTransaksi.setInt(3, kembalian);
            pstTransaksi.executeUpdate();

            ResultSet rsKey = pstTransaksi.getGeneratedKeys();
            if (rsKey.next()) {
                int idTransaksi = rsKey.getInt(1);

                String sqlDetail = "INSERT INTO detail_transaksi (id_transaksi, kode_barang, jumlah, subtotal) VALUES (?, ?, ?, ?)";
                PreparedStatement pstDetail = conn.prepareStatement(sqlDetail);

                String sqlUpdateStok = "UPDATE barang SET stok = stok - ? WHERE kode_barang = ?";
                PreparedStatement pstStok = conn.prepareStatement(sqlUpdateStok);

                PreparedStatement pstLog = conn.prepareStatement(
                    "INSERT INTO log_activity_barang(user, aktivitas, kode_barang, nama_barang, jumlah, detail) VALUES (?, ?, ?, ?, ?, ?)"
                );

                for (int i = 0; i < model.getRowCount(); i++) {
                    String kodeBarang = (String) model.getValueAt(i, 0);
                    String namaBarang = (String) model.getValueAt(i, 1);
                    int jumlah = (int) model.getValueAt(i, 3);
                    int subtotal = (int) model.getValueAt(i, 4);

                    pstDetail.setInt(1, idTransaksi);
                    pstDetail.setString(2, kodeBarang);
                    pstDetail.setInt(3, jumlah);
                    pstDetail.setInt(4, subtotal);
                    pstDetail.executeUpdate();

                    pstStok.setInt(1, jumlah);
                    pstStok.setString(2, kodeBarang);
                    pstStok.executeUpdate();

                    // 🔹 Insert log transaksi
                    pstLog.setString(1, currentUser);
                    pstLog.setString(2, "transaksi");
                    pstLog.setString(3, kodeBarang);
                    pstLog.setString(4, namaBarang);
                    pstLog.setInt(5, jumlah);
                    pstLog.setString(6, "Transaksi ID: " + idTransaksi);
                    pstLog.executeUpdate();
                }
            }

            // Cetak struk sederhana
            StringBuilder struk = new StringBuilder();
            struk.append("=== STRUK PEMBELIAN ===\n");
            for (int i = 0; i < model.getRowCount(); i++) {
                struk.append(model.getValueAt(i, 1)).append(" x ")
                     .append(model.getValueAt(i, 3)).append(" = Rp ")
                     .append(model.getValueAt(i, 4)).append("\n");
            }
            struk.append("Total: Rp ").append(total).append("\n");
            struk.append("Bayar: Rp ").append(bayar).append("\n");
            struk.append("Kembalian: Rp ").append(kembalian).append("\n");

            JOptionPane.showMessageDialog(this, struk.toString());
            JOptionPane.showMessageDialog(this, "Transaksi berhasil disimpan!");

            // 🔹 Auto update grafik di dashboard
            if (parent != null) {
                parent.refreshDashboard();
            }

           

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error bayar: " + e.getMessage());
        }
    }
}
