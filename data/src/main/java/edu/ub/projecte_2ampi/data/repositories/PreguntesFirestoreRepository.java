package edu.ub.projecte_2ampi.data.repositories;

import android.util.Log;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

import edu.ub.projecte_2ampi.domain.Relations.RelacioProfessorAssignatura;
import edu.ub.projecte_2ampi.domain.Valoracions.Pregunta;
import edu.ub.projecte_2ampi.domain.valueObjects.TipusValoracio;
import edu.ub.projecte_2ampi.features.repository.PreguntesRepository;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;

public class PreguntesFirestoreRepository implements PreguntesRepository {
    private static final String RELACIO_COLLECTION_NAME = "preguntes";
    /* Attributes */
    private final FirebaseFirestore db;

    public PreguntesFirestoreRepository(){
        db = FirebaseFirestore.getInstance();
    }

    private Single<Void> add(Pregunta pregunta) {
        if (pregunta == null) {
            return Single.error(new IllegalArgumentException("La relació no pot ser nul·la"));
        }

        return Single.create(emitter ->
                db.collection(RELACIO_COLLECTION_NAME) // Puedes cambiar el nombre si quieres
                        .document(pregunta.getId())
                        .set(pregunta)
                        .addOnSuccessListener(__ -> emitter.onSuccess(null))
                        .addOnFailureListener(e -> emitter.onError(new Throwable("Error al afegir la pregunta", e)))
        );
    }

    @Override
    public Completable checkAndAddComentari(Pregunta pregunta) {
        final String TAG = "FirestoreInit";

        if (pregunta == null || pregunta.getId() == null) {
            return Completable.error(new IllegalArgumentException("La relació i el seu ID no poden ser nuls"));
        }

        return Single.<DocumentSnapshot>create(emitter ->
                        db.collection(RELACIO_COLLECTION_NAME)
                                .document(pregunta.getId())
                                .get()
                                .addOnSuccessListener(emitter::onSuccess)
                                .addOnFailureListener(emitter::onError)
                )
                .flatMapCompletable(documentSnapshot -> {
                    if (!documentSnapshot.exists()) {
                        Log.d(TAG, "Pregunta no existeix, afegint...");
                        return add(pregunta)
                                .doOnSuccess(__ -> Log.d(TAG, "Pregunta afegida correctament"))
                                .doOnError(error -> Log.e(TAG, "Error afegint la pregunta", error))
                                .ignoreElement(); // Convertir Single<Void> a Completable
                    } else {
                        Log.d(TAG, "La pregunta ja existeix");
                        return Completable.complete();
                    }
                });
    }

    @Override
    public Single<Pregunta> getById(String id) {
        final String TAG = "PreguntesFirestore";

        if (id == null || id.isEmpty()) {
            Log.e(TAG, "❌ Error: ID nul o buit | ID rebut: " + id);
            return Single.error(new IllegalArgumentException("L'ID no pot ser nul o buit"));
        }

        Log.d(TAG, "🔍 Iniciant getById() de pregunta | ID: " + id);

        return Single.create(emitter ->
                db.collection(RELACIO_COLLECTION_NAME)
                        .document(id)
                        .get()
                        .addOnFailureListener(error -> {
                            Log.e(TAG, "❌ Error obtenint document", error);
                            emitter.onError(error);
                        })
                        .addOnSuccessListener(documentSnapshot -> {
                            if (!documentSnapshot.exists()) {
                                Log.e(TAG, "⚠️ Document no trobat | ID: " + id);
                                emitter.onError(new Exception("Document no trobat"));
                                return;
                            }

                            try {
                                String text = documentSnapshot.getString("text");
                                String nomMetodeAvaluacio = documentSnapshot.getString("nomValoracio");
                                String tipusValoracioStr = documentSnapshot.getString("tipusValoracio");

                                if (text == null || nomMetodeAvaluacio == null || tipusValoracioStr == null) {
                                    Log.e(TAG, "⚠️ Camps requerits nuls o buits");
                                    emitter.onError(new Exception("Estructura del document invàlida"));
                                    return;
                                }

                                TipusValoracio tipusValoracio = TipusValoracio.valueOf(tipusValoracioStr); // conversió enum

                                Pregunta pregunta = new Pregunta(
                                        id,
                                        text,
                                        tipusValoracio,
                                        nomMetodeAvaluacio
                                );

                                Log.d(TAG, "✅ Pregunta recuperada correctament: " + pregunta.getText());
                                emitter.onSuccess(pregunta);

                            } catch (Exception e) {
                                Log.e(TAG, "❌ Error processant el document", e);
                                emitter.onError(new Exception("Error processant document"));
                            }
                        })
        );
    }

    @Override
    public Observable<List<Pregunta>> getbyTipus(TipusValoracio tipus) {
        final String TAG = "PreguntesFirestore";

        if (tipus == null) {
            Log.e(TAG, "⚠️ TipusValoracio nul");
            return Observable.error(new IllegalArgumentException("El tipus de valoració no pot ser nul"));
        }

        Log.d(TAG, "🔍 Buscant preguntes amb tipus: " + tipus.name());

        return Observable.create(emitter ->
                db.collection(RELACIO_COLLECTION_NAME)
                        .whereEqualTo("tipusValoracio", tipus.name())
                        .get()
                        .addOnSuccessListener(querySnapshot -> {
                            if (querySnapshot.isEmpty()) {
                                Log.d(TAG, "⚠️ No s'han trobat preguntes amb tipus: " + tipus.name());
                                emitter.onNext(new ArrayList<>()); // Lista vacía si no hay resultados
                                emitter.onComplete();
                                return;
                            }

                            List<Pregunta> preguntes = new ArrayList<>();

                            for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                                try {
                                    String id = doc.getId();
                                    String text = doc.getString("text");
                                    String nomMetode = doc.getString("nomValoracio");
                                    String tipusStr = doc.getString("tipusValoracio");

                                    if (text == null || nomMetode == null || tipusStr == null) {
                                        Log.w(TAG, "⚠️ Camp nul en el document amb ID: " + id);
                                        continue;
                                    }

                                    TipusValoracio tipusDoc = TipusValoracio.valueOf(tipusStr);

                                    Pregunta pregunta = new Pregunta(id, text, tipusDoc, nomMetode);
                                    preguntes.add(pregunta);
                                } catch (Exception e) {
                                    Log.e(TAG, "❌ Error processant document", e);
                                }
                            }

                            Log.d(TAG, "✅ Preguntes trobades: " + preguntes.size());
                            emitter.onNext(preguntes);
                            emitter.onComplete();
                        })
                        .addOnFailureListener(error -> {
                            Log.e(TAG, "❌ Error en la consulta Firestore", error);
                            emitter.onError(error);
                        })
        );
    }
}
