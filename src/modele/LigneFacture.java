package modele;

public class LigneFacture {
    private int id;
    private Produit produit;
    private int quantite;
    private double sousTotal;

    public LigneFacture() {}

    public LigneFacture(int id, Produit produit, int quantite, double sousTotal) {
        this.id = id;
        this.produit = produit;
        this.quantite = quantite;
        this.sousTotal = sousTotal;
    }

    // ----- Getters & Setters -----

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Produit getProduit() {
        return produit;
    }

    public void setProduit(Produit produit) {
        this.produit = produit;
    }

    public int getQuantite() {
        return quantite;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
    }

    public double getSousTotal() {
        return sousTotal;
    }

    public void setSousTotal(double sousTotal) {
        this.sousTotal = sousTotal;
    }
}
