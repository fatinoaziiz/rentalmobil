package rentalmobiloop;

import java.util.Scanner;

public class RentalmobilOOP {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        Petugas petugas = new Petugas("PTG-01", "Budi");

        System.out.println("=== SIMULASI KASUS PAPAN TULIS ===");
        Peminjaman amir = new Peminjaman("Amir", "3302123456780001");
        Mobil mobilAmir = new innova(); // Polymorphism
        cetakStruk(petugas, amir, mobilAmir, "4/12-2026", "5/12-2026", 2, 2);

        System.out.println("\n=== INPUT TRANSAKSI BARU ===");
        System.out.print("Nama Peminjam       : ");
        String nama = input.nextLine();
        System.out.print("No. KTP             : ");
        String ktp = input.nextLine();
        
        System.out.println("Pilih Mobil:");
        System.out.println("1. Avanza (Rp 100.000/hari)");
        System.out.println("2. Innova (Rp 150.000/hari)");
        System.out.println("3. Elf    (Rp 200.000/hari)");
        System.out.print("Pilihan (1-3)       : ");
        int pilihan = input.nextInt();
        input.nextLine();

        Mobil mobilPilihan;
        switch (pilihan) {
            case 1:
                mobilPilihan = new Avanza();
                break;
            case 2:
                mobilPilihan = new innova();
                break;
            case 3:
                mobilPilihan = new Elf();
                break;
            default:
                System.out.println("Pilihan tidak valid, default ke Avanza.");
                mobilPilihan = new Avanza();
        }

        System.out.print("Tanggal Sewa        : ");
        String tglSewa = input.nextLine();
        System.out.print("Tanggal Kembali     : ");
        String tglKembali = input.nextLine();
        System.out.print("Lama Sewa (hari)    : ");
        int lamaHari = input.nextInt();
        System.out.print("Terlambat (jam)     : ");
        int jamTelat = input.nextInt();

        Peminjaman peminjamBaru = new Peminjaman(nama, ktp);
        cetakStruk(petugas, peminjamBaru, mobilPilihan, tglSewa, tglKembali, lamaHari, jamTelat);
        
        input.close();
    }

    public static void cetakStruk(Petugas petugas, Peminjaman peminjam, Mobil mobil,
                                  String tglSewa, String tglKembali, int lamaHari, int jamTelat) {
        double biayaSewa = mobil.hitungBiayaSewa(lamaHari);
        double denda = mobil.hitungDenda(jamTelat);
        double totalBayar = biayaSewa + denda;

        System.out.println("\n-----------------------------------------");
        System.out.println("         STRUK RENTAL MOBIL              ");
        System.out.println("-----------------------------------------");
        System.out.println("Petugas         : " + petugas.getNamaPetugas());
        System.out.println("Peminjam        : " + peminjam.getNama());
        System.out.println("Unit Mobil      : " + mobil.getNamaMobil());
        System.out.println("Tarif / Hari    : Rp " + (int) mobil.getHargaPerHari());
        System.out.println("Periode Sewa    : " + tglSewa + " s/d " + tglKembali + " (" + lamaHari + " hari)");
        System.out.println("Biaya Sewa      : Rp " + (int) biayaSewa);
        System.out.println("Denda (" + jamTelat + " jam)   : Rp " + (int) denda);
        System.out.println("-----------------------------------------");
        System.out.println("TOTAL BAYAR     : Rp " + (int) totalBayar);
        System.out.println("-----------------------------------------");
    }
}