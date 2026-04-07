package ui;

import dao.FactureDAO;

import modele.Facture;
import modele.LigneFacture;
import modele.Produit;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.List;

public class PanelFactures extends JPanel {
    
    private JTable tableFactures;
    private DefaultTableModel modelFactures;
    private FactureDAO factureDAO = new FactureDAO();
    
    public PanelFactures() {
        setLayout(new BorderLayout());
        
        // Panel superieur avec boutons
        JPanel panelHaut = new JPanel();
        
        JButton btnRafraichir = new JButton("Rafraichir");
        btnRafraichir.addActionListener(e -> rafraichirFactures());
        
        JButton btnVoirDetails = new JButton("Voir details");
        btnVoirDetails.addActionListener(e -> afficherDetailsFacture());

        
        JButton btnSupprimer = new JButton("Supprimer");
        btnSupprimer.addActionListener(e -> supprimerFacture());
        
        panelHaut.add(btnRafraichir);
        panelHaut.add(btnVoirDetails);
        panelHaut.add(btnSupprimer);
        
        // Table des factures
        String[] colonnes = {"ID", "Date", "Total (MAD)", "Nb Articles"};
        modelFactures = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableFactures = new JTable(modelFactures);
        
        add(panelHaut, BorderLayout.NORTH);
        add(new JScrollPane(tableFactures), BorderLayout.CENTER);
        
        // Charger les factures au démarrage
        rafraichirFactures();
    }
    
