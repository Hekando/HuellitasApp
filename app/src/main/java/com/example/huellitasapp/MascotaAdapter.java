
package com.example.huellitasapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MascotaAdapter extends RecyclerView.Adapter<MascotaAdapter.MascotaViewHolder> {

    private List<Mascota> listaMascotas;
    private OnMascotaClickListener listener;

    // Interfaz para detectar cuando se selecciona una mascota
    public interface OnMascotaClickListener {
        void onMascotaClick(Mascota mascota);
    }

    public MascotaAdapter(List<Mascota> listaMascotas,
                          OnMascotaClickListener listener) {
        this.listaMascotas = listaMascotas;
        this.listener = listener;
    }

    // Conecta el diseño item_mascota.xml
    @NonNull
    @Override
    public MascotaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_mascota, parent, false);

        return new MascotaViewHolder(vista);
    }

    // Muestra los datos de cada mascota
    @Override
    public void onBindViewHolder(@NonNull MascotaViewHolder holder, int position) {

        Mascota mascota = listaMascotas.get(position);

        holder.txtNombre.setText(mascota.getNombre());
        holder.txtEspecie.setText("Especie: " + mascota.getEspecie());
        holder.txtEdad.setText("Edad: " + mascota.getEdad() + " años");

        holder.txtVacunado.setText(
                "Vacunado: " + (mascota.isVacunado() ? "Sí" : "No")
        );

        holder.txtEstado.setText("Estado: " + mascota.getEstado());

        // Detectar clic sobre la tarjeta
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onMascotaClick(mascota);
            }
        });
    }

    // Cantidad de mascotas registradas
    @Override
    public int getItemCount() {
        return listaMascotas.size();
    }

    // Elementos de cada tarjeta
    public static class MascotaViewHolder extends RecyclerView.ViewHolder {

        TextView txtNombre, txtEspecie, txtEdad, txtVacunado, txtEstado;

        public MascotaViewHolder(@NonNull View itemView) {
            super(itemView);

            txtNombre = itemView.findViewById(R.id.txt_nombre);
            txtEspecie = itemView.findViewById(R.id.txt_especie);
            txtEdad = itemView.findViewById(R.id.txt_edad);
            txtVacunado = itemView.findViewById(R.id.txt_vacunado);
            txtEstado = itemView.findViewById(R.id.txt_estado);
        }
    }
}
