# Tests de l'API avec curl

Prérequis :
- MariaDB démarré : `sudo systemctl start mariadb`
- Application lancée (`Workshop1Application`), le log affiche `Tomcat started on port 8090`
- `jq` installé (formate le JSON) : `sudo apt install jq`
- Base de l'API : `http://localhost:8090/api`

## 0. Préparer le terminal et la base

### Fonction `api` : affiche tout, formaté
Copiez ce bloc une fois dans votre terminal (à refaire dans chaque nouveau terminal) :
```bash
api() {
  echo "==> curl $*"                                  # la requête envoyée
  curl -s -D - -o /tmp/api-body.json "$@"             # code HTTP + en-têtes
  jq . /tmp/api-body.json 2>/dev/null || cat /tmp/api-body.json   # corps JSON indenté
  echo
}
```
`api` accepte les mêmes options que `curl`. Exemple de sortie :
```
==> curl -X POST http://localhost:8090/api/agences/FindByNom?nom=Agence%20Double
HTTP/1.1 300
Content-Type: application/json
Date: Fri, 04 Dec 2026 15:24:39 GMT

{
  "status": 300,
  "error": "MULTIPLE_CHOICES",
  "message": "Agence trouve plusieurs fois avec nom'Agence Double'",
  "path": "/api/agences/FindByNom"
}
```

### Remplir la base (recommandé)
Charge toutes les données de test d'un coup. Relançable : supprime puis recrée uniquement les lignes de test.
```bash
mariadb -u root -proot autoloc_db < seed.sql
```

> Les blocs « Préparation » ci-dessous font la même chose via l'API, mais créent des doublons
> si on les relance (et les véhicules échouent : immatriculation unique). Préférez `seed.sql`.

---

## 1. Recherche d'une agence par nom — `POST /agences/FindByNom?nom=...`

### Préparation (optionnel si seed.sql chargé)
```bash
api -X POST http://localhost:8090/api/agences -H "Content-Type: application/json" \
  -d '{"nom":"Agence Unique","ville":"Tunis","adresse":"Av. Habib Bourguiba","telephone":"71234567"}'

api -X POST http://localhost:8090/api/agences -H "Content-Type: application/json" \
  -d '{"nom":"Agence Double","ville":"Sousse","adresse":"Rue de la Plage","telephone":"73123456"}'

api -X POST http://localhost:8090/api/agences -H "Content-Type: application/json" \
  -d '{"nom":"Agence Double","ville":"Sfax","adresse":"Route de Tunis","telephone":"74123456"}'
```

### Succès — attendu `200`
```bash
api -X POST "http://localhost:8090/api/agences/FindByNom?nom=Agence%20Unique"
```

### Ressource introuvable — attendu `404`
```bash
api -X POST "http://localhost:8090/api/agences/FindByNom?nom=Agence%20Fantome"
```
Message : `Agence introuvable avec  nom"Agence Fantome"`

### Plusieurs résultats (MultiChoicesException) — attendu `300`
```bash
api -X POST "http://localhost:8090/api/agences/FindByNom?nom=Agence%20Double"
```
Message : `Agence trouve plusieurs fois avec nom'Agence Double'`

### Autres cas
```bash
# casse différente (MariaDB ignore la casse) — attendu 200
api -X POST "http://localhost:8090/api/agences/FindByNom?nom=agence%20unique"

# nom vide — attendu 404
api -X POST "http://localhost:8090/api/agences/FindByNom?nom="

# paramètre nom absent — actuellement 500 (le handler général capte l'erreur)
api -X POST "http://localhost:8090/api/agences/FindByNom"

# mauvaise méthode (GET au lieu de POST) — actuellement 500
api "http://localhost:8090/api/agences/FindByNom?nom=Agence%20Unique"
```

---

## 2. Agences par partie d'adresse — `GET /agences/adresse?adresse=...` (question 6)

### Préparation (optionnel si seed.sql chargé)
```bash
api -X POST http://localhost:8090/api/agences -H "Content-Type: application/json" \
  -d '{"nom":"Agence Lac","ville":"Tunis","adresse":"Rue du Lac 12","telephone":"71000001"}'

api -X POST http://localhost:8090/api/agences -H "Content-Type: application/json" \
  -d '{"nom":"Agence Port","ville":"Sfax","adresse":"Avenue du Port 5","telephone":"74000002"}'
```

