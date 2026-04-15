package edu.ub.projecte_2ampi;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;


import edu.ub.projecte_2ampi.data.repositories.AssignaturaFirestoreRepository;
import edu.ub.projecte_2ampi.data.repositories.ComentariFirestoreRepository;
import edu.ub.projecte_2ampi.data.repositories.PreguntesFirestoreRepository;
import edu.ub.projecte_2ampi.data.repositories.RelacioProfessorAssignaturaFirestoreRepository;
import edu.ub.projecte_2ampi.data.repositories.SolitaireRepositoryImpl;
import edu.ub.projecte_2ampi.data.repositories.UserFirestoreRepository;
import edu.ub.projecte_2ampi.data.repositories.ValoracioNumericaFirestoreRepository;
import edu.ub.projecte_2ampi.features.repository.AssignaturaRepository;
import edu.ub.projecte_2ampi.features.repository.ComentariRepository;
import edu.ub.projecte_2ampi.features.repository.PreguntesRepository;
import edu.ub.projecte_2ampi.features.repository.SolitaireRepository;
import edu.ub.projecte_2ampi.features.repository.UserRepository;

import edu.ub.projecte_2ampi.features.usecases.DrawCardUseCase;
import edu.ub.projecte_2ampi.features.usecases.GetLlistaValoracionsUseCase;
import edu.ub.projecte_2ampi.features.usecases.GetPreguntesForProfessors;
import edu.ub.projecte_2ampi.features.usecases.MoveCardUseCase;
import edu.ub.projecte_2ampi.features.usecases.ResetGameUseCase;
import edu.ub.projecte_2ampi.features.usecases.ValorarUnProfessorAmbComentariUseCase;
import edu.ub.projecte_2ampi.features.repository.ValoracioNumericaRepository;
import edu.ub.projecte_2ampi.features.usecases.ValorarUnaAssignaturaUseCase;
import edu.ub.projecte_2ampi.features.usecases.getComentarisByProfessorUseCase;
import edu.ub.projecte_2ampi.features.usecases.getCursUsuariUseCase;
import edu.ub.projecte_2ampi.features.usecases.GetPreguntesByAssignaturaUseCase;
import edu.ub.projecte_2ampi.features.usecases.getComentarisByAlumneIdUseCase;
import edu.ub.projecte_2ampi.features.usecases.getValoracioMitjaAssignaturaUseCase;
import edu.ub.projecte_2ampi.features.usecases.getValoracioMitjaClassesAssignaturaUseCase;
import edu.ub.projecte_2ampi.features.usecases.getValoracioMitjaMetodeAvaluacioAssignaturaUseCase;
import edu.ub.projecte_2ampi.features.usecases.getValoracioMitjaProfessorEnAssignaturaUseCase;
import edu.ub.projecte_2ampi.features.usecases.getValoracioProfessorUseCase;
import edu.ub.projecte_2ampi.features.usecases.implementations.DrawCardUseCaseImpl;
import edu.ub.projecte_2ampi.features.usecases.implementations.GetLlistaValoracionsUseCaseImpl;
import edu.ub.projecte_2ampi.features.usecases.implementations.GetPreguntesForProfessorsImpl;
import edu.ub.projecte_2ampi.features.usecases.implementations.GetProfessorsByAssignaturaUseCaseImpl;
import edu.ub.projecte_2ampi.features.usecases.GetUserByRolAndByAssignaturaUseCase;
import edu.ub.projecte_2ampi.features.usecases.GetProfessorsByAssignaturaUseCase;
import edu.ub.projecte_2ampi.features.usecases.LogInUseCase;
import edu.ub.projecte_2ampi.features.usecases.getAssignaturesForUserUseCase;
import edu.ub.projecte_2ampi.features.usecases.getAssignaturaForUserUseCase;
import edu.ub.projecte_2ampi.features.usecases.getByIdUseCase;
import edu.ub.projecte_2ampi.features.usecases.getByIdAssignaturaUseCase;
import edu.ub.projecte_2ampi.features.usecases.GetPreguntesByEvaluationMethodUseCase;
import edu.ub.projecte_2ampi.features.usecases.GetPreguntesByClasseUseCase;
import edu.ub.projecte_2ampi.features.usecases.GuardarValoracioUseCase;
import edu.ub.projecte_2ampi.features.usecases.canviarContrassenyaUseCase;
import edu.ub.projecte_2ampi.features.usecases.getGameStateUseCase;

