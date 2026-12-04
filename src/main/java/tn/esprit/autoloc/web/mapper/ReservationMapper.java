package tn.esprit.autoloc.web.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.web.dto.ReservationDto;

@Mapper(config = MapStructConfig.class, uses = ReferenceMapper.class)
public interface ReservationMapper extends GenericMapper<Reservation, ReservationDto> {

    @Override
    @Mapping(target = "idClient", source = "client.idClient")
    @Mapping(target = "idVehicule", source = "vehicule.idVehicule")
    @Mapping(target = "idContrat", source = "contrat.idContrat")
    ReservationDto toDto(Reservation reservation);

    @Override
    @Mapping(target = "client", source = "idClient")
    @Mapping(target = "vehicule", source = "idVehicule")
    @Mapping(target = "contrat", source = "idContrat")
    Reservation toEntity(ReservationDto dto);
}
