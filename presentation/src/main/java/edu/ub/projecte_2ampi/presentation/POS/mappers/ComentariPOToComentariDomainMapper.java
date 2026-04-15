package edu.ub.projecte_2ampi.presentation.POS.mappers;

import edu.ub.projecte_2ampi.domain.Valoracions.Comentari;
import edu.ub.projecte_2ampi.features.IMappers.IMapperPOToDO;
import edu.ub.projecte_2ampi.presentation.POS.ComentariPO;

public class ComentariPOToComentariDomainMapper implements IMapperPOToDO<ComentariPO, Comentari> {
    @Override
    public Comentari mapToDomain(ComentariPO source) {
        return new Comentari(
                source.getId_professor(),
                source.getId_assignatura(),
                source.getId_alumne(),
                source.getComentari()
        );
    }
}
