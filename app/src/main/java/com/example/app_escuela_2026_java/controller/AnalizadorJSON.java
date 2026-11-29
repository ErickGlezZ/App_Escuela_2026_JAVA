
package com.example.app_escuela_2026_java.controller;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class AnalizadorJSON {

    public JSONObject peticionHTTP(
            String direccionUrl,
            String metodo,
            ArrayList<String> datos) {

        if (datos == null || datos.size() != 7) {
            throw new IllegalArgumentException(
                    "Se necesitan exactamente 7 campos del alumno."
            );
        }

        String cadenaJSON;

        try {

            JSONObject objeto = new JSONObject();

            // Los nombres deben coincidir con los que recibe PHP.
            objeto.put("nc", datos.get(0));
            objeto.put("nombre", datos.get(1));
            objeto.put("primerAp", datos.get(2));
            objeto.put("segundoAp", datos.get(3));
            objeto.put("fechaNac", datos.get(4));
            objeto.put("semestre", datos.get(5));
            objeto.put("carrera", datos.get(6));

            cadenaJSON = objeto.toString();

        } catch (JSONException e) {

            throw new RuntimeException(
                    "Error al construir el JSON.",
                    e
            );
        }

        HttpURLConnection conexion = null;

        try {

            URL url = new URL(direccionUrl);

            conexion = (HttpURLConnection) url.openConnection();

            conexion.setRequestMethod(metodo);
            conexion.setDoOutput(true);

            conexion.setConnectTimeout(15000);
            conexion.setReadTimeout(15000);

            conexion.setRequestProperty(
                    "Content-Type",
                    "application/json; charset=UTF-8"
            );

            conexion.setRequestProperty(
                    "Accept",
                    "application/json"
            );

            byte[] datosJSON =
                    cadenaJSON.getBytes(StandardCharsets.UTF_8);

            conexion.setFixedLengthStreamingMode(datosJSON.length);

            // ENVIAR JSON AL SERVIDOR.

            try (OutputStream os = conexion.getOutputStream()) {

                os.write(datosJSON);
                os.flush();

            }

            // RECIBIR RESPUESTA DEL SERVIDOR.

            int codigoRespuesta = conexion.getResponseCode();

            InputStream is;

            if (codigoRespuesta >= 200 && codigoRespuesta < 300) {

                is = new BufferedInputStream(
                        conexion.getInputStream()
                );

            } else {

                is = conexion.getErrorStream();

            }

            if (is == null) {

                throw new IOException(
                        "El servidor no devolvió contenido. HTTP: "
                                + codigoRespuesta
                );

            }

            StringBuilder cadena = new StringBuilder();

            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(is, StandardCharsets.UTF_8))) {

                String fila;

                while ((fila = br.readLine()) != null) {
                    cadena.append(fila);
                }

            }

            String respuesta = cadena.toString();

            if (respuesta.trim().isEmpty()) {

                throw new IOException(
                        "El servidor devolvió una respuesta vacía. HTTP: "
                                + codigoRespuesta
                );

            }

            // También procesamos los JSON de error (HTTP 400, 500, etc.).
            JSONObject jsonObject = new JSONObject(respuesta);

            if (codigoRespuesta < 200 || codigoRespuesta >= 300) {

                jsonObject.put("_httpCode", codigoRespuesta);

            }

            return jsonObject;

        } catch (IOException | JSONException e) {

            throw new RuntimeException(
                    "Error en petición HTTP: " + e.getMessage(),
                    e
            );

        } finally {

            if (conexion != null) {
                conexion.disconnect();
            }

        }
    }
}
