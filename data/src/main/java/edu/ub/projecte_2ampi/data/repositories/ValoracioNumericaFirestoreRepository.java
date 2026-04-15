package edu.ub.projecte_2ampi.data.repositories;

import android.util.Log;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.Source;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

import edu.ub.projecte_2ampi.domain.Valoracions.ValoracioNumerica;
import edu.ub.projecte_2ampi.domain.valueObjects.TipusValoracio;
import edu.ub.projecte_2ampi.features.repository.ValoracioNumericaRepository;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

public class ValoracioNumericaFirestoreRepository implements ValoracioNumericaRepository {

    private static final String VALORACIO_COLLECTION_NAME = "valoracions";
    private static final String TAG = "ValoracioRepo";
    private final FirebaseFirestore db;

    public ValoracioNumericaFirestoreRepository() {
        db = FirebaseFirestore.getInstance();
    }

    @Override
    public Completable add(ValoracioNumerica valoracio) {
        Log.e(TAG, "Entra en add");

        if (!isValid(valoracio)) {
            Log.e(TAG, "Valoración inválida en add()");
            return Completable.error(new IllegalArgumentException("La valoración no es válida"));
        }

        // Convertir a mapa per Firestore
        Map<String, Object> valoracioMap = convertToMap(valoracio);

        return Completable.create(emitter -> {
            Log.d(TAG, "Intentando añadir valoración");

            db.collection(VALORACIO_COLLECTION_NAME)
                    .add(valoracioMap)
                    .addOnSuccessListener(documentReference -> {
                        String generatedId = documentReference.getId();
                        valoracio.setId(generatedId); // actualitzem l'objecte en memòria

                        // Afegim el camp "id_valoracio" al document
                        documentReference.update("id_valoracio", generatedId)
                                .addOnSuccessListener(aVoid -> {
                                    Log.d(TAG, "ID valoracio afegit al document");
                                    emitter.onComplete();
                                })
                                .addOnFailureListener(e -> {
                                    Log.e(TAG, "Error al actualitzar el camp id_valoracio", e);
                                    emitter.onError(e);
                                });
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Error al afegir valoració", e);
                        emitter.onError(e);
                    });
        });
    }



    @Override
    public Single<ValoracioNumerica> getById(String id) {
        if (id == null || id.isEmpty()) {
            Log.e(TAG, "ID nulo o vacío en getById()");
            return Single.error(new IllegalArgumentException("ID requerido"));
        }

        return Single.create(emitter -> {
            Log.d(TAG, "Obteniendo valoración por ID: " + id);
            db.collection(VALORACIO_COLLECTION_NAME)
                    .document(id)
                    .get(Source.SERVER)
                    .addOnSuccessListener(document -> {
                        if (!document.exists()) {
                            Log.e(TAG, "Valoración no encontrada: " + id);
                            emitter.onError(new NoSuchElementException("Valoración no encontrada"));
                            return;
                        }

                        try {
                            ValoracioNumerica valoracio = convertToValoracio(document);
                            Log.d(TAG, "Valoración obtenida: " + valoracio.getId());
                            emitter.onSuccess(valoracio);
                        } catch (Exception e) {
                            Log.e(TAG, "Error al convertir documento", e);
                            emitter.onError(new Exception("Error al procesar valoración", e));
                        }
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Error al obtener valoración", e);
                        emitter.onError(new Exception("Error al obtener valoración", e));
                    });
        });
    }

    @Override
    public Single<Double> getValoracioProfessor(String idProfessor) {
        if (idProfessor == null || idProfessor.isEmpty()) {
            return Single.error(new IllegalArgumentException("ID de profesor requerido"));
        }

        return Single.create(emitter -> {
            Log.d(TAG, "Calculando promedio para profesor: " + idProfessor);
            db.collection(VALORACIO_COLLECTION_NAME)
                    .whereEqualTo("tipus", TipusValoracio.PROFESSORAT.name())
                    .whereEqualTo("id_professor", idProfessor)
                    .get()
                    .addOnSuccessListener(query -> {
                        if (query.isEmpty()) {
                            emitter.onError(new NoSuchElementException("No hay valoraciones"));
                            return;
                        }

                        double suma = 0;
                        int count = 0;

                        for (DocumentSnapshot doc : query.getDocuments()) {
                            Number valor = doc.getDouble("valoracio");
                            if (valor != null) {
                                suma += valor.doubleValue();
                                count++;
                            }
                        }
                        double promedio = count > 0 ? suma / count : 0;

                        emitter.onSuccess(promedio);
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Error al calcular promedio", e);
                        emitter.onError(new Exception("Error al calcular promedio", e));
                    });
        });
    }

