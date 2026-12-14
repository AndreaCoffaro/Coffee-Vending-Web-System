package com.example.monitoraggiocoffeapp.Dao;

import com.example.monitoraggiocoffeapp.entity.Distributore;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DistributoreDao {

    // Configurazione database
    private static final String DB_URL = "jdbc:mysql://localhost:3306/database_monitoraggio";
    private static final String DB_USER = System.getenv().getOrDefault("DB_USER", "root");
    private static final String DB_PASSWORD = System.getenv("DB_PASSWORD");

    private Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            throw new SQLException("Driver MySQL non trovato", e);
        }

        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }


    public boolean aggiornaHeartbeat(String codiceDistributore) {
        String sql = "UPDATE distributori SET ultimo_heartbeat = NOW() WHERE codice_distributore = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, codiceDistributore);
            int righeAggiornate = pstmt.executeUpdate();
            return righeAggiornate > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    public List<Distributore> getAllDistributori() {
        List<Distributore> listaDistributori = new ArrayList<>();
        String sql = "SELECT * FROM distributori ORDER BY codice_distributore";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Distributore d = mapResultSetToDistributore(rs);
                listaDistributori.add(d);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }


        return listaDistributori;
    }



    public boolean aggiungiDistributore(String codiceDistributore,
                                        double latitudine,
                                        double longitudine,
                                        String stato) {

        String sql = "INSERT INTO distributori " +
                "(codice_distributore, latitudine, longitudine, stato, " +
                "ultimo_heartbeat, data_creazione, data_aggiornamento) " +
                "VALUES (?, ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, codiceDistributore);
            pstmt.setDouble(2, latitudine);
            pstmt.setDouble(3, longitudine);
            pstmt.setString(4, stato);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    public boolean rimuoviDistributore(String codiceDistributore) {
        String sql = "DELETE FROM distributori WHERE codice_distributore = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, codiceDistributore);
            int righeEliminate = pstmt.executeUpdate();
            return righeEliminate > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean cambiaStato(String codiceDistributore, Distributore.StatoDistributore nuovoStato) {
        String sql = "UPDATE distributori SET stato = ?, data_aggiornamento = NOW() WHERE codice_distributore = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nuovoStato.name());
            pstmt.setString(2, codiceDistributore);

            int righeAggiornate = pstmt.executeUpdate();
            return righeAggiornate > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    public List<Distributore> findDistributoriDaMarcareInattivi(int timeoutSecondi) {
        List<Distributore> risultato = new ArrayList<>();
        String sql = "SELECT * FROM distributori " +
                "WHERE stato != 'IN_MANUTENZIONE' " +
                "AND stato != 'INATTIVO' " +
                "AND (ultimo_heartbeat IS NULL OR ultimo_heartbeat < DATE_SUB(NOW(), INTERVAL ? SECOND))";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, timeoutSecondi);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    risultato.add(mapResultSetToDistributore(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return risultato;
    }


    public List<Distributore> findDistributoriDaRiattivare(int timeoutSecondi) {
        List<Distributore> risultato = new ArrayList<>();
        String sql = "SELECT * FROM distributori " +
                "WHERE stato = 'INATTIVO' " +
                "AND ultimo_heartbeat IS NOT NULL " +
                "AND ultimo_heartbeat >= DATE_SUB(NOW(), INTERVAL ? SECOND)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, timeoutSecondi);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    risultato.add(mapResultSetToDistributore(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return risultato;
    }

    // Mappa ResultSet a oggetto Distributore
    private Distributore mapResultSetToDistributore(ResultSet rs) throws SQLException {
        Distributore d = new Distributore();
        d.setId(rs.getInt("id"));
        d.setCodiceDistributore(rs.getString("codice_distributore"));
        d.setLatitudine(rs.getDouble("latitudine"));
        d.setLongitudine(rs.getDouble("longitudine"));

        String statoStr = rs.getString("stato");
        d.setStato(Distributore.StatoDistributore.valueOf(statoStr));

        d.setUltimoHeartbeat(rs.getTimestamp("ultimo_heartbeat"));
        d.setDataCreazione(rs.getTimestamp("data_creazione"));
        d.setDataAggiornamento(rs.getTimestamp("data_aggiornamento"));

        // Nuovi campi (con controllo per compatibilità)
        try {
            d.setLocation(rs.getString("location"));
            d.setModel(rs.getString("model"));
            d.setSupplyCaffe(rs.getInt("supply_caffe"));
            d.setSupplyLatte(rs.getInt("supply_latte"));
            d.setSupplyCioccolato(rs.getInt("supply_cioccolato"));
            d.setSupplyZucchero(rs.getInt("supply_zucchero"));
            d.setSupplyBicchieri(rs.getInt("supply_bicchieri"));
            d.setSupplyAcqua(rs.getInt("supply_acqua"));
        } catch (SQLException e) {
            // Colonne non presenti, usa valori di default
            d.setLocation("Non specificata");
            d.setModel("Coffee Standard");
            d.setSupplyCaffe(100);
            d.setSupplyLatte(100);
            d.setSupplyCioccolato(100);
            d.setSupplyZucchero(100);
            d.setSupplyBicchieri(100);
            d.setSupplyAcqua(100);
        }

        return d;
    }
}