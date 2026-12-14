package rentalmobiloop;

public class Peminjaman {
    private String nama;
    private String noKtp;

    public Peminjaman(String nama, String noKtp) {
        this.nama = nama;
        this.noKtp = noKtp;
    }

    public String getNama() {
        return nama;
    }

    public String getNoKtp() {
        return noKtp;
    }
}