package rentalmobiloop;

public interface TarifRental {
    double DENDA_PER_JAM = 50000;
    
    double hitungBiayaSewa(int lamaHari);
    double hitungDenda(int jamTerlambat);
}