package tn.esprit.autoloc.web.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.web.dto.AgenceDto;

@Mapper(config = MapStructConfig.class, uses = {EmployeeMapper.class, VehiculeMapper.class})
public interface AgenceMapper extends GenericMapper<Agence, AgenceDto> {

    @Override
    AgenceDto toDto(Agence agence);

    // L'effectif est calculé par le service ; les véhicules s'affectent avec l'API du Chap. 9.
    @Override
    @Mapping(target = "effectif", ignore = true)
    @Mapping(target = "vehicules", ignore = true)
    Agence toEntity(AgenceDto dto);
}
