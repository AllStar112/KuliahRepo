package id.ac.kuliahrepo.service;

import id.ac.kuliahrepo.exception.ValidationException;
import id.ac.kuliahrepo.model.Dosen;
import id.ac.kuliahrepo.model.Mahasiswa;
import id.ac.kuliahrepo.model.User;

public class AuthService {
    private User currentUser;

    public User login(String nama, String nomorIdentitas, String role) throws ValidationException {
        if (nama == null || nama.trim().isEmpty()) {
            throw new ValidationException("Nama Lengkap tidak boleh kosong.");
        }
        if (nomorIdentitas == null || nomorIdentitas.trim().isEmpty()) {
            throw new ValidationException("NIM / NIDN tidak boleh kosong.");
        }
        String cleanNomor = nomorIdentitas.trim();
        if (!cleanNomor.matches("\\d+")) {
            throw new ValidationException("NIM / NIDN harus berupa angka saja.");
        }

        String id = "USR-" + System.currentTimeMillis();
        if ("Dosen".equalsIgnoreCase(role)) {
            currentUser = new Dosen(id, nama.trim(), cleanNomor);
        } else {
            currentUser = new Mahasiswa(id, nama.trim(), cleanNomor);
        }
        return currentUser;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void logout() {
        this.currentUser = null;
    }
}
