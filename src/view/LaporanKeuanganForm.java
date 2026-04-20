/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

import com.itextpdf.kernel.colors.ColorConstants;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.io.FileOutputStream;
import java.io.File;
import java.time.LocalDate;
import java.text.NumberFormat;
import java.util.Locale;

// 🔹 Import iText 7
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.property.TextAlignment;
import com.itextpdf.layout.property.VerticalAlignment;

public class LaporanKeuanganForm extends JFrame {
    private JTable tableBarang;
    private JLabel lblPendapatan, lblPengeluaran, lblStok;
    private JTextField txtTanggalAwal, txtTanggalAkhir;
    private JButton btnFilter, btnCetak, btnHarian, btnBulanan;

    public LaporanKeuanganForm() {
        setTitle("Laporan Keuangan");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // 🔹 Panel filter tanggal
        JPanel panelFilter = new JPanel(new FlowLayout());
        panelFilter.add(new JLabel("Tanggal Awal (yyyy-MM-dd):"));
        txtTanggalAwal = new JTextField(10);
        panelFilter.add(txtTanggalAwal);

        panelFilter.add(new JLabel("Tanggal Akhir (yyyy-MM-dd):"));
        txtTanggalAkhir = new JTextField(10);
        panelFilter.add(txtTanggalAkhir);

        btnFilter = new JButton("Tampilkan Laporan");
        btnHarian = new JButton("Filter Harian");
        btnBulanan = new JButton("Filter Bulanan");
        panelFilter.add(btnFilter);
        panelFilter.add(btnHarian);
        panelFilter.add(btnBulanan);

        // 🔹 Tabel barang terjual + total harga
        tableBarang = new JTable(new DefaultTableModel(
            new Object[]{"Kode Barang", "Nama Barang", "Jumlah Terjual", "Tanggal", "Total Harga"}, 0
        ));

        // 🔹 Label ringkasan
        lblPendapatan = new JLabel("Total Pendapatan: Rp 0");
        lblPengeluaran = new JLabel("Total Pengeluaran (Kembalian): Rp 0");
        lblStok = new JLabel("Sisa Stok Barang: -");

        // 🔹 Tombol cetak laporan
        btnCetak = new JButton("Cetak Laporan (PDF)");

        JPanel panelRingkasan = new JPanel(new GridLayout(3, 1, 10, 10));
        panelRingkasan.add(lblPendapatan);
        panelRingkasan.add(lblPengeluaran);
        panelRingkasan.add(lblStok);

        JPanel panelBawah = new JPanel(new BorderLayout());
        panelBawah.add(panelRingkasan, BorderLayout.CENTER);
        panelBawah.add(btnCetak, BorderLayout.SOUTH);

        setLayout(new BorderLayout());
        add(panelFilter, BorderLayout.NORTH);
        add(new JScrollPane(tableBarang), BorderLayout.CENTER);
        add(panelBawah, BorderLayout.SOUTH);

        // 🔹 Event tombol
        btnFilter.addActionListener(e -> loadData());
        btnCetak.addActionListener(e -> cetakPDF());
        btnHarian.addActionListener(e -> filterHarian());
        btnBulanan.addActionListener(e -> filterBulanan());
    }

    // 🔹 Format angka ke Rupiah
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

            // 🔹 Data barang terjual + total harga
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

            // 🔹 Total pendapatan
            ResultSet rsPendapatan = st.executeQuery("SELECT SUM(total_harga) AS total_pendapatan FROM transaksi t" + whereClause);
            if (rsPendapatan.next()) {
                lblPendapatan.setText("Total Pendapatan: " + formatRupiah(rsPendapatan.getInt("total_pendapatan")));
            }

            // 🔹 Total pengeluaran (kembalian)
            ResultSet rsPengeluaran = st.executeQuery("SELECT SUM(kembalian) AS total_kembalian FROM transaksi t" + whereClause);
            if (rsPengeluaran.next()) {
                lblPengeluaran.setText("Total Pengeluaran (Kembalian): " + formatRupiah(rsPengeluaran.getInt("total_kembalian")));
            }

