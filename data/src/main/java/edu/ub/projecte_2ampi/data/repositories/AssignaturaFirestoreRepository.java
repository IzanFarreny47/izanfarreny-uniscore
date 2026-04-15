package edu.ub.projecte_2ampi.data.repositories;

import android.util.Log;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import com.google.firebase.firestore.Source;

import java.util.ArrayList;
import java.util.List;

import edu.ub.projecte_2ampi.domain.AssignturaAndDeriv.Assignatura;

import edu.ub.projecte_2ampi.features.repository.AssignaturaRepository;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

public class AssignaturaFirestoreRepository implements AssignaturaRepository {

    private static final String ASSIGNATURA_COLLECTION_NAME = "assignatures";
    /* Attributes */
    private final FirebaseFirestore db;

    /**
     * Empty constructor
     */
    public AssignaturaFirestoreRepository() {
        db = FirebaseFirestore.getInstance();
    }

    public Single<Void> add(Assignatura assignatura) {
        if (assignatura == null) {
            return Single.error(new IllegalArgumentException("La asignatura no puede ser nula"));
        }

        return Single.create(emitter ->
                db.collection(ASSIGNATURA_COLLECTION_NAME)
                        .document(assignatura.getId())
                        .set(assignatura)
                        .addOnSuccessListener(__ -> emitter.onSuccess(null))
                        .addOnFailureListener(e -> emitter.onError(new Throwable("Error al agregar la asignatura", e)))
        );
    }

    @Override
    public Single<Assignatura> getById(String id) {
        final String TAG = "FireDB";

        if (id == null || id.isEmpty()) {
            Log.e(TAG, "⚠️ Error: ID nulo o vacío | ID recibido: " + id);
            return Single.error(new IllegalArgumentException("El ID no puede ser nulo o vacío"));
        }

        Log.d(TAG, "▶ Iniciando getById() | ID: " + id);

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        Log.d(TAG, "✓ Conexión Firestore obtenida");

        return Single.create(emitter ->
                db.collection(ASSIGNATURA_COLLECTION_NAME)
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
                                String nom = documentSnapshot.getString("nom");
                                Long credits = documentSnapshot.getLong("credits");

                                if (nom == null || credits == null) {
                                    Log.e(TAG, "⚠️ Campos requeridos son nulos" +
                                            "\n- Nom: " + nom +
                                            "\n- Credits: " + credits +
                                            "\n- Todos los campos: " + documentSnapshot.getData());
                                    emitter.onError(new Exception("Estructura del documento inválida"));
                                    return;
                                }

                                Assignatura assignatura = new Assignatura(
                                        nom,
                                        credits.intValue(),
                                        documentSnapshot.getId()
                                );

                                Log.d(TAG, "✓ Documento parseado correctamente: " + assignatura);
                                emitter.onSuccess(assignatura);

                            } catch (Exception e) {
                                Log.e(TAG, "⚠️ Error parseando documento", e);
                                emitter.onError(new Exception("Error procesando documento"));
                            }
                        })
        );
    }

    public Single<List<Assignatura>> getAll() {
        final String TAG = "FirestoreDebug";

        Log.d(TAG, "▶▶▶ INICIANDO getAll() ◀◀◀");

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        if (db == null) {
            Log.e(TAG, "⚠️ Error al obtener instancia Firestore");
            return Single.error(new Exception("Error inicializando Firestore"));
        }

        Log.d(TAG, "✓ Instancia Firestore obtenida");
        Log.d(TAG, "▷ Ejecutando consulta en colección: " + ASSIGNATURA_COLLECTION_NAME);

        return Single.create(emitter ->
                db.collection(ASSIGNATURA_COLLECTION_NAME)
                        .get(Source.SERVER)
                        .addOnSuccessListener(snapshot -> {
                            Log.d(TAG, "✓ Consulta completada");
                            Log.d(TAG, "▷ Documentos encontrados: " + snapshot.size());

                            List<Assignatura> result = new ArrayList<>();

                            for (QueryDocumentSnapshot doc : snapshot) {
                                try {
                                    Log.d(TAG, "▷ Procesando documento ID: " + doc.getId());
                                    Log.d(TAG, "  - Datos completos: " + doc.getData());

                                    String nom = doc.getString("nom");
                                    Long credits = doc.getLong("credits");

                                    if (nom == null || credits == null) {
                                        Log.w(TAG, "⚠️ Documento con campos nulos - ID: " + doc.getId());
                                        continue;
                                    }

                                    Assignatura assignatura = new Assignatura(
                                            nom,
                                            credits.intValue(),
                                            doc.getId()
                                    );
                                    result.add(assignatura);

                                } catch (Exception e) {
                                    Log.e(TAG, "⚠️ Error procesando documento " + doc.getId(), e);
                                }
                            }

                            Log.d(TAG, "▷ Total de asignaturas válidas: " + result.size());

                            if (result.isEmpty()) {
                                Log.w(TAG, "⚠️ Colección vacía o todos los documentos inválidos");
                                Log.d(TAG, "▷ Soluciones:");
                                Log.d(TAG, "  - Verificar que existen documentos en Firestore Console");
                                Log.d(TAG, "  - Confirmar nombres de campos (nom, credits)");
                            }

                            emitter.onSuccess(result);
                        })
                        .addOnFailureListener(error -> {
                            Log.e(TAG, "⚠️ Error en consulta Firestore", error);
                            emitter.onError(error);
                        })
        );
    }

    public Completable checkAndAddAssignatura(String assignaturaId, Assignatura assignatura) {
        final String TAG = "FirestoreInit";

        if (assignaturaId == null || assignatura == null) {
            return Completable.error(new IllegalArgumentException("El ID y la asignatura no pueden ser nulos"));
        }

        return Single.<DocumentSnapshot>create(emitter ->
                        db.collection(ASSIGNATURA_COLLECTION_NAME)
                                .document(assignaturaId)
                                .get()
                                .addOnSuccessListener(emitter::onSuccess)
                                .addOnFailureListener(emitter::onError)
                )
                .flatMapCompletable(documentSnapshot -> {
                    if (!documentSnapshot.exists()) {
                        Log.d(TAG, "Asignatura " + assignatura.getNom() + " no existe, agregando...");
                        return add(assignatura)
                                .doOnSuccess(__ -> Log.d(TAG, "Asignatura " + assignatura.getNom() + " agregada"))
                                .doOnError(error -> Log.e(TAG, "Error agregando asignatura " + assignatura.getNom(), error))
                                .ignoreElement(); // Convertimos Single<Void> a Completable
                    } else {
                        Log.d(TAG, "Asignatura " + assignatura.getNom() + " ya existe");
                        return Completable.complete();
                    }
                }
        );
    }
}