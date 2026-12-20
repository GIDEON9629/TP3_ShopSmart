public class FactureService {
    public void afficher(String client, String produit, String categorie, int quantite,
                         double totalHT, double totalTTC) {
        System.out.println("--- FACTURE ---");
        System.out.println("Client : " + client);
        System.out.println("Produit : " + produit + " (" + categorie + ") x" + quantite);
        System.out.println("Total HT : " + totalHT + " €");
        System.out.println("Total TTC : " + totalTTC + " €");
    }
}
