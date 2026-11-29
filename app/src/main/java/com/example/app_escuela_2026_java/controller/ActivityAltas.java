package com.example.app_escuela_2026_java.controller;

import android.app.Activity;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.example.app_escuela_2026_java.R;

import org.json.JSONObject;

import java.util.ArrayList;

public class ActivityAltas extends Activity {

    // Dirección pública de la API en AwardSpace.
    private static final String URL_API =
            "https://sistemaabcc-alumnos.atwebpages.com/api_php_mysql/api_mysql_altas.php";
            //http://sistemaabcc-alumnos.atwebpages.com/api_php_mysql/api_mysql_altas.php

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_altas);
    }

    public void agregarAlumno(View v) {

        ConnectivityManager cm =
                (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);

        Network network = cm.getActiveNetwork();

        NetworkCapabilities capacidades =
                network != null ? cm.getNetworkCapabilities(network) : null;

        if (capacidades == null ||
                !capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {

            Toast.makeText(
                    this,
                    "No hay conexión a Internet.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Datos de prueba. Posteriormente los obtendremos
        // directamente de los campos del formulario.
        ArrayList<String> datos = new ArrayList<>();

        datos.add("100");          // nc
        datos.add("C3PO");         // nombre
        datos.add("Prueba");       // primerAp
        datos.add("Android");      // segundoAp
        datos.add("2000-10-10");   // fechaNac
        datos.add("1");            // semestre
        datos.add("ISC");           // carrera

        new Thread(() -> {

            try {

                AnalizadorJSON analizadorJSON = new AnalizadorJSON();

                JSONObject respuesta = analizadorJSON.peticionHTTP(
                        URL_API,
                        "POST",
                        datos
                );

                boolean resultado = respuesta.getBoolean("alta");

                String mensaje = respuesta.optString(
                        "mensaje",
                        "El servidor no proporcionó un mensaje."
                );

                Log.i("RESPUESTA_API", respuesta.toString());

                runOnUiThread(() -> {

                    Toast.makeText(
                            ActivityAltas.this,
                            mensaje,
                            Toast.LENGTH_LONG
                    ).show();

                    if (resultado) {
                        Log.i("ALTA", "Alumno registrado correctamente.");
                    } else {
                        Log.e("ALTA", "No se pudo registrar el alumno.");
                    }

                });

            } catch (Exception e) {

                Log.e("ERROR_API", "Error al registrar alumno", e);

                runOnUiThread(() -> Toast.makeText(
                        ActivityAltas.this,
                        "Error de conexión: " + e.getMessage(),
                        Toast.LENGTH_LONG
                ).show());

            }

        }).start();
    }
}
