package dao;

import modele.Produit;
import java.sql.*;
import java.util.*;

public class ProduitDAO {

    public List<Produit> afficherTous() throws Exception {
        List<Produit> produits = new ArrayList<>();
        Connection conn = ConnexionBD.getConnexion();
        Statement st = conn.createStatement();
        ResultSet rs = st.executeQuery("SELECT * FROM produit");

        while(rs.next()) {
            produits.add(new Produit(
                rs.getInt("id"),
                rs.getString("nom"),
                rs.getDouble("prix")
            ));
        }
        return produits;
    }

    // Ajouter un nouveau produit
    public void ajouter(Produit produit) throws Exception {
        Connection conn = ConnexionBD.getConnexion();
        String sql = "INSERT INTO produit (nom, prix) VALUES (?, ?)";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, produit.getNom());
        ps.setDouble(2, produit.getPrix());
        ps.executeUpdate();
    }

    // Modifier un produit existant
    public void modifier(Produit produit) throws Exception {
        Connection conn = ConnexionBD.getConnexion();
        String sql = "UPDATE produit SET nom = ?, prix = ? WHERE id = ?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, produit.getNom());
        ps.setDouble(2, produit.getPrix());
        ps.setInt(3, produit.getId());
        ps.executeUpdate();
    }

    // Supprimer un produit
    public void supprimer(int id) throws Exception {
        Connection conn = ConnexionBD.getConnexion();
        String sql = "DELETE FROM produit WHERE id = ?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, id);
        ps.executeUpdate();
    }

    // Récupérer un produit par son ID
    public Produit getById(int id) throws Exception {
        Connection conn = ConnexionBD.getConnexion();
        String sql = "SELECT * FROM produit WHERE id = ?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, id);
        ResultSet rs = ps.executeQuery();
        
        if (rs.next()) {
            return new Produit(
                rs.getInt("id"),
                rs.getString("nom"),
                rs.getDouble("prix")
            );
        }
        return null;
    }
}