import edu.ub.projecte_2ampi.features.usecases.implementations.GetUserByRolAndByAssignaturaUseCaseImpl;
import edu.ub.projecte_2ampi.features.usecases.implementations.MoveCardUseCaseImpl;
import edu.ub.projecte_2ampi.features.usecases.implementations.ResetGameUseCaseImpl;
import edu.ub.projecte_2ampi.features.usecases.implementations.getGameStateUseCaseImpl;
import edu.ub.projecte_2ampi.features.usecases.implementations.LogInUseCaseImpl;
import edu.ub.projecte_2ampi.features.usecases.implementations.ValorarUnProfessorAmbComentariUseCaseImpl;

import edu.ub.projecte_2ampi.features.usecases.implementations.ValorarUnaAssignaturaUseCaseImpl;
import edu.ub.projecte_2ampi.features.usecases.implementations.canviarContrassenyaUseCaseImpl;
import edu.ub.projecte_2ampi.features.usecases.implementations.getAssignaturaForUserUseCaseImpl;
import edu.ub.projecte_2ampi.features.usecases.implementations.getAssignaturesForUserUseCaseImpl;
import edu.ub.projecte_2ampi.features.usecases.implementations.getByIdAssignaturaUseCaseImpl;
import edu.ub.projecte_2ampi.features.usecases.implementations.getByIdUseCaseImpl;
import edu.ub.projecte_2ampi.features.usecases.implementations.getComentarisByAlumneIdUseCaseImpl;
import edu.ub.projecte_2ampi.features.usecases.implementations.getCursUsuariUseCaseImpl;
import edu.ub.projecte_2ampi.features.usecases.implementations.getDepartamentByIdUseCaseImpl;
import edu.ub.projecte_2ampi.features.usecases.implementations.GetPreguntesByAssignaturaUseCaseImpl;
import edu.ub.projecte_2ampi.features.usecases.implementations.GetPreguntesByClasseUseCaseImpl;
import edu.ub.projecte_2ampi.features.usecases.implementations.GetPreguntesByEvaluationMethodUseCaseImpl;
import edu.ub.projecte_2ampi.features.usecases.implementations.GuardarValoracioUseCaseImpl;
import edu.ub.projecte_2ampi.features.usecases.implementations.getComentarisByProfessorUseCaseImpl;
import edu.ub.projecte_2ampi.features.usecases.getDepartamentByIdUseCase;

import edu.ub.projecte_2ampi.features.usecases.implementations.getValoracioMitjaAssignaturaUseCaseImpl;
import edu.ub.projecte_2ampi.features.usecases.implementations.getValoracioMitjaClassesAssignaturaUseCaseImpl;
import edu.ub.projecte_2ampi.features.usecases.implementations.getValoracioMitjaMetodeAvaluacioAssignaturaUseCaseImpl;
import edu.ub.projecte_2ampi.features.usecases.implementations.getValoracioMitjaProfessorEnAssignaturaUseCaseImpl;
import edu.ub.projecte_2ampi.features.usecases.implementations.getValoracioProfessorUseCaseImpl;
import edu.ub.projecte_2ampi.presentation.ViewModel.AssignaturaProfessorViewModel;
import edu.ub.projecte_2ampi.presentation.ViewModel.AssignaturaViewModel;
import edu.ub.projecte_2ampi.presentation.ViewModel.CanviarContrassenyaViewModel;
import edu.ub.projecte_2ampi.presentation.ViewModel.EstadistiquesViewModel;
import edu.ub.projecte_2ampi.presentation.ViewModel.LoginViewModel;
import edu.ub.projecte_2ampi.presentation.ViewModel.MainViewModel;
import edu.ub.projecte_2ampi.presentation.ViewModel.RuletaAssignaturesViewModel;
import edu.ub.projecte_2ampi.presentation.ViewModel.SolitaireViewModel;
import edu.ub.projecte_2ampi.presentation.ViewModel.UsuariPerfilActivityViewModel;
import edu.ub.projecte_2ampi.presentation.ViewModel.ValoracioAssignaturesViewModel;
import edu.ub.projecte_2ampi.presentation.ViewModel.ValoracioClasseViewModel;
import edu.ub.projecte_2ampi.presentation.ViewModel.ValoracioEvaluationMethodViewModel;
import edu.ub.projecte_2ampi.presentation.ViewModel.ValoracioProfessorsViewModel;

