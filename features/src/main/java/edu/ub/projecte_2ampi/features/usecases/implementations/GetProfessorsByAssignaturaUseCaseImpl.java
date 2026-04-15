package edu.ub.projecte_2ampi.features.usecases.implementations;

import java.util.List;

import java.util.stream.Collectors;

import edu.ub.projecte_2ampi.domain.Clients.Usuari;
import edu.ub.projecte_2ampi.features.repository.UserRepository;
import edu.ub.projecte_2ampi.features.usecases.GetProfessorsByAssignaturaUseCase;

import io.reactivex.rxjava3.core.Observable;

public class GetProfessorsByAssignaturaUseCaseImpl implements GetProfessorsByAssignaturaUseCase {

    private final UserRepository userRepository;

    public GetProfessorsByAssignaturaUseCaseImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public Observable<List<Usuari>> execute(String idAssignatura) {
        return userRepository.getAll()
                .map(usuaris -> usuaris.stream()
                        .filter(u -> "professor".equals(u.getStatus()) &&
                                u.getAssignatures() != null &&
                                u.getAssignatures().contains(idAssignatura))
                        .collect(Collectors.toList()));
    }

}
