package com.example.app_escuela_2026_java.controller;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.Nullable;

import com.example.app_escuela_2026_java.R;

public class ActivityMenu extends Activity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);
    }

    public void abrirActivities(View view){

        Intent i = null;
        if(view.getId() == R.id.btn_altas){
            i = new Intent(this, ActivityAltas.class);
        } else if (view.getId() == R.id.btn_bajas) {

        }else if (view.getId() == R.id.btn_cambios) {

        }else if (view.getId() == R.id.btn_consultas) {
            i = new Intent(this, ActivityConsultas.class);
        }
        startActivity(i);
    }

}
