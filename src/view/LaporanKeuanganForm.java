/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;
import java.io.FileOutputStream;
import java.io.File;
import java.time.LocalDate;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;

// Import iText 7
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;

public class LaporanKeuanganForm extends JFrame {
    private JTable tableBarang;
    private JLabel lblPendapatan, lblPengeluaran, lblStok;
    private JTextField txtTanggalAwal, txtTanggalAkhir;
    private JButton btnFilter, btnCetak, btnHarian, btnBulanan;

    // 🎨 Definisi Warna Tema (Tema My Kasir)
    private final Color warnaTeal = new Color(0, 150, 166);
    private final Color warnaOranye = new Color(255, 112, 0);
    private final Color warnaPutih = Color.WHITE;
    private final Color warnaAbuInput = new Color(245, 245, 245);

    public LaporanKeuanganForm() {
        setTitle("Laporan Keuangan - MY KASIR");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // Layout Utama
        JPanel contentPane = new JPanel(new BorderLayout(15, 15));
        contentPane.setBackground(warnaPutih);
        contentPane.setBorder(new EmptyBorder(20, 20, 20, 20));
        setContentPane(contentPane);

        // ==========================================
        // 1. PANEL ATAS (Filter & Tombol Terintegrasi)
        // ==========================================
        JPanel panelAtas = new JPanel(new BorderLayout());
        panelAtas.setBackground(warnaPutih);
        
        // Panel Filter Periode (Input + Tombol dalam satu baris)
        JPanel panelFilterContainer = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        panelFilterContainer.setBackground(warnaPutih);
        panelFilterContainer.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(warnaTeal), "Filter Periode", TitledBorder.LEFT, TitledBorder.TOP, 
            new Font("SansSerif", Font.BOLD, 12), warnaTeal));
        
        txtTanggalAwal = createStyledTextField(8);
        txtTanggalAkhir = createStyledTextField(8);

        // Bagian Input Tanggal
        panelFilterContainer.add(new JLabel("Mulai (YY-MM-DD):"));
        panelFilterContainer.add(txtTanggalAwal);
        panelFilterContainer.add(new JLabel("Sampai:"));
        panelFilterContainer.add(txtTanggalAkhir);
        
        // Jarak pemisah
        panelFilterContainer.add(new Box.Filler(new Dimension(10, 0), new Dimension(10, 0), new Dimension(10, 0)));

        // Bagian Tombol Aksi (Di sebelah kanan input)
        btnFilter = createStyledButton("Tampilkan Laporan", warnaTeal);
        btnHarian = createStyledButton("Hari Ini", warnaAbuInput);
        btnHarian.setForeground(Color.DARK_GRAY);
        btnBulanan = createStyledButton("Bulan Ini", warnaAbuInput);
        btnBulanan.setForeground(Color.DARK_GRAY);
        
        panelFilterContainer.add(btnFilter);
        panelFilterContainer.add(btnHarian);
        panelFilterContainer.add(btnBulanan);

        panelAtas.add(panelFilterContainer, BorderLayout.CENTER);
        add(panelAtas, BorderLayout.NORTH);

        // ==========================================
        // 2. PANEL TENGAH (Tabel Laporan)
        // ==========================================
        tableBarang = new JTable(new DefaultTableModel(
            new Object[]{"Kode Barang", "Nama Barang", "Jumlah Terjual", "Tanggal Terakhir", "Total Harga"}, 0
        ));
        
        tableBarang.setRowHeight(30);
        tableBarang.setSelectionBackground(warnaTeal);
        tableBarang.setSelectionForeground(Color.WHITE);
        
        JTableHeader header = tableBarang.getTableHeader();
        header.setBackground(warnaTeal);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("SansSerif", Font.BOLD, 13));

        JScrollPane scrollPane = new JScrollPane(tableBarang);
        scrollPane.setBorder(BorderFactory.createLineBorder(warnaTeal, 1));
        add(scrollPane, BorderLayout.CENTER);

        // ==========================================
        // 3. PANEL BAWAH (Ringkasan & Cetak)
        // ==========================================
        JPanel panelBawah = new JPanel(new BorderLayout(15, 15));
        panelBawah.setBackground(warnaPutih);
        
        JPanel panelRingkasan = new JPanel(new GridLayout(3, 1, 8, 8));
        panelRingkasan.setBackground(warnaAbuInput);
        panelRingkasan.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));
        
        lblPendapatan = new JLabel("Total Pendapatan: Rp 0");
        lblPengeluaran = new JLabel("Total Pengeluaran (Kembalian): Rp 0");
        lblStok = new JLabel("Sisa Stok Barang: -");
        
        Font fontRingkasan = new Font("SansSerif", Font.BOLD, 13);
        lblPendapatan.setFont(fontRingkasan);
        lblPendapatan.setForeground(warnaTeal);
        lblPengeluaran.setFont(fontRingkasan);
        lblStok.setFont(fontRingkasan);

        panelRingkasan.add(lblPendapatan);
        panelRingkasan.add(lblPengeluaran);
        panelRingkasan.add(lblStok);

        btnCetak = createStyledButton("CETAK LAPORAN (PDF)", warnaOranye);
        btnCetak.setPreferredSize(new Dimension(250, 45));
        btnCetak.setFont(new Font("SansSerif", Font.BOLD, 14));

        panelBawah.add(panelRingkasan, BorderLayout.CENTER);
        panelBawah.add(btnCetak, BorderLayout.EAST);
        add(panelBawah, BorderLayout.SOUTH);

        // Event Listeners
        btnFilter.addActionListener(e -> loadData());
        btnCetak.addActionListener(e -> cetakPDF());
        btnHarian.addActionListener(e -> filterHarian());
        btnBulanan.addActionListener(e -> filterBulanan());
    }

    private JTextField createStyledTextField(int columns) {
        JTextField field = new JTextField(columns);
        field.setBackground(warnaAbuInput);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        return field;
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(bg == warnaAbuInput ? Color.BLACK : Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        return btn;
    }

    private String formatRupiah(int angka) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        return nf.format(angka);
    }

    private void loadData() {
        try {
            Connection conn = config.Koneksi.getConnection();
            Statement st = conn.createStatement();
            String tglAwal = txtTanggalAwal.getText().trim();
            String tglAkhir = txtTanggalAkhir.getText().trim();
            String whereClause = "";
            if (!tglAwal.isEmpty() && !tglAkhir.isEmpty()) {
                whereClause = " WHERE t.tanggal BETWEEN '" + tglAwal + " 00:00:00' AND '" + tglAkhir + " 23:59:59'";
            }
            DefaultTableModel model = (DefaultTableModel) tableBarang.getModel();
            model.setRowCount(0);
            ResultSet rsBarang = st.executeQuery(
                "SELECT b.kode_barang, b.nama_barang, SUM(d.jumlah) AS total_jual, " +
                "MAX(t.tanggal) AS tanggal, SUM(d.subtotal) AS total_harga " +
                "FROM detail_transaksi d " +
                "JOIN barang b ON d.kode_barang=b.kode_barang " +
                "JOIN transaksi t ON d.id_transaksi=t.id_transaksi " +
                whereClause +
                " GROUP BY b.kode_barang, b.nama_barang"
            );
            while (rsBarang.next()) {
                model.addRow(new Object[]{
                    rsBarang.getString("kode_barang"),
                    rsBarang.getString("nama_barang"),
                    rsBarang.getInt("total_jual"),
                    rsBarang.getString("tanggal"),
                    formatRupiah(rsBarang.getInt("total_harga"))
                });
            }
            ResultSet rsPendapatan = st.executeQuery("SELECT SUM(total_harga) AS total_pendapatan FROM transaksi t" + whereClause);
            if (rsPendapatan.next()) lblPendapatan.setText("Total Pendapatan: " + formatRupiah(rsPendapatan.getInt("total_pendapatan")));
            ResultSet rsPengeluaran = st.executeQuery("SELECT SUM(kembalian) AS total_kembalian FROM transaksi t" + whereClause);
            if (rsPengeluaran.next()) lblPengeluaran.setText("Total Pengeluaran (Kembalian): " + formatRupiah(rsPengeluaran.getInt("total_kembalian")));
            ResultSet rsStok = st.executeQuery("SELECT SUM(stok) AS total_stok FROM barang");
            if (rsStok.next()) lblStok.setText("Sisa Stok Barang: " + rsStok.getInt("total_stok"));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error laporan: " + e.getMessage());
        }
    }

    private void filterHarian() {
        LocalDate today = LocalDate.now();
        txtTanggalAwal.setText(today.toString());
        txtTanggalAkhir.setText(today.toString());
        loadData();
    }

    private void filterBulanan() {
        LocalDate today = LocalDate.now();
        txtTanggalAwal.setText(today.withDayOfMonth(1).toString());
        txtTanggalAkhir.setText(today.withDayOfMonth(today.lengthOfMonth()).toString());
        loadData();
    }

    private void cetakPDF() {
        try {
            File folderBase = new File("LaporanKeuangan");
            if (!folderBase.exists()) folderBase.mkdirs();
            String tglAwal = txtTanggalAwal.getText().trim();
            String tglAkhir = txtTanggalAkhir.getText().trim();
            if (tglAwal.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Tentukan tanggal terlebih dahulu!");
                return;
            }
            String filePath = folderBase.getAbsolutePath() + "/Laporan_" + tglAwal.replace("-", "_") + "_sd_" + tglAkhir.replace("-", "_") + ".pdf";
            PdfWriter writer = new PdfWriter(new FileOutputStream(filePath));
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);
            DeviceRgb tealIText = new DeviceRgb(0, 150, 166);
            document.add(new Paragraph("LAPORAN KEUANGAN - MY KASIR").setBold().setFontSize(18).setFontColor(tealIText));
            document.add(new Paragraph("Periode: " + tglAwal + " s/d " + tglAkhir));
            document.add(new Paragraph("\nRINGKASAN:"));
            document.add(new Paragraph(lblPendapatan.getText()));
            document.add(new Paragraph(lblPengeluaran.getText()));
            document.add(new Paragraph(lblStok.getText()));
            document.add(new Paragraph("\n"));
            Table table = new Table(5);
            String[] headers = {"Kode", "Nama Barang", "Terjual", "Tanggal", "Subtotal"};
            for (String h : headers) table.addCell(new Cell().add(new Paragraph(h)).setBold().setBackgroundColor(tealIText).setFontColor(ColorConstants.WHITE));
            DefaultTableModel modelTable = (DefaultTableModel) tableBarang.getModel();
            for (int i = 0; i < modelTable.getRowCount(); i++) {
                for (int j = 0; j < modelTable.getColumnCount(); j++) table.addCell(new Cell().add(new Paragraph(modelTable.getValueAt(i, j).toString())));
            }
            document.add(table);
            document.close();
            JOptionPane.showMessageDialog(this, "Laporan berhasil dicetak ke: " + filePath);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error cetak PDF: " + e.getMessage());
        }
    }
}