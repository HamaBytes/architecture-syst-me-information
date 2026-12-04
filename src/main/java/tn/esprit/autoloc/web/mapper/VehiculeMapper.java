package tn.esprit.autoloc.web.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.web.dto.VehiculeDto;

@Mapper(config = MapStructConfig.class, uses = {ReferenceMapper.class, EquipmentMapper.class})
public interface VehiculeMapper extends GenericMapper<Vehicule, VehiculeDto> {

    @Override
    @Mapping(target = "idAgence", source = "agence.idAgence")
    VehiculeDto toDto(Vehicule vehicule);

    // Équipements et réservations ne sont pas modifiables par ce DTO.
    @Override
    @Mapping(target = "agence", source = "idAgence")
    @Mapping(target = "equipments", ignore = true)
    @Mapping(target = "reservations", ignore = true)
    Vehicule toEntity(VehiculeDto dto);
}
