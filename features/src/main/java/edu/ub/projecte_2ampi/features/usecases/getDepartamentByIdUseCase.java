package edu.ub.projecte_2ampi.features.usecases;

import edu.ub.projecte_2ampi.features.repository.UserRepository;
import io.reactivex.rxjava3.core.Single;

public interface getDepartamentByIdUseCase {



    Single<String> execute(String id);

}
