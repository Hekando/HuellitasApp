
package com.example.huellitasapp;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

public class AgregarActivity extends AppCompatActivity {

    private EditText inputNombre, inputEdad, inputDescripcion;
    private Spinner spinnerEspecie, spinnerEstado;
    private RadioGroup radioVacunado;

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agregar);

        // Conectar los elementos del XML
        inputNombre = findViewById(R.id.input_nombre);
        inputEdad = findViewById(R.id.input_edad);
        inputDescripcion = findViewById(R.id.input_descripcion);

        spinnerEspecie = findViewById(R.id.spinner_especie);
        spinnerEstado = findViewById(R.id.spinner_estado);
        radioVacunado = findViewById(R.id.radio_vacunado);

        Button btnGuardar = findViewById(R.id.btn_guardar);

        // Conectar con Firestore
        db = FirebaseFirestore.getInstance();

        // Opciones de especie
        String[] especies = {"Perro", "Gato", "Otro"};

        ArrayAdapter<String> adapterEspecie = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                especies
        );

        adapterEspecie.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerEspecie.setAdapter(adapterEspecie);

        // Opciones de estado
        String[] estados = {"Disponible", "En proceso", "Adoptado"};

        ArrayAdapter<String> adapterEstado = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                estados
        );

        adapterEstado.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerEstado.setAdapter(adapterEstado);

        // Botón guardar
        btnGuardar.setOnClickListener(v -> guardarMascota());
    }

    // CREATE: guardar mascota en Firestore
    private void guardarMascota() {

        String nombre = inputNombre.getText().toString().trim();
        String especie = spinnerEspecie.getSelectedItem().toString();
        String edadTexto = inputEdad.getText().toString().trim();
        String estado = spinnerEstado.getSelectedItem().toString();
        String descripcion = inputDescripcion.getText().toString().trim();

        // Validar campos obligatorios
        if (TextUtils.isEmpty(nombre) ||
                TextUtils.isEmpty(edadTexto) ||
                TextUtils.isEmpty(descripcion)) {

            Toast.makeText(this,
                    "Completa todos los campos",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Validar vacunación
        int seleccion = radioVacunado.getCheckedRadioButtonId();

        if (seleccion == -1) {
            Toast.makeText(this,
                    "Selecciona si está vacunado",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Validar edad
        int edad;

        try {
            edad = Integer.parseInt(edadTexto);

            if (edad < 0) {
                Toast.makeText(this,
                        "La edad no puede ser negativa",
                        Toast.LENGTH_SHORT).show();
                return;
            }

        } catch (NumberFormatException e) {
            Toast.makeText(this,
                    "Ingresa una edad válida",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        boolean vacunado = (seleccion == R.id.radio_si);

        // Crear objeto mascota
        Mascota mascota = new Mascota(
                nombre,
                especie,
                edad,
                vacunado,
                estado,
                descripcion
        );

        // Guardar en la colección mascotas
        db.collection("mascotas")
                .add(mascota)
                .addOnSuccessListener(documentReference -> {

                    Toast.makeText(this,
                            "Mascota registrada correctamente",
                            Toast.LENGTH_SHORT).show();

                    finish();
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(this,
                            "Error al guardar: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }
}
