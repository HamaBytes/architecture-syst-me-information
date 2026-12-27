package tn.esprit.autoloc.service;

import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Vehicule;

import java.math.BigDecimal;
import java.util.List;

public interface IVehiculeService extends IGenericService<Vehicule, Long> {
    double calculTarif(Vehicule vehicule, int nombreJours, VehiculeOffre offre);

    void desaffecterAgence(Long idVehicule);

    Vehicule affecterAgence(Long idVehicule, Long idAgence);

    Vehicule affecterEquipement(Long idVehicule, Long idEquipment);

    List<Vehicule> findByTarifMin(BigDecimal tarif);

    Vehicule findByImmatriculation(String immatriculation);

    List<Vehicule> findByEffectifAgenceMin(Integer effectif);

    List<String> findMarques();

    List<Vehicule> findTarifSuperieurMoyenne();
}
