package com.example.cronometro_de_toma_de_datos;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.DecimalFormat;
import java.util.List;

public class RegistrosAdapter extends RecyclerView.Adapter<RegistrosAdapter.RegistroViewHolder> {

    private List<Registro> registros;
    private DecimalFormat decimalFormat = new DecimalFormat("#.##");

    public RegistrosAdapter(List<Registro> registros) {
        this.registros = registros;
    }

    @NonNull
    @Override
    public RegistroViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_registro, parent, false);
        return new RegistroViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RegistroViewHolder holder, int position) {
        Registro registro = registros.get(position);
        
        holder.textViewNombreCompleto.setText(registro.getNombreCompleto());
        holder.textViewSexo.setText(registro.getSexo());
        holder.textViewNacionalidad.setText(registro.getNacionalidad());
        holder.textViewTipoRegistro.setText(obtenerTextoTipo(registro.getTipoBiometrico()));
        holder.textViewFecha.setText(registro.getFechaRegistro());
        
        // Mostrar tiempo si existe
        if (registro.tieneTiempo()) {
            holder.textViewTiempo.setText(decimalFormat.format(registro.getTiempoSegundos()) + " seg");
            holder.textViewTiempo.setTextColor(holder.itemView.getContext().getResources().getColor(android.R.color.holo_green_dark));
        } else {
            holder.textViewTiempo.setText("Sin tiempo");
            holder.textViewTiempo.setTextColor(holder.itemView.getContext().getResources().getColor(android.R.color.darker_gray));
        }
        
        // Cambiar color del tipo según el método
        int colorFondo = obtenerColorTipo(registro.getTipoBiometrico());
        holder.textViewTipoRegistro.setBackgroundColor(
            holder.itemView.getContext().getResources().getColor(colorFondo)
        );
    }

    @Override
    public int getItemCount() {
        return registros.size();
    }

    private String obtenerTextoTipo(String tipo) {
        switch (tipo) {
            case "huella": return "Huella";
            case "facial": return "Facial";
            case "fotografia": return "Foto";
            case "manual": return "Manual";
            case "datos_basicos": return "Básico";
            default: return tipo;
        }
    }

    private int obtenerColorTipo(String tipo) {
        switch (tipo) {
            case "huella": return android.R.color.holo_blue_light;
            case "facial": return android.R.color.holo_green_light;
            case "fotografia": return android.R.color.holo_orange_light;
            case "manual": return android.R.color.holo_purple;
            case "datos_basicos": return android.R.color.darker_gray;
            default: return android.R.color.darker_gray;
        }
    }

    public void actualizarRegistros(List<Registro> nuevosRegistros) {
        this.registros = nuevosRegistros;
        notifyDataSetChanged();
    }

    static class RegistroViewHolder extends RecyclerView.ViewHolder {
        TextView textViewNombreCompleto, textViewSexo, textViewNacionalidad;
        TextView textViewTipoRegistro, textViewTiempo, textViewFecha;

        public RegistroViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewNombreCompleto = itemView.findViewById(R.id.textViewNombreCompleto);
            textViewSexo = itemView.findViewById(R.id.textViewSexo);
            textViewNacionalidad = itemView.findViewById(R.id.textViewNacionalidad);
            textViewTipoRegistro = itemView.findViewById(R.id.textViewTipoRegistro);
            textViewTiempo = itemView.findViewById(R.id.textViewTiempo);
            textViewFecha = itemView.findViewById(R.id.textViewFecha);
        }
    }
}
