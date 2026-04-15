package edu.ub.projecte_2ampi.data.repositories;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Source;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

import edu.ub.projecte_2ampi.domain.AssignturaAndDeriv.Assignatura;
import edu.ub.projecte_2ampi.domain.Clients.Alumne;
import edu.ub.projecte_2ampi.domain.Clients.Professor;
import edu.ub.projecte_2ampi.domain.Clients.Usuari;
import edu.ub.projecte_2ampi.domain.valueObjects.TipusValoracio;
import edu.ub.projecte_2ampi.features.repository.UserRepository;

import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Completable;
import kotlin.Suppress;

import android.util.Log;

public class UserFirestoreRepository implements UserRepository {
    /* Constants */
    private static final String USERS_COLLECTION_NAME = "users";
    /* Attributes */
    private final FirebaseFirestore db;
    /**
     * Empty constructor
     */
    public UserFirestoreRepository() {
        db = FirebaseFirestore.getInstance();
    }

    @Override
    public Single<Void> add(Usuari user) {
        return Single.create(emitter -> {
            if (user == null) {
                emitter.onError(new IllegalArgumentException("El usuario no puede ser nulo"));
                return;
            }

            db.collection(USERS_COLLECTION_NAME)
                    .document(user.getId())
                    .set(user)
                    .addOnSuccessListener(aVoid -> emitter.onSuccess(null))
                    .addOnFailureListener(e -> emitter.onError(new Throwable("Error al agregar el usuario", e)));
        });
    }

    public Observable<Usuari> getById(String id) {
        final String TAG = "UserRepository";

        if (id == null || id.isEmpty()) {
            return Observable.error(new IllegalArgumentException("ID no puede ser nulo o vacío"));
        }

        Log.d(TAG, "Buscando usuario con ID: " + id);

        return Observable.create(emitter ->
                db.collection(USERS_COLLECTION_NAME)
                        .document(id)
                        .get(Source.SERVER)
                        .addOnSuccessListener(document -> {
                            if (!document.exists()) {
                                Log.w(TAG, "Documento no existe");
                                emitter.onError(new Exception("Usuario no encontrado"));
                                return;
                            }

                            try {
                                Log.d(TAG, "Documento encontrado, procediendo a mapeo");
                                Map<String, Object> userData = document.getData();
                                String status = getStringValue(userData, "status");

                                Usuari usuari;

                                if ("estudiant".equals(status)) {
                                    Alumne alumne = new Alumne();
                                    Long cursLong = document.getLong("curs");
                                    if (cursLong != null) {
                                        alumne.setCurs(cursLong.intValue());
                                    }
                                    usuari = alumne;
                                } else {

                                    Professor professor = new Professor();
                                    professor.setDepartament(getStringValue(userData, "departament"));
                                    usuari = professor;
                                }

                                // Camps comuns
                                usuari.setId(document.getId());
                                usuari.setNom(getStringValue(userData, "nom"));
                                usuari.setCognoms(getStringValue(userData, "cognoms"));
                                usuari.setEmail(getStringValue(userData, "email"));
                                usuari.setPassword(getStringValue(userData, "password"));
                                usuari.setData_naixement(getStringValue(userData, "data_naixement"));
                                usuari.setStatus(status);
                                usuari.setUrlFoto(getStringValue(userData, "url_foto"));
                                usuari.setAssignatures(convertAssignaturesIds(userData.get("assignaturesIds")));

                                Log.d(TAG, "Usuari mapejat correctament: " + usuari.getNom());
                                emitter.onNext(usuari);
                                emitter.onComplete();

                            } catch (Exception e) {
                                Log.e(TAG, "Error durant el mapeig del usuari", e);
                                emitter.onError(new Exception("Error al processar les dades del usuari"));
                            }
                        })
                        .addOnFailureListener(error -> {
                            Log.e(TAG, "Error en la consulta", error);
                            emitter.onError(error);
                        })
        );
    }