public class AppContainer {
    private final Application application;

    /* Dependency injection */
    /* Repositories */
    private final UserRepository userRepo = new UserFirestoreRepository();
    private final AssignaturaRepository assignaturaRepo = new AssignaturaFirestoreRepository();
    private final RelacioProfessorAssignaturaFirestoreRepository
            relacioProfAssRepo = new RelacioProfessorAssignaturaFirestoreRepository();
    private final PreguntesRepository preguntesRepo = new PreguntesFirestoreRepository();
    private final ValoracioNumericaRepository valoracioRepo =
            new ValoracioNumericaFirestoreRepository();

    private final ComentariRepository comentariRepo =
            new ComentariFirestoreRepository();
    private final SolitaireRepository solitaireRepository = new SolitaireRepositoryImpl();

    /* Use Cases */
    private final getAssignaturesForUserUseCase fetchAssignaturesForUserUseCase =
            new getAssignaturesForUserUseCaseImpl(userRepo);
    private final getAssignaturaForUserUseCase fetchAssignaturaForUserUseCase = new getAssignaturaForUserUseCaseImpl(userRepo);
    private final LogInUseCase loginUseCase = new LogInUseCaseImpl(userRepo);

    private final getDepartamentByIdUseCase getDepartamentByIdUseCase = new getDepartamentByIdUseCaseImpl(userRepo);
    private final getByIdUseCase getByIdUseCase = new getByIdUseCaseImpl(userRepo);
    private final GetPreguntesByClasseUseCase getPreguntesByClasseUseCase =
            new GetPreguntesByClasseUseCaseImpl(preguntesRepo);
    private final getByIdAssignaturaUseCase getByIdAssignaturaUseCase =
            new getByIdAssignaturaUseCaseImpl(assignaturaRepo);
    private final GetUserByRolAndByAssignaturaUseCase
            getUserByRolAndByAssignaturaUseCase =
            new GetUserByRolAndByAssignaturaUseCaseImpl(relacioProfAssRepo);
    private final GetProfessorsByAssignaturaUseCase getProfessorsByAssignaturaUseCase =
            new GetProfessorsByAssignaturaUseCaseImpl(userRepo);
    private final GetPreguntesByEvaluationMethodUseCase
            getPreguntesByEvaluationMethodUseCase =
            new GetPreguntesByEvaluationMethodUseCaseImpl(preguntesRepo);

    private final GetPreguntesByAssignaturaUseCase
            getPreguntesByAssignaturaUseCase =
            new GetPreguntesByAssignaturaUseCaseImpl(preguntesRepo);

    private final GetLlistaValoracionsUseCase getLlistaValoracionsUseCase =
            new GetLlistaValoracionsUseCaseImpl(valoracioRepo);

    private final GetProfessorsByAssignaturaUseCase getProfessorByAssignaturaUseCase = new GetProfessorsByAssignaturaUseCaseImpl(userRepo);
    private final getComentarisByProfessorUseCase getComentarisByProfessorUseCase = new getComentarisByProfessorUseCaseImpl(comentariRepo);
    private final getComentarisByAlumneIdUseCase getComentarisByAlumneIdUseCase = new getComentarisByAlumneIdUseCaseImpl(comentariRepo);
    private final GuardarValoracioUseCase guardarValoracioUseCase =
            new GuardarValoracioUseCaseImpl(valoracioRepo);
    private final ValorarUnProfessorAmbComentariUseCase valorarUnProfessorAmbComentariUseCase =
            new ValorarUnProfessorAmbComentariUseCaseImpl(comentariRepo);
    private final GetPreguntesForProfessors getPreguntesForProfessors =
            new GetPreguntesForProfessorsImpl(preguntesRepo);

