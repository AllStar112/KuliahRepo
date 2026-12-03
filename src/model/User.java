package model;

import java.io.Serializable;

public abstract class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String nama;

    protected User(String id, String nama) {
        this.id = id;
        this.nama = nama;
    }

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public abstract String getRoleName();

    public abstract boolean canUpload(JenisDokumen jenis);

    public abstract JenisDokumen getUploadJenis();

    @Override
    public String toString() {
        return nama + " - " + getRoleName();
    }
}
