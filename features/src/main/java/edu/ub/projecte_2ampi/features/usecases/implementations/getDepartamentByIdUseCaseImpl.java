package edu.ub.projecte_2ampi.features.usecases.implementations;

import edu.ub.projecte_2ampi.features.repository.UserRepository;
import edu.ub.projecte_2ampi.features.usecases.getCursUsuariUseCase;
import edu.ub.projecte_2ampi.features.usecases.getDepartamentByIdUseCase;
import io.reactivex.rxjava3.core.Single;

public class getDepartamentByIdUseCaseImpl implements getDepartamentByIdUseCase {
    private final UserRepository userRepository;



    public getDepartamentByIdUseCaseImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public Single<String> execute(String id) {
        return userRepository.getDepartamentProfessor(id);
    }

}


