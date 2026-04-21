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
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;
import config.Koneksi;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;

public class TransaksiForm extends JFrame {
    private JTextField txtKodeBarang, txtJumlah, txtBayar, txtKembalian, txtTotalDisplay;
    private JTable tableKeranjang;
    private JButton btnBayar, btnHapus;
    private JLabel lblTotal;
    private MainApp parent; 
    private String currentUser = "kasir1"; 

    // 🎨 Definisi Warna Tema (Tema My Kasir)
    private final Color warnaTeal = new Color(0, 150, 166);
    private final Color warnaOranye = new Color(255, 112, 0);
    private final Color warnaPutih = Color.WHITE;
    private final Color warnaAbuInput = new Color(245, 245, 245);

    public TransaksiForm(MainApp parent) {
        this.parent = parent;

        setTitle("Form Transaksi Kasir - MY KASIR");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // Layout utama
        setLayout(new BorderLayout(20, 20));
        JPanel contentPane = new JPanel(new BorderLayout(20, 20));
        contentPane.setBackground(warnaPutih);
        contentPane.setBorder(new EmptyBorder(20, 20, 20, 20));
        setContentPane(contentPane);

        // ==========================================
        // 1. PANEL KIRI (Input & Tabel)
        // ==========================================
        JPanel panelKiri = new JPanel(new BorderLayout(0, 20));
        panelKiri.setBackground(warnaPutih);

        // Bagian Input Atas
        JPanel panelInputContainer = new JPanel(new GridLayout(2, 2, 15, 15));
        panelInputContainer.setBackground(warnaPutih);
        panelInputContainer.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(warnaTeal), "Input Barang", TitledBorder.LEFT, TitledBorder.TOP, 
            new Font("SansSerif", Font.BOLD, 12), warnaTeal));
        
        JLabel lblKode = new JLabel("  KODE BARANG");
        lblKode.setFont(new Font("SansSerif", Font.BOLD, 12));
        txtKodeBarang = createStyledTextField();
        
        JLabel lblJumlah = new JLabel("  JUMLAH");
        lblJumlah.setFont(new Font("SansSerif", Font.BOLD, 12));
        txtJumlah = createStyledTextField();

        panelInputContainer.add(lblKode);
        panelInputContainer.add(txtKodeBarang);
        panelInputContainer.add(lblJumlah);
        panelInputContainer.add(txtJumlah);

        panelKiri.add(panelInputContainer, BorderLayout.NORTH);

        // Bagian Tabel Tengah
        tableKeranjang = new JTable(new DefaultTableModel(
            new Object[]{"Kode","Nama","Harga","Jumlah","Subtotal"}, 0
        ));
        
        // Styling Tabel
        tableKeranjang.setRowHeight(30);
        tableKeranjang.setSelectionBackground(warnaTeal);
        tableKeranjang.setSelectionForeground(Color.WHITE);
        tableKeranjang.setFont(new Font("SansSerif", Font.PLAIN, 13));
        
        JTableHeader header = tableKeranjang.getTableHeader();
        header.setBackground(warnaTeal);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("SansSerif", Font.BOLD, 13));

        JScrollPane scrollPane = new JScrollPane(tableKeranjang);
        scrollPane.setBorder(BorderFactory.createLineBorder(warnaTeal, 1));
        panelKiri.add(scrollPane, BorderLayout.CENTER);

        add(panelKiri, BorderLayout.CENTER);

        // ==========================================
        // 2. PANEL KANAN (Total & Pembayaran)
        // ==========================================
        JPanel panelKanan = new JPanel(new BorderLayout(0, 10));
        panelKanan.setBackground(warnaPutih);
        panelKanan.setPreferredSize(new Dimension(320, 0));

        JPanel panelFormBayar = new JPanel(new GridLayout(6, 1, 10, 10));
        panelFormBayar.setBackground(warnaPutih);
        panelFormBayar.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        lblTotal = new JLabel("TOTAL TAGIHAN");
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 14));
        panelFormBayar.add(lblTotal);

        txtTotalDisplay = new JTextField("0");
        txtTotalDisplay.setEditable(false);
        txtTotalDisplay.setHorizontalAlignment(JTextField.RIGHT);
        txtTotalDisplay.setBackground(warnaTeal);
        txtTotalDisplay.setForeground(Color.WHITE);
        txtTotalDisplay.setFont(new Font("SansSerif", Font.BOLD, 28));
        txtTotalDisplay.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        panelFormBayar.add(txtTotalDisplay);

        JLabel lblBayar = new JLabel("JUMLAH BAYAR (Rp)");
        lblBayar.setFont(new Font("SansSerif", Font.BOLD, 12));
        panelFormBayar.add(lblBayar);
        
        txtBayar = createStyledTextField();
        txtBayar.setFont(new Font("SansSerif", Font.BOLD, 18));
        panelFormBayar.add(txtBayar);

        JLabel lblKembali = new JLabel("KEMBALIAN");
        lblKembali.setFont(new Font("SansSerif", Font.BOLD, 12));
        panelFormBayar.add(lblKembali);
        
        txtKembalian = createStyledTextField();
        txtKembalian.setEditable(false);
        txtKembalian.setForeground(warnaOranye);
        txtKembalian.setFont(new Font("SansSerif", Font.BOLD, 18));
        panelFormBayar.add(txtKembalian);

        panelKanan.add(panelFormBayar, BorderLayout.NORTH);

        // Bagian Tombol Bawah
        JPanel panelTombol = new JPanel(new GridLayout(1, 2, 10, 0));
        panelTombol.setBackground(warnaPutih);
        panelTombol.setPreferredSize(new Dimension(0, 50));
        
        btnHapus = new JButton("Hapus Baris");
        btnHapus.setBackground(new Color(220, 53, 69)); // Merah Bahaya
        btnHapus.setForeground(Color.WHITE);
        btnHapus.setFocusPainted(false);
        btnHapus.setFont(new Font("SansSerif", Font.BOLD, 12));

        btnBayar = new JButton("Proses Bayar");
        btnBayar.setBackground(warnaOranye); // Warna Aksen My Kasir
        btnBayar.setForeground(Color.WHITE);
        btnBayar.setFocusPainted(false);
        btnBayar.setFont(new Font("SansSerif", Font.BOLD, 12));
        
        panelTombol.add(btnHapus);
        panelTombol.add(btnBayar);

        panelKanan.add(panelTombol, BorderLayout.SOUTH);
        add(panelKanan, BorderLayout.EAST);

        // === Event Listeners ===
        txtJumlah.addActionListener(e -> tambahBarang());
        txtKodeBarang.addActionListener(e -> tambahBarang());
        btnBayar.addActionListener(e -> bayarTransaksi());
        btnHapus.addActionListener(e -> hapusBarang());
    }

    // Helper untuk membuat TextField bergaya modern
    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setBackground(warnaAbuInput);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        return field;
    }

    // --- FUNGSI-FUNGSI LOGIKA (Tetap Sesuai Kode Asli Anda) ---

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
        txtTotalDisplay.setText(String.valueOf(total)); 
        lblTotal.setText("TOTAL TAGIHAN"); 
    }

    private void bayarTransaksi() {
        try {
            DefaultTableModel model = (DefaultTableModel) tableKeranjang.getModel();
            int total = Integer.parseInt(txtTotalDisplay.getText());

            if (total == 0) {
                JOptionPane.showMessageDialog(this, "Keranjang masih kosong!");
                return;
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

                    pstLog.setString(1, currentUser);
                    pstLog.setString(2, "transaksi");
                    pstLog.setString(3, kodeBarang);
                    pstLog.setString(4, namaBarang);
                    pstLog.setInt(5, jumlah);
                    pstLog.setString(6, "Transaksi ID: " + idTransaksi);
                    pstLog.executeUpdate();
                }
            }

            // Struk Cetak
            StringBuilder struk = new StringBuilder();
            struk.append("      === MY KASIR ===\n");
            struk.append("     STRUK PEMBELIAN\n");
            struk.append("------------------------------\n");
            for (int i = 0; i < model.getRowCount(); i++) {
                struk.append(model.getValueAt(i, 1)).append("\n")
                     .append(model.getValueAt(i, 3)).append(" x ").append(model.getValueAt(i, 2))
                     .append(" = Rp ").append(model.getValueAt(i, 4)).append("\n");
            }
            struk.append("------------------------------\n");
            struk.append("TOTAL     : Rp ").append(total).append("\n");
            struk.append("BAYAR     : Rp ").append(bayar).append("\n");
            struk.append("KEMBALI   : Rp ").append(kembalian).append("\n");
            struk.append("------------------------------\n");
            struk.append("     Terima Kasih!\n");

            JOptionPane.showMessageDialog(this, new JTextArea(struk.toString()), 
                "Struk Pembelian", JOptionPane.INFORMATION_MESSAGE);

            JOptionPane.showMessageDialog(this, "Transaksi Berhasil!");
            model.setRowCount(0);
            txtBayar.setText("");
            txtKembalian.setText("");
            txtKodeBarang.setText("");
            txtJumlah.setText("");
            hitungTotal();

            if (parent != null) {
                parent.refreshDashboard();
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error bayar: " + e.getMessage());
        }
    }
}