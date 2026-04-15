package edu.ub.projecte_2ampi.data.repositories;

import static com.google.firebase.database.collection.BuildConfig.APPLICATION_ID;

import android.util.Log;

import com.google.firebase.database.collection.BuildConfig;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Source;

import java.util.ArrayList;
import java.util.List;

import edu.ub.projecte_2ampi.domain.Valoracions.Comentari;
import edu.ub.projecte_2ampi.features.repository.ComentariRepository;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import android.content.Context;
import android.content.SharedPreferences;
import com.google.firebase.database.collection.BuildConfig;

public class ComentariFirestoreRepository implements ComentariRepository {


    private static final String COMENTARI_COLLECTION_NAME = "comentaris";
    private final FirebaseFirestore db;

    public ComentariFirestoreRepository() {
        db = FirebaseFirestore.getInstance();
    }


    private Completable add(Comentari comentari) {
        if (comentari == null) {
            return Completable.error(new IllegalArgumentException("El comentari no puede ser nulo"));
        }

        return Completable.create(emitter ->
                db.collection(COMENTARI_COLLECTION_NAME)
                        .document(comentari.getId())
                        .set(comentari)
                        .addOnSuccessListener(__ -> emitter.onComplete()) // ✅ FIN correcto sin valor
                        .addOnFailureListener(e -> emitter.onError(new Throwable("Error al agregar el comentari", e)))
        );
    }


     // Idealmente, persistido con SharedPreferences

    @Override
    public Completable checkAndAddComentari(Comentari comentari) {
        final String TAG = "FirestoreInit";

        if (comentari == null) {
            return Completable.error(new IllegalArgumentException("El comentari no puede ser nulo"));
        }

        String comentariId = comentari.getId();

        return Single.<DocumentSnapshot>create(emitter ->
                        db.collection(COMENTARI_COLLECTION_NAME)
                                .document(comentariId)
                                .get()
                                .addOnSuccessListener(emitter::onSuccess)
                                .addOnFailureListener(emitter::onError)
                )
                .flatMapCompletable(documentSnapshot -> {
                    if (!documentSnapshot.exists() ) {

                        if (comentari.getComentari() == null || comentari.getComentari().trim().isEmpty()) {
                            Log.d(TAG, "Comentari vacío, no se añadirá.");
                            return Completable.complete();
                        }

                        comentari.setId(comentariId);
                        Log.d(TAG, "Comentari " + comentariId + " no existe, agregando...");
                        return add(comentari)
                                .doOnComplete(() -> Log.d(TAG, "Comentari " + comentariId + " agregado"))
                                .doOnError(error -> Log.e(TAG, "Error agregando comentari " + comentariId, error));
                    } else {
                        Log.d(TAG, "Comentari " + comentariId + " ya existe");
                        return Completable.complete();
                    }
                });
    }


