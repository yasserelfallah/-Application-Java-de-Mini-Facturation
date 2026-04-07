package dao;

import modele.*;
import java.sql.*;
import java.util.*;

public class FactureDAO {

    public int ajouterFacture(Facture facture) throws Exception {
        Connection conn = ConnexionBD.getConnexion();

        PreparedStatement ps = conn.prepareStatement(
            "INSERT INTO facture(date_facture, total) VALUES(NOW(), ?)", Statement.RETURN_GENERATED_KEYS
        );
        ps.setDouble(1, facture.getTotal());
        ps.executeUpdate();

        ResultSet rs = ps.getGeneratedKeys();
        int idFacture = 0;
        if (rs.next()) {
            idFacture = rs.getInt(1);
        }

        // Enregistrer les lignes
        for (LigneFacture ligne : facture.getLignes()) {
            PreparedStatement ps2 = conn.prepareStatement(
                "INSERT INTO ligne_facture(id_facture, id_produit, quantite, sous_total) VALUES (?, ?, ?, ?)"
            );
            ps2.setInt(1, idFacture);
            ps2.setInt(2, ligne.getProduit().getId());
            ps2.setInt(3, ligne.getQuantite());
            ps2.setDouble(4, ligne.getSousTotal());
            ps2.executeUpdate();
        }

        return idFacture;
    }
    
    public List<Facture> getAllFactures() throws Exception {
        List<Facture> factures = new ArrayList<>();
        Connection conn = ConnexionBD.getConnexion();
        
        Statement st = conn.createStatement();
        ResultSet rs = st.executeQuery("SELECT * FROM facture ORDER BY date_facture DESC");
        
        while (rs.next()) {
            Facture facture = new Facture();
            facture.setId(rs.getInt("id"));
            facture.setDateFacture(rs.getTimestamp("date_facture"));
            facture.setTotal(rs.getDouble("total"));
            
            // Charger les lignes
            facture.setLignes(getLignesByFactureId(facture.getId()));
            
            factures.add(facture);
        }
        
        return factures;
    }
    
    public Facture getFactureById(int id) throws Exception {
        Connection conn = ConnexionBD.getConnexion();
        
        PreparedStatement ps = conn.prepareStatement("SELECT * FROM facture WHERE id = ?");
        ps.setInt(1, id);
        ResultSet rs = ps.executeQuery();
        
        if (rs.next()) {
            Facture facture = new Facture();
            facture.setId(rs.getInt("id"));
            facture.setDateFacture(rs.getTimestamp("date_facture"));
            facture.setTotal(rs.getDouble("total"));
            facture.setLignes(getLignesByFactureId(id));
            
            return facture;
        }
        
        return null;
    }
    
    private List<LigneFacture> getLignesByFactureId(int factureId) throws Exception {
        List<LigneFacture> lignes = new ArrayList<>();
        Connection conn = ConnexionBD.getConnexion();
        
        PreparedStatement ps = conn.prepareStatement(
            "SELECT lf.*, p.nom, p.prix " +
            "FROM ligne_facture lf " +
            "JOIN produit p ON lf.id_produit = p.id " +
            "WHERE lf.id_facture = ?"
        );
        ps.setInt(1, factureId);
        ResultSet rs = ps.executeQuery();
        
        while (rs.next()) {
            Produit produit = new Produit(
                rs.getInt("id_produit"),
                rs.getString("nom"),
                rs.getDouble("prix")
            );
            
            LigneFacture ligne = new LigneFacture(
                rs.getInt("id"),
                produit,
                rs.getInt("quantite"),
                rs.getDouble("sous_total")
            );
            
            lignes.add(ligne);
        }
        
        return lignes;
    }
    
    public void deleteFacture(int id) throws Exception {
        Connection conn = ConnexionBD.getConnexion();
        
        // D'abord supprimer les lignes
        PreparedStatement ps1 = conn.prepareStatement("DELETE FROM ligne_facture WHERE id_facture = ?");
        ps1.setInt(1, id);
        ps1.executeUpdate();
        
        // Puis la facture
        PreparedStatement ps2 = conn.prepareStatement("DELETE FROM facture WHERE id = ?");
        ps2.setInt(1, id);
        ps2.executeUpdate();
    }
}