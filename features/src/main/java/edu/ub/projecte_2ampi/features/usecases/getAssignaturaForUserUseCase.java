package edu.ub.projecte_2ampi.features.usecases;

import java.util.List;

import edu.ub.projecte_2ampi.domain.AssignturaAndDeriv.Assignatura;
import io.reactivex.rxjava3.core.Single;

public interface getAssignaturaForUserUseCase {


    Single<Assignatura> execute(String userId, String assignaturaId);


}
