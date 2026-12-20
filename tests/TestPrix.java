public class TestPrix {
    public static void main(String[] args) {
        verifier("ELECTRONIQUE", 2, 240);
        verifier("ELECTRONIQUE", 3, 342);
        verifier("VETEMENT", 1, 120);
        verifier("VETEMENT", 2, 216);
        verifier("ALIMENTAIRE", 4, 422);
        verifier("ALIMENTAIRE", 5, 516.95);
        System.out.println("6 tests de seuil réussis");
    }

    private static void verifier(String categorie, int quantite, double attendu) {
        TotalCommande total = new CalculateurPrix().calculerPourCategorie(categorie, quantite, 100);
        if (total.totalHT() != quantite * 100 || Math.abs(total.totalTTC() - attendu) > 1e-8) {
            throw new AssertionError(categorie + " x" + quantite + " : " + total);
        }
    }
}
