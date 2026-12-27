-- Données de test pour CURL-TESTS.md
-- Lancer l'application une fois avant (Hibernate crée les tables), puis :
--   mariadb -u root -proot autoloc_db < seed.sql
-- Relançable : supprime d'abord uniquement les lignes de test ci-dessous.

DELETE FROM vehicule WHERE immatriculation IN ('100 TU 1001', '100 TU 1002', '100 TU 1003');
DELETE FROM agence WHERE nom IN ('Agence Unique', 'Agence Double', 'Agence Lac', 'Agence Port');

-- Agences
INSERT INTO agence (nom, ville, adresse, telephone, effectif) VALUES
    ('Agence Unique', 'Tunis',  'Av. Habib Bourguiba', '71234567', 3),
    ('Agence Double', 'Sousse', 'Rue de la Plage',     '73123456', 0),
    ('Agence Double', 'Sfax',   'Route de Tunis',      '74123456', 0),
    ('Agence Lac',    'Tunis',  'Rue du Lac 12',       '71000001', 5),
    ('Agence Port',   'Sfax',   'Avenue du Port 5',    '74000002', 10);

-- Véhicules (rattachés à une agence)
INSERT INTO vehicule (immatriculation, marque, modele, categorie, tarif_journalier, statut, id_agence) VALUES
    ('100 TU 1001', 'Renault', 'Clio',     'CITADINE',  80.00, 'DISPONIBLE',
        (SELECT id_agence FROM agence WHERE nom = 'Agence Unique')),
    ('100 TU 1002', 'Peugeot', '508',      'BERLINE',  150.00, 'DISPONIBLE',
        (SELECT id_agence FROM agence WHERE nom = 'Agence Lac')),
    ('100 TU 1003', 'Kia',     'Sportage', 'SUV',      200.00, 'DISPONIBLE',
        (SELECT id_agence FROM agence WHERE nom = 'Agence Port'));

SELECT id_agence, nom, ville, adresse, effectif FROM agence;
SELECT id_vehicule, immatriculation, modele, tarif_journalier, id_agence FROM vehicule ORDER BY tarif_journalier DESC;