    @Override
    public Observable<List<Usuari>> getAll() {
        final String TAG = "UserRepository";
        Log.d(TAG, "Iniciando obtención de todos los usuarios");

        return Observable.create(emitter ->
                db.collection(USERS_COLLECTION_NAME)
                        .get(Source.SERVER)
                        .addOnSuccessListener(querySnapshot -> {
                            List<Usuari> usuarios = new ArrayList<>();
                            int errores = 0;

                            for (DocumentSnapshot document : querySnapshot.getDocuments()) {
                                Map<String, Object> userData = null;

                                try {
                                    userData = document.getData();
                                    Usuari usuari = new Usuari();

                                    usuari.setId(document.getId());
                                    usuari.setStatus(getStringValue(userData, "status"));
                                    usuari.setNom(getStringValue(userData, "nom"));
                                    usuari.setCognoms(getStringValue(userData, "cognoms"));
                                    usuari.setEmail(getStringValue(userData, "email"));
                                    usuari.setPassword(getStringValue(userData, "password"));
                                    usuari.setData_naixement(getStringValue(userData,
                                            "data_naixement"));
                                    usuari.setUrlFoto(getStringValue(userData, "url_foto"));

                                    Log.d("UsuarioFoto", "Url? " + usuari.getUrl_foto());

                                    usuari.setAssignatures(convertAssignaturesIds(userData.get(
                                            "assignaturesIds")));

                                    if ("professor".equals(usuari.getStatus())) {
                                        Professor professor = new Professor();
                                        professor.setId(usuari.getId());
                                        professor.setStatus(usuari.getStatus());
                                        professor.setNom(usuari.getNom());
                                        professor.setCognoms(usuari.getCognoms());
                                        professor.setEmail(usuari.getEmail());
                                        professor.setPassword(usuari.getPassword());
                                        professor.setData_naixement(usuari.getData_naixement());
                                        professor.setUrlFoto(usuari.getUrlFoto());
                                        professor.setAssignatures(usuari.getAssignatures());
                                        professor.setDepartament(getStringValue(userData,
                                                "departament"));

                                        usuarios.add(professor);
                                    } else{
                                        Alumne alumne = new Alumne();
                                        alumne.setId(usuari.getId());
                                        alumne.setStatus(usuari.getStatus());
                                        alumne.setNom(usuari.getNom());
                                        alumne.setCognoms(usuari.getCognoms());
                                        alumne.setEmail(usuari.getEmail());
                                        alumne.setPassword(usuari.getPassword());
                                        alumne.setData_naixement(usuari.getData_naixement());
                                        alumne.setUrlFoto(usuari.getUrlFoto());
                                        alumne.setAssignatures(usuari.getAssignatures());
                                        alumne.setCurs(document.getLong("curs").intValue());

                                        usuarios.add(alumne);
                                    }

                                } catch (Exception e) {
                                    errores++;
                                    Log.e(TAG, "Error procesando documento " + document.getId(), e);
                                    if (userData != null) {
                                        Log.e(TAG, "Datos del usuario problemático: " + userData);
                                    } else {
                                        Log.e(TAG, "El documento no contenía datos");
                                    }
                                }
                            }

                            Log.d(TAG, "Proceso completado. " + usuarios.size() + " usuarios obtenidos, " + errores + " errores");
                            emitter.onNext(usuarios);
                            emitter.onComplete();
                        })
                        .addOnFailureListener(e -> {
                            Log.e(TAG, "Error al obtener usuarios", e);
                            emitter.onError(e);
                        })
        );
    }