### Tests
```bash
# partie d'adresse — attendu 200 avec "Agence Lac" seulement
api "http://localhost:8090/api/agences/adresse?adresse=Lac"

# partie commune à plusieurs adresses — attendu 200 avec "Agence Lac" et "Agence Port"
api "http://localhost:8090/api/agences/adresse?adresse=du"

# casse différente — attendu 200 avec "Agence Port"
api "http://localhost:8090/api/agences/adresse?adresse=port"

# aucune correspondance — attendu 200 avec []
api "http://localhost:8090/api/agences/adresse?adresse=Inexistante"
```

---

## 3. Véhicules par tarif minimum, du plus cher au moins cher — `GET /vehicules/tarif?min=...` (question 7)

### Préparation (optionnel si seed.sql chargé)
```bash
api -X POST http://localhost:8090/api/vehicules -H "Content-Type: application/json" \
  -d '{"immatriculation":"100 TU 1001","marque":"Renault","modele":"Clio","categorie":"CITADINE","tarifJournalier":80,"statut":"DISPONIBLE"}'

api -X POST http://localhost:8090/api/vehicules -H "Content-Type: application/json" \
  -d '{"immatriculation":"100 TU 1002","marque":"Peugeot","modele":"508","categorie":"BERLINE","tarifJournalier":150,"statut":"DISPONIBLE"}'

api -X POST http://localhost:8090/api/vehicules -H "Content-Type: application/json" \
  -d '{"immatriculation":"100 TU 1003","marque":"Kia","modele":"Sportage","categorie":"SUV","tarifJournalier":200,"statut":"DISPONIBLE"}'
```

### Tests
```bash
# tarif >= 150 — attendu 200 : Sportage (200) puis 508 (150), pas la Clio
api "http://localhost:8090/api/vehicules/tarif?min=150"

# tarif >= 0 — attendu 200 : les 3 véhicules, 200 > 150 > 80
api "http://localhost:8090/api/vehicules/tarif?min=0"

# tarif décimal — attendu 200 : Sportage et 508
api "http://localhost:8090/api/vehicules/tarif?min=149.99"

# tarif trop haut — attendu 200 avec []
api "http://localhost:8090/api/vehicules/tarif?min=1000"

# paramètre min absent — actuellement 500
api "http://localhost:8090/api/vehicules/tarif"

# min non numérique — actuellement 500
api "http://localhost:8090/api/vehicules/tarif?min=abc"
```

---

## 4. Véhicule par immatriculation (JPQL) — `GET /vehicules/immatriculation/{immatriculation}` (question 10)

Les espaces de l'immatriculation s'écrivent `%20` dans l'URL. Données : `seed.sql`.

```bash
# immatriculation existante — attendu 200 : Peugeot 508
api "http://localhost:8090/api/vehicules/immatriculation/100%20TU%201002"

# immatriculation inconnue — attendu 404 (ResourceNotFoundException)
api "http://localhost:8090/api/vehicules/immatriculation/999%20TU%209999"
```

---

## 5. Véhicules dont l'effectif de l'agence est >= min (JPQL) — `GET /vehicules/effectif-agence?min=...` (question 11)

Données `seed.sql` : Clio → Agence Unique (3), 508 → Agence Lac (5), Sportage → Agence Port (10).

```bash
# effectif >= 5 — attendu 200 : 508 et Sportage, pas la Clio
api "http://localhost:8090/api/vehicules/effectif-agence?min=5"

# effectif >= 0 — attendu 200 : les véhicules rattachés à une agence (pas ceux sans agence)
api "http://localhost:8090/api/vehicules/effectif-agence?min=0"

# effectif trop haut — attendu 200 avec []
api "http://localhost:8090/api/vehicules/effectif-agence?min=100"

# paramètre min absent — actuellement 500
api "http://localhost:8090/api/vehicules/effectif-agence"
```

---

## 6. Liste des marques (JPQL) — `GET /vehicules/marques` (question 12)

```bash
# attendu 200 : ["Kia","Peugeot","Renault"] (sans doublon, ordre alphabétique) + les marques des autres véhicules de la base
api "http://localhost:8090/api/vehicules/marques"
```

---

## 7. Véhicules au tarif supérieur à la moyenne (JPQL) — `GET /vehicules/tarif-superieur-moyenne` (question 13)

Données `seed.sql` seules : moyenne = (80 + 150 + 200) / 3 = 143,33.

```bash
# attendu 200 : Sportage (200) puis 508 (150), pas la Clio (80)
api "http://localhost:8090/api/vehicules/tarif-superieur-moyenne"
```

---

## Astuces

```bash
# n'afficher que certains champs
curl -s "http://localhost:8090/api/vehicules/tarif?min=0" | jq '.[] | {modele, tarifJournalier}'

# voir aussi les en-têtes envoyés (requête complète, très détaillé)
curl -v "http://localhost:8090/api/agences/adresse?adresse=Lac"
```
