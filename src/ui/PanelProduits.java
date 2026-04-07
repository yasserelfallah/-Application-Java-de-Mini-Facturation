package ui;

import dao.ProduitDAO;
import modele.Produit;
import javax.swing.*;
import java.awt.*;

import java.util.List;

public class PanelProduits extends JPanel {
    
    private JTable tableProduits;
    private ProduitDAO produitDAO = new ProduitDAO();
    private PanelPanier panelPanier;
    private JPanel panelBoutonsAdmin;
    private JPanel panelPrincipal;

    public PanelProduits(PanelPanier panelPanier) {
        this.panelPanier = panelPanier;
        setLayout(new BorderLayout());
        
        // Panel principal
        panelPrincipal = new JPanel(new BorderLayout());
        
        // Panel pour les boutons d'administration
        panelBoutonsAdmin = new JPanel(new FlowLayout(FlowLayout.LEFT));
        initialiserBoutonsAdmin();
        
        panelPrincipal.add(panelBoutonsAdmin, BorderLayout.NORTH);
        
        try {
            chargerProduits();
        } catch (Exception e) {
            e.printStackTrace();
            panelPrincipal.add(new JLabel("Erreur de chargement des produits"), BorderLayout.CENTER);
        }
        
        add(panelPrincipal, BorderLayout.CENTER);
    }
    
    private void chargerProduits() throws Exception {
        List<Produit> produits = produitDAO.afficherTous();

        String[] colonnes = {"ID", "Nom", "Prix"};
        Object[][] donnees = new Object[produits.size()][3];

        for (int i = 0; i < produits.size(); i++) {
            Produit p = produits.get(i);
            donnees[i][0] = p.getId();
            donnees[i][1] = p.getNom();
            donnees[i][2] = p.getPrix();
        }

        tableProduits = new JTable(donnees, colonnes);
        JScrollPane scrollPane = new JScrollPane(tableProduits);
        
        // Ajouter le scrollPane au centre du panelPrincipal
        panelPrincipal.add(scrollPane, BorderLayout.CENTER);

        // ---- Bouton Ajouter au panier ----
        JButton btnAjouterPanier = new JButton("Ajouter au panier");
        btnAjouterPanier.addActionListener(e -> ajouterAuPanier());
        
        JPanel panelBouton = new JPanel();
        panelBouton.add(btnAjouterPanier);

        panelPrincipal.add(panelBouton, BorderLayout.SOUTH);
    }
    
    private void initialiserBoutonsAdmin() {
        // Bouton Ajouter produit
        JButton btnAjouter = new JButton("➕ Ajouter");
        btnAjouter.addActionListener(e -> ouvrirFormulaireAjout());
        panelBoutonsAdmin.add(btnAjouter);
        
        // Bouton Modifier produit
        JButton btnModifier = new JButton("✏️ Modifier");
        btnModifier.addActionListener(e -> ouvrirFormulaireModification());
        panelBoutonsAdmin.add(btnModifier);
        
        // Bouton Supprimer produit
        JButton btnSupprimer = new JButton("🗑️ Supprimer");
        btnSupprimer.addActionListener(e -> supprimerProduit());
        panelBoutonsAdmin.add(btnSupprimer);
        
        // Bouton Rafraîchir
        JButton btnRafraichir = new JButton("🔄 Rafraichir");
        btnRafraichir.addActionListener(e -> rafraichirTableau());
        panelBoutonsAdmin.add(btnRafraichir);
    }
    
