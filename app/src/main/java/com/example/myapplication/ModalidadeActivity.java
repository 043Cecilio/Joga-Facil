package com.example.myapplication;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class ModalidadeActivity extends AppCompatActivity {

    private EditText editTextNome;
    private Button btnSalvar;
    private ListView listViewMod;

    private AppDatabase db;
    private List<Modalidade> listaModalidades;
    private ArrayAdapter<Modalidade> adapter;
    private Modalidade modalidadeEmEdicao = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_modalidade);


        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        db = AppDatabase.getInstance(this);

        editTextNome = findViewById(R.id.editTextNomeModalidade);
        btnSalvar = findViewById(R.id.btnSalvarModalidade);
        listViewMod = findViewById(R.id.listViewModalidades);


        atualizarLista();


        btnSalvar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String nome = editTextNome.getText().toString().trim();

                if (nome.isEmpty()) {
                    Toast.makeText(ModalidadeActivity.this, R.string.toast_error_modality_empty, Toast.LENGTH_SHORT).show();
                    return;
                }

                if (modalidadeEmEdicao == null) {
                    Modalidade novaModalidade = new Modalidade(nome);

                    new Thread(() -> {
                        db.modalidadeDao().insert(novaModalidade);
                        runOnUiThread(() -> {
                            editTextNome.setText("");
                            atualizarLista();
                        });
                    }).start();

                } else {

                    modalidadeEmEdicao.setNome(nome);

                    new Thread(() -> {
                        db.modalidadeDao().update(modalidadeEmEdicao);
                        runOnUiThread(() -> {
                            modalidadeEmEdicao = null;
                            btnSalvar.setText(R.string.btn_ok);
                            editTextNome.setText("");
                            atualizarLista();
                        });
                    }).start();
                }
            }
        });


        listViewMod.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                modalidadeEmEdicao = listaModalidades.get(position);
                editTextNome.setText(modalidadeEmEdicao.getNome());
                btnSalvar.setText("Atualizar"); // Altera o texto do botão temporariamente
            }
        });


        listViewMod.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                final Modalidade modalidadeSelecionada = listaModalidades.get(position);

                new AlertDialog.Builder(ModalidadeActivity.this)
                        .setTitle(R.string.dialog_delete_title)
                        .setMessage(R.string.dialog_delete_message)
                        .setPositiveButton(R.string.yes, (dialog, which) -> {
                            new Thread(() -> {
                                db.modalidadeDao().delete(modalidadeSelecionada);
                                runOnUiThread(() -> {
                                    Toast.makeText(ModalidadeActivity.this, R.string.toast_deleted, Toast.LENGTH_SHORT).show();
                                    atualizarLista();
                                });
                            }).start();
                        })
                        .setNegativeButton(R.string.no, null)
                        .show();

                return true;
            }
        });
    }

    private void atualizarLista() {
        new Thread(() -> {
            listaModalidades = db.modalidadeDao().getAll();
            runOnUiThread(() -> {
                adapter = new ArrayAdapter<>(ModalidadeActivity.this, android.R.layout.simple_list_item_1, listaModalidades);
                listViewMod.setAdapter(adapter);
            });
        }).start();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}