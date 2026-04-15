package edu.ub.projecte_2ampi.data.repositories;

import android.util.Log;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Source;

import java.util.ArrayList;
import java.util.List;

import edu.ub.projecte_2ampi.domain.Relations.RelacioProfessorAssignatura;
import edu.ub.projecte_2ampi.features.repository.RelacioProfessorAssignaturaRepository;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;

public class RelacioProfessorAssignaturaFirestoreRepository implements RelacioProfessorAssignaturaRepository {
    private static final String RELACIO_COLLECTION_NAME = "relacions_professor_assignatura";
    /* Attributes */
    private final FirebaseFirestore db;

    public RelacioProfessorAssignaturaFirestoreRepository(){
        db = FirebaseFirestore.getInstance();
    }

    private Single<Void> add(RelacioProfessorAssignatura relacio) {
        if (relacio == null) {
            return Single.error(new IllegalArgumentException("La relació no pot ser nul·la"));
        }

        return Single.create(emitter ->
                db.collection("relacions_professor_assignatura") // Puedes cambiar el nombre si quieres
                        .document(relacio.getId())
                        .set(relacio)
                        .addOnSuccessListener(__ -> emitter.onSuccess(null))
                        .addOnFailureListener(e -> emitter.onError(new Throwable("Error al afegir la relació", e)))
        );
    }

    @Override
    public Completable checkAndAddComentari(RelacioProfessorAssignatura relacio) {
        final String TAG = "FirestoreInit";

        if (relacio == null || relacio.getId() == null) {
            return Completable.error(new IllegalArgumentException("La relació i el seu ID no poden ser nuls"));
        }

        return Single.<DocumentSnapshot>create(emitter ->
                        db.collection("relacions_professor_assignatura")
                                .document(relacio.getId())
                                .get()
                                .addOnSuccessListener(emitter::onSuccess)
                                .addOnFailureListener(emitter::onError)
                )
                .flatMapCompletable(documentSnapshot -> {
                    if (!documentSnapshot.exists()) {
                        Log.d(TAG, "Relació no existeix, afegint...");
                        return add(relacio)
                                .doOnSuccess(__ -> Log.d(TAG, "Relació afegida correctament"))
                                .doOnError(error -> Log.e(TAG, "Error afegint la relació", error))
                                .ignoreElement(); // Convertir Single<Void> a Completable
                    } else {
                        Log.d(TAG, "La relació ja existeix");
                        return Completable.complete();
                    }
                });
    }

    @Override
    public Single<RelacioProfessorAssignatura> getById(String id) {
        final String TAG = "FireDB";

        if (id == null || id.isEmpty()) {
            Log.e(TAG, "⚠️ Error: ID nulo o vacío | ID recibido: " + id);
            return Single.error(new IllegalArgumentException("El ID no puede ser nulo o vacío"));
        }

        Log.d(TAG, "▶ Iniciando getById() de relació | ID: " + id);

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        Log.d(TAG, "✓ Conexión Firestore obtenida");

        return Single.create(emitter ->
                db.collection("relacions_professor_assignatura")
                        .document(id)
                        .get(Source.SERVER)
                        .addOnFailureListener(exception -> {
                            Log.e(TAG, "⚠️ Fallo en la operación Firestore", exception);
                            emitter.onError(exception);
                        })
                        .addOnSuccessListener(documentSnapshot -> {
                            if (!documentSnapshot.exists()) {
                                Log.e(TAG, "⚠️ Documento no encontrado | ID: " + id);
                                emitter.onError(new Exception("Documento no encontrado"));
                                return;
                            }

                            try {
                                String idProfessor = documentSnapshot.getString("idProfessor");
                                String idAssignatura = documentSnapshot.getString("idAssignatura");
                                String rol = documentSnapshot.getString("rol");

                                if (idProfessor == null || idAssignatura == null || rol == null) {
                                    Log.e(TAG, "⚠️ Campos requeridos son nulos" +
                                            "\n- idProfessor: " + idProfessor +
                                            "\n- idAssignatura: " + idAssignatura +
                                            "\n- rol: " + rol +
                                            "\n- Todos los campos: " + documentSnapshot.getData());
                                    emitter.onError(new Exception("Estructura del documento inválida"));
                                    return;
                                }

                                RelacioProfessorAssignatura relacio = new RelacioProfessorAssignatura(
                                        idProfessor,
                                        idAssignatura,
                                        rol
                                );

                                relacio.setId(documentSnapshot.getId()); // Por si quieres forzar el ID manual

                                Log.d(TAG, "✓ Documento parseado correctamente: " + relacio);
                                emitter.onSuccess(relacio);

                            } catch (Exception e) {
                                Log.e(TAG, "⚠️ Error parseando documento", e);
                                emitter.onError(new Exception("Error procesando documento"));
                            }
                        })
        );
    }

    @Override
    public Observable<List<String>> getByRol(String idAssignatura, String rol) {
        final String TAG = "FireDB";

        if (idAssignatura == null || idAssignatura.isEmpty() || rol == null || rol.isEmpty()) {
            Log.e(TAG, "⚠️ Error: Parámetros nulos o vacíos | idAssignatura: " + idAssignatura + ", rol: " + rol);
            return Observable.error(new IllegalArgumentException("Ni el ID de la asignatura ni el rol pueden ser nulos o vacíos"));
        }

        Log.d(TAG, "▶ Buscando relació con rol: " + rol + " para asignatura: " + idAssignatura);

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        return Observable.create(emitter ->
                db.collection("relacions_professor_assignatura")
                        .whereEqualTo("idAssignatura", idAssignatura)
                        .whereEqualTo("rol", rol)
                        .get(Source.SERVER)
                        .addOnSuccessListener(querySnapshot -> {
                            if (querySnapshot.isEmpty()) {
                                Log.e(TAG, "⚠️ No se encontró ninguna relación con los criterios dados");
                                emitter.onError(new Exception("No se encontró ninguna relación con el rol y asignatura dados"));
                                return;
                            }

                            // Lista para almacenar todos los idProfessor encontrados
                            List<String> idProfessors = new ArrayList<>();

                            // Iterar sobre todos los documentos que cumplen con los criterios
                            for (DocumentSnapshot document : querySnapshot.getDocuments()) {
                                String idProfessor = document.getString("idProfessor");

                                if (idProfessor != null && !idProfessor.isEmpty()) {
                                    idProfessors.add(idProfessor);
                                } else {
                                    Log.e(TAG, "⚠️ Campo idProfessor nulo o vacío en un documento");
                                }
                            }

                            // Si encontramos algún idProfessor, lo devolvemos
                            if (!idProfessors.isEmpty()) {
                                Log.d(TAG, "✓ Profesores encontrados: " + idProfessors);
                                emitter.onNext(idProfessors);
                                emitter.onComplete();
                            } else {
                                Log.e(TAG, "⚠️ No se encontraron idProfessor válidos");
                                emitter.onError(new Exception("No se encontraron idProfessor válidos"));
                            }
                        })
                        .addOnFailureListener(e -> {
                            Log.e(TAG, "⚠️ Error en la consulta Firestore", e);
                            emitter.onError(e);
                        })
        );
    }
    
}
