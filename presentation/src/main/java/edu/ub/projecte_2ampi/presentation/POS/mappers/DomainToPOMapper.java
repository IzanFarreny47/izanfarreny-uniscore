package edu.ub.projecte_2ampi.presentation.POS.mappers;

import org.modelmapper.ModelMapper;

import java.util.List;
import java.util.stream.Collectors;

import edu.ub.projecte_2ampi.domain.Valoracions.Pregunta;
import edu.ub.projecte_2ampi.presentation.POS.PreguntaPO;

public class DomainToPOMapper extends ModelMapper {
    private static final ModelMapper modelMapper = new ModelMapper();
    public static <S, T> T mapObject(S source, Class<T> destinationType) {
        return modelMapper.map(source, destinationType);
    }

    public static <S, T> List<T> mapList(List<S> source, Class<T> targetClass) {
        return source
                .stream()
                .map(element -> {
                    T mappedElement = modelMapper.map(element, targetClass);

                    // Mapeig manual per convertir TipusValoracio a String
                    if (element instanceof Pregunta && mappedElement instanceof PreguntaPO) {
                        Pregunta pregunta = (Pregunta) element;
                        PreguntaPO preguntaPO = (PreguntaPO) mappedElement;

                        // Mapeig manual dels valors de tipusValoracio i nomValoracio
                        if (pregunta.getTipusValoracio() != null) {
                            // Convertir enum a String
                            preguntaPO.setTipusVal(pregunta.getTipusValoracio().name());
                        }
                        // Assignar nomValoracio
                        preguntaPO.setNomMetodeAvaluacio(pregunta.getNomValoracio());

                    }

                    return mappedElement;
                })
                .collect(Collectors.toList());
    }
}
