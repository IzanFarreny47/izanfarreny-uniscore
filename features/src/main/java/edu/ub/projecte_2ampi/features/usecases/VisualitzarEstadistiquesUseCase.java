package edu.ub.projecte_2ampi.features.usecases;

import java.util.List;

import io.reactivex.rxjava3.core.Single;

public interface VisualitzarEstadistiquesUseCase {
    Single<List<Double>> execute(String id_assignatura);
}
