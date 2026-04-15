package edu.ub.projecte_2ampi.features.usecases;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;

public interface getCursUsuariUseCase {
    Single<Integer> execute(String id);
}
