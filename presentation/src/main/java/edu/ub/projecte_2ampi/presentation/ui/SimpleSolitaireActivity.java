package edu.ub.projecte_2ampi.presentation.ui;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;
import androidx.appcompat.app.AppCompatActivity;

import edu.ub.projecte_2ampi.MyApplication;
import edu.ub.projecte_2ampi.R;
import edu.ub.projecte_2ampi.databinding.ActivitySolitaireSimpleBinding;
import edu.ub.projecte_2ampi.presentation.POS.CardPO;
import edu.ub.projecte_2ampi.presentation.POS.GameStatePO;
import edu.ub.projecte_2ampi.presentation.ViewModel.SolitaireViewModel;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;

import java.util.List;

public class SimpleSolitaireActivity extends AppCompatActivity {
    private ActivitySolitaireSimpleBinding binding;
    private SolitaireViewModel viewModel;
    private CompositeDisposable disposables = new CompositeDisposable();
    private int selectedIndex = -1;
    private int selectedFromPile = -2;
    private CardPO selectedCard = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySolitaireSimpleBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(
                this,
                ((MyApplication) getApplication()).getViewModelFactory()
        ).get(SolitaireViewModel.class);

        disposables.add(
                viewModel.getGameStateObservable()
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(this::render,
                                throwable -> {
                                    Log.e("Solitaire", "Error en renderizado", throwable);
                                    Toast.makeText(this, "ERROR: " + throwable.getMessage(), Toast.LENGTH_SHORT).show();
                                })
        );

        binding.drawButton.setOnClickListener(v -> viewModel.onDrawCard());

        binding.drawButton.setBackgroundColor(Color.parseColor("#001100"));

        binding.resetButton.setOnClickListener(v -> viewModel.onResetGame());

