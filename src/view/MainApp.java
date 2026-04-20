/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.text.NumberFormat;
import java.util.Locale;

// 🔹 Import form lain
import view.TransaksiForm;
import view.BarangForm;
import view.LaporanKeuanganForm;
import view.LoginForm;
import view.LogActivityForm; // perbaikan typo

// 🔹 Import JFreeChart
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

// 🔹 Import untuk backup otomatis
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import config.BackupDatabase;

public class MainApp extends JFrame {
    private String currentUser;
    private JPanel dashboard;

    public MainApp(String username) {
        this.currentUser = username;

        setTitle("Menu Utama - " + username);
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Sidebar kiri
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new GridLayout(5, 1, 10, 10));
        sidebar.setBackground(new Color(30, 60, 90));

        JButton btnTransaksi = new JButton("Transaksi");
        JButton btnBarang = new JButton("Barang");
        JButton btnKeuangan = new JButton("Laporan Keuangan");
        JButton btnLog = new JButton("Log Activity");
        JButton btnLogout = new JButton("Logout");

        sidebar.add(btnTransaksi);
        sidebar.add(btnBarang);
        sidebar.add(btnKeuangan);
        sidebar.add(btnLog);
        sidebar.add(btnLogout);

        // Header atas
        JPanel header = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        header.setBackground(new Color(30, 60, 90));
        JButton btnHalo = new JButton("Halo " + username);
        header.add(btnHalo);

        // Dashboard tengah (Waterfall Chart)
        dashboard = new JPanel();
        dashboard.setLayout(new GridLayout(1, 1, 20, 20));
        dashboard.setBackground(new Color(240, 240, 240));

        dashboard.add(createWaterfallChart());

        // Layout utama
        setLayout(new BorderLayout());
        add(sidebar, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);
        add(dashboard, BorderLayout.CENTER);

        // Event tombol
        btnTransaksi.addActionListener(e -> new TransaksiForm(this).setVisible(true));
        btnBarang.addActionListener(e -> new BarangForm().setVisible(true));
        btnKeuangan.addActionListener(e -> new LaporanKeuanganForm().setVisible(true));
        btnLog.addActionListener(e -> new LogActivityForm().setVisible(true));
        btnLogout.addActionListener(e -> {
            try {
                Connection conn = config.Koneksi.getConnection();
                PreparedStatement pstLog = conn.prepareStatement(
                    "INSERT INTO log_activity_login(user, aktivitas, status, keterangan) VALUES (?, ?, ?, ?)"
                );
                pstLog.setString(1, currentUser);
                pstLog.setString(2, "logout");
                pstLog.setString(3, "berhasil");
                pstLog.setString(4, "User keluar dari aplikasi");
                pstLog.executeUpdate();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error log logout: " + ex.getMessage());
            }

            dispose();
            new LoginForm().setVisible(true);
        });

        // 🔹 Scheduler Backup Harian
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
        scheduler.scheduleAtFixedRate(() -> {
            String filePath = "C:/backup/kasir_" + System.currentTimeMillis() + ".sql";
            BackupDatabase.backup(filePath);
        }, 0, 1, TimeUnit.DAYS);
    }

    // 🔹 Waterfall Chart Pendapatan vs Pengeluaran Harian
    private JPanel createWaterfallChart() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        try {
            Connection conn = config.Koneksi.getConnection();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(
                "SELECT DATE(t.tanggal) AS hari, SUM(total_harga) AS total_pendapatan, SUM(kembalian) AS total_pengeluaran " +
                "FROM transaksi t GROUP BY DATE(t.tanggal) ORDER BY hari"
            );
            while (rs.next()) {
                String hari = rs.getString("hari");
                String formattedDate = new SimpleDateFormat("dd-MM-yyyy").format(java.sql.Date.valueOf(hari));

                dataset.addValue(rs.getInt("total_pendapatan"), "Pendapatan", formattedDate);
                dataset.addValue(-rs.getInt("total_pengeluaran"), "Pengeluaran", formattedDate);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error grafik waterfall: " + e.getMessage());
        }

        JFreeChart chart = ChartFactory.createStackedBarChart(
            "Grafik Pendapatan vs Pengeluaran Harian",
            "",
            "Jumlah Rp",
            dataset
        );

        CategoryPlot plot = chart.getCategoryPlot();

        NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
        rangeAxis.setNumberFormatOverride(NumberFormat.getInstance(new Locale("id", "ID")));

        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, Color.GREEN); // Pendapatan = hijau
        renderer.setSeriesPaint(1, Color.RED);   // Pengeluaran = merah

        return new ChartPanel(chart);
    }

    // 🔹 Refresh dashboard (dipanggil setelah transaksi baru)
    public void refreshDashboard() {
        dashboard.removeAll();
        dashboard.add(createWaterfallChart());
        dashboard.revalidate();
        dashboard.repaint();
    }

    // 🔹 Main method
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginForm().setVisible(true);
        });
    }
}
