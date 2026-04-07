package ui;

import modele.Produit;
import modele.LigneFacture;
import modele.Facture;
import dao.FactureDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Date;

public class PanelPanier extends JPanel {
    
    private DefaultTableModel modelPanier;
    private JTable tablePanier;
    private JLabel labelTotal;
    private ArrayList<LigneFacture> lignesPanier;
    private double total = 0.0;
    
    public PanelPanier() {
        lignesPanier = new ArrayList<>();
        setLayout(new BorderLayout());
        
        // Table du panier
        String[] colonnes = {"Produit", "Prix unitaire", "Quantité", "Sous-total"};
        modelPanier = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablePanier = new JTable(modelPanier);
        
        // Panel pour les boutons et le total
        JPanel panelBas = new JPanel(new BorderLayout());
        
        // Boutons
        JPanel panelBoutons = new JPanel();
        
        JButton btnRetirer = new JButton("Retirer du panier");
        btnRetirer.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int ligneSelectionnee = tablePanier.getSelectedRow();
                if (ligneSelectionnee >= 0) {
                    LigneFacture ligne = lignesPanier.get(ligneSelectionnee);
                    lignesPanier.remove(ligneSelectionnee);
                    modelPanier.removeRow(ligneSelectionnee);
                    total -= ligne.getSousTotal();
                    mettreAJourTotal();
                }
            }
        });
        
        JButton btnVider = new JButton("Vider le panier");
        btnVider.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                lignesPanier.clear();
                modelPanier.setRowCount(0);
                total = 0.0;
                mettreAJourTotal();
            }
        });
        
        JButton btnGenererFacture = new JButton("Générer facture");
        btnGenererFacture.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (lignesPanier.isEmpty()) {
                    JOptionPane.showMessageDialog(PanelPanier.this,
                        "Le panier est vide !");
                    return;
                }
                
                int confirmation = JOptionPane.showConfirmDialog(PanelPanier.this,
                    "Générer une facture pour " + total + " MAD ?",
                    "Confirmation",
                    JOptionPane.YES_NO_OPTION);
                
                if (confirmation == JOptionPane.YES_OPTION) {
                    try {
                        Facture facture = new Facture();
                        facture.setDateFacture(new Date());
                        facture.setTotal(total);
                        facture.setLignes(new ArrayList<>(lignesPanier));
                        
                        FactureDAO factureDAO = new FactureDAO();
                        int idFacture = factureDAO.ajouterFacture(facture);
                        
                        JOptionPane.showMessageDialog(PanelPanier.this,
                            "Facture #" + idFacture + " générée avec succès !");
                        
                        // Vider le panier après generation
                        lignesPanier.clear();
                        modelPanier.setRowCount(0);
                        total = 0.0;
                        mettreAJourTotal();
                        
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(PanelPanier.this,
                            "Erreur lors de la génération de la facture : " + ex.getMessage());
                    }
                }
            }
        });
        
        panelBoutons.add(btnRetirer);
        panelBoutons.add(btnVider);
        panelBoutons.add(btnGenererFacture);
        
        // Label total
        labelTotal = new JLabel("Total : 0.00 €");
        labelTotal.setFont(new Font("Arial", Font.BOLD, 14));
        labelTotal.setHorizontalAlignment(SwingConstants.RIGHT);
        
        panelBas.add(panelBoutons, BorderLayout.WEST);
        panelBas.add(labelTotal, BorderLayout.EAST);
        
        add(new JScrollPane(tablePanier), BorderLayout.CENTER);
        add(panelBas, BorderLayout.SOUTH);
    }
    
    // Methode pour ajouter un produit au panier
    public void ajouterProduit(Produit produit, int quantite) {
        // Verifier si le produit existe deja
        for (LigneFacture ligne : lignesPanier) {
            if (ligne.getProduit().getId() == produit.getId()) {
                // Mettre a jour la quantite
                ligne.setQuantite(ligne.getQuantite() + quantite);
                ligne.setSousTotal(ligne.getQuantite() * ligne.getProduit().getPrix());
                
                // Mettre à jour l'affichage
                rafraichirTable();
                total = 0;
                for (LigneFacture l : lignesPanier) {
                    total += l.getSousTotal();
                }
                mettreAJourTotal();
                return;
            }
        }
        
        // Sinon, creer une nouvelle ligne
        double sousTotal = produit.getPrix() * quantite;
        LigneFacture ligne = new LigneFacture(0, produit, quantite, sousTotal);
        lignesPanier.add(ligne);
        
        // Ajouter a la table
        modelPanier.addRow(new Object[]{
            produit.getNom(),
            String.format("%.2f MAD", produit.getPrix()),
            quantite,
            String.format("%.2f MAD", sousTotal)
        });
        
        // Mettre a jour le total
        total += sousTotal;
        mettreAJourTotal();
    }
    
    private void rafraichirTable() {
        modelPanier.setRowCount(0);
        for (LigneFacture ligne : lignesPanier) {
            modelPanier.addRow(new Object[]{
                ligne.getProduit().getNom(),
                String.format("%.2f MAD", ligne.getProduit().getPrix()),
                ligne.getQuantite(),
                String.format("%.2f MAD", ligne.getSousTotal())
            });
        }
    }
    
    private void mettreAJourTotal() {
        labelTotal.setText(String.format("Total : %.2f MAD", total));
    }
    
    // Getters pour acceder aux donnees
    public ArrayList<LigneFacture> getLignesPanier() {
        return lignesPanier;
    }
    
    public double getTotal() {
        return total;
    }
}