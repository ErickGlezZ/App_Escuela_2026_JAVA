package com.example.app_escuela_2026_java.controller;

import android.app.Activity;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.app_escuela_2026_java.R;
import com.example.app_escuela_2026_java.controller.AnalizadorJSON;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;



public class ActivityConsultas extends Activity {

    RecyclerView recyclerView;
    RecyclerView.Adapter adapter;
    RecyclerView.LayoutManager layoutManager;

    EditText cajaBusqueda;

    static ArrayList registros = new ArrayList();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_consultas);

        cajaBusqueda = findViewById(R.id.caja_busqueda);
        cajaBusqueda.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable editable) {

            }

            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                Toast.makeText(getBaseContext(), cajaBusqueda.getText().toString(),
                        Toast.LENGTH_LONG).show();

            }
        });

        recyclerView = findViewById(R.id.recyclerview_alumnos);
        recyclerView.setHasFixedSize(true);

        layoutManager = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(layoutManager);

        registros.clear();

        new Thread(new Runnable() {
            @Override
            public void run() {

                String url = "http://10.0.2.2:8888/Semestre_Ago_Dic_2026/Practicas_PHP_(Backend)/App_ABCC_Escolares/api_php_mysql/api_mysql_consultas.php";

                String metodo = "POST";

                AnalizadorJSON analizadorJSON = new AnalizadorJSON();
                JSONObject jsonObject = analizadorJSON.peticionHTTP(url, metodo);

                try {
                    JSONArray datos = jsonObject.getJSONArray("alumnos");

                    Log.i("MSJ=>",datos.toString());


                    for (int i=0; i<datos.length(); i++){
                        StringBuilder cadena = new StringBuilder();
                        cadena.append(datos.getJSONObject(i).getString("nc") + " | " +
                                datos.getJSONObject(i).getString("n"));

                        ActivityConsultas.registros.add(cadena);
                    }


                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            adapter = new AdaptadorRegistros(registros);

                            recyclerView.setAdapter(adapter);
                        }
                    });

                } catch (JSONException e) {
                    e.printStackTrace();
                }

            }
        }).start();



    }
}


class AdaptadorRegistros extends RecyclerView.Adapter<AdaptadorRegistros.MyViewHolder>{
    private ArrayList datos;
    public AdaptadorRegistros(ArrayList datos){
        this.datos = datos;
    }
    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        TextView textView = (TextView) LayoutInflater.from(parent.getContext()).inflate(R.layout.textview_recycleview, parent, false);
        MyViewHolder myViewHolder = new MyViewHolder(textView);
        return myViewHolder;
    }
    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        //holder.textView.setText((Integer) datos.get(position));
        holder.textView.setText((CharSequence) datos.get(position));
    }
    @Override
    public int getItemCount() {
        return datos.size();
    }
    //clase INTERNA
    public static class MyViewHolder extends RecyclerView.ViewHolder{
        public TextView textView;
        public MyViewHolder(TextView t){
            super(t);
            textView = t;
        }
    }
}//Clase AdaptadorRegistros