    @Override
    public Single<List<Assignatura>> getAssignaturesForUser(String userId) {
        final String TAG = "UserRepository";

        if (userId == null || userId.isEmpty()) {
            return Single.error(new IllegalArgumentException("ID no puede ser nulo o vacío"));
        }

        Log.d(TAG, "Buscando asignaturas para usuario con ID: " + userId);

        return Single.create(emitter ->
                db.collection(USERS_COLLECTION_NAME)
                        .document(userId)
                        .get(Source.SERVER)
                        .addOnSuccessListener(document -> {
                            if (!document.exists()) {
                                Log.w(TAG, "Documento no existe");
                                emitter.onError(new Exception("Usuario no encontrado"));
                                return;
                            }

                            try {
                                Log.d(TAG, "Documento encontrado, procediendo a mapeo");

                                Object rawIds = document.get("assignaturesIds");
                                List<String> assignaturesIds = convertAssignaturesIds(rawIds);

                                if (assignaturesIds.isEmpty()) {
                                    emitter.onSuccess(new ArrayList<>());
                                    return;
                                }

                                AssignaturaFirestoreRepository assignaturaRepository = new AssignaturaFirestoreRepository();

                                // Crear una lista de Single<Assignatura>
                                List<Single<Assignatura>> singles = new ArrayList<>();
                                for (String id : assignaturesIds) {
                                    singles.add(assignaturaRepository.getById(id));
                                }

                                // Combinar todos los Single en uno solo que devuelva la lista
                                Single.zip(singles, objects -> {
                                    List<Assignatura> assignatures = new ArrayList<>();
                                    for (Object obj : objects) {
                                        assignatures.add((Assignatura) obj);
                                    }
                                    return assignatures;
                                }).subscribe(emitter::onSuccess, emitter::onError);

                            } catch (Exception e) {
                                Log.e(TAG, "Error durante el mapeo de las asignaturas", e);
                                emitter.onError(new Exception("Error al procesar los datos de las asignaturas"));
                            }
                        })
                        .addOnFailureListener(e -> {
                            Log.e(TAG, "Error en la consulta", e);
                            emitter.onError(e);
                        })
        );
    }
    @Override
    public Single<Assignatura> getAssignaturaByUserIdAndAssignaturaId(String userId, String assignaturaId) {
        final String TAG = "UserRepository";

        if (userId == null || userId.isEmpty() || assignaturaId == null || assignaturaId.isEmpty()) {
            return Single.error(new IllegalArgumentException("ID de usuario o asignatura no pueden ser nulos o vacíos"));
        }

        Log.d(TAG, "Buscando asignatura con ID de usuario: " + userId + " y ID de asignatura: " + assignaturaId);

        return Single.create(emitter ->
                db.collection(USERS_COLLECTION_NAME)
                        .document(userId)
                        .get(Source.SERVER)
                        .addOnSuccessListener(document -> {
                            if (!document.exists()) {
                                Log.w(TAG, "Documento de usuario no existe");
                                emitter.onError(new Exception("Usuario no encontrado"));
                                return;
                            }

                            try {
                                Log.d(TAG, "Documento de usuario encontrado, procediendo a mapeo");

                                // Obtenemos la lista de asignaturas del usuario
                                Object rawIds = document.get("assignaturesIds");
                                List<String> assignaturesIds = convertAssignaturesIds(rawIds);

                                // Si la lista de asignaturas no está vacía, buscamos la asignatura
                                if (assignaturesIds.isEmpty() || !assignaturesIds.contains(assignaturaId)) {
                                    emitter.onError(new Exception("Asignatura no encontrada en este usuario"));
                                    return;
                                }

                                // Si el ID de la asignatura está en la lista, la buscamos
                                AssignaturaFirestoreRepository assignaturaRepository = new AssignaturaFirestoreRepository();
                                assignaturaRepository.getById(assignaturaId)
                                        .subscribe(
                                                assignatura -> emitter.onSuccess(assignatura),
                                                throwable -> emitter.onError(new Exception("Error al obtener la asignatura"))
                                        );
                            } catch (Exception e) {
                                Log.e(TAG, "Error durante el mapeo de la asignatura", e);
                                emitter.onError(new Exception("Error al procesar los datos de la asignatura"));
                            }
                        })
                        .addOnFailureListener(e -> {
                            Log.e(TAG, "Error en la consulta", e);
                            emitter.onError(e);
                        })
        );
    }

    public Completable checkAndAddUser(String userId, Usuari user) {
        final String TAG = "FirestoreInit";

        if (userId == null || user == null) {
            return Completable.error(new IllegalArgumentException("El ID y el usuario no peden ser nulos"));
        }

        return Single.<DocumentSnapshot>create(emitter ->
                        db.collection(USERS_COLLECTION_NAME)
                                .document(userId)
                                .get()
                                .addOnSuccessListener(emitter::onSuccess)
                                .addOnFailureListener(emitter::onError)
                )
                .flatMapCompletable(documentSnapshot -> {
                    if (!documentSnapshot.exists()) {
                        Log.d(TAG, "Usuario " + user.getNom() + " no existe, agregando...");
                        return add(user)
                                .doOnSuccess(__ -> Log.d(TAG, "Usuario " + user.getNom() + " agregado"))
                                .doOnError(error -> Log.e(TAG, "Error agregando usuario " + user.getNom(), error))
                                .ignoreElement(); // Convertimos Single<Void> a Completable
                    } else {
                        Log.d(TAG, "Usuario " + user.getNom() + " ya existe");
                        return Completable.complete();
                    }
                });

    }

