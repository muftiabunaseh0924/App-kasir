package config;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class BackupDatabase {

    public static void backup(String filePath) {
        try {
            // 🔹 Pastikan folder backup ada
            File file = new File(filePath);
            File folder = file.getParentFile();
            if (!folder.exists()) {
                folder.mkdirs(); // otomatis buat folder jika belum ada
            }

            Connection conn = Koneksi.getConnection();
            Statement st = conn.createStatement();
            PrintWriter pw = new PrintWriter(new FileWriter(filePath));

            // ============================
            // Backup tabel barang
            // ============================
            ResultSet rsBarang = st.executeQuery("SELECT * FROM barang");
            pw.println("-- Backup tabel barang");
            while (rsBarang.next()) {
                String kode = rsBarang.getString("kode_barang");
                String nama = rsBarang.getString("nama_barang");
                int harga = rsBarang.getInt("harga");
                int stok = rsBarang.getInt("stok");

                pw.println("INSERT INTO barang VALUES('" + kode + "','" + nama + "'," + harga + "," + stok + ");");
            }
            pw.println();

            // ============================
            // Backup tabel transaksi
            // ============================
            ResultSet rsTransaksi = st.executeQuery("SELECT * FROM transaksi");
            pw.println("-- Backup tabel transaksi");
            while (rsTransaksi.next()) {
                int id = rsTransaksi.getInt("id_transaksi");
                String tanggal = rsTransaksi.getString("tanggal");
                int total = rsTransaksi.getInt("total_harga");
                int bayar = rsTransaksi.getInt("uang_bayar");
                int kembali = rsTransaksi.getInt("kembalian");

                pw.println("INSERT INTO transaksi VALUES(" + id + ",'" + tanggal + "'," + total + "," + bayar + "," + kembali + ");");
            }
            pw.println();

            // ============================
            // Backup tabel detail_transaksi
            // ============================
            ResultSet rsDetail = st.executeQuery("SELECT * FROM detail_transaksi");
            pw.println("-- Backup tabel detail_transaksi");
            while (rsDetail.next()) {
                int id = rsDetail.getInt("id_detail");
                int idTransaksi = rsDetail.getInt("id_transaksi");
                String kode = rsDetail.getString("kode_barang");
                int jumlah = rsDetail.getInt("jumlah");
                int subtotal = rsDetail.getInt("subtotal");

                pw.println("INSERT INTO detail_transaksi VALUES(" + id + "," + idTransaksi + ",'" + kode + "'," + jumlah + "," + subtotal + ");");
            }
            pw.println();

            // ============================
            // Backup tabel log_activity_barang
            // ============================
            ResultSet rsLogBarang = st.executeQuery("SELECT * FROM log_activity_barang");
            pw.println("-- Backup tabel log_activity_barang");
            while (rsLogBarang.next()) {
                int id = rsLogBarang.getInt("id");
                String user = rsLogBarang.getString("user");
                String aktivitas = rsLogBarang.getString("aktivitas");
                String kode = rsLogBarang.getString("kode_barang");
                String nama = rsLogBarang.getString("nama_barang");
                int jumlah = rsLogBarang.getInt("jumlah");
                String detail = rsLogBarang.getString("detail");

                pw.println("INSERT INTO log_activity_barang VALUES(" + id + ",'" + user + "','" + aktivitas + "','" + kode + "','" + nama + "'," + jumlah + ",'" + detail + "');");
            }
            pw.println();

            // ============================
            // Backup tabel log_activity_login
            // ============================
            ResultSet rsLogLogin = st.executeQuery("SELECT * FROM log_activity_login");
            pw.println("-- Backup tabel log_activity_login");
            while (rsLogLogin.next()) {
                int id = rsLogLogin.getInt("id");
                String user = rsLogLogin.getString("user");
                String aktivitas = rsLogLogin.getString("aktivitas");
                String status = rsLogLogin.getString("status");
                String ket = rsLogLogin.getString("keterangan");

                pw.println("INSERT INTO log_activity_login VALUES(" + id + ",'" + user + "','" + aktivitas + "','" + status + "','" + ket + "');");
            }
            pw.println();

            pw.close();
            System.out.println("Backup berhasil ke: " + filePath);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