    @Override
    public Single<Double> getPromigValoracioAssignatura(String idAssignatura) {
        if (idAssignatura == null || idAssignatura.isEmpty()) {
            return Single.error(new IllegalArgumentException("ID de asignatura requerido"));
        }

        return Single.create(emitter -> {
            db.collection(VALORACIO_COLLECTION_NAME)
                    .whereEqualTo("tipus", TipusValoracio.ASSIGNATURA.name())
                    .whereEqualTo("id_assignatura", idAssignatura)
                    .get()
                    .addOnSuccessListener(query -> {
                        if (query.isEmpty()) {
                            emitter.onError(new NoSuchElementException("No hay valoraciones"));
                            return;
                        }

                        double suma = 0;
                        int count = 0;

                        for (DocumentSnapshot doc : query.getDocuments()) {
                            Number valor = doc.getDouble("valoracio");
                            if (valor != null) {
                                suma += valor.doubleValue();
                                count++;
                            }
                        }

                        emitter.onSuccess(count > 0 ? suma / count : 0);
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Error al calcular promedio", e);
                        emitter.onError(e);
                    });
        });
    }

    @Override
    public Single<List<Double>> getValoracioAssignatura(String idAssignatura) {
        if (idAssignatura == null || idAssignatura.isEmpty()) {
            return Single.error(new IllegalArgumentException("ID de asignatura requerido"));
        }

        return Single.create(emitter -> {
            db.collection(VALORACIO_COLLECTION_NAME)
                    .whereEqualTo("tipus", TipusValoracio.ASSIGNATURA.name())
                    .whereEqualTo("id_assignatura", idAssignatura)
                    .get()
                    .addOnSuccessListener(query -> {
                        List<Double> valores = query.getDocuments().stream()
                                .map(doc -> doc.getDouble("valoracio"))
                                .filter(val -> val != null)
                                .collect(Collectors.toList());

                        if (valores.isEmpty()) {
                            emitter.onError(new NoSuchElementException("No hay valoraciones"));
                        } else {
                            emitter.onSuccess(valores);
                        }
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Error al obtener valoraciones", e);
                        emitter.onError(e);
                    });
        });
    }

    @Override
    public Single<Double> getPromigValoracioProfessorAssignatura(String id_assignatura, String id_professor) {
        if (id_assignatura == null || id_assignatura.isEmpty()) {
            return Single.error(new IllegalArgumentException("ID de asignatura requerido"));
        }
        if (id_professor == null || id_professor.isEmpty()) {
            return Single.error(new IllegalArgumentException("ID de profesor requerido"));
        }

        return Single.create(emitter -> {
            Log.d(TAG, "Calculando promedio para profesor " + id_professor +
                    " en asignatura " + id_assignatura);

            db.collection(VALORACIO_COLLECTION_NAME)
                    .whereEqualTo("tipus", TipusValoracio.PROFESSORAT.name())
                    .whereEqualTo("id_professor", id_professor)
                    .whereEqualTo("id_assignatura", id_assignatura)
                    .get()
                    .addOnSuccessListener(query -> {
                        if (query.isEmpty()) {
                            Log.d(TAG, "No se encontraron valoraciones para este profesor en la asignatura");
                            emitter.onSuccess(0.0); // Devuelve 0 si no hay valoraciones
                            return;
                        }

                        double suma = 0;
                        int count = 0;

                        for (DocumentSnapshot doc : query.getDocuments()) {
                            Number valor = doc.getDouble("valoracio");
                            if (valor != null) {
                                suma += valor.doubleValue();
                                count++;
                                Log.d(TAG, "Valoración encontrada: " + valor + " (Doc ID: " + doc.getId() + ")");
                            }
                        }

                        double promedio = count > 0 ? suma / count : 0;
                        Log.d(TAG, "Promedio calculado: " + promedio + " basado en " + count + " valoraciones");

                        emitter.onSuccess(promedio);
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Error al calcular promedio para profesor en asignatura", e);
                        emitter.onError(new Exception("Error al calcular promedio", e));
                    });
        });
    }

