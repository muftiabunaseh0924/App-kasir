/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * Final MainApp.java dengan tampilan modern
 */
/*
 * Final MainApp.java (sidebar kotak seragam, JFreeChart 1.5.6)
 */
package view;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.border.EmptyBorder;

// Import JFreeChart
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.chart.ui.RectangleEdge;

// Import untuk backup otomatis
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import config.BackupDatabase;

public class MainApp extends JFrame {
    private String currentUser;
    private JPanel dashboard;
    
    // 🎨 Definisi Warna Tema sesuai Identitas "My Kasir"
    private final Color warnaTeal = new Color(0, 150, 166);
    private final Color warnaOranye = new Color(255, 112, 0);
    private final Color warnaSidebar = new Color(0, 120, 133); 
    private final Color warnaPutih = Color.WHITE;

    public MainApp(String username) {
        this.currentUser = username;

        setTitle("MY KASIR - " + username);
        setSize(1200, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // ==========================================
        // 1. SIDEBAR KIRI
        // ==========================================
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(warnaSidebar);
        sidebar.setPreferredSize(new Dimension(220, getHeight()));

        JButton btnTransaksi = createSidebarButton("Kasir");
        JButton btnBarang = createSidebarButton("Barang");
        JButton btnKeuangan = createSidebarButton("Laporan Keuangan");
        JButton btnLog = createSidebarButton("Log Activity");
        JButton btnLogout = createSidebarButton("Logout");

        sidebar.add(Box.createVerticalStrut(30));   
        sidebar.add(btnTransaksi);
        sidebar.add(Box.createVerticalStrut(15));
        sidebar.add(btnBarang);
        sidebar.add(Box.createVerticalStrut(15));
        sidebar.add(btnKeuangan);
        sidebar.add(Box.createVerticalStrut(15));
        sidebar.add(btnLog);
        sidebar.add(Box.createVerticalGlue());      
        sidebar.add(btnLogout);
        sidebar.add(Box.createVerticalStrut(20));   

        // ==========================================
        // 2. HEADER ATAS (PENYEMBUTAN USER)
        // ==========================================
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(warnaTeal); // Latar belakang Teal agar menonjol
        header.setPreferredSize(new Dimension(getWidth(), 80));
        // Garis bawah Oranye tebal (Sesuai Logo)
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 5, 0, warnaOranye));

        // Logo di kiri header
        JLabel lblLogo = new JLabel("<html>&nbsp;&nbsp;<font color='white'>My</font> <font color='#ff7000'>Kasir</font></html>");
        lblLogo.setFont(new Font("SansSerif", Font.BOLD, 26));
        header.add(lblLogo, BorderLayout.WEST);

        // Info User di kanan header (GREETING)
        JLabel lblUser = new JLabel("Halo, " + username + "  ");
        lblUser.setForeground(warnaPutih);
        lblUser.setFont(new Font("SansSerif", Font.BOLD, 20)); // Font lebih besar
        lblUser.setBorder(new EmptyBorder(0, 0, 0, 20));
        header.add(lblUser, BorderLayout.EAST);

        // ==========================================
        // 3. DASHBOARD TENGAH
        // ==========================================
        dashboard = new JPanel(new BorderLayout());
        dashboard.setBackground(warnaPutih);
        dashboard.add(createWaterfallChart(), BorderLayout.CENTER);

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

        // Scheduler Backup
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
        scheduler.scheduleAtFixedRate(() -> {
            String filePath = "C:/backup/kasir_" + System.currentTimeMillis() + ".sql";
            BackupDatabase.backup(filePath);
        }, 0, 1, TimeUnit.DAYS);
    }

    private JButton createSidebarButton(String text) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setForeground(Color.WHITE);
        button.setBackground(warnaTeal);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(new Color(0, 100, 110), 1));
        button.setFont(new Font("SansSerif", Font.BOLD, 13));

        Dimension size = new Dimension(190, 45);
        button.setPreferredSize(size);
        button.setMaximumSize(size);
        button.setMinimumSize(size);
        return button;
    }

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
            "RINGKASAN PERFORMA KEUANGAN HARIAN",
            "Tanggal", "Jumlah Rp", dataset
        );

        chart.setBackgroundPaint(warnaPutih);
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(new Color(250, 250, 250));
        plot.setRangeGridlinePaint(new Color(230, 230, 230));

        NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
        rangeAxis.setNumberFormatOverride(NumberFormat.getInstance(new Locale("id", "ID")));

        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, warnaTeal); 
        renderer.setSeriesPaint(1, warnaOranye); 

        chart.getLegend().setPosition(RectangleEdge.BOTTOM);
        plot.getDomainAxis().setCategoryLabelPositions(org.jfree.chart.axis.CategoryLabelPositions.UP_45);

        return new ChartPanel(chart);
    }

    public void refreshDashboard() {
        dashboard.removeAll();
        dashboard.add(createWaterfallChart(), BorderLayout.CENTER);
        dashboard.revalidate();
        dashboard.repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}