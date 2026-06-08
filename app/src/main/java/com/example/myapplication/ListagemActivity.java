package com.example.myapplication;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.ActionMode;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class ListagemActivity extends AppCompatActivity {

    private ListView listViewTorneios;
    private List<Torneio> listaTorneios;
    private TorneioAdapter adapter;
    private ActionMode actionMode;
    private int posicaoSelecionada;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_listagem);

        db = AppDatabase.getInstance(this);
        listViewTorneios = findViewById(R.id.listViewTorneios);

        atualizarLista();

        listViewTorneios.setOnItemLongClickListener((parent, view, position, id) -> {
            if (actionMode != null) return false;
            posicaoSelecionada = position;
            actionMode = startActionMode(actionModeCallback);
            view.setSelected(true);
            return true;
        });
    }

    private void atualizarLista() {
        new Thread(() -> {
            listaTorneios = db.torneioDao().getAll();
            runOnUiThread(() -> {
                adapter = new TorneioAdapter(this, listaTorneios);
                listViewTorneios.setAdapter(adapter);
            });
        }).start();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_listagem, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.menu_adicionar) {
            Intent intent = new Intent(this, MainActivity.class);
            startActivityForResult(intent, 100);
            return true;
        } else if (id == R.id.menu_modalidades) {
            Intent intent = new Intent(this, ModalidadeActivity.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.menu_configuracoes) {
            abrirJanelaConfiguracoes();
            return true;
        } else if (id == R.id.menu_sobre) {
            startActivity(new Intent(this, SobreActivity.class));
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void abrirJanelaConfiguracoes() {
        SharedPreferences prefs = getSharedPreferences("ConfigApp", MODE_PRIVATE);
        boolean sugerirPreenchimento = prefs.getBoolean("sugerir_preenchimento", false);

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(getString(R.string.dialog_settings_title));

        String[] opcoes = { getString(R.string.dialog_suggest_filling) };
        boolean[] checados = { sugerirPreenchimento };

        builder.setMultiChoiceItems(opcoes, checados, (dialog, which, isChecked) -> {
            checados[which] = isChecked;
        });

        builder.setPositiveButton(getString(R.string.btn_ok), (dialog, which) -> {
            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean("sugerir_preenchimento", checados[0]);
            editor.apply();
            Toast.makeText(this, getString(R.string.toast_settings_saved), Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton(getString(R.string.btn_cancel), null);
        builder.show();
    }

    private ActionMode.Callback actionModeCallback = new ActionMode.Callback() {
        @Override
        public boolean onCreateActionMode(ActionMode mode, Menu menu) {
            mode.getMenuInflater().inflate(R.menu.menu_contextual, menu);
            mode.setTitle(getString(R.string.context_menu_title));
            return true;
        }

        @Override
        public boolean onPrepareActionMode(ActionMode mode, Menu menu) { return false; }

        @Override
        public boolean onActionItemClicked(ActionMode mode, MenuItem item) {
            int id = item.getItemId();
            Torneio torneio = listaTorneios.get(posicaoSelecionada);

            if (id == R.id.menu_editar) {
                Intent intent = new Intent(ListagemActivity.this, MainActivity.class);
                intent.putExtra("id_torneio", torneio.getId());
                intent.putExtra("nome", torneio.getNome());
                intent.putExtra("faseGrupos", torneio.getFaseGrupos());
                intent.putExtra("dataInicio", torneio.getDataInicio().toString());
                intent.putExtra("modalidadeId", torneio.getModalidadeId());
                startActivityForResult(intent, 200);
                mode.finish();
                return true;
            } else if (id == R.id.menu_excluir) {

                new AlertDialog.Builder(ListagemActivity.this)
                        .setTitle(getString(R.string.dialog_delete_title))
                        .setMessage(getString(R.string.dialog_delete_message))
                        .setPositiveButton(getString(R.string.yes), (dialog, which) -> {
                            new Thread(() -> {
                                db.torneioDao().delete(torneio);
                                runOnUiThread(() -> {
                                    atualizarLista();
                                    Toast.makeText(ListagemActivity.this, getString(R.string.toast_deleted), Toast.LENGTH_SHORT).show();
                                });
                            }).start();
                        })
                        .setNegativeButton(getString(R.string.no), null)
                        .show();
                mode.finish();
                return true;
            }
            return false;
        }

        @Override
        public void onDestroyActionMode(ActionMode mode) { actionMode = null; }
    };

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            atualizarLista();
        }
    }
}