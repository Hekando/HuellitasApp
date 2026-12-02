
package com.example.huellitasapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

public class VerActivity extends AppCompatActivity {

    private TextView txtNombre, txtEspecie, txtEdad;
    private TextView txtVacunado, txtEstado, txtDescripcion;

    private FirebaseFirestore db;
    private String mascotaId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ver);

        txtNombre = findViewById(R.id.txt_nombre);
        txtEspecie = findViewById(R.id.txt_especie);
        txtEdad = findViewById(R.id.txt_edad);
        txtVacunado = findViewById(R.id.txt_vacunado);
        txtEstado = findViewById(R.id.txt_estado);
        txtDescripcion = findViewById(R.id.txt_descripcion);

        Button btnEditar = findViewById(R.id.btn_editar);
        Button btnEliminar = findViewById(R.id.btn_eliminar);

        db = FirebaseFirestore.getInstance();

        mascotaId = getIntent().getStringExtra(
                ListarActivity.EXTRA_MASCOTA_ID);

        if (mascotaId == null || mascotaId.isEmpty()) {
            Toast.makeText(this, "No se encontró la mascota",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        cargarMascota();

        btnEditar.setOnClickListener(v -> {
            Intent intent = new Intent(VerActivity.this,
                    EditarActivity.class);

            intent.putExtra(ListarActivity.EXTRA_MASCOTA_ID, mascotaId);
            startActivity(intent);
        });

        btnEliminar.setOnClickListener(v -> confirmarEliminacion());
    }

    private void cargarMascota() {

        db.collection("mascotas")
                .document(mascotaId)
                .get()
                .addOnSuccessListener(documento -> {

                    if (documento.exists()) {

                        Mascota mascota = documento.toObject(Mascota.class);

                        if (mascota != null) {
                            txtNombre.setText(mascota.getNombre());
                            txtEspecie.setText("Especie: " + mascota.getEspecie());
                            txtEdad.setText("Edad: " + mascota.getEdad() + " años");

                            txtVacunado.setText("Vacunado: " +
                                    (mascota.isVacunado() ? "Sí" : "No"));

                            txtEstado.setText("Estado: " + mascota.getEstado());
                            txtDescripcion.setText(mascota.getDescripcion());
                        }

                    } else {
                        Toast.makeText(this, "La mascota ya no existe",
                                Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Error al cargar: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
    }

    private void confirmarEliminacion() {

        new AlertDialog.Builder(this)
                .setTitle("Eliminar mascota")
                .setMessage("¿Estás seguro de que deseas eliminar esta mascota?")
                .setPositiveButton("Sí, eliminar", (dialog, which) -> {
                    eliminarMascota();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void eliminarMascota() {

        db.collection("mascotas")
                .document(mascotaId)
                .delete()
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this,
                            "Mascota eliminada correctamente",
                            Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Error al eliminar: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
    }
}
