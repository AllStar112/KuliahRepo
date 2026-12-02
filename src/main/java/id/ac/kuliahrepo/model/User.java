package id.ac.kuliahrepo.model;

import java.io.Serializable;

public abstract class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String nama;
    private final String role;

    protected User(String id, String nama, String role) {
        this.id = id;
        this.nama = nama;
        this.role = role;
    }

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public String getRole() {
        return role;
    }

    public abstract String getNomorIdentitas();

    public abstract String getHakAkses();

    public abstract DocumentType getAllowedUploadType();
}
