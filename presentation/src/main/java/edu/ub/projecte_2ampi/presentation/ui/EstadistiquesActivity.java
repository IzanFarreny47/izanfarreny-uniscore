package edu.ub.projecte_2ampi.presentation.ui;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.pdf.PdfDocument;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.View;
import android.widget.ScrollView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.github.mikephil.charting.charts.HorizontalBarChart;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Map;

import edu.ub.projecte_2ampi.MyApplication;
import edu.ub.projecte_2ampi.databinding.ActivityEstadistiquesBinding;
import edu.ub.projecte_2ampi.domain.valueObjects.TipusValoracio;
import edu.ub.projecte_2ampi.presentation.POS.PreguntaPO;
import edu.ub.projecte_2ampi.presentation.POS.ValoracioNumericaPO;
import edu.ub.projecte_2ampi.presentation.ViewModel.EstadistiquesViewModel;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.disposables.CompositeDisposable;

public class EstadistiquesActivity extends AppCompatActivity {
    private EstadistiquesViewModel estadistiquesViewModel;
    private final CompositeDisposable disposables = new CompositeDisposable();
    private ActivityEstadistiquesBinding binding;

    // Atributs
    private String client_id;
    private String assignatura_id;
    private String nom_assignatura;
    private String nom_professor;

    // Llistes de valoracions
    private ArrayList<ValoracioNumericaPO> valoracionsAssignatura = new ArrayList<>();
    private ArrayList<ValoracioNumericaPO> valoracionsTeoria = new ArrayList<>();
    private ArrayList<ValoracioNumericaPO> valoracionsProblemes = new ArrayList<>();
    private ArrayList<ValoracioNumericaPO> valoracionsLaboratori = new ArrayList<>();
    private ArrayList<ValoracioNumericaPO> valoracions1rParcial = new ArrayList<>();
    private ArrayList<ValoracioNumericaPO> valoracions2nParcial = new ArrayList<>();
    private ArrayList<ValoracioNumericaPO> valoracionsProjecte = new ArrayList<>();

    private Map<TipusValoracio, Map<Integer, List<Integer>>> OrdenacioPreguntes = new HashMap<>();
    private Map<TipusValoracio, Map<Integer, List<PreguntaPO>>> MapaPreguntes = new HashMap<>();

    // Gràfiques
    HorizontalBarChart mpHorizontalBarChartAssignatura;
    HorizontalBarChart mpHorizontalBarChartTeoria;
    HorizontalBarChart mpHorizontalBarChartProblemes;
    HorizontalBarChart mpHorizontalBarChartLaboratori;
    HorizontalBarChart mpHorizontalBarChart1rParcial;
    HorizontalBarChart mpHorizontalBarChart2nParcial;
    HorizontalBarChart mpHorizontalBarChartProjecte;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEstadistiquesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Recuperar información del intent
        this.client_id = getIntent().getStringExtra("CLIENT_ID");
        this.assignatura_id = getIntent().getStringExtra("ASSIGNATURA_ID");
        this.nom_assignatura = getIntent().getStringExtra("NOM_ASSIGNATURA");
        this.nom_professor = getIntent().getStringExtra("NOM_PROFESSOR");