    private void ouvrirFormulaireAjout() {
        // Création de la boite de dialogue pour l'ajout
        JDialog dialog = new JDialog((Frame)SwingUtilities.getWindowAncestor(this), "Ajouter un produit", true);
        dialog.setLayout(new GridLayout(4, 2, 10, 10));
        dialog.setSize(300, 200);
        
        JLabel lblNom = new JLabel("Nom:");
        JTextField txtNom = new JTextField();
        
        JLabel lblPrix = new JLabel("Prix:");
        JTextField txtPrix = new JTextField();
        
        JButton btnValider = new JButton("Valider");
        JButton btnAnnuler = new JButton("Annuler");
        
        btnValider.addActionListener(e -> {
            try {
                String nom = txtNom.getText().trim();
                double prix = Double.parseDouble(txtPrix.getText().trim());
                
                if (nom.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Le nom ne peut pas être vide!");
                    return;
                }
                
                if (prix <= 0) {
                    JOptionPane.showMessageDialog(dialog, "Le prix doit être positif!");
                    return;
                }
                
                Produit nouveauProduit = new Produit(0, nom, prix);
                produitDAO.ajouter(nouveauProduit);
                
                JOptionPane.showMessageDialog(dialog, "Produit ajouté avec succès!");
                dialog.dispose();
                rafraichirTableau();
                
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Prix invalide!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Erreur: " + ex.getMessage());
            }
        });
        
        btnAnnuler.addActionListener(e -> dialog.dispose());
        
        dialog.add(lblNom);
        dialog.add(txtNom);
        dialog.add(lblPrix);
        dialog.add(txtPrix);
        dialog.add(btnValider);
        dialog.add(btnAnnuler);
        
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    private void ouvrirFormulaireModification() {
        int ligne = tableProduits.getSelectedRow();
        if (ligne < 0) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un produit à modifier!");
            return;
        }
        
        int id = (int) tableProduits.getValueAt(ligne, 0);
        
        try {
            Produit produit = produitDAO.getById(id);
            if (produit == null) {
                JOptionPane.showMessageDialog(this, "Produit non trouvé!");
                return;
            }
            
            // Création de la boîte de dialogue pour la modification
            JDialog dialog = new JDialog((Frame)SwingUtilities.getWindowAncestor(this), "Modifier le produit", true);
            dialog.setLayout(new GridLayout(4, 2, 10, 10));
            dialog.setSize(300, 200);
            
            JLabel lblNom = new JLabel("Nom:");
            JTextField txtNom = new JTextField(produit.getNom());
            
            JLabel lblPrix = new JLabel("Prix:");
            JTextField txtPrix = new JTextField(String.valueOf(produit.getPrix()));
            
            JButton btnValider = new JButton("Valider");
            JButton btnAnnuler = new JButton("Annuler");
            
            btnValider.addActionListener(e -> {
                try {
                    String nom = txtNom.getText().trim();
                    double prix = Double.parseDouble(txtPrix.getText().trim());
                    
                    if (nom.isEmpty()) {
                        JOptionPane.showMessageDialog(dialog, "Le nom ne peut pas être vide!");
                        return;
                    }
                    
                    if (prix <= 0) {
                        JOptionPane.showMessageDialog(dialog, "Le prix doit être positif!");
                        return;
                    }
                    
                    produit.setNom(nom);
                    produit.setPrix(prix);
                    produitDAO.modifier(produit);
                    
                    JOptionPane.showMessageDialog(dialog, "Produit modifié avec succès!");
                    dialog.dispose();
                    rafraichirTableau();
                    
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(dialog, "Prix invalide!");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, "Erreur: " + ex.getMessage());
                }
            });
            
            btnAnnuler.addActionListener(e -> dialog.dispose());
            
            dialog.add(lblNom);
            dialog.add(txtNom);
            dialog.add(lblPrix);
            dialog.add(txtPrix);
            dialog.add(btnValider);
            dialog.add(btnAnnuler);
            
            dialog.setLocationRelativeTo(this);
            dialog.setVisible(true);
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage());
        }
    }
    
    private void supprimerProduit() {
        int ligne = tableProduits.getSelectedRow();
        if (ligne < 0) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un produit à supprimer!");
            return;
        }
        
        int id = (int) tableProduits.getValueAt(ligne, 0);
        String nom = (String) tableProduits.getValueAt(ligne, 1);
        
        int confirmation = JOptionPane.showConfirmDialog(this, 
            "Voulez-vous vraiment supprimer le produit: " + nom + "?",
            "Confirmation de suppression",
            JOptionPane.YES_NO_OPTION);
        
        if (confirmation == JOptionPane.YES_OPTION) {
            try {
                produitDAO.supprimer(id);
                JOptionPane.showMessageDialog(this, "Produit supprimé avec succès!");
                rafraichirTableau();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage());
            }
        }
    }
    
    private void rafraichirTableau() {
        try {
            // Supprimer tous les composants sauf le panelBoutonsAdmin
            panelPrincipal.removeAll();
            
            // Réajouter le panelBoutonsAdmin
            panelPrincipal.add(panelBoutonsAdmin, BorderLayout.NORTH);
            
            // Recharger les produits
            List<Produit> produits = produitDAO.afficherTous();
            String[] colonnes = {"ID", "Nom", "Prix"};
            Object[][] donnees = new Object[produits.size()][3];
            
            for (int i = 0; i < produits.size(); i++) {
                Produit p = produits.get(i);
                donnees[i][0] = p.getId();
                donnees[i][1] = p.getNom();
                donnees[i][2] = p.getPrix();
            }
            
            tableProduits = new JTable(donnees, colonnes);
            JScrollPane scrollPane = new JScrollPane(tableProduits);
            
            // Ajouter le nouveau tableau au centre
            panelPrincipal.add(scrollPane, BorderLayout.CENTER);
            
            // ---- Re-ajouter le bouton Ajouter au panier ----
            JButton btnAjouterPanier = new JButton("Ajouter au panier");
            btnAjouterPanier.addActionListener(e -> ajouterAuPanier());
            
            JPanel panelBouton = new JPanel();
            panelBouton.add(btnAjouterPanier);
            
            panelPrincipal.add(panelBouton, BorderLayout.SOUTH);
            
            // Rafraîchir l'affichage
            panelPrincipal.revalidate();
            panelPrincipal.repaint();
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur lors du rafraîchissement: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    /** Ajouter le produit sélectionné au panier */
    private void ajouterAuPanier() {
        int ligne = tableProduits.getSelectedRow();
        if (ligne < 0) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un produit !");
            return;
        }

        int id = (int) tableProduits.getValueAt(ligne, 0);
        String nom = (String) tableProduits.getValueAt(ligne, 1);
        double prix = (double) tableProduits.getValueAt(ligne, 2);

        Produit produit = new Produit(id, nom, prix);

        String qStr = JOptionPane.showInputDialog(this, "Quantité :", "1");
        try {
            int q = Integer.parseInt(qStr);

            if (q <= 0) {
                JOptionPane.showMessageDialog(this, "La quantité doit être positive !");
                return;
            }

            panelPanier.ajouterProduit(produit, q);

            JOptionPane.showMessageDialog(this,
                q + " x " + nom + " ajouté(s) au panier !");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Quantité invalide !");
        }
    }
}