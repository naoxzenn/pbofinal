import java.sql.*;
import java.util.Scanner;

public class Main {
    static Scanner input = new Scanner(System.in);
    static Connection conn;
    static User userLogin = null;

    public static void main(String[] args) {
        conn = DatabaseConnection.connect();

        while (true) {
            System.out.println("SISTEM PELAPORAN FASILITAS UMUM");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Keluar");
            System.out.print("\nPilih: ");

            int pilih = input.nextInt();
            input.nextLine();

            if (pilih == 1) {
                login();
            } else if (pilih == 2) {
                register();
            } else if (pilih == 3) {
                System.out.println("\nTerima kasih!");
                break;
            }
        }
    }

    // REGISTER
    static void register() {

        System.out.println("REGISTER");

        System.out.print("Username: ");
        String username = input.nextLine();

        System.out.print("Password: ");
        String password = input.nextLine();

        System.out.print("Nama Lengkap: ");
        String nama = input.nextLine();


        try {
            String sql = "INSERT INTO users (username, password, nama_lengkap) VALUES (?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, nama);
            ps.executeUpdate();

            System.out.println("\n✓ Register berhasil!");
        } catch (Exception e) {
            System.out.println("\n✗ Register gagal: " + e.getMessage());
        }
    }

    // LOGIN
    static void login() {
        System.out.println("LOGIN");

        System.out.print("Username: ");
        String username = input.nextLine();

        System.out.print("Password: ");
        String password = input.nextLine();

        try {
            String sql = "SELECT * FROM users WHERE username=? AND password=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                userLogin = new User(
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("nama_lengkap"),
                        rs.getString("role")
                );

                System.out.println("\n✓ Login berhasil!");
                System.out.println("Selamat datang, " + userLogin.namaLengkap + "!");

                if (userLogin.role.equals("admin")) {
                    menuAdmin();
                } else {
                    menuUser();
                }
            } else {
                System.out.println("\n✗ Username/Password salah!");
            }
        } catch (Exception e) {
            System.out.println("\n✗ Error: " + e.getMessage());
        }
    }

    // MENU ADMIN
    static void menuAdmin() {
        while (true) {
            System.out.println("MENU ADMIN");
            System.out.println("User: " + userLogin.username + " (Admin)\n");
            System.out.println("1. Lihat Semua Laporan");
            System.out.println("2. Ubah Status Laporan");
            System.out.println("3. Hapus Laporan");
            System.out.println("4. Logout");
            System.out.print("\nPilih: ");

            int pilih = input.nextInt();
            input.nextLine();

            if (pilih == 1) {
                lihatSemuaLaporan();
            } else if (pilih == 2) {
                ubahStatus();
            } else if (pilih == 3) {
                hapusLaporan();
            } else if (pilih == 4) {
                userLogin = null;
                break;
            }
        }
    }

    static void menuUser() {
        while (true) {
            System.out.println("MENU USER");
            System.out.println("User: " + userLogin.username + " (User)\n");
            System.out.println("1. Buat Laporan");
            System.out.println("2. Lihat Laporan Saya");
            System.out.println("3. Logout");
            System.out.print("\nPilih: ");

            int pilih = input.nextInt();
            input.nextLine();

            if (pilih == 1) {
                buatLaporan();
            } else if (pilih == 2) {
                lihatLaporanSaya();
            } else if (pilih == 3) {
                userLogin = null;
                break;
            }
        }
    }

    static void buatLaporan() {
        System.out.println("BUAT LAPORAN");

        System.out.print("Nama Fasilitas: ");
        String fasilitas = input.nextLine();

        System.out.print("Lokasi: ");
        String lokasi = input.nextLine();

        System.out.print("Deskripsi: ");
        String deskripsi = input.nextLine();

        try {
            String sql = "INSERT INTO laporan (username, nama_fasilitas, lokasi, deskripsi, status) VALUES (?, ?, ?, ?, 'Pending')";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, userLogin.username);
            ps.setString(2, fasilitas);
            ps.setString(3, lokasi);
            ps.setString(4, deskripsi);
            ps.executeUpdate();

            System.out.println("\n✓ Laporan berhasil dibuat!");
        } catch (Exception e) {
            System.out.println("\n✗ Gagal: " + e.getMessage());
        }
    }

    static void lihatLaporanSaya() {
        System.out.println("LAPORAN SAYA");

        try {
            String sql = "SELECT * FROM laporan WHERE username=? ORDER BY tanggal DESC";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, userLogin.username);
            ResultSet rs = ps.executeQuery();

            boolean ada = false;
            while (rs.next()) {
                ada = true;
                Laporan lap = new Laporan();
                lap.id = rs.getInt("id");
                lap.username = rs.getString("username");
                lap.namaFasilitas = rs.getString("nama_fasilitas");
                lap.lokasi = rs.getString("lokasi");
                lap.deskripsi = rs.getString("deskripsi");
                lap.status = rs.getString("status");
                lap.tanggal = rs.getString("tanggal");
                lap.tampilkan();
            }

            if (!ada) {
                System.out.println("Belum ada laporan.");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void lihatSemuaLaporan() {
        System.out.println("SEMUA LAPORAN");

        try {
            String sql = "SELECT * FROM laporan ORDER BY tanggal DESC";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            boolean ada = false;
            while (rs.next()) {
                ada = true;
                Laporan lap = new Laporan();
                lap.id = rs.getInt("id");
                lap.username = rs.getString("username");
                lap.namaFasilitas = rs.getString("nama_fasilitas");
                lap.lokasi = rs.getString("lokasi");
                lap.deskripsi = rs.getString("deskripsi");
                lap.status = rs.getString("status");
                lap.tanggal = rs.getString("tanggal");
                lap.tampilkan();
            }

            if (!ada) {
                System.out.println("Belum ada laporan.");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void ubahStatus() {
        System.out.println("UBAH STATUS LAPORAN");

        System.out.print("ID Laporan: ");
        int id = input.nextInt();
        input.nextLine();

        System.out.println("\n1. Pending");
        System.out.println("2. Diproses");
        System.out.println("3. Selesai");
        System.out.print("Pilih status: ");
        int pilih = input.nextInt();
        input.nextLine();

        String status = "Pending";
        if (pilih == 2) status = "Diproses";
        else if (pilih == 3) status = "Selesai";

        try {
            String sql = "UPDATE laporan SET status=? WHERE id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, status);
            ps.setInt(2, id);
            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("\n✓ Status berhasil diubah!");
            } else {
                System.out.println("\n✗ Laporan tidak ditemukan!");
            }
        } catch (Exception e) {
            System.out.println("\n✗ Error: " + e.getMessage());
        }
    }

    static void hapusLaporan() {
        System.out.println("HAPUS LAPORAN");

        System.out.print("ID Laporan: ");
        int id = input.nextInt();
        input.nextLine();

        System.out.print("Yakin hapus? (y/n): ");
        String yakin = input.nextLine();

        if (yakin.equalsIgnoreCase("y")) {
            try {
                String sql = "DELETE FROM laporan WHERE id=?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setInt(1, id);
                int rows = ps.executeUpdate();

                if (rows > 0) {
                    System.out.println("\n✓ Laporan berhasil dihapus!");
                } else {
                    System.out.println("\n✗ Laporan tidak ditemukan!");
                }
            } catch (Exception e) {
                System.out.println("\n✗ Error: " + e.getMessage());
            }
        }
    }

}