            // 🔹 Sisa stok barang
            ResultSet rsStok = st.executeQuery("SELECT SUM(stok) AS total_stok FROM barang");
            if (rsStok.next()) {
                lblStok.setText("Sisa Stok Barang: " + rsStok.getInt("total_stok"));
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error laporan: " + e.getMessage());
        }
    }

    // 🔹 Filter Harian
    private void filterHarian() {
        LocalDate today = LocalDate.now();
        txtTanggalAwal.setText(today.toString());
        txtTanggalAkhir.setText(today.toString());
        loadData();
    }

    // 🔹 Filter Bulanan
    private void filterBulanan() {
        LocalDate today = LocalDate.now();
        LocalDate firstDay = today.withDayOfMonth(1);
        LocalDate lastDay = today.withDayOfMonth(today.lengthOfMonth());

        txtTanggalAwal.setText(firstDay.toString());
        txtTanggalAkhir.setText(lastDay.toString());
        loadData();
    }

    private void cetakPDF() {
        try {
            // 🔹 Buat folder utama dan subfolder
            File folderBase = new File("LaporanKeuangan");
            if (!folderBase.exists()) folderBase.mkdirs();

            File folderHarian = new File(folderBase, "Harian");
            if (!folderHarian.exists()) folderHarian.mkdirs();

            File folderBulanan = new File(folderBase, "Bulanan");
            if (!folderBulanan.exists()) folderBulanan.mkdirs();

            // 🔹 Ambil tanggal awal & akhir
            String tglAwal = txtTanggalAwal.getText().trim();
            String tglAkhir = txtTanggalAkhir.getText().trim();

            // 🔹 Tentukan path file
            String filePath;
            if (tglAwal.equals(tglAkhir)) {
                filePath = folderHarian.getAbsolutePath() +
                           "/LaporanHarian_" + tglAwal.replace("-", "_") + ".pdf";
            } else {
                LocalDate awal = LocalDate.parse(tglAwal);
                int bulan = awal.getMonthValue();
                int tahun = awal.getYear();

                filePath = folderBulanan.getAbsolutePath() +
                           "/LaporanBulanan_" +  tglAwal.replace("-", "_") + ".pdf";
            }

            // 🔹 Buat PDF
            PdfWriter writer = new PdfWriter(new FileOutputStream(filePath));
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);

            document.add(new Paragraph("Laporan Keuangan"));
            document.add(new Paragraph("Periode: " + tglAwal + " s/d " + tglAkhir));
            document.add(new Paragraph("\n"));

            document.add(new Paragraph(lblPendapatan.getText()));
            document.add(new Paragraph(lblPengeluaran.getText()));
            document.add(new Paragraph(lblStok.getText()));
            document.add(new Paragraph("\n"));

            // 🔹 Buat tabel dengan 5 kolom
           Table table = new Table(5);

           // 🔹 Header dengan styling
           String[] headers = {"Kode Barang", "Nama Barang", "Jumlah Terjual", "Tanggal", "Total Harga"};
           for (String h : headers) {
                Cell headerCell = new Cell().add(new Paragraph(h))
                    .setBold()
                    .setBackgroundColor(ColorConstants.LIGHT_GRAY)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setVerticalAlignment(VerticalAlignment.MIDDLE);
                table.addCell(headerCell);
            }

            // 🔹 Isi data dari JTable
            DefaultTableModel model = (DefaultTableModel) tableBarang.getModel();
            for (int i = 0; i < model.getRowCount(); i++) {
                for (int j = 0; j < model.getColumnCount(); j++) {
                    Cell cell = new Cell().add(new Paragraph(model.getValueAt(i, j).toString()))
                         .setTextAlignment(TextAlignment.CENTER);
                    table.addCell(cell);
    }
}

document.add(table);
document.close();

JOptionPane.showMessageDialog(this, "Laporan berhasil dicetak ke: " + filePath);

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error cetak PDF: " + e.getMessage());
    }
  }
}
