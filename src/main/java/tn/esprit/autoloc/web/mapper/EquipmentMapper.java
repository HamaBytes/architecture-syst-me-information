package tn.esprit.autoloc.web.mapper;

import org.mapstruct.Mapper;
import tn.esprit.autoloc.domain.Equipment;
import tn.esprit.autoloc.web.dto.EquipmentDto;

@Mapper(config = MapStructConfig.class)
public interface EquipmentMapper extends GenericMapper<Equipment, EquipmentDto> {
}
