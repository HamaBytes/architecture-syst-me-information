package tn.esprit.autoloc.web.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprit.autoloc.domain.Employee;
import tn.esprit.autoloc.web.dto.EmployeeDto;

@Mapper(config = MapStructConfig.class, uses = ReferenceMapper.class)
public interface EmployeeMapper extends GenericMapper<Employee, EmployeeDto> {

    @Override
    @Mapping(target = "idAgence", source = "agence.idAgence")
    EmployeeDto toDto(Employee employee);

    @Override
    @Mapping(target = "agence", source = "idAgence")
    Employee toEntity(EmployeeDto dto);
}
