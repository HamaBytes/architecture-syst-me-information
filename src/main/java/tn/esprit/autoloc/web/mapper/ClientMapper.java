package tn.esprit.autoloc.web.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.web.dto.ClientDto;

@Mapper(config = MapStructConfig.class, uses = ReservationMapper.class)
public interface ClientMapper extends GenericMapper<Client, ClientDto> {

    @Override
    ClientDto toDto(Client client);

    @Override
    @Mapping(target = "reservations", ignore = true)
    Client toEntity(ClientDto dto);
}
