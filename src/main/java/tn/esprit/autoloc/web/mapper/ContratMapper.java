package tn.esprit.autoloc.web.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.web.dto.ContratDto;

@Mapper(config = MapStructConfig.class, uses = PaiementMapper.class)
public interface ContratMapper extends GenericMapper<Contrat, ContratDto> {

    @Override
    ContratDto toDto(Contrat contrat);

    @Override
    @Mapping(target = "paiements", ignore = true)
    Contrat toEntity(ContratDto dto);
}