    @Override
    public Single<Double> getPromigValoracioClassesAssignatura(String id_assignatura) {
        if (id_assignatura == null || id_assignatura.isEmpty()) {
            return Single.error(new IllegalArgumentException("ID de asignatura requerido"));
        }

        return Single.create(emitter -> {
            Log.d(TAG, "Calculando promedio de clases para asignatura: " + id_assignatura);

            db.collection(VALORACIO_COLLECTION_NAME)
                    .whereEqualTo("tipus", TipusValoracio.CLASSE.name())
                    .whereEqualTo("id_assignatura", id_assignatura)
                    .get()
                    .addOnSuccessListener(query -> {
                        if (query.isEmpty()) {
                            Log.d(TAG, "No se encontraron valoraciones de clases para esta asignatura");
                            emitter.onSuccess(0.0); // Devuelve 0 si no hay valoraciones
                            return;
                        }

                        double suma = 0;
                        int count = 0;

                        for (DocumentSnapshot doc : query.getDocuments()) {
                            Number valor = doc.getDouble("valoracio");
                            if (valor != null) {
                                suma += valor.doubleValue();
                                count++;
                                Log.d(TAG, "Valoración de clase encontrada: " + valor + " (Doc ID: " + doc.getId() + ")");
                            }
                        }

                        double promedio = count > 0 ? suma / count : 0;
                        Log.d(TAG, "Promedio de clases calculado: " + promedio +
                                " basado en " + count + " valoraciones");

                        emitter.onSuccess(promedio);
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Error al calcular promedio de clases para asignatura", e);
                        emitter.onError(new Exception("Error al calcular promedio de clases", e));
                    });
        });
    }

    @Override
    public Single<Double> getPromigValoracioMetodesAvaluacioAssignatura(String id_assignatura) {
        if (id_assignatura == null || id_assignatura.isEmpty()) {
            return Single.error(new IllegalArgumentException("ID de asignatura requerido"));
        }

        return Single.create(emitter -> {
            Log.d(TAG, "Calculando promedio de métodos de evaluación para asignatura: " + id_assignatura);

            db.collection(VALORACIO_COLLECTION_NAME)
                    .whereEqualTo("tipus", TipusValoracio.METODE_AVALUACIO.name())
                    .whereEqualTo("id_assignatura", id_assignatura)
                    .get()
                    .addOnSuccessListener(query -> {
                        if (query.isEmpty()) {
                            Log.d(TAG, "No se encontraron valoraciones de métodos de evaluación para esta asignatura");
                            emitter.onSuccess(0.0); // Valor por defecto cuando no hay valoraciones
                            return;
                        }

                        double suma = 0;
                        int count = 0;
                        List<Double> valores = new ArrayList<>(); // Para posible depuración

                        for (DocumentSnapshot doc : query.getDocuments()) {
                            Number valor = doc.getDouble("valoracio");
                            if (valor != null) {
                                double val = valor.doubleValue();
                                suma += val;
                                count++;
                                valores.add(val); // Almacenar para logs
                            }
                        }

                        double promedio = count > 0 ? suma / count : 0;

                        Log.d(TAG, String.format(
                                "Promedio métodos evaluación: %.2f (basado en %d valoraciones: %s)",
                                promedio, count, valores.toString()));

                        emitter.onSuccess(promedio);
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Error al calcular promedio de métodos de evaluación", e);
                        emitter.onError(new Exception("Error al calcular promedio de métodos de evaluación", e));
                    });
        });
    }

