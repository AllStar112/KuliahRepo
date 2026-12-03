package model;

public class Dosen extends User {
    private static final long serialVersionUID = 1L;

    private final String nidn;

    public Dosen(String nidn, String nama) {
        super("DOSEN-" + nidn, nama);
        this.nidn = nidn;
    }

    public String getNidn() {
        return nidn;
    }

    @Override
    public String getRoleName() {
        return "Dosen";
    }

    @Override
    public boolean canUpload(JenisDokumen jenis) {
        return jenis == JenisDokumen.SOURCE;
    }

    @Override
    public JenisDokumen getUploadJenis() {
        return JenisDokumen.SOURCE;
    }
}
