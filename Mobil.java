package rentalmobiloop;

public abstract class Mobil implements TarifRental {
    protected String namaMobil;
    protected double hargaPerHari;

    public Mobil(String namaMobil, double hargaPerHari) {
        this.namaMobil = namaMobil;
        this.hargaPerHari = hargaPerHari;
    }

    public String getNamaMobil() {
        return namaMobil;
    }

    public double getHargaPerHari() {
        return hargaPerHari;
    }

    @Override
    public double hitungBiayaSewa(int lamaHari) {
        return this.hargaPerHari * lamaHari;
    }

    @Override
    public double hitungDenda(int jamTerlambat) {
        return jamTerlambat * DENDA_PER_JAM;
    }
}