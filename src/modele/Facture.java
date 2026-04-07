package modele;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Facture {
    private int id;
    private Date dateFacture;
    private double total;
    private List<LigneFacture> lignes;

    public Facture() {}

    public Facture(int id, Date dateFacture, double total) {
        this.id = id;
        this.dateFacture = dateFacture;
        this.total = total;
    }

    // ----- Getters & Setters -----

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Date getDateFacture() {
        return dateFacture;
    }

    public void setDateFacture(Date dateFacture) {
        this.dateFacture = dateFacture;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public List<LigneFacture> getLignes() {
        return lignes;
    }

    public void setLignes(List<LigneFacture> lignes) {
        this.lignes = lignes;
    }
    
    public void addLigneFacture(LigneFacture ligne) {
        if (this.lignes == null) {
            this.lignes = new ArrayList<>();
        }
        this.lignes.add(ligne);
        this.total += ligne.getSousTotal();
    }
    
    public int getNombreArticles() {
        if (lignes == null) return 0;
        int totalArticles = 0;
        for (LigneFacture ligne : lignes) {
            totalArticles += ligne.getQuantite();
        }
        return totalArticles;
    }
    
    @Override
    public String toString() {
        return "Facture #" + id + " - " + dateFacture + " - Total: " + total + " €";
    }
}