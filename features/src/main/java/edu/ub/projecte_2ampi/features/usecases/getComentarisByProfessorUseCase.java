package edu.ub.projecte_2ampi.features.usecases;

import java.util.List;

import edu.ub.projecte_2ampi.domain.Valoracions.Comentari;
import io.reactivex.rxjava3.core.Observable;


public interface getComentarisByProfessorUseCase {
    Observable<List<Comentari>> execute(String id_professor);
}
