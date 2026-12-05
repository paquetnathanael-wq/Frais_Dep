# Frais de déplacement

Appli mobile (PWA) de suivi des avances de frais : payé, déclaré, remboursé, avec montant avancé et déclaré distincts et service qui doit (DLG, DEC, EAFC, autre académie). Données dans une base Supabase, protégées par connexion (chaque compte ne voit que ses dossiers).

## Mise en place
1. **Supabase** : créer un projet gratuit sur supabase.com, ouvrir *SQL Editor*, coller `supabase/schema.sql` et exécuter.
2. **Authentication** : *Authentication > Providers > Email* activé. Pour une appli perso, tu peux désactiver *Confirm email*, puis désactiver les inscriptions (*Settings > Sign In / Providers > Allow new users to sign up*) une fois ton compte créé.
3. **Secrets GitHub** : *Settings > Secrets and variables > Actions > New repository secret* :
   - `SUPABASE_URL` : *Project Settings > API > Project URL*
   - `SUPABASE_ANON_KEY` : *Project Settings > API > anon public key*
4. **GitHub Pages** : *Settings > Pages > Source : GitHub Actions*. Le workflow publie à chaque push sur `main`.
5. Ouvrir l'adresse de Pages sur le téléphone, créer le compte, puis « Ajouter à l'écran d'accueil ».

Sans `config.js` (test local), l'appli fonctionne en mode local (données dans le navigateur).
