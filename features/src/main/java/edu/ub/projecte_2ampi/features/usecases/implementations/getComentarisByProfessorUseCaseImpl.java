package edu.ub.projecte_2ampi.features.usecases.implementations;

import java.util.List;

import edu.ub.projecte_2ampi.domain.Valoracions.Comentari;
import edu.ub.projecte_2ampi.domain.Valoracions.Pregunta;
import edu.ub.projecte_2ampi.domain.valueObjects.TipusValoracio;
import edu.ub.projecte_2ampi.features.repository.ComentariRepository;
import edu.ub.projecte_2ampi.features.repository.PreguntesRepository;
import edu.ub.projecte_2ampi.features.usecases.getComentarisByProfessorUseCase;
import io.reactivex.rxjava3.core.Observable;

public class getComentarisByProfessorUseCaseImpl implements getComentarisByProfessorUseCase {

    private final ComentariRepository comentariRepository;
    public getComentarisByProfessorUseCaseImpl(ComentariRepository comentariRepository) {
        this.comentariRepository = comentariRepository;
    }
    @Override
    public Observable<List<Comentari>> execute(String id_professor) {
        
        return comentariRepository.getComentarisforProfessor(id_professor);
    }
    

    
}

















