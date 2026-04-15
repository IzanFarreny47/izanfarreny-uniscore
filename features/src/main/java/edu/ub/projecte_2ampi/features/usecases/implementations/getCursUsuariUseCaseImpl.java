package edu.ub.projecte_2ampi.features.usecases.implementations;

import java.util.List;

import edu.ub.projecte_2ampi.domain.Valoracions.Pregunta;
import edu.ub.projecte_2ampi.domain.valueObjects.TipusValoracio;
import edu.ub.projecte_2ampi.features.repository.PreguntesRepository;
import edu.ub.projecte_2ampi.features.repository.UserRepository;
import edu.ub.projecte_2ampi.features.usecases.getCursUsuariUseCase;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;

public class getCursUsuariUseCaseImpl implements getCursUsuariUseCase {
    private final UserRepository userRepository;

    public getCursUsuariUseCaseImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public Single<Integer> execute(String id) {
        return userRepository.getCursAlumne(id);
    }
}
