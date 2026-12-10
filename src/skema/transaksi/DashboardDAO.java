package skema.transaksi;

import Utils.KoneksiDatabase;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

public class DashboardDAO {

    // =========================================
    // 1. RINGKASAN DASHBOARD
    // Function: fn_dashboard_ringkasan()
    // =========================================
    public RingkasanDashboard getRingkasanDashboard()
            throws SQLException {

        String sql
                = "SELECT total_transaksi, "
                + "total_pendapatan, "
                + "total_customer "
                + "FROM public.fn_dashboard_ringkasan()";

        try (
                Connection conn = KoneksiDatabase.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {

                long totalTransaksi
                        = rs.getLong("total_transaksi");

                BigDecimal totalPendapatan
                        = rs.getBigDecimal("total_pendapatan");

                long totalCustomer
                        = rs.getLong("total_customer");

                return new RingkasanDashboard(
                        totalTransaksi,
                        totalPendapatan != null
                                ? totalPendapatan
                                : BigDecimal.ZERO,
                        totalCustomer
                );
            }

            throw new SQLException(
                    "Function ringkasan dashboard tidak mengembalikan data."
            );
        }
    }

    // =========================================
    // 2. TRANSAKSI TERBARU
    // Function: fn_dashboard_transaksi_terbaru()
    // =========================================
    public List<TransaksiDashboard> getTransaksiTerbaru()
            throws SQLException {

        List<TransaksiDashboard> daftar = new ArrayList<>();

        String sql
                = "SELECT id_transaksi, "
                + "kode_transaksi, "
                + "nama_customer, "
                + "nama_item, "
                + "total, "
                + "status "
                + "FROM public.fn_dashboard_transaksi_terbaru()";

        try (
                Connection conn = KoneksiDatabase.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                daftar.add(new TransaksiDashboard(
                        rs.getLong("id_transaksi"),
                        rs.getString("kode_transaksi"),
                        rs.getString("nama_customer"),
                        rs.getString("nama_item"),
                        rs.getBigDecimal("total"),
                        rs.getString("status")
                ));
            }
        }

        return daftar;
    }

    // =========================================
    // 3. PENDAPATAN BULANAN
    // Function: fn_dashboard_pendapatan_bulanan()
    // =========================================
    public List<PendapatanBulanan> getPendapatanBulanan()
            throws SQLException {

        List<PendapatanBulanan> daftar = new ArrayList<>();

        String sql
                = "SELECT nama_bulan, pendapatan "
                + "FROM public.fn_dashboard_pendapatan_bulanan()";

        try (
                Connection conn = KoneksiDatabase.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                daftar.add(new PendapatanBulanan(
                        rs.getString("nama_bulan"),
                        rs.getBigDecimal("pendapatan")
                ));
            }
        }

        return daftar;
    }

    // =========================================
    // MODEL RINGKASAN DASHBOARD
    // =========================================
    public static class RingkasanDashboard {

        public final long totalTransaksi;
        public final BigDecimal totalPendapatan;
        public final long totalCustomer;

        public RingkasanDashboard(
                long totalTransaksi,
                BigDecimal totalPendapatan,
                long totalCustomer) {

            this.totalTransaksi = totalTransaksi;
            this.totalPendapatan = totalPendapatan;
            this.totalCustomer = totalCustomer;
        }
    }

    // =========================================
    // MODEL TRANSAKSI DASHBOARD
    // =========================================
    public static class TransaksiDashboard {

        public final long idTransaksi;
        public final String kodeTransaksi;
        public final String customer;
        public final String namaItem;
        public final BigDecimal total;
        public final String status;

        public TransaksiDashboard(
                long idTransaksi,
                String kodeTransaksi,
                String customer,
                String namaItem,
                BigDecimal total,
                String status) {

            this.idTransaksi = idTransaksi;
            this.kodeTransaksi = kodeTransaksi;
            this.customer = customer;
            this.namaItem = namaItem;
            this.total = total;
            this.status = status;
        }
    }

    // =========================================
    // MODEL PENDAPATAN BULANAN
    // =========================================
    public static class PendapatanBulanan {

        public final String bulan;
        public final BigDecimal pendapatan;

        public PendapatanBulanan(
                String bulan,
                BigDecimal pendapatan) {

            this.bulan = bulan;
            this.pendapatan = pendapatan;
        }
    }
}