    private final ValorarUnaAssignaturaUseCase valorarUnaAssignaturaUseCase =
            new ValorarUnaAssignaturaUseCaseImpl(valoracioRepo);

    private final getValoracioMitjaAssignaturaUseCase getValoracioMitjaAssignaturaUseCase =
            new getValoracioMitjaAssignaturaUseCaseImpl(valoracioRepo);
    private final getValoracioMitjaClassesAssignaturaUseCase getValoracioMitjaClassesAssignaturaUseCase =
            new getValoracioMitjaClassesAssignaturaUseCaseImpl(valoracioRepo);
    private final getValoracioProfessorUseCase getValoracioProfessorUseCaseImpl =
            new getValoracioProfessorUseCaseImpl(valoracioRepo);

    private final getValoracioMitjaMetodeAvaluacioAssignaturaUseCase
            getValoracioMitjaMetodeAvaluacioAssignaturaUseCase =
            new getValoracioMitjaMetodeAvaluacioAssignaturaUseCaseImpl(valoracioRepo);
    private final getValoracioMitjaProfessorEnAssignaturaUseCase
            getValoracioMitjaProfessorEnAssignaturaUseCase =
            new getValoracioMitjaProfessorEnAssignaturaUseCaseImpl(valoracioRepo);

    private final getCursUsuariUseCase getCursUsuariUseCase =
            new getCursUsuariUseCaseImpl(userRepo);
    private final canviarContrassenyaUseCase canviarContrassenyaUseCase =
            new canviarContrassenyaUseCaseImpl(userRepo);
    private final DrawCardUseCase DrawCardUseCase =
            new DrawCardUseCaseImpl(solitaireRepository);
    private final getGameStateUseCase getGameStateUseCase =
            new getGameStateUseCaseImpl(solitaireRepository);
    private final MoveCardUseCase MoveCardUseCase =
            new MoveCardUseCaseImpl(solitaireRepository);
    private final ResetGameUseCase ResetGameUseCase =
            new ResetGameUseCaseImpl(solitaireRepository);

    /* ViewModelFactory */
    public ViewModelFactory viewModelFactory = new ViewModelFactory(this);

    public static class ViewModelFactory implements ViewModelProvider.Factory{
        private final AppContainer appContainer;

        public ViewModelFactory(AppContainer appContainer) {
            this.appContainer = appContainer;
        }

