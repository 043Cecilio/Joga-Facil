package com.example.myapplication;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText editTextNomeTorneio;
    private Spinner spinnerModalidade;
    private TextView textViewDataSelecionada;
    private Button btnSelecionarData;
    private CheckBox cbFaseGrupos;

    private AppDatabase db;
    private List<Modalidade> listaModalidades;
    private LocalDate dataSelecionada = LocalDate.now();
    private int idTorneioEdicao = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        db = AppDatabase.getInstance(this);

        editTextNomeTorneio = findViewById(R.id.editTextNomeTorneio);
        spinnerModalidade = findViewById(R.id.spinnerModalidade);
        textViewDataSelecionada = findViewById(R.id.textViewDataSelecionada);
        btnSelecionarData = findViewById(R.id.btnSelecionarData);
        cbFaseGrupos = findViewById(R.id.cbFaseGrupos);


        carregarModalidades();
        atualizarLabelData();

        btnSelecionarData.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                dataSelecionada = LocalDate.of(year, month + 1, dayOfMonth);
                atualizarLabelData();
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });

        Intent intent = getIntent();
        if (intent.hasExtra("id_torneio")) {
            idTorneioEdicao = intent.getIntExtra("id_torneio", -1);
            editTextNomeTorneio.setText(intent.getStringExtra("nome"));
            cbFaseGrupos.setChecked("Sim".equalsIgnoreCase(intent.getStringExtra("faseGrupos")) || "Yes".equalsIgnoreCase(intent.getStringExtra("faseGrupos")));
            dataSelecionada = LocalDate.parse(intent.getStringExtra("dataInicio"));
            atualizarLabelData();

            int idMod = intent.getIntExtra("modalidadeId", -1);
            for (int i = 0; i < listaModalidades.size(); i++) {
                if (listaModalidades.get(i).getId() == idMod) {
                    spinnerModalidade.setSelection(i);
                    break;
                }
            }
        } else {
            SharedPreferences prefs = getSharedPreferences("ConfigApp", MODE_PRIVATE);
            if (prefs.getBoolean("sugerir_preenchimento", false)) {
                editTextNomeTorneio.setText(getString(R.string.default_tournament_name));
            }
        }
    }

    private void carregarModalidades() {
        listaModalidades = db.modalidadeDao().getAll();

        if (listaModalidades == null || listaModalidades.isEmpty()) {
            db.modalidadeDao().insert(new Modalidade("Futebol"));
            db.modalidadeDao().insert(new Modalidade("Basquete"));
            db.modalidadeDao().insert(new Modalidade("Vôlei"));
            listaModalidades = db.modalidadeDao().getAll();
        }

        ArrayAdapter<Modalidade> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, listaModalidades);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerModalidade.setAdapter(adapter);
    }

    private void atualizarLabelData() {
        DateTimeFormatter formatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(Locale.getDefault());
        textViewDataSelecionada.setText(getString(R.string.label_date) + " " + dataSelecionada.format(formatter));
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_cadastro, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == android.R.id.home) {
            finish();
            return true;
        }

        if (id == R.id.menu_limpar) {
            editTextNomeTorneio.setText("");
            cbFaseGrupos.setChecked(false);
            dataSelecionada = LocalDate.now();
            atualizarLabelData();
            Toast.makeText(this, getString(R.string.toast_cleared), Toast.LENGTH_SHORT).show();
            return true;
        }

        if (id == R.id.menu_salvar) {
            String nome = editTextNomeTorneio.getText().toString().trim();
            if (nome.isEmpty()) {
                Toast.makeText(this, getString(R.string.toast_error_name), Toast.LENGTH_SHORT).show();
                return true;
            }
            if (spinnerModalidade.getSelectedItem() == null) {
                Toast.makeText(this, "Cadastre uma modalidade antes!", Toast.LENGTH_SHORT).show();
                return true;
            }

            Modalidade modSelecionada = (Modalidade) spinnerModalidade.getSelectedItem();
            String faseG = cbFaseGrupos.isChecked() ? getString(R.string.yes) : getString(R.string.no);

            if (idTorneioEdicao == -1) {
                Torneio t = new Torneio(nome, "Adulto", faseG, dataSelecionada, modSelecionada.getId());
                db.torneioDao().insert(t);
            } else {
                Torneio t = new Torneio(nome, "Adulto", faseG, dataSelecionada, modSelecionada.getId());
                t.setId(idTorneioEdicao);
                db.torneioDao().update(t);
            }

            setResult(RESULT_OK);
            finish();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}