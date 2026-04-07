package ui;

import javax.swing.*;
import java.awt.*;

public class FenetrePrincipale extends JFrame {

    public FenetrePrincipale() {
        setTitle("Mini Facturation");
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JTabbedPane onglets = new JTabbedPane();
        
        // Creer d'abord le panier
        PanelPanier panelPanier = new PanelPanier();
        
        // Puis creer le panel produits avec reference au panier
        PanelProduits panelProduits = new PanelProduits(panelPanier);

        onglets.add("Produits", panelProduits);
        onglets.add("Panier", panelPanier);
        onglets.add("Factures", new PanelFactures());

        add(onglets, BorderLayout.CENTER);
    }
}