    @Override
    public Single<List<ValoracioNumerica>> getValoracionsPerTipus(String idAssignatura, TipusValoracio tipusValoracio) {
        if (idAssignatura == null || idAssignatura.isEmpty()) {
            return Single.error(new IllegalArgumentException("ID de assignatura requerido"));
        }

        if (tipusValoracio == null) {
            return Single.error(new IllegalArgumentException("Tipus de valoració requerido"));
        }

        return Single.create(emitter -> {
            db.collection(VALORACIO_COLLECTION_NAME)
                    .whereEqualTo("tipus", tipusValoracio.name())
                    .whereEqualTo("id_assignatura", idAssignatura)
                    .get()
                    .addOnSuccessListener(query -> {
                        List<ValoracioNumerica> valoracions = new ArrayList<>();

                        for (QueryDocumentSnapshot doc : query) {
                            try {
                                String idVal = doc.getString("id_valoracio");
                                String idAlumne = doc.getString("id_alumne");
                                String idPregunta = doc.getString("id_pregunta");
                                String idProfessor = doc.getString("id_professor");
                                String idAssignaturaDoc = doc.getString("id_assignatura");
                                Double valoracio = doc.getDouble("valoracio");
                                Double subtipusDouble = doc.getDouble("subtipus");

                                if (idVal == null || idAlumne == null || idPregunta == null ||
                                        idAssignaturaDoc == null || valoracio == null || subtipusDouble == null) {
                                    Log.w(TAG, "Documento descartado por campos nulos: " + doc.getId());
                                    continue;
                                }

                                int subtipus = subtipusDouble.intValue();

                                ValoracioNumerica valoracioNumerica = new ValoracioNumerica(
                                        idAlumne,
                                        idPregunta,
                                        idProfessor,
                                        tipusValoracio,
                                        valoracio,
                                        idAssignaturaDoc,
                                        subtipus
                                );
                                valoracioNumerica.setId(idVal);

                                valoracions.add(valoracioNumerica);
                            } catch (Exception e) {
                                Log.e(TAG, "Error al mapear document a ValoracioNumerica", e);
                            }
                        }

                        if (valoracions.isEmpty()) {
                            emitter.onError(new NoSuchElementException("No hay valoraciones"));
                        } else {
                            emitter.onSuccess(valoracions);
                        }
                    })
                                     .addOnFailureListener(e -> {
                        Log.e(TAG, "Error al obtener valoraciones", e);
                        emitter.onError(e);
                    });
        });
    }


    // Métodos auxiliares privados
    private boolean isValid(ValoracioNumerica valoracio) {
        if (valoracio == null) {
            Log.e(TAG, "Valoración es nula");
            return false;
        }

        if (valoracio.getId_alumne() == null || valoracio.getId_alumne().isEmpty()) {
            Log.e(TAG, "Falta id_alumne");
            return false;
        }

        if (valoracio.getId_pregunta() == null || valoracio.getId_pregunta().isEmpty()) {
            Log.e(TAG, "Falta id_pregunta");
            return false;
        }

        if (valoracio.getTipus() == null) {
            Log.e(TAG, "Falta tipo de valoración");
            return false;
        }

        if (valoracio.getId_professor() == null || valoracio.getId_professor().isEmpty()) {
            Log.e(TAG, "Falta id_professor");
            return false;
        }

        if (valoracio.getValoracio() < 0 || valoracio.getValoracio() > 10) {
            Log.e(TAG, "Valoración fuera de rango: " + valoracio.getValoracio());
            return false;
        }

        if (valoracio.getId_assignatura() == null || valoracio.getId_assignatura().isEmpty()) {
            Log.e(TAG, "Falta id_assignatura");
            return false;
        }

        return true;
    }

    private Map<String, Object> convertToMap(ValoracioNumerica valoracio) {
        Map<String, Object> map = new HashMap<>();
        map.put("id_valoracio", valoracio.getId());
        map.put("id_alumne", valoracio.getId_alumne());
        map.put("id_pregunta", valoracio.getId_pregunta());
        map.put("id_professor", valoracio.getId_professor());
        map.put("id_assignatura", valoracio.getId_assignatura());
        map.put("tipus", valoracio.getTipus().name());
        map.put("valoracio", valoracio.getValoracio());
        map.put("subtipus", valoracio.getSubtipus());
        return map;
    }

    private ValoracioNumerica convertToValoracio(DocumentSnapshot document) {
        String id = document.getId();
        String idAlumne = document.getString("id_alumne");
        String idPregunta = document.getString("id_pregunta");
        String idProfessor = document.getString("id_professor");
        TipusValoracio tipus = TipusValoracio.valueOf(document.getString("tipus"));
        Double valoracio = document.getDouble("valoracio");
        String idAssignatura = document.getString("id_assignatura");
        Double subtipus = document.getDouble("subtipus");

        ValoracioNumerica v = new ValoracioNumerica(
                idAlumne,
                idPregunta,
                idProfessor,
                tipus,
                valoracio,
                idAssignatura,
                subtipus.intValue()
        );
        v.setId(id);
        return v;
    }
}