        // Configurar la vista
        initViewModel();
        observeViewModel();
    }



    private void initEstadistiques(){
        // Inicialitzem els atributs de la vista
        mpHorizontalBarChartAssignatura = binding.GraficaAssignatura;
        mpHorizontalBarChartTeoria = binding.GraficaClasseTeoria;
        mpHorizontalBarChartProblemes = binding.GraficaClasseProblemes;
        mpHorizontalBarChartLaboratori = binding.GraficaClasseLaboratori;
        mpHorizontalBarChart1rParcial = binding.Grafica1rParcial;
        mpHorizontalBarChart2nParcial = binding.Grafica2nParcial;
        mpHorizontalBarChartProjecte = binding.GraficaProjecte;

        // Escrivim les estadístiques
        String text;
        text = estadistiques(valoracionsAssignatura);
        binding.estadistiquesAssignatura.setText(text);

        text = estadistiques(valoracionsTeoria);
        binding.estadistiquesClasseTeoria.setText(text);

        text = estadistiques(valoracionsProblemes);
        binding.estadistiquesClasseProblemes.setText(text);

        text = estadistiques(valoracionsLaboratori);
        binding.estadistiquesClasseLaboratori.setText(text);

        text = estadistiques(valoracions1rParcial);
        binding.estadistiques1rParcial.setText(text);

        text = estadistiques(valoracions2nParcial);
        binding.estadistiques2nParcial.setText(text);

        text = estadistiques(valoracionsProjecte);
        binding.estadistiquesProjecte.setText(text);

        ordenaDataICreaCharts(0.9f, 10);
    }

    private void ordenaDataICreaCharts(float count, float rang){
        // Valoracions Assignatura
        List<BarEntry> entriesAssignatura = calcularMitjanesPerBatch(valoracionsAssignatura, 0, TipusValoracio.ASSIGNATURA);
        BarDataSet setAssignatura = new BarDataSet(entriesAssignatura, "Valoracions Assignatura");
        BarData dataAssignatura = new BarData(setAssignatura);
        dataAssignatura.setBarWidth(count);
        mpHorizontalBarChartAssignatura.getAxisLeft().setAxisMaximum(rang);
        mpHorizontalBarChartAssignatura.setData(dataAssignatura);
        mpHorizontalBarChartAssignatura.invalidate(); // Actualitzar la gràfica

        // Valoracions Teoria
        List<BarEntry> entriesTeoria = calcularMitjanesPerBatch(valoracionsTeoria, 1, TipusValoracio.CLASSE);
        BarDataSet setTeoria = new BarDataSet(entriesTeoria, "Valoracions Teoria");
        BarData dataTeoria = new BarData(setTeoria);
        dataTeoria.setBarWidth(count);
        mpHorizontalBarChartTeoria.getAxisLeft().setAxisMaximum(rang);
        mpHorizontalBarChartTeoria.setData(dataTeoria);
        mpHorizontalBarChartTeoria.invalidate(); // Actualitzar la gràfica

        // Valoracions Problemes
        List<BarEntry> entriesProblemes = calcularMitjanesPerBatch(valoracionsProblemes, 2, TipusValoracio.CLASSE);
        BarDataSet setProblemes = new BarDataSet(entriesProblemes, "Valoracions Problemes");
        BarData dataProblemes = new BarData(setProblemes);
        dataProblemes.setBarWidth(count);
        mpHorizontalBarChartProblemes.getAxisLeft().setAxisMaximum(rang);
        mpHorizontalBarChartProblemes.setData(dataProblemes);
        mpHorizontalBarChartProblemes.invalidate(); // Actualitzar la gràfica

        // Valoracions Laboratori
        List<BarEntry> entriesLaboratori = calcularMitjanesPerBatch(valoracionsLaboratori, 3, TipusValoracio.CLASSE);
        BarDataSet setLaboratori = new BarDataSet(entriesLaboratori, "Valoracions Laboratori");
        BarData dataLaboratori = new BarData(setLaboratori);
        dataLaboratori.setBarWidth(count);
        mpHorizontalBarChartLaboratori.getAxisLeft().setAxisMaximum(rang);
        mpHorizontalBarChartLaboratori.setData(dataLaboratori);
        mpHorizontalBarChartLaboratori.invalidate(); // Actualitzar la gràfica

        // Valoracions 1r Parcial
        List<BarEntry> entries1rParcial = calcularMitjanesPerBatch(valoracions1rParcial, 1, TipusValoracio.METODE_AVALUACIO);
        BarDataSet set1rParcial = new BarDataSet(entries1rParcial, "Valoracions 1r Parcial");
        BarData data1rParcial = new BarData(set1rParcial);
        data1rParcial.setBarWidth(count);
        mpHorizontalBarChart1rParcial.getAxisLeft().setAxisMaximum(rang);
        mpHorizontalBarChart1rParcial.setData(data1rParcial);
        mpHorizontalBarChart1rParcial.invalidate(); // Actualitzar la gràfica

        // Valoracions 2n Parcial
        List<BarEntry> entries2nParcial = calcularMitjanesPerBatch(valoracions2nParcial, 2, TipusValoracio.METODE_AVALUACIO);
        BarDataSet set2nParcial = new BarDataSet(entries2nParcial, "Valoracions 2n Parcial");
        BarData data2nParcial = new BarData(set2nParcial);
        data2nParcial.setBarWidth(count);
        mpHorizontalBarChart2nParcial.getAxisLeft().setAxisMaximum(rang);
        mpHorizontalBarChart2nParcial.setData(data2nParcial);
        mpHorizontalBarChart2nParcial.invalidate(); // Actualitzar la gràfica

        // Valoracions Projecte
        List<BarEntry> entriesProjecte = calcularMitjanesPerBatch(valoracionsProjecte, 3, TipusValoracio.METODE_AVALUACIO);
        BarDataSet setProjecte = new BarDataSet(entriesProjecte, "Valoracions Projecte");
        BarData dataProjecte = new BarData(setProjecte);
        dataProjecte.setBarWidth(count);
        mpHorizontalBarChartProjecte.getAxisLeft().setAxisMaximum(rang);
        mpHorizontalBarChartProjecte.setData(dataProjecte);
        mpHorizontalBarChartProjecte.invalidate(); // Actualitzar la gràfica
    }

    private List<BarEntry> calcularMitjanesPerBatch(List<ValoracioNumericaPO> experiments,
                                                    int subtipus, TipusValoracio tipusValoracio) {
        // Pas 1: Agrupar les valoracions per ID de pregunta
        Map<Integer, List<Float>> groupedExperiments = new HashMap<>();
        for (ValoracioNumericaPO experiment : experiments) {
            groupedExperiments
                    .computeIfAbsent((int) Integer.parseInt(experiment.getId_pregunta()),
                            k -> new ArrayList<>())
                    .add((float) experiment.getValoracio());

            // Mirem si ja hem afegit el tipusValoracio
            if (!OrdenacioPreguntes.containsKey(tipusValoracio)) {
                OrdenacioPreguntes.put(tipusValoracio, new HashMap<>());
            }

            // Obtenim el mapa intern per al tipusValoracio
            Map<Integer, List<Integer>> innerMap = OrdenacioPreguntes.get(tipusValoracio);

            // Comprovem si ja existeix una entrada per al subtipus
            if (innerMap != null) {
                if (!innerMap.containsKey(subtipus)) {
                    innerMap.put(subtipus, new ArrayList<>());
                    // Afegim l'ID de la pregunta al subtipus corresponent
                    List<Integer> values = innerMap.get(subtipus);
                    values.add(Integer.parseInt(experiment.getId_pregunta()));
                }
            } else {
                Log.e("Error", "innerMap is null");
            }
        }

        // Pas 2: Calcular la mitjana per cada grup
        List<BarEntry> means = new ArrayList<>();
        int i = 1;
        for (Map.Entry<Integer, List<Float>> entry : groupedExperiments.entrySet()) {
            List<Float> values = entry.getValue();
            float mean = estadistiquesViewModel.calcularMitjana(values);
            means.add(new BarEntry(i, mean));
            i++;
        }

        // Pas 3: Ordenar les mitjanes per ID de pregunta
        return means;
    }

    private void initViewModel() {
        this.estadistiquesViewModel = new ViewModelProvider(
                this,
                ((MyApplication) getApplication()).getViewModelFactory())
                .get(EstadistiquesViewModel.class);
        estadistiquesViewModel.setIdAssignatura(this.assignatura_id);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            initBottons();
        }
    }

    private String estadistiques(ArrayList<ValoracioNumericaPO> valoracions) {
        float mitjana;
        float mediana;
        float desviacio_tipica;

        // Estadístiques de l'Assignatura
        mitjana = estadistiquesViewModel.calcularMitjana(extractXValues(valoracions));
        mediana = estadistiquesViewModel.calcularMediana(extractXValues(valoracions));
        if (mediana == 0.0f){
            Log.d("EstadistiquesActivity", "Llista buida --> mediana = 0.0f");
        }
        desviacio_tipica = estadistiquesViewModel.calcularDesviacioEstandar(
                extractXValues(valoracions), mitjana);
        String text = "Mitjana: " + mitjana + "\nMediana: " + mediana + "\nDesviació Estàndard: "
                + desviacio_tipica;
        return text;
    }

    private List<Float> extractXValues(List<ValoracioNumericaPO> valoracions) {
        List<Float> xValues = new ArrayList<>();
        for (ValoracioNumericaPO valoracio : valoracions) {
            xValues.add((float) valoracio.getValoracio());
        }
        return xValues;
    }

    private void observeViewModel() {
        Completable allDataLoaded = Completable.mergeArray(
                estadistiquesViewModel.getValoracionsAssignatura()
                        .observeOn(AndroidSchedulers.mainThread())
                        .doOnNext(valoracions -> {
                            // Update valoracionsAssignatura list
                            valoracionsAssignatura.addAll(valoracions);
                        })
                        .ignoreElements(),

                estadistiquesViewModel.getValoracionsMetodes()
                        .observeOn(AndroidSchedulers.mainThread())
                        .doOnNext(valoracions -> {
                            // Update valoracions1rParcial, valoracions2nParcial, valoracionsProjecte lists
                            for (ValoracioNumericaPO valoracio : valoracions) {
                                if (valoracio.getSubtipus() == 1) {
                                    valoracions1rParcial.add(valoracio);
                                } else if (valoracio.getSubtipus() == 2) {
                                    valoracions2nParcial.add(valoracio);
                                } else if (valoracio.getSubtipus() == 3) {
                                    valoracionsProjecte.add(valoracio);
                                }
                            }
                        })
                        .ignoreElements(),

                estadistiquesViewModel.getValoracionsClasse()
                        .observeOn(AndroidSchedulers.mainThread())
                        .doOnNext(valoracions -> {
                            // Update valoracionsTeoria, valoracionsProblemes, valoracionsLaboratori lists
                            for (ValoracioNumericaPO valoracio : valoracions) {
                                if (valoracio.getSubtipus() == 1) {
                                    valoracionsTeoria.add(valoracio);
                                } else if (valoracio.getSubtipus() == 2) {
                                    valoracionsProblemes.add(valoracio);
                                } else if (valoracio.getSubtipus() == 3) {
                                    valoracionsLaboratori.add(valoracio);
                                }
                            }
                        })
                        .ignoreElements()
        );
        // D'aquesta manera obliguem a que totes les dades es carreguin abans d'inicialitzar les gràfiques
        disposables.add(
                allDataLoaded
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(() -> {
                            initEstadistiques();
                            checkPermissionAndInitButtons();
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                initBottons();
                            }
                        }, this::showError)
        );
    }

    private void checkPermissionAndInitButtons(){
        // Comprovar si tenim permís per escriure en emmagatzematge extern
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 1);
            } else {
                initBottons();
            }
        } else {
            initBottons();
        }
    }

    public void initBottons(){
        binding.botoDescarregar.setOnClickListener(v->descarrga());
    }

    public void descarrga(){
        ScrollView scrollView = binding.getRoot();
        View content = scrollView.getChildAt(0); // Obtenemos la vista interna

        // Medimos la vista con altura y anchura especificadas
        int width = content.getWidth();
        int height = content.getHeight();

        if (width == 0 || height == 0) {
            content.measure(
                    View.MeasureSpec.makeMeasureSpec(scrollView.getWidth(), View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            width = content.getMeasuredWidth();
            height = content.getMeasuredHeight();
            content.layout(0, 0, width, height);
        }

        // Creamos el bitmap con todo el contenido
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        content.draw(canvas);

        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(width, height, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);

        Canvas pdfCanvas = page.getCanvas();
        pdfCanvas.drawBitmap(bitmap, 0, 0, null);

        document.finishPage(page);

        String fileName = "Estadistiques_Valoracions.pdf";
        File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        File file = new File(downloadsDir, fileName);

        try {
            FileOutputStream fos = new FileOutputStream(file);
            document.writeTo(fos);
            document.close();
            fos.close();
            Toast.makeText(this, "PDF guardado en Descargas", Toast.LENGTH_LONG).show();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al guardar el PDF", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        disposables.clear();
        super.onDestroy();
    }

    private void showError(Throwable error) {
        Log.e("AssignaturaProfActivity", "Error: " + error.getMessage());
    }

    private void hideLoading() {
        Log.d("AssignaturaProfActivity", "Loading finished");
    }

    private void showLoading() {
        Log.d("AssignaturaProfActivity", "Loading started");
    }
}
