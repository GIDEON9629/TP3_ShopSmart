# TP3 ShopSmart — Mefteh Mokhtar

Le programme traite trois commandes et conserve leurs montants dans MySQL 8.
Les paiements et les e-mails sont simulés par des messages dans la console.

## Exécution sous PowerShell

Prérequis : JDK 17 ou supérieur, Docker Compose et [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/).
Décompresser le pilote à la racine dans un dossier mysql-connector-j-<version>.
Depuis la racine, choisir un mot de passe local au premier démarrage et le conserver pour les exécutions suivantes.

~~~powershell
$env:SHOPSMART_PASSWORD = Read-Host "Mot de passe local MySQL" -MaskInput
docker compose -f db/docker-compose.yml up -d
$jar = (Get-Item mysql-connector-j-*/*.jar).FullName
javac --release 17 -encoding UTF-8 -d build src/*.java tests/*.java
java -cp build TestPrix
~~~

Une fois MySQL prêt, lancer les trois commandes puis vérifier les lignes avec le même mot de passe.

~~~powershell
java -cp "build;$jar" GestionnaireCommandeShopSmart
docker compose -f db/docker-compose.yml exec mysql mysql -ushopsmart -p shopsmart_tp -e "SELECT * FROM commandes;"
~~~

Chaque lancement ajoute trois lignes. Pour une base existante, appliquer db/schema.sql avec un compte autorisé et définir SHOPSMART_URL, SHOPSMART_USER et SHOPSMART_PASSWORD. Les variables Docker ne recréent pas les utilisateurs d’un volume déjà initialisé.

## Diagnostic et réponses

1. La méthode initiale gérait six tâches : calcul du prix, paiement, enregistrement, facture, notification et journalisation.
2. Chaque catégorie multipliait quantité et prix, déduisait la remise à partir du seuil puis appliquait la TVA au montant réduit. Seuls trois paramètres variaient.

| Catégorie | Seuil inclus | Remise | TVA |
|---|---:|---:|---:|
| Électronique | 3 | 5 % | 20 % |
| Vêtement | 2 | 10 % | 20 % |
| Alimentaire | 5 | 2 % | 5,5 % |

3. Dans le code initial, il fallait ajouter une branche avant le dernier else du bloc de paiement. Une erreur de condition pouvait modifier le traitement des autres modes.
4. Pour passer à 7 %, remplacer 0.05 par 0.07 dans la branche ELECTRONIQUE, désormais dans CalculateurPrix, puis actualiser le test du seuil.

## Paiement et synthèse

5. ModePaiement définit payer(double montant).
6. PaiementCB valide la carte, PaiementPayPal simule la redirection et PaiementVirement annonce la confirmation en attente.
7. Le gestionnaire sélectionne le mode dans une Map et conserve l’exception pour un code inconnu.
8. CalculateurPrix suit le principe de responsabilité unique. Seules les règles tarifaires justifient sa modification.
9. Pour Apple Pay, créer PaiementApplePay et enregistrer son code dans la Map du gestionnaire. La méthode traiterCommande et les trois modes actuels restent inchangés. Cela illustre le principe ouvert/fermé.
10. Une formule paramétrée suffit pour les catégories. Les paiements ont chacun une procédure distincte, ce qui justifie une interface commune.
11. CommandeRepository centralise la connexion et la requête. Un changement de moteur se limite ainsi à la persistance. Pour tester le gestionnaire sans base, on pourrait injecter le dépôt par constructeur et fournir un double de test.

## Vérification avant et après

Les deux versions ont été lancées sur MySQL 8 dans une base de test vide à chaque passage. Seul le port de connexion du programme initial a été adapté. Les 30 lignes de console correspondent et les trois enregistrements sont identiques hors horodatage généré par MySQL.

| Version | Console et résultat SQL | Transcription |
|---|---|---|
| Initiale | [Rendu](verification/original.png) | [Texte brut](verification/original.txt) |
| Finale | [Rendu](verification/final.png) | [Texte brut](verification/final.txt) |
