public class CalculateurPrix {
    public TotalCommande calculerPourCategorie(String categorie, int quantite, double prixUnitaire) {
        return switch (categorie) {
            case "ELECTRONIQUE" -> calculer(quantite, prixUnitaire, 3, 0.05, 0.20);
            case "VETEMENT" -> calculer(quantite, prixUnitaire, 2, 0.10, 0.20);
            case "ALIMENTAIRE" -> calculer(quantite, prixUnitaire, 5, 0.02, 0.055);
            default -> throw new IllegalArgumentException("Catégorie inconnue : " + categorie);
        };
    }

    public TotalCommande calculer(int quantite, double prixUnitaire, int seuilRemise,
                                   double tauxRemise, double tauxTVA) {
        double ht = quantite * prixUnitaire;
        double remise = quantite >= seuilRemise ? ht * tauxRemise : 0;
        double net = ht - remise;
        return new TotalCommande(ht, net + net * tauxTVA);
    }
}
