package edu.ub.projecte_2ampi.presentation.POS.mappers;

import edu.ub.projecte_2ampi.domain.Valoracions.ValoracioNumerica;
import edu.ub.projecte_2ampi.domain.valueObjects.TipusValoracio;
import edu.ub.projecte_2ampi.features.IMappers.IMapperPOToDO;
import edu.ub.projecte_2ampi.presentation.POS.ValoracioNumericaPO;

public class ValPOToValDomainMapper implements IMapperPOToDO<ValoracioNumericaPO, ValoracioNumerica> {
    @Override
    public ValoracioNumerica mapToDomain(ValoracioNumericaPO source) {
        return new ValoracioNumerica(
                source.getId_alumne(),
                source.getId_pregunta(),
                source.getId_professor(),
                TipusValoracio.valueOf(source.getTipusValoracio()),
                source.getValoracio(),
                source.getId_assignatura(),
                source.getSubtipus()
        );
    }
}
