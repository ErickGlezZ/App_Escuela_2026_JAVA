
package com.example.app_escuela_2026_java.controller;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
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

    private JSONObject jsonObject;

    public JSONObject peticionHTTP(String direccionUrl, String metodo, ArrayList<String> datos) {

        String cadenaJSON;

        try {
            JSONObject objeto = new JSONObject();

            objeto.put("numControl", datos.get(0));
            objeto.put("nombre", datos.get(1));
            objeto.put("primerAp", datos.get(2));
            objeto.put("segundoAp", datos.get(3));
            objeto.put("fechaNac", datos.get(4));
            objeto.put("semestre", datos.get(5));
            objeto.put("carrera", datos.get(6));

            cadenaJSON = objeto.toString();

        } catch (JSONException e) {
            throw new RuntimeException("Error al construir JSON", e);
        }

        HttpURLConnection conexion = null;

        try {

            URL url = new URL(direccionUrl);

            conexion = (HttpURLConnection) url.openConnection();

            conexion.setRequestMethod(metodo);
            conexion.setDoOutput(true);
            conexion.setConnectTimeout(10000);
            conexion.setReadTimeout(10000);

            conexion.setRequestProperty(
                    "Content-Type",
                    "application/json; charset=UTF-8"
            );

            conexion.setRequestProperty(
                    "Accept",
                    "application/json"
            );

            byte[] datosJSON = cadenaJSON.getBytes(StandardCharsets.UTF_8);

            conexion.setFixedLengthStreamingMode(datosJSON.length);

            // ENVIAR REQUEST

            OutputStream os = new BufferedOutputStream(conexion.getOutputStream());

            os.write(datosJSON);
            os.flush();
            os.close();

            // RECIBIR RESPONSE

            int codigoRespuesta = conexion.getResponseCode();

            InputStream is;

            if (codigoRespuesta >= 200 && codigoRespuesta < 300) {
                is = new BufferedInputStream(conexion.getInputStream());
            } else {
                is = conexion.getErrorStream();
            }

            if (is == null) {
                throw new IOException("El servidor no devolvió contenido. HTTP: " + codigoRespuesta);
            }

            BufferedReader br = new BufferedReader(
                    new InputStreamReader(is, StandardCharsets.UTF_8)
            );

            StringBuilder cadena = new StringBuilder();

            String fila;

            while ((fila = br.readLine()) != null) {
                cadena.append(fila);
            }

            br.close();
            is.close();

            String respuesta = cadena.toString();

            if (codigoRespuesta < 200 || codigoRespuesta >= 300) {
                throw new IOException(
                        "Error HTTP " + codigoRespuesta + ": " + respuesta
                );
            }

            jsonObject = new JSONObject(respuesta);

        } catch (IOException | JSONException e) {

            throw new RuntimeException("Error en petición HTTP: " + e.getMessage(), e);

        } finally {

            if (conexion != null) {
                conexion.disconnect();
            }

        }

        return jsonObject;

    }


}
