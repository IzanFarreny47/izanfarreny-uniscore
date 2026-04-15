package edu.ub.projecte_2ampi.features.usecases.implementations;

import java.util.List;

import edu.ub.projecte_2ampi.domain.Valoracions.Comentari;
import edu.ub.projecte_2ampi.features.repository.ComentariRepository;
import edu.ub.projecte_2ampi.features.usecases.getComentarisByAlumneIdUseCase;
import io.reactivex.rxjava3.core.Observable;


public class getComentarisByAlumneIdUseCaseImpl implements getComentarisByAlumneIdUseCase {
    private final ComentariRepository comentariRepository;
    public getComentarisByAlumneIdUseCaseImpl(ComentariRepository comentariRepository) {
        this.comentariRepository = comentariRepository;
    }
    @Override
    public Observable<List<Comentari>> execute(String id_professor) {

        return comentariRepository.getComentarisforAlumne(id_professor);
    }

}