        @SuppressWarnings("unchecked")
        @NonNull
        @Override
        public <T extends ViewModel> T create(Class<T> modelClass) {
            if(modelClass.isAssignableFrom(LoginViewModel.class)){
                return (T) new LoginViewModel(appContainer.loginUseCase);
            } else if (modelClass.isAssignableFrom(MainViewModel.class)) {
                return (T) new MainViewModel(appContainer.fetchAssignaturesForUserUseCase,
                        appContainer.getByIdUseCase);
            }else if (modelClass.isAssignableFrom(AssignaturaViewModel.class)){
                return (T) new AssignaturaViewModel(appContainer.getByIdAssignaturaUseCase,
                        appContainer.getProfessorsByAssignaturaUseCase,
                        appContainer.getByIdUseCase);
            }else if(modelClass.isAssignableFrom(ValoracioEvaluationMethodViewModel.class)){
                return (T) new ValoracioEvaluationMethodViewModel(
                        appContainer.getUserByRolAndByAssignaturaUseCase,
                        appContainer.getByIdUseCase,
                        appContainer.getPreguntesByEvaluationMethodUseCase,
                        appContainer.guardarValoracioUseCase,
                        appContainer.getByIdAssignaturaUseCase);
            }else if(modelClass.isAssignableFrom(ValoracioProfessorsViewModel.class)){
                return (T) new ValoracioProfessorsViewModel(
                        appContainer.getPreguntesForProfessors,
                        appContainer.getProfessorByAssignaturaUseCase,
                        appContainer.guardarValoracioUseCase,
                        appContainer.valorarUnProfessorAmbComentariUseCase,
                        appContainer.getByIdUseCase);
            }
            else if(modelClass.isAssignableFrom(ValoracioAssignaturesViewModel.class)){
                return (T) new ValoracioAssignaturesViewModel(
                        appContainer.valorarUnaAssignaturaUseCase,
                        appContainer.getUserByRolAndByAssignaturaUseCase,
                        appContainer.getByIdUseCase,
                        appContainer.guardarValoracioUseCase,
                        appContainer.getPreguntesByAssignaturaUseCase
                        );

            }
            else if(modelClass.isAssignableFrom(ValoracioClasseViewModel.class)){
                return (T) new ValoracioClasseViewModel(
                        appContainer.getUserByRolAndByAssignaturaUseCase,
                        appContainer.getByIdUseCase,
                        appContainer.getPreguntesByClasseUseCase,
                        appContainer.guardarValoracioUseCase,
                        appContainer.getByIdAssignaturaUseCase
                );
            }
            else if(modelClass.isAssignableFrom(AssignaturaProfessorViewModel.class)){
                return (T) new AssignaturaProfessorViewModel(
                        appContainer.getByIdAssignaturaUseCase,
                        appContainer.getProfessorsByAssignaturaUseCase,
                        appContainer.getByIdUseCase,
                        appContainer.getValoracioMitjaAssignaturaUseCase,
                        appContainer.getValoracioMitjaClassesAssignaturaUseCase,
                        appContainer.getValoracioMitjaMetodeAvaluacioAssignaturaUseCase,
                        appContainer.getValoracioMitjaProfessorEnAssignaturaUseCase
                );
            }else if(modelClass.isAssignableFrom(UsuariPerfilActivityViewModel.class)){
                return (T) new UsuariPerfilActivityViewModel(

                        appContainer.getByIdUseCase,
                        appContainer.fetchAssignaturesForUserUseCase,
                        appContainer.getCursUsuariUseCase,
                        appContainer.getComentarisByProfessorUseCase,
                        appContainer.fetchAssignaturaForUserUseCase,
                        appContainer.getValoracioProfessorUseCaseImpl,
                        appContainer.getDepartamentByIdUseCase,
                        appContainer.getComentarisByAlumneIdUseCase

                );
            }else if(modelClass.isAssignableFrom(CanviarContrassenyaViewModel.class)){
                return (T) new CanviarContrassenyaViewModel(
                        appContainer.getByIdUseCase,
                        appContainer.canviarContrassenyaUseCase
                );
            }else if(modelClass.isAssignableFrom(RuletaAssignaturesViewModel.class)) {
                return (T) new RuletaAssignaturesViewModel(
                        appContainer.fetchAssignaturesForUserUseCase
                );
            }else if(modelClass.isAssignableFrom(SolitaireViewModel.class)) {
                return (T) new SolitaireViewModel(
                        appContainer.getGameStateUseCase,
                        appContainer.DrawCardUseCase,
                        appContainer.MoveCardUseCase,
                        appContainer.ResetGameUseCase
                );
            }else if(modelClass.isAssignableFrom(EstadistiquesViewModel.class)){
                return (T) new EstadistiquesViewModel(
                        appContainer.getLlistaValoracionsUseCase,
                        appContainer.getPreguntesByAssignaturaUseCase,
                        appContainer.getPreguntesByClasseUseCase,
                        appContainer.getPreguntesByEvaluationMethodUseCase
                );
            }
            throw new IllegalArgumentException("ViewModel Not Found");
        }
    }

    public AppContainer(Application application){
        this.application = application;
    }
    public Application getApplication() {
        return application;
    }
}
