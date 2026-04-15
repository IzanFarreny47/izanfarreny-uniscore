package edu.ub.projecte_2ampi.features.IMappers;

public interface IMapperPOToDO<PO, DO> {
    DO mapToDomain(PO source);
}