    private void rafraichirFactures() {
        try {
            // Vider la table
            modelFactures.setRowCount(0);
            
            // Recuperer les factures depuis la base de donnees
            List<Facture> factures = chargerFacturesDepuisBD();
            
            // Ajouter chaque facture a la table
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
            
            for (Facture facture : factures) {
                int nbArticles = calculerNombreArticles(facture);
                
                modelFactures.addRow(new Object[]{
                    facture.getId(),
                    sdf.format(facture.getDateFacture()),
                    String.format("%.2f", facture.getTotal()),
                    nbArticles
                });
            }
            
        } catch (Exception e){
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Erreur lors du chargement des factures : " + e.getMessage(),
                "Erreur",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private int calculerNombreArticles(Facture facture) {
        int nbArticles = 0;
        if (facture.getLignes() != null) {
            for (LigneFacture ligne : facture.getLignes()) {
                nbArticles += ligne.getQuantite();
            }
        }
        return nbArticles;
    }
    
    private List<Facture> chargerFacturesDepuisBD() throws Exception {
        List<Facture> factures = new java.util.ArrayList<>();
        
        Connection conn = dao.ConnexionBD.getConnexion();
        Statement st = conn.createStatement();
        ResultSet rs = st.executeQuery("SELECT * FROM facture ORDER BY date_facture DESC");
        
        while (rs.next()) {
            Facture facture = new Facture();
            facture.setId(rs.getInt("id"));
            facture.setDateFacture(rs.getTimestamp("date_facture"));
            facture.setTotal(rs.getDouble("total"));
            
            // Charger les lignes de la facture
            List<LigneFacture> lignes = chargerLignesFacture(facture.getId());
            facture.setLignes(lignes);
            
            factures.add(facture);
        }
        
        return factures;
    }
    
    private List<LigneFacture> chargerLignesFacture(int idFacture) throws Exception {
        List<LigneFacture> lignes = new java.util.ArrayList<>();
        
        Connection conn = dao.ConnexionBD.getConnexion();
        PreparedStatement ps = conn.prepareStatement(
            "SELECT lf.*, p.nom, p.prix " +
            "FROM ligne_facture lf " +
            "JOIN produit p ON lf.id_produit = p.id " +
            "WHERE lf.id_facture = ?"
        );
        ps.setInt(1, idFacture);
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
    
    private void afficherDetailsFacture() {
        int ligneSelectionnee = tableFactures.getSelectedRow();
        if (ligneSelectionnee < 0) {
            JOptionPane.showMessageDialog(this,
                "Veuillez selectionner une facture !",
                "Information",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        try {
            int idFacture = (int) tableFactures.getValueAt(ligneSelectionnee, 0);
            
            // Recuperer la facture complete
            Facture facture = chargerFactureParId(idFacture);
            
            // Afficher les details dans une nouvelle fenetre
            afficherFenetreDetails(facture);
            
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Erreur : " + e.getMessage(),
                "Erreur",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private Facture chargerFactureParId(int idFacture) throws Exception {
        Connection conn = dao.ConnexionBD.getConnexion();
        PreparedStatement ps = conn.prepareStatement("SELECT * FROM facture WHERE id = ?");
        ps.setInt(1, idFacture);
        ResultSet rs = ps.executeQuery();
        
        if (rs.next()) {
            Facture facture = new Facture();
            facture.setId(rs.getInt("id"));
            facture.setDateFacture(rs.getTimestamp("date_facture"));
            facture.setTotal(rs.getDouble("total"));
            facture.setLignes(chargerLignesFacture(idFacture));
            return facture;
        }
        
        throw new Exception("Facture non trouvee");
    }
    
    private void afficherFenetreDetails(Facture facture) {
        JDialog dialog = new JDialog();
        dialog.setTitle("Details de la facture #" + facture.getId());
        dialog.setSize(600, 400);
        dialog.setModal(true);
        
        JPanel panel = new JPanel(new BorderLayout());
        
        // En-tete
        JPanel panelEntete = new JPanel(new GridLayout(3, 2));
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        
        panelEntete.add(new JLabel("Numero de facture :"));
        panelEntete.add(new JLabel("#" + facture.getId()));
        panelEntete.add(new JLabel("Date :"));
        panelEntete.add(new JLabel(sdf.format(facture.getDateFacture())));
        panelEntete.add(new JLabel("Total :"));
        panelEntete.add(new JLabel(String.format("%.2f MAD", facture.getTotal())));
        
        // Table des lignes
        String[] colonnes = {"Produit", "Prix unitaire", "Quantite", "Sous-total"};
        DefaultTableModel model = new DefaultTableModel(colonnes, 0);
        
        for (LigneFacture ligne : facture.getLignes()) {
            model.addRow(new Object[]{
                ligne.getProduit().getNom(),
                String.format("%.2f MAD", ligne.getProduit().getPrix()),
                ligne.getQuantite(),
                String.format("%.2f MAD", ligne.getSousTotal())
            });
        }
        
        JTable tableDetails = new JTable(model);
        
        // Panel bas
        JPanel panelBas = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JLabel labelTotal = new JLabel("Total : " + String.format("%.2f MAD", facture.getTotal()));
        labelTotal.setFont(new Font("Arial", Font.BOLD, 14));
        panelBas.add(labelTotal);
        
        panel.add(panelEntete, BorderLayout.NORTH);
        panel.add(new JScrollPane(tableDetails), BorderLayout.CENTER);
        panel.add(panelBas, BorderLayout.SOUTH);
        
        dialog.add(panel);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
   
    
   
    
    
    
    private void supprimerFacture() {
        int ligneSelectionnee = tableFactures.getSelectedRow();
        if (ligneSelectionnee < 0) {
            JOptionPane.showMessageDialog(this,
                "Veuillez selectionner une facture !",
                "Information",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        int idFacture = (int) tableFactures.getValueAt(ligneSelectionnee, 0);
        
        int confirmation = JOptionPane.showConfirmDialog(this,
            "etes-vous sur de vouloir supprimer la facture #" + idFacture + " ?\n" +
            "Cette action est irreversible !",
            "Confirmation de suppression",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirmation == JOptionPane.YES_OPTION) {
            try {
                Connection conn = dao.ConnexionBD.getConnexion();
                
                // Supprimer d'abord les lignes
                PreparedStatement ps1 = conn.prepareStatement("DELETE FROM ligne_facture WHERE id_facture = ?");
                ps1.setInt(1, idFacture);
                ps1.executeUpdate();
                
                // Puis la facture
                PreparedStatement ps2 = conn.prepareStatement("DELETE FROM facture WHERE id = ?");
                ps2.setInt(1, idFacture);
                ps2.executeUpdate();
                
                JOptionPane.showMessageDialog(this,
                    "Facture #" + idFacture + " supprimee avec succès !",
                    "Succès",
                    JOptionPane.INFORMATION_MESSAGE);
                
                // Rafraichir la liste
                rafraichirFactures();
                
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this,
                    "Erreur lors de la suppression : " + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}