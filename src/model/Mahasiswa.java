package model;

public class Mahasiswa extends User {
    private static final long serialVersionUID = 1L;

    private final String nim;

    public Mahasiswa(String nim, String nama) {
        super("MHS-" + nim, nama);
        this.nim = nim;
    }

    public String getNim() {
        return nim;
    }

    @Override
    public String getRoleName() {
        return "Mahasiswa";
    }

    @Override
    public boolean canUpload(JenisDokumen jenis) {
        return jenis == JenisDokumen.SUMMARY;
    }

    @Override
    public JenisDokumen getUploadJenis() {
        return JenisDokumen.SUMMARY;
    }
}