    public Single<Usuari> logIn(String email, String password) {
        final String TAG = "LogIn";

        if (email == null || password == null || email.isEmpty() || password.isEmpty()) {
            return Single.error(new IllegalArgumentException("Email i/o contrasenya buits"));
        }

        return Single.create(emitter -> {
            db.collection(USERS_COLLECTION_NAME).whereEqualTo("email", email)
                    .whereEqualTo("password", password).get(Source.SERVER)
                    .addOnSuccessListener(querySnapshot -> {
                        if(querySnapshot.isEmpty()) {
                            emitter.onError(new Exception("Email o contrasenya incorrectes"));
                            return;
                        }

                        DocumentSnapshot document = querySnapshot.getDocuments().get(0);
                        Map<String, Object> userData = document.getData();

                        try {
                            String status = getStringValue(userData, "status");

                            Usuari user;

                            if ("professor".equals(status)) {
                                Professor professor = new Professor();
                                professor.setDepartament(getStringValue(userData, "departament"));
                                user = professor;
                            } else {
                                Alumne alumne = new Alumne();
                                Long curs = document.getLong("curs");
                                alumne.setCurs(curs != null ? curs.intValue() : 1);
                                user = alumne;
                            }

                            user.setId(document.getId());
                            user.setNom(getStringValue(userData, "nom"));
                            user.setCognoms(getStringValue(userData, "cognoms"));
                            user.setEmail(getStringValue(userData, "email"));
                            user.setPassword(getStringValue(userData, "password"));
                            user.setData_naixement(getStringValue(userData, "data_naixement"));
                            user.setUrlFoto(getStringValue(userData, "url_foto"));
                            user.setStatus(status);
                            user.setAssignatures(convertAssignaturesIds(userData.get("assignaturesIds")));

                            Log.d(TAG, "Usuari logat amb èxit: " + user.getNom());
                            emitter.onSuccess(user);

                        } catch (Exception e) {
                            Log.e(TAG, "Error durant el mapeig del usuari", e);
                            emitter.onError(new Exception("Error al processar les dades del usuari"));
                        }
                    })
                    .addOnFailureListener(emitter::onError);
        });

    }

    @Override
    public Single<Integer> getCursAlumne(String id) {
        if (id == null || id.isEmpty()) {
            return Single.error(new IllegalArgumentException("ID d'usuari requerit"));
        }

        return Single.create(emitter -> {
            db.collection(USERS_COLLECTION_NAME)
                    .document(id)
                    .get()
                    .addOnSuccessListener(snapshot -> {
                        if (snapshot.exists()) {
                            Long cursLong = snapshot.getLong("curs");
                            if (cursLong != null) {
                                emitter.onSuccess(cursLong.intValue());
                            } else {
                                emitter.onError(new NoSuchElementException("El camp 'curs' no està disponible"));
                            }
                        } else {
                            emitter.onError(new NoSuchElementException("L'usuari no existeix"));
                        }
                    })
                    .addOnFailureListener(emitter::onError);
        });
    }
    @Override
    public Single<String> getDepartamentProfessor(String id) {
        if (id == null || id.isEmpty()) {
            return Single.error(new IllegalArgumentException("ID d'usuari requerit"));
        }

        return Single.create(emitter -> {
            db.collection(USERS_COLLECTION_NAME)
                    .document(id)
                    .get()
                    .addOnSuccessListener(snapshot -> {
                        if (snapshot.exists()) {
                            String depa = snapshot.getString("departament");
                            if (depa != null) {
                                emitter.onSuccess(depa);
                            } else {
                                emitter.onError(new NoSuchElementException("El camp 'departament' no està disponible"));
                            }
                        } else {
                            emitter.onError(new NoSuchElementException("L'usuari no existeix"));
                        }
                    })
                    .addOnFailureListener(emitter::onError);
        });
    }

    @Override
    public Completable updateContrassenya(String userId, String contrassenya) {
        return Completable.create(emitter -> {
            if (userId == null || contrassenya == null) {
                emitter.onError(new IllegalArgumentException("UserId o contrassenya no puede ser null"));
                return;
            }

            db.collection(USERS_COLLECTION_NAME)
                    .document(userId)
                    .update("password", contrassenya)
                    .addOnSuccessListener(aVoid -> emitter.onComplete())
                    .addOnFailureListener(emitter::onError);
        });
    }
    private String getStringValue(Map<String, Object> data, String key) {
        if (data.containsKey(key)) {
            Object value = data.get(key);
            return value != null ? value.toString() : null;
        }
        return null;
    }

    private int convertStatus(Object statusValue) {
        if (statusValue instanceof Integer) {
            return (Integer) statusValue;
        } else if (statusValue instanceof String) {
            try {
                return Integer.parseInt((String) statusValue);
            } catch (NumberFormatException e) {
                return 0;
            }
        } else if (statusValue instanceof Long) {
            return ((Long) statusValue).intValue();
        }
        return 0;
    } // Convertim l'status a int

    @SuppressWarnings("unchecked")
    private ArrayList<String> convertAssignaturesIds(Object assignaturesValue) {
        if (assignaturesValue instanceof ArrayList) {
            try {
                return (ArrayList<String>) assignaturesValue;
            } catch (ClassCastException e) {
                return new ArrayList<>();
            }
        }
        return new ArrayList<>();
    }
}