    @Override
    public Single<Comentari> getById(String id) {
        final String TAG = "FireDB";

        if (id == null || id.isEmpty()) {
            Log.e(TAG, "⚠️ Error: ID nulo o vacío | ID recibido: " + id);
            return Single.error(new IllegalArgumentException("El ID no puede ser nulo o vacío"));
        }

        Log.d(TAG, "▶ Iniciando getById() | ID: " + id);


        Log.d(TAG, "✓ Conexión Firestore obtenida");

        return Single.create(emitter ->
                db.collection(COMENTARI_COLLECTION_NAME)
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
                                String id_comentari = documentSnapshot.getString("id");
                                String id_professor = documentSnapshot.getString("id_professor");
                                String id_assignatura = documentSnapshot.getString("id_assignatura");
                                String id_alumne = documentSnapshot.getString("id_alumne");
                                String comentari_text = documentSnapshot.getString("comentari_text");

                                if (id_comentari == null || id_professor == null || id_assignatura == null
                                    || comentari_text == null) {
                                    Log.e(TAG, "⚠️ Campos requeridos son nulos" +
                                            "\n- Id: " + id_comentari +
                                            "\n- Professor: " + id_professor +
                                            "\n- Todos los campos: " + documentSnapshot.getData());
                                    emitter.onError(new Exception("Estructura del documento inválida"));
                                    return;
                                }

                                Comentari comentari = new Comentari(
                                        id_professor,
                                        id_assignatura,
                                        id_alumne,
                                        comentari_text
                                );

                                comentari.setId(id_comentari);

                                Log.d(TAG, "✓ Documento parseado correctamente: " + comentari);
                                emitter.onSuccess(comentari);

                            } catch (Exception e) {
                                Log.e(TAG, "⚠️ Error parseando documento", e);
                                emitter.onError(new Exception("Error procesando documento"));
                            }
                        })
        );
    }

    @Override
    public Observable<List<Comentari>> getComentarisforProfessor(String id_professor) {
        final String TAG = "ComentariRepo";

        return Observable.create(emitter -> {
            Log.d(TAG, "🔍 Buscando comentarios para el profesor con ID: " + id_professor);

            db.collection(COMENTARI_COLLECTION_NAME)
                    .whereEqualTo("id_professor", id_professor)
                    .get(Source.SERVER)
                    .addOnSuccessListener(querySnapshot -> {
                        List<Comentari> comentaris = new ArrayList<>();

                        for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                            try {
                                String id_comentari = doc.getString("id");
                                String id_assignatura = doc.getString("id_assignatura");
                                String id_alumne = doc.getString("id_alumne");
                                String comentari_text = doc.getString("comentari");

                                if (id_comentari != null && id_assignatura != null && comentari_text != null) {
                                    Comentari comentari = new Comentari(
                                            id_professor,
                                            id_assignatura,
                                            id_alumne,
                                            comentari_text
                                    );
                                    comentari.setId(id_comentari);

                                    if(!comentari.getComentari().isEmpty()){
                                        comentaris.add(comentari);
                                    }


                                } else {
                                    Log.w(TAG, "⚠️ Documento con campos nulos: " + doc.getData());
                                }
                            } catch (Exception e) {
                                Log.e(TAG, "❌ Error al procesar documento: " + doc.getId(), e);
                            }
                        }
                        for (Comentari comentari : comentaris) {
                            Log.d("ComentariRepo", "Comentari:" + comentari.getComentari() + comentari.getId() + comentari.getId_alumne() + comentari.getId_assignatura() +
                                    comentari.getId_professor());
                        }

                        Log.d(TAG, "✅ Comentarios obtenidos en repo: " + comentaris.size());
                        emitter.onNext(comentaris);
                        emitter.onComplete();
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "❌ Error al obtener comentarios del profesor", e);
                        emitter.onError(e);
                    });
        });
    }
    @Override
    public Observable<List<Comentari>> getComentarisforAlumne(String id_alumne) {
        final String TAG = "ComentariRepo";

        return Observable.create(emitter -> {
            Log.d(TAG, "🔍 Buscando comentarios para el Alumno con ID: " + id_alumne);

            db.collection(COMENTARI_COLLECTION_NAME)
                    .whereEqualTo("id_alumne", id_alumne)
                    .get(Source.SERVER)
                    .addOnSuccessListener(querySnapshot -> {
                        List<Comentari> comentaris = new ArrayList<>();

                        for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                            try {
                                String id_comentari = doc.getString("id");
                                String id_assignatura = doc.getString("id_assignatura");
                                String id_professor = doc.getString("id_professor");
                                String comentari_text = doc.getString("comentari");

                                if (id_comentari != null && id_assignatura != null && comentari_text != null) {
                                    Comentari comentari = new Comentari(
                                            id_professor,
                                            id_assignatura,
                                            id_alumne,
                                            comentari_text
                                    );
                                    comentari.setId(id_comentari);
                                    if(!comentari.getComentari().isEmpty()){
                                        comentaris.add(comentari);
                                    }

                                } else {
                                    Log.w(TAG, "⚠️ Documento con campos nulos: " + doc.getData());
                                }
                            } catch (Exception e) {
                                Log.e(TAG, "❌ Error al procesar documento: " + doc.getId(), e);
                            }
                        }
                        for (Comentari comentari : comentaris) {
                            Log.d("ComentariRepo", "Comentari:" + comentari.getComentari() + comentari.getId() + comentari.getId_alumne() + comentari.getId_assignatura() +
                                    comentari.getId_professor());
                        }

                        Log.d(TAG, "✅ Comentarios obtenidos en repo: " + comentaris.size());
                        emitter.onNext(comentaris);
                        emitter.onComplete();
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "❌ Error al obtener comentarios del profesor", e);
                        emitter.onError(e);
                    });
        });
    }

    @Override
    public Observable<List<Comentari>> getComentarisforAssignatura(String id_assignatura) {
        final String TAG = "ComentariRepo";

        return Observable.create(emitter -> {
            Log.d(TAG, "🔍 Buscando comentarios para la asignatura con ID: " + id_assignatura);

            db.collection(COMENTARI_COLLECTION_NAME)
                    .whereEqualTo("id_assignatura", id_assignatura)
                    .get(Source.SERVER)
                    .addOnSuccessListener(querySnapshot -> {
                        List<Comentari> comentaris = new ArrayList<>();

                        for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                            try {
                                String id_comentari = doc.getString("id");
                                String id_professor = doc.getString("id_professor");
                                String id_alumne = doc.getString("id_alumne");
                                String comentari_text = doc.getString("comentari_text");

                                if (id_comentari != null && id_professor != null && comentari_text != null) {
                                    Comentari comentari = new Comentari(
                                            id_professor,
                                            id_assignatura,
                                            id_alumne,
                                            comentari_text
                                    );
                                    comentari.setId(id_comentari);
                                    if(!comentari.getComentari().isEmpty()){
                                        comentaris.add(comentari);
                                    }
                                } else {
                                    Log.w(TAG, "⚠️ Documento con campos nulos: " + doc.getData());
                                }
                            } catch (Exception e) {
                                Log.e(TAG, "❌ Error al procesar documento: " + doc.getId(), e);
                            }
                        }

                        Log.d(TAG, "✅ Comentarios obtenidos: " + comentaris.size());
                        emitter.onNext(comentaris);
                        emitter.onComplete();
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "❌ Error al obtener comentarios de la asignatura", e);
                        emitter.onError(e);
                    });
        });
    }
}
