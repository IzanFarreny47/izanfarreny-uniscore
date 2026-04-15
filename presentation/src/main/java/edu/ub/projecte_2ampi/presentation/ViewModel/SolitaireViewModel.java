package edu.ub.projecte_2ampi.presentation.ViewModel;


import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import edu.ub.projecte_2ampi.features.usecases.DrawCardUseCase;
import edu.ub.projecte_2ampi.features.usecases.MoveCardUseCase;
import edu.ub.projecte_2ampi.features.usecases.ResetGameUseCase;
import edu.ub.projecte_2ampi.features.usecases.getGameStateUseCase;
import edu.ub.projecte_2ampi.presentation.POS.CardPO;
import edu.ub.projecte_2ampi.presentation.POS.GameStatePO;
import edu.ub.projecte_2ampi.presentation.POS.mappers.DomainToPOMapperEE;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;
import io.reactivex.rxjava3.subjects.BehaviorSubject;
import io.reactivex.rxjava3.core.Observable;

import java.util.List;
public class SolitaireViewModel extends ViewModel {

    private final getGameStateUseCase getState;
    private final DrawCardUseCase drawCard;
    private final MoveCardUseCase moveCard;
    private final ResetGameUseCase resetGame;

    private final CompositeDisposable disposables = new CompositeDisposable();
    private final BehaviorSubject<GameStatePO> gameStateSubject = BehaviorSubject.create();

    public SolitaireViewModel(
            getGameStateUseCase getState,
            DrawCardUseCase drawCard,
            MoveCardUseCase moveCard,
            ResetGameUseCase resetGame) {
        this.getState = getState;
        this.drawCard = drawCard;
        this.moveCard = moveCard;
        this.resetGame = resetGame;
        loadInitialState();
    }

    private void loadInitialState() {
        disposables.add(
                getState.execute()
                        .subscribeOn(Schedulers.io())
                        .map(DomainToPOMapperEE::mapGameState)
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(gameStateSubject::onNext)
        );
    }

    public Observable<GameStatePO> getGameStateObservable() {
        return gameStateSubject.hide();
    }

    public void onDrawCard() {
        disposables.add(
                drawCard.execute()
                        .subscribeOn(Schedulers.io())
                        .map(DomainToPOMapperEE::mapGameState)
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(gameStateSubject::onNext)
        );
    }

    public void onMoveCard(int fromPile, int fromIndex, int toPile) {
        disposables.add(
                moveCard.execute(fromPile, fromIndex, toPile)
                        .subscribeOn(Schedulers.io())
                        .map(DomainToPOMapperEE::mapGameState)
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(gameStateSubject::onNext)
        );
    }

    public void onResetGame() {
        disposables.add(
                resetGame.execute()
                        .subscribeOn(Schedulers.io())
                        .map(DomainToPOMapperEE::mapGameState)
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(gameStateSubject::onNext)
        );
    }

    @Override
    protected void onCleared() {
        disposables.clear();
        super.onCleared();
    }
}