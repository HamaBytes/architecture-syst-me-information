package tn.esprit.autoloc.web.mapper;

import java.util.List;

/**
 * Contrat commun des mappers MapStruct entité ↔ DTO (y compris pour les listes).
 *
 * @param <E> entité JPA
 * @param <D> DTO exposé par l'API
 */
public interface GenericMapper<E, D> {
    D toDto(E entity);

    E toEntity(D dto);

    List<D> toDtoList(List<E> entities);

    List<E> toEntityList(List<D> dtos);
}
