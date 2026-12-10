package controller;

import Utils.AutentikasiException;
import java.util.Locale;
import java.util.function.Consumer;
import javax.swing.JOptionPane;
import skema.akun.AkunDAO;
import view.register;

public class RegisterController {

    private final register formRegister;
    private final AkunDAO akunDAO = new AkunDAO();

    // Callback navigasi
    private final Runnable onBackToLogin;
    private final Consumer<String> onRegisterSuccess;

    public RegisterController(
            register formRegister,
            Runnable onBackToLogin,
            Consumer<String> onRegisterSuccess) {

        this.formRegister = formRegister;
        this.onBackToLogin = onBackToLogin;
        this.onRegisterSuccess = onRegisterSuccess;

        initListener();
    }

    private void initListener() {

        // Tombol Register
        formRegister.getRegisterButton().addActionListener(
                e -> prosesRegister()
        );

        // Tombol kembali ke Login
        formRegister.getBackToLoginButton().addActionListener(e -> {

            formRegister.resetRegisterForm();
            onBackToLogin.run();

        });
    }

    private void prosesRegister() {

        String nama = formRegister.getField_username()
                .getText()
                .trim();

        String email = formRegister.getField_email()
                .getText()
                .trim();

        String password = new String(
                formRegister.getField_password().getPassword()
        );

        String confirmPassword = new String(
                formRegister.getField_confirm_password().getPassword()
        );

        // ======================================
        // VALIDASI INPUT
        // ======================================
        if (nama.isEmpty()
                || "Username".equalsIgnoreCase(nama)
                || email.isEmpty()
                || "Email".equalsIgnoreCase(email)
                || password.isEmpty()
                || "Password".equals(password)
                || confirmPassword.isEmpty()
                || "Confirm Password".equals(confirmPassword)) {

            tampilkanPesan(
                    "Semua field wajib diisi.",
                    "Validasi",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // ======================================
        // VALIDASI USERNAME
        // ======================================
        if (nama.length() < 3 || nama.length() > 100) {

            tampilkanPesan(
                    "Username harus terdiri dari 3-100 karakter.",
                    "Validasi",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // ======================================
        // VALIDASI EMAIL
        // ======================================
        String polaEmail
                = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

        if (!email.matches(polaEmail) || email.length() > 150) {

            tampilkanPesan(
                    "Format email tidak valid.",
                    "Validasi",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // ======================================
        // VALIDASI PASSWORD
        // ======================================
        if (password.length() < 8) {

            tampilkanPesan(
                    "Password minimal 8 karakter.",
                    "Validasi",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // ======================================
        // VALIDASI CONFIRM PASSWORD
        // ======================================
        if (!password.equals(confirmPassword)) {

            tampilkanPesan(
                    "Password dan Confirm Password tidak cocok.",
                    "Validasi",
                    JOptionPane.WARNING_MESSAGE
            );

            formRegister.getField_confirm_password().setText("");

            return;
        }

        // ======================================
        // SIMPAN KE DATABASE
        // ======================================
        try {

            akunDAO.registerAccount(
                    nama,
                    email.toLowerCase(Locale.ROOT),
                    password
            );

            tampilkanPesan(
                    "Registrasi berhasil!\n"
                    + "Silakan login menggunakan akun baru kamu.",
                    "Register Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
            );

            formRegister.resetRegisterForm();

            // Kembali ke Login dan isi username baru
            onRegisterSuccess.accept(nama);

        } catch (AutentikasiException ex) {

            tampilkanPesan(
                    ex.getMessage(),
                    "Register Gagal",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void tampilkanPesan(
            String pesan,
            String judul,
            int tipe
    ) {

        JOptionPane.showMessageDialog(
                formRegister,
                pesan,
                judul,
                tipe
        );
    }
}
