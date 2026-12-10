package controller;

import Utils.AutentikasiException;
import java.util.function.Consumer;
import javax.swing.JOptionPane;
import model.Akun;
import skema.akun.AkunDAO;
import view.login;

public class LoginController {

    private final login formLogin;
    private final AkunDAO akunDAO = new AkunDAO();

    // Callback dari page untuk mengatur navigasi
    private final Consumer<Akun> onLoginSuccess;
    private final Runnable onRegisterRequested;
    private final Runnable onBackRequested;
    private final Runnable onForgotPasswordRequested;

    public LoginController(
            login formLogin,
            Consumer<Akun> onLoginSuccess,
            Runnable onRegisterRequested,
            Runnable onBackRequested,
            Runnable onForgotPasswordRequested) {

        this.formLogin = formLogin;
        this.onLoginSuccess = onLoginSuccess;
        this.onRegisterRequested = onRegisterRequested;
        this.onBackRequested = onBackRequested;
        this.onForgotPasswordRequested = onForgotPasswordRequested;

        initListener();
    }

    private void initListener() {

        // Tombol Login
        formLogin.get_login_btn().addActionListener(
                e -> prosesLogin()
        );

        // Tombol Register
        formLogin.getRegisterButton().addActionListener(
                e -> onRegisterRequested.run()
        );

        // Tombol kembali ke Frontpage
        formLogin.getBackToFrontPageButton().addActionListener(
                e -> onBackRequested.run()
        );

        // Tombol Forgot Password
        formLogin.getForgotPasswordButton().addActionListener(
                e -> onForgotPasswordRequested.run()
        );
    }

    private void prosesLogin() {

        String nama = formLogin.getField_username()
                .getText()
                .trim();

        String password = new String(
                formLogin.getField_password().getPassword()
        );

        // ======================================
        // VALIDASI INPUT
        // ======================================
        if (nama.isEmpty()
                || "Username".equalsIgnoreCase(nama)
                || password.isEmpty()
                || "Password".equals(password)) {

            JOptionPane.showMessageDialog(
                    formLogin,
                    "Username dan password wajib diisi.",
                    "Validasi",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        try {

            // ======================================
            // LOGIN KE DATABASE
            // ======================================
            Akun pengguna = akunDAO.login(nama, password);

            if (pengguna == null) {

                throw new AutentikasiException(
                        "Login gagal. Periksa kembali akun Anda."
                );
            }

            // ======================================
            // VALIDASI ROLE
            // ======================================
            if (!pengguna.isAdmin() && !pengguna.isCustomer()) {

                JOptionPane.showMessageDialog(
                        formLogin,
                        "Role akun tidak memiliki akses ke aplikasi ini.",
                        "Akses Ditolak",
                        JOptionPane.WARNING_MESSAGE
                );

                formLogin.getField_password().setText("");
                return;
            }

            // ======================================
            // LOGIN BERHASIL
            // ======================================
            formLogin.getField_password().setText("");

            JOptionPane.showMessageDialog(
                    formLogin,
                    "Selamat datang, " + pengguna.getNama(),
                    "Login Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
            );

            // Serahkan navigasi kepada page
            onLoginSuccess.accept(pengguna);

        } catch (AutentikasiException ex) {

            JOptionPane.showMessageDialog(
                    formLogin,
                    ex.getMessage(),
                    "Login Gagal",
                    JOptionPane.ERROR_MESSAGE
            );

            formLogin.getField_password().setText("");

        } catch (RuntimeException ex) {

            ex.printStackTrace();

            JOptionPane.showMessageDialog(
                    formLogin,
                    "Terjadi kesalahan saat login. Silakan coba kembali.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );

            formLogin.getField_password().setText("");
        }
    }
}
