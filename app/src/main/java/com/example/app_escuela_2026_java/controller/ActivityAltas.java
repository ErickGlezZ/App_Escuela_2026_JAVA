
package com.example.app_escuela_2026_java.controller;

import android.app.Activity;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.app.DatePickerDialog;

import androidx.annotation.Nullable;

import com.example.app_escuela_2026_java.R;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;

public class ActivityAltas extends Activity {

    private static final String URL_API =
            "http://sistemaabcc-alumnos.atwebpages.com/api_php_mysql/api_mysql_altas.php";

    // Campos del formulario.
    private EditText txtNc;
    private EditText txtNombre;
    private EditText txtPrimerAp;
    private EditText txtSegundoAp;
    private EditText txtFechaNac;
    private EditText txtSemestre;
    private EditText txtCarrera;

    private Button btnRegistrar;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_altas);

        // Relacionar los campos de Java con los elementos XML.
        txtNc = findViewById(R.id.txtNc);
        txtNombre = findViewById(R.id.txtNombre);
        txtPrimerAp = findViewById(R.id.txtPrimerAp);
        txtSegundoAp = findViewById(R.id.txtSegundoAp);
        txtFechaNac = findViewById(R.id.txtFechaNac);
        txtSemestre = findViewById(R.id.txtSemestre);
        txtCarrera = findViewById(R.id.txtCarrera);

        btnRegistrar = findViewById(R.id.button);

        // Mostrar selector de fecha.
        txtFechaNac.setOnClickListener(v -> mostrarSelectorFecha());

    }

    // Selector de fecha de nacimiento.
    private void mostrarSelectorFecha() {

        Calendar calendario = Calendar.getInstance();

        int anio = calendario.get(Calendar.YEAR);
        int mes = calendario.get(Calendar.MONTH);
        int dia = calendario.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog selector = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {

                    String fecha = String.format(
                            java.util.Locale.US,
                            "%04d-%02d-%02d",
                            year,
                            month + 1,
                            dayOfMonth
                    );

                    txtFechaNac.setText(fecha);

                },
                anio,
                mes,
                dia
        );

        // No permitir fechas futuras.
        selector.getDatePicker().setMaxDate(
                System.currentTimeMillis()
        );

        selector.show();
    }

    // Registrar alumno.
    public void agregarAlumno(View v) {

        // Obtener los datos de la interfaz.
        String nc = txtNc.getText().toString().trim();
        String nombre = txtNombre.getText().toString().trim();
        String primerAp = txtPrimerAp.getText().toString().trim();
        String segundoAp = txtSegundoAp.getText().toString().trim();
        String fechaNac = txtFechaNac.getText().toString().trim();
        String semestre = txtSemestre.getText().toString().trim();
        String carrera = txtCarrera.getText().toString().trim();

        // Validar campos obligatorios.
        if (nc.isEmpty()) {
            txtNc.setError("Ingresa el número de control");
            txtNc.requestFocus();
            return;
        }

        if (nombre.isEmpty()) {
            txtNombre.setError("Ingresa el nombre");
            txtNombre.requestFocus();
            return;
        }

        if (primerAp.isEmpty()) {
            txtPrimerAp.setError("Ingresa el primer apellido");
            txtPrimerAp.requestFocus();
            return;
        }

        if (segundoAp.isEmpty()) {
            txtSegundoAp.setError("Ingresa el segundo apellido");
            txtSegundoAp.requestFocus();
            return;
        }

        if (fechaNac.isEmpty()) {
            txtFechaNac.setError("Selecciona la fecha de nacimiento");
            txtFechaNac.requestFocus();
            return;
        }

        if (semestre.isEmpty()) {
            txtSemestre.setError("Ingresa el semestre");
            txtSemestre.requestFocus();
            return;
        }

        if (carrera.isEmpty()) {
            txtCarrera.setError("Ingresa la carrera");
            txtCarrera.requestFocus();
            return;
        }

        // Comprobar conexión a Internet.
        ConnectivityManager cm =
                (ConnectivityManager) getSystemService(
                        Context.CONNECTIVITY_SERVICE
                );

        Network network = cm.getActiveNetwork();

        NetworkCapabilities capacidades =
                network != null ? cm.getNetworkCapabilities(network) : null;

        if (capacidades == null ||
                !capacidades.hasCapability(
                        NetworkCapabilities.NET_CAPABILITY_INTERNET
                )) {

            Toast.makeText(
                    this,
                    "No hay conexión a Internet.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Preparar los siete datos para la API.
        ArrayList<String> datos = new ArrayList<>();

        datos.add(nc);
        datos.add(nombre);
        datos.add(primerAp);
        datos.add(segundoAp);
        datos.add(fechaNac);
        datos.add(semestre);
        datos.add(carrera);

        // Evitar registros duplicados por múltiples pulsaciones.
        btnRegistrar.setEnabled(false);
        btnRegistrar.setText("REGISTRANDO...");

        // Enviar petición HTTP en segundo plano.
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

                        Log.i(
                                "ALTA",
                                "Alumno registrado correctamente."
                        );

                        // Limpiar formulario después del registro.
                        limpiarFormulario();

                    } else {

                        Log.e(
                                "ALTA",
                                "No se pudo registrar el alumno."
                        );

                    }

                    btnRegistrar.setEnabled(true);
                    btnRegistrar.setText("REGISTRAR ALUMNO");

                });

            } catch (Exception e) {

                Log.e("ERROR_API", "Error al registrar alumno", e);

                runOnUiThread(() -> {

                    Toast.makeText(
                            ActivityAltas.this,
                            "Error de conexión: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();

                    btnRegistrar.setEnabled(true);
                    btnRegistrar.setText("REGISTRAR ALUMNO");

                });

            }

        }).start();

    }

    // Limpiar los campos después de registrar.
    private void limpiarFormulario() {

        txtNc.setText("");
        txtNombre.setText("");
        txtPrimerAp.setText("");
        txtSegundoAp.setText("");
        txtFechaNac.setText("");
        txtSemestre.setText("");
        txtCarrera.setText("");

        txtNc.requestFocus();

    }

}
