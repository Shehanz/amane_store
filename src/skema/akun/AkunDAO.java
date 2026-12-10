package skema.akun;

import Utils.AutentikasiException;
import Utils.KoneksiDatabase;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.Akun;

public class AkunDAO {

    // =========================================
    // LOGIN
    // =========================================
    public Akun login(String nama, String password)
            throws AutentikasiException {

        String sql = "SELECT * FROM public.login_user(?, ?)";

        try (
                Connection conn = KoneksiDatabase.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nama);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    boolean success = rs.getBoolean("success");

                    if (!success) {
                        throw new AutentikasiException(
                                rs.getString("message")
                        );
                    }

                    Long idPengguna = rs.getLong("user_id");
                    String namaPengguna = rs.getString("nama");
                    String role = rs.getString("role");

                    return new Akun(
                            idPengguna,
                            namaPengguna,
                            role
                    );
                }

                throw new AutentikasiException(
                        "Login gagal."
                );
            }

        } catch (SQLException e) {

            e.printStackTrace();

            throw new AutentikasiException(
                    "Kesalahan koneksi database.", e
            );
        }
    }

    // =========================================
    // REGISTER CUSTOMER
    // Menggunakan PostgreSQL Function
    // =========================================
    public void registerAccount(
            String nama,
            String email,
            String password
    ) throws AutentikasiException {

        String sql
                = "SELECT success, message, user_id "
                + "FROM public.fn_register_customer("
                + "CAST(? AS VARCHAR), "
                + "CAST(? AS VARCHAR), "
                + "CAST(? AS TEXT)"
                + ")";

        try (
                Connection conn = KoneksiDatabase.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            // =====================================
            // PARAMETER FUNCTION
            // =====================================
            ps.setString(1, nama);
            ps.setString(2, email);
            ps.setString(3, password);

            // =====================================
            // EKSEKUSI FUNCTION
            // =====================================
            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {

                    throw new AutentikasiException(
                            "Function registrasi tidak mengembalikan hasil."
                    );
                }

                boolean success = rs.getBoolean("success");

                String message = rs.getString("message");

                Long userId = rs.getObject(
                        "user_id", Long.class
                );

                // =====================================
                // VALIDASI HASIL REGISTRASI
                // =====================================
                if (!success) {

                    throw new AutentikasiException(
                            message != null
                                    ? message
                                    : "Registrasi gagal."
                    );
                }

                // Registrasi berhasil
                System.out.println(
                        "Registrasi berhasil. User ID: " + userId
                );
            }

        } catch (SQLException e) {

            e.printStackTrace();

            throw new AutentikasiException(
                    "Registrasi gagal karena kesalahan database.",
                    e
            );
        }
    }
}
