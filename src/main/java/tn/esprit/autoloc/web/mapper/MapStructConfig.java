package tn.esprit.autoloc.web.mapper;

import org.mapstruct.MapperConfig;
import org.mapstruct.MappingConstants;
import org.mapstruct.NullValueMappingStrategy;
import org.mapstruct.ReportingPolicy;

/**
 * Configuration partagée : mappers gérés par Spring, tout attribut cible oublié bloque la compilation,
 * et une liste absente devient une liste vide (les collections des entités ne sont jamais null).
 */
@MapperConfig(componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.ERROR,
        nullValueIterableMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT)
public interface MapStructConfig {
}
