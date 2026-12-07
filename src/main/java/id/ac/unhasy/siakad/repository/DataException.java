package id.ac.unhasy.siakad.repository;

/** Kesalahan akses data dengan pesan yang siap ditampilkan ke pengguna. */
public class DataException extends RuntimeException {
    public DataException(String pesan) { super(pesan); }
    public DataException(String pesan, Throwable sebab) { super(pesan + ": " + sebab.getMessage(), sebab); }
}
