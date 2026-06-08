package com.example.myapplication;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.List;
import java.util.Locale;

public class TorneioAdapter extends ArrayAdapter<Torneio> {
    private Context context;
    private List<Torneio> torneios;

    public TorneioAdapter(Context context, List<Torneio> torneios) {
        super(context, 0, torneios);
        this.context = context;
        this.torneios = torneios;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(android.R.layout.simple_list_item_2, parent, false);
        }

        Torneio torneio = torneios.get(position);
        TextView text1 = convertView.findViewById(android.R.id.text1);
        TextView text2 = convertView.findViewById(android.R.id.text2);

        DateTimeFormatter formatadorLocalizado = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(Locale.getDefault());
        String dataFormatada = torneio.getDataInicio().format(formatadorLocalizado);

        String nomeModalidade = AppDatabase.getInstance(context).modalidadeDao().getNomePorId(torneio.getModalidadeId());

        text1.setText(torneio.getNome() + " (" + torneio.getCategoria() + ")");
        text2.setText(nomeModalidade + " | " + dataFormatada + " | Grupo: " + torneio.getFaseGrupos());

        return convertView;
    }
}