package edu.ub.projecte_2ampi.features.repository;

import java.util.List;

import edu.ub.projecte_2ampi.domain.Valoracions.ValoracioNumerica;
import edu.ub.projecte_2ampi.domain.valueObjects.TipusValoracio;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

public interface ValoracioNumericaRepository {

    Completable add(ValoracioNumerica valoracio);
    Single<ValoracioNumerica> getById(String id);
    Single<Double> getValoracioProfessor(String id_professor);
    Single<Double> getPromigValoracioAssignatura(String id_assignatura);
    Single<List<Double>> getValoracioAssignatura(String id_assignatura);
    Single<Double> getPromigValoracioProfessorAssignatura(String id_assignatura, String id_professor);
    Single<Double> getPromigValoracioClassesAssignatura(String id_assignatura);
    Single<Double> getPromigValoracioMetodesAvaluacioAssignatura(String id_assigatura);
    Single<List<ValoracioNumerica>> getValoracionsPerTipus(String idAssignatura, TipusValoracio tipusValoracio);
}
