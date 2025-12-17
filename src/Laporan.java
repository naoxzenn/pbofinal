public class Laporan {
    int id;
    String username;
    String namaFasilitas;
    String lokasi;
    String deskripsi;
    String status;
    String tanggal;

    public void tampilkan() {
        System.out.println("ID: " + id);
        System.out.println("Pelapor: " + username);
        System.out.println("Fasilitas: " + namaFasilitas);
        System.out.println("Lokasi: " + lokasi);
        System.out.println("Deskripsi: " + deskripsi);
        System.out.println("Status: " + status);
        System.out.println("Tanggal: " + tanggal);
        System.out.println("─────────────────────────────────────────");
    }
}