        binding.resetButton.setBackgroundColor(Color.parseColor("#001100"));


    }

    private void render(GameStatePO state) {
        // Actualizar info del mazo
        binding.textDrawPile.setText("Mazo: " + state.getDrawPile().size() + " cartas");
        binding.textDrawPile.setTextColor(Color.BLACK);

        // Actualizar info del descarte
        int discardSize = state.getDiscardPile().size();
        if (discardSize > 0) {
            CardPO topCard = state.getDiscardPile().get(discardSize - 1);
            binding.textDiscardPile.setText(topCard.getText());

            binding.textDiscardPile.setBackgroundColor(Color.parseColor("#666666"));

            binding.textDiscardPile.setTextColor(topCard.isRed() ? Color.RED : Color.BLACK);

            binding.textDiscardPile.setOnClickListener(v -> {
                if (selectedCard == null) {
                    selectedCard = topCard;
                    selectedIndex = discardSize - 1;
                    selectedFromPile = -1; // viene del descarte
                    binding.textDiscardPile.setBackgroundColor(Color.YELLOW);
                } else {

                    viewModel.onMoveCard(selectedFromPile, selectedIndex, 0);
                    resetSelection();
                }
            });
        } else {
            binding.textDiscardPile.setText(" ");
            binding.textDiscardPile.setBackgroundColor(Color.parseColor("#999999"));
            binding.textDiscardPile.setOnClickListener(null);
        }

        // Mostrar el tableau completo (7 pilas)
        LinearLayout tableauLayout = binding.tableauLayout;
        tableauLayout.removeAllViews();

        List<List<CardPO>> tableau = state.getTableau();
        if (tableau.isEmpty()) return;

        // Crear una fila horizontal para las 7 pilas
        tableauLayout.setOrientation(LinearLayout.HORIZONTAL);

        // Altura máxima para cada carta basada en la altura del tableauLayout dividida entre 13
        int maxCardsInPile = 13;
        int cardHeight = tableauLayout.getHeight() > 0 ? tableauLayout.getHeight() / maxCardsInPile : 100; // fallback 100px

        for (int pileIndex = 0; pileIndex < tableau.size(); pileIndex++) {
            List<CardPO> pile = tableau.get(pileIndex);

            LinearLayout pileLayout = new LinearLayout(this);
            pileLayout.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.MATCH_PARENT, 1f
            );
            pileLayout.setLayoutParams(layoutParams);
            pileLayout.setPadding(4, 0, 4, 0);

            if (pile.isEmpty()) {
                // Aquí creamos un botón visible para pila vacía
                Button emptyButton = new Button(this);
                emptyButton.setText("Vacío");
                emptyButton.setBackgroundColor(Color.GRAY);
                emptyButton.setTextColor(Color.WHITE);

                int finalPileIndex = pileIndex;
                emptyButton.setOnClickListener(v -> {
                    if (selectedCard != null) {
                        viewModel.onMoveCard(selectedFromPile, selectedIndex, finalPileIndex);
                        resetSelection();
                    }
                });

                pileLayout.addView(emptyButton);

            } else {
                for (int cardIndex = 0; cardIndex < pile.size(); cardIndex++) {
                    CardPO card = pile.get(cardIndex);
                    
                    Button button = new Button(this);
                    int width = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 80, getResources().getDisplayMetrics());
                    int height = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 120, getResources().getDisplayMetrics());
                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(width, height);
                    button.setLayoutParams(params);

                    if (card.isFaceUp()) {
                        button.setText(card.getText());

                        button.setBackgroundResource(0); // quita imagen si la había
                        button.setBackgroundColor(Color.parseColor("#666666"));
                        button.setTextColor(card.isRed() ? Color.RED : Color.BLACK);
                    } else {
                        button.setText("");
                        button.setBackgroundResource(R.drawable.cardbehindpng);

                    }
                    LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            cardHeight
                    );
                    cardParams.setMargins(8, 8, 8, 8); // margen en todos lados

                    button.setLayoutParams(cardParams);

                    int finalPileIndex = pileIndex;
                    int finalCardIndex = cardIndex;

                    button.setOnClickListener(v -> {
                        if (selectedCard == null) {
                            selectedCard = card;
                            selectedIndex = finalCardIndex;
                            selectedFromPile = finalPileIndex;
                            button.setBackgroundColor(Color.YELLOW);
                        } else {
                            viewModel.onMoveCard(selectedFromPile, selectedIndex, finalPileIndex);
                            resetSelection();
                        }
                    });

                    pileLayout.addView(button);
                }
            }
            tableauLayout.addView(pileLayout);
        }

        // Renderizado de fundaciones igual que antes
        LinearLayout foundationLayout = binding.foundationLayout;
        foundationLayout.removeAllViews();

        List<List<CardPO>> foundations = state.getFoundations();
        for (int i = 0; i < foundations.size(); i++) {
            List<CardPO> pile = foundations.get(i);

            Button pileView = new Button(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            );
            params.setMargins(8, 8, 8, 8);  // margenes izquierda y derecha para separar
            pileView.setLayoutParams(params);

            if (pile.isEmpty()) {
                pileView.setText("Vacío");
                pileView.setBackgroundColor(Color.parseColor("#999999"));
            } else {
                CardPO topCard = pile.get(pile.size() - 1);
                pileView.setText(topCard.getText());
                pileView.setBackgroundColor(Color.parseColor("#666666"));
                pileView.setTextColor(topCard.isRed() ? Color.RED : Color.BLACK);
            }

            int finalFoundationIndex = i;
            pileView.setOnClickListener(v -> {
                if (selectedCard != null) {
                    viewModel.onMoveCard(selectedFromPile, selectedIndex, 100 + finalFoundationIndex);
                    resetSelection();
                }
            });

            foundationLayout.addView(pileView);
        }
    }


    private void resetSelection() {
        selectedCard = null;
        selectedIndex = -1;
        selectedFromPile = -2;
    }

    @Override
    protected void onDestroy() {
        disposables.clear();
        super.onDestroy();
    }
}
