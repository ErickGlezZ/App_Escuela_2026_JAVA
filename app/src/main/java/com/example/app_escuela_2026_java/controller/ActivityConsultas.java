package com.example.app_escuela_2026_java.controller;

import android.app.Activity;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.app_escuela_2026_java.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class ActivityConsultas extends Activity {

    private static final String URL_API =
            "http://sistemaabcc-alumnos.atwebpages.com/api_php_mysql/api_mysql_consultas_filtro.php";

    private RecyclerView recyclerView;
    private AdaptadorRegistros adapter;
    private EditText cajaBusqueda;

    private final ArrayList<String> registros = new ArrayList<>();
    private final ArrayList<String> registrosOriginales = new ArrayList<>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_consultas);

        // Relacionar elementos de la interfaz.
        cajaBusqueda = findViewById(R.id.caja_busqueda);

        recyclerView = findViewById(R.id.recyclerview_alumnos);

        recyclerView.setHasFixedSize(true);

        recyclerView.setLayoutManager(
                new LinearLayoutManager(this)
        );

        // Crear adaptador.
        adapter = new AdaptadorRegistros(registros);

        recyclerView.setAdapter(adapter);

        // Configurar búsqueda.
        cajaBusqueda.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {

                filtrarRegistros(s.toString());

            }

            @Override
            public void afterTextChanged(Editable editable) {
            }

        });

        // Consultar alumnos al abrir la pantalla.
        consultarAlumnos();

    }

    // Consultar alumnos desde AwardSpace.
    private void consultarAlumnos() {

        new Thread(() -> {

            try {

                AnalizadorJSON analizadorJSON = new AnalizadorJSON();

                // Solicitud GET: no necesita enviar datos.
                JSONObject respuesta = analizadorJSON.peticionHTTP(
                        URL_API,
                        "GET",
                        null
                );

                // Obtener arreglo de alumnos.
                JSONArray datos = respuesta.getJSONArray("alumnos");

                ArrayList<String> listaTemporal = new ArrayList<>();

                Log.i("CONSULTA_API", datos.toString());

                for (int i = 0; i < datos.length(); i++) {

                    JSONObject alumno = datos.getJSONObject(i);

                    // Obtener los datos del alumno.
                    String nc = obtenerCampo(alumno, "nc", "Num_Control");
                    String nombre = obtenerCampo(alumno, "nombre", "n", "Nombre");
                    String primerAp = obtenerCampo(alumno, "primerAp", "Primer_Ap");
                    String segundoAp = obtenerCampo(alumno, "segundoAp", "Segundo_Ap");
                    String fechaNac = obtenerCampo(alumno, "fechaNac", "Fecha_Nac");
                    String semestre = obtenerCampo(alumno, "semestre", "Semestre");
                    String carrera = obtenerCampo(alumno, "carrera", "Carrera");

                    // Construir la información que se mostrará.
                    StringBuilder cadena = new StringBuilder();

                    cadena.append("Número de control: ").append(nc).append("\n");
                    cadena.append("Nombre: ").append(nombre).append("\n");
                    cadena.append("Primer apellido: ").append(primerAp).append("\n");
                    cadena.append("Segundo apellido: ").append(segundoAp).append("\n");
                    cadena.append("Fecha de nacimiento: ").append(fechaNac).append("\n");
                    cadena.append("Semestre: ").append(semestre).append("\n");
                    cadena.append("Carrera: ").append(carrera);

                    listaTemporal.add(cadena.toString());

                }

                runOnUiThread(() -> {

                    registros.clear();
                    registrosOriginales.clear();

                    registros.addAll(listaTemporal);
                    registrosOriginales.addAll(listaTemporal);

                    adapter.notifyDataSetChanged();

                    Toast.makeText(
                            ActivityConsultas.this,
                            "Alumnos encontrados: " + registros.size(),
                            Toast.LENGTH_SHORT
                    ).show();

                });

            } catch (Exception e) {

                Log.e(
                        "ERROR_CONSULTA",
                        "Error al consultar alumnos",
                        e
                );

                runOnUiThread(() -> Toast.makeText(
                        ActivityConsultas.this,
                        "Error al consultar: " + e.getMessage(),
                        Toast.LENGTH_LONG
                ).show());

            }

        }).start();

    }

    // Obtener un campo utilizando posibles nombres de la API.
    private String obtenerCampo(
            JSONObject alumno,
            String... nombres) {

        for (String nombre : nombres) {

            if (alumno.has(nombre) && !alumno.isNull(nombre)) {

                return alumno.optString(nombre, "");

            }

        }

        return "No disponible";
    }

    // Filtrar alumnos por cualquier dato mostrado.
    private void filtrarRegistros(String texto) {

        String busqueda = texto.toLowerCase().trim();

        registros.clear();

        if (busqueda.isEmpty()) {

            registros.addAll(registrosOriginales);

        } else {

            for (String registro : registrosOriginales) {

                if (registro.toLowerCase().contains(busqueda)) {

                    registros.add(registro);

                }

            }

        }

        adapter.notifyDataSetChanged();

    }

}


// ADAPTADOR DEL RECYCLERVIEW.


class AdaptadorRegistros extends RecyclerView.Adapter<AdaptadorRegistros.MyViewHolder> {

    private final ArrayList<String> datos;

    public AdaptadorRegistros(ArrayList<String> datos) {
        this.datos = datos;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.textview_recycleview, parent, false);

        return new MyViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {

        holder.textView.setText(datos.get(position));

    }

    @Override
    public int getItemCount() {
        return datos.size();
    }

    public static class MyViewHolder extends RecyclerView.ViewHolder {

        TextView textView;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);

            textView = itemView.findViewById(R.id.textView_registros);
        }
    }
}

