
package com.example.huellitasapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class ListarActivity extends AppCompatActivity {

    public static final String EXTRA_MASCOTA_ID = "mascota_id";

    private RecyclerView recyclerMascotas;
    private TextView txtVacio;
    private MascotaAdapter adapter;
    private List<Mascota> listaMascotas;

    private FirebaseFirestore db;
    private ListenerRegistration listenerFirestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_listar);

        recyclerMascotas = findViewById(R.id.recycler_mascotas);
        txtVacio = findViewById(R.id.txt_vacio);
        Button btnAgregar = findViewById(R.id.btn_agregar);

        db = FirebaseFirestore.getInstance();

        listaMascotas = new ArrayList<>();

        adapter = new MascotaAdapter(listaMascotas, mascota -> {
            Intent intent = new Intent(ListarActivity.this, VerActivity.class);
            intent.putExtra(EXTRA_MASCOTA_ID, mascota.getId());
            startActivity(intent);
        });

        recyclerMascotas.setLayoutManager(
                new LinearLayoutManager(this));

        recyclerMascotas.setAdapter(adapter);

        btnAgregar.setOnClickListener(v -> {
            Intent intent = new Intent(ListarActivity.this,
                    AgregarActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onStart() {
        super.onStart();

        listenerFirestore = db.collection("mascotas")
                .orderBy("nombre", Query.Direction.ASCENDING)
                .addSnapshotListener((value, error) -> {

                    if (error != null) {
                        Toast.makeText(this,
                                "Error al cargar mascotas: " + error.getMessage(),
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    if (value == null) {
                        return;
                    }

                    listaMascotas.clear();

                    for (DocumentSnapshot documento : value.getDocuments()) {

                        Mascota mascota = documento.toObject(Mascota.class);

                        if (mascota != null) {
                            mascota.setId(documento.getId());
                            listaMascotas.add(mascota);
                        }
                    }

                    adapter.notifyDataSetChanged();

                    if (listaMascotas.isEmpty()) {
                        txtVacio.setVisibility(View.VISIBLE);
                        recyclerMascotas.setVisibility(View.GONE);
                    } else {
                        txtVacio.setVisibility(View.GONE);
                        recyclerMascotas.setVisibility(View.VISIBLE);
                    }
                });
    }

    @Override
    protected void onStop() {
        super.onStop();

        if (listenerFirestore != null) {
            listenerFirestore.remove();
            listenerFirestore = null;
        }
    }
}
