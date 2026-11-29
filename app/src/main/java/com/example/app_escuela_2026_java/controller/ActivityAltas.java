package com.example.app_escuela_2026_java.controller;

import android.app.Activity;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.annotation.Nullable;

import com.example.app_escuela_2026_java.R;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class ActivityAltas extends Activity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState){

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_altas);
    }

    public void agregarAlumno(View v){

        AnalizadorJSON analizadorJSON = new AnalizadorJSON();
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);

        Network network = cm.getActiveNetwork();

        if (network != null && cm.getNetworkCapabilities(cm.getActiveNetwork()) != null){
        //http:\\localhost\Practicas_PHP_(Backend)\App_ABCC_Escolares\api_php_mysql\api_mysql_altas.php
            String url = "http://10.0.2.2:80, 443/Practicas_PHP_(Backend)/App_ABCC_Escolares/api_php_mysql/api_mysql_altas.php";
            String metodo = "POST";
            ArrayList datos = new ArrayList();


            datos.add("100");
            datos.add("C3PO");
            datos.add("-");
            datos.add("-");
            datos.add("2000-10-10");
            datos.add("1");
            datos.add("ISC");

            new Thread(new Runnable() {
                @Override
                public void run() {

                    try {

                        JSONObject jsonObject = analizadorJSON.peticionHTTP(url, metodo, datos);

                        boolean resultado = jsonObject.getBoolean("alta");

                        if (resultado) {
                            Log.i("MSJ=>", "Alumno registrado exitosamente");
                        } else {
                            Log.i("MSJ=>", "No se pudo registrar el alumno");
                        }

                    } catch (Exception e) {

                        Log.e("ERROR_API", "Error al registrar alumno", e);

                    }

                }
            }).start();


        }else {
            Log.e("MSJ=>", "Error en conectividad WIFI");
        }
    }
}
