package rentalmobiloop;

public class Petugas {
    private String idPetugas;
    private String namaPetugas;

    public Petugas(String idPetugas, String namaPetugas) {
        this.idPetugas = idPetugas;
        this.namaPetugas = namaPetugas;
    }

    public String getNamaPetugas() {
        return namaPetugas;
    }
}