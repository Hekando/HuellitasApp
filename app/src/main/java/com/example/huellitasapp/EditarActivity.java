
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

import java.util.HashMap;
import java.util.Map;

public class EditarActivity extends AppCompatActivity {

    private EditText inputNombre, inputEdad, inputDescripcion;
    private Spinner spinnerEspecie, spinnerEstado;
    private RadioGroup radioVacunado;

    private FirebaseFirestore db;
    private String mascotaId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editar);

        inputNombre = findViewById(R.id.input_nombre);
        inputEdad = findViewById(R.id.input_edad);
        inputDescripcion = findViewById(R.id.input_descripcion);

        spinnerEspecie = findViewById(R.id.spinner_especie);
        spinnerEstado = findViewById(R.id.spinner_estado);
        radioVacunado = findViewById(R.id.radio_vacunado);

        Button btnActualizar = findViewById(R.id.btn_actualizar);

        db = FirebaseFirestore.getInstance();

        mascotaId = getIntent().getStringExtra(
                ListarActivity.EXTRA_MASCOTA_ID);

        configurarSpinners();

        if (mascotaId == null || mascotaId.isEmpty()) {
            Toast.makeText(this, "No se encontró la mascota",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        cargarDatosMascota();

        btnActualizar.setOnClickListener(v -> actualizarMascota());
    }

    private void configurarSpinners() {

        String[] especies = {"Perro", "Gato", "Otro"};

        ArrayAdapter<String> adapterEspecie = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, especies);

        adapterEspecie.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spinnerEspecie.setAdapter(adapterEspecie);

        String[] estados = {"Disponible", "En proceso", "Adoptado"};

        ArrayAdapter<String> adapterEstado = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, estados);

        adapterEstado.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spinnerEstado.setAdapter(adapterEstado);
    }

    private void cargarDatosMascota() {

        db.collection("mascotas")
                .document(mascotaId)
                .get()
                .addOnSuccessListener(documento -> {

                    if (documento.exists()) {

                        Mascota mascota = documento.toObject(Mascota.class);

                        if (mascota != null) {

                            inputNombre.setText(mascota.getNombre());
                            inputEdad.setText(String.valueOf(mascota.getEdad()));
                            inputDescripcion.setText(mascota.getDescripcion());

                            seleccionarSpinner(spinnerEspecie,
                                    mascota.getEspecie());

                            seleccionarSpinner(spinnerEstado,
                                    mascota.getEstado());

                            if (mascota.isVacunado()) {
                                radioVacunado.check(R.id.radio_si);
                            } else {
                                radioVacunado.check(R.id.radio_no);
                            }
                        }

                    } else {
                        Toast.makeText(this, "La mascota no existe",
                                Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Error al cargar: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
    }

    private void seleccionarSpinner(Spinner spinner, String valor) {

        for (int i = 0; i < spinner.getCount(); i++) {

            if (spinner.getItemAtPosition(i).toString().equals(valor)) {
                spinner.setSelection(i);
                break;
            }
        }
    }

    private void actualizarMascota() {

        String nombre = inputNombre.getText().toString().trim();
        String especie = spinnerEspecie.getSelectedItem().toString();
        String edadTexto = inputEdad.getText().toString().trim();
        String estado = spinnerEstado.getSelectedItem().toString();
        String descripcion = inputDescripcion.getText().toString().trim();

        if (TextUtils.isEmpty(nombre) ||
                TextUtils.isEmpty(edadTexto) ||
                TextUtils.isEmpty(descripcion)) {

            Toast.makeText(this, "Completa todos los campos",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        int seleccion = radioVacunado.getCheckedRadioButtonId();

        if (seleccion == -1) {
            Toast.makeText(this, "Selecciona si está vacunado",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        int edad;

        try {
            edad = Integer.parseInt(edadTexto);

            if (edad < 0) {
                Toast.makeText(this, "La edad no puede ser negativa",
                        Toast.LENGTH_SHORT).show();
                return;
            }

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Ingresa una edad válida",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        boolean vacunado = (seleccion == R.id.radio_si);

        Map<String, Object> datosActualizados = new HashMap<>();

        datosActualizados.put("nombre", nombre);
        datosActualizados.put("especie", especie);
        datosActualizados.put("edad", edad);
        datosActualizados.put("vacunado", vacunado);
        datosActualizados.put("estado", estado);
        datosActualizados.put("descripcion", descripcion);

        db.collection("mascotas")
                .document(mascotaId)
                .update(datosActualizados)
                .addOnSuccessListener(unused -> {

                    Toast.makeText(this,
                            "Mascota actualizada correctamente",
                            Toast.LENGTH_SHORT).show();

                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Error al actualizar: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
    }
}
