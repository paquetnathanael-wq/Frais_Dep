# Frais de déplacement

Application Android (APK) et web installable (PWA) pour suivre les avances de frais de déplacement : payé, déclaré, remboursé, avec montant avancé et montant déclaré distincts, et service qui doit (DLG, DEC, EAFC, autre académie).

Même fonctionnement que *Suivi km LLD* : la base est une base SQLite privée sur le téléphone (dans l'APK), avec sauvegarde automatique hebdomadaire dans un dossier au choix, export/import JSON et export CSV. Hors APK (navigateur), les données sont dans le navigateur.

## Compiler l'APK (GitHub Actions)
Le workflow `Compiler l'APK Android` signe l'APK avec une clé stockée dans les secrets du dépôt. Secrets à créer (*Settings > Secrets and variables > Actions > New repository secret*) :

- `KEYSTORE_B64` : le fichier de clé `.p12` encodé en base64
- `KEYSTORE_PASSWORD` : le mot de passe de la clé (sans espace)

Créer une clé (alias `kmlld`, comme pour Suivi km LLD, qui peut même être réutilisée) :

```
keytool -genkeypair -v -storetype PKCS12 -keystore release.p12 -alias kmlld -keyalg RSA -keysize 2048 -validity 10000
base64 -w0 release.p12        # Linux / Git Bash ; sous macOS : base64 -i release.p12
```

Puis lancer le workflow (*Actions > Compiler l'APK Android > Run workflow*) : l'APK est publié dans *Releases*.
Garde `release.p12` et son mot de passe en lieu sûr : sans eux, les mises à jour de l'APK ne s'installeront plus par-dessus.
