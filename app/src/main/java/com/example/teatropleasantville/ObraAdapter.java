package com.example.teatropleasantville;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

// ADAPTER DE LAZY LIST PERSONALIZADA CON CLIC LARGO
public class ObraAdapter extends RecyclerView.Adapter<ObraAdapter.ObraViewHolder> {

    private List<Obra> listaObras;

    // Interface para clic largo (Cambio/Baja)
    public interface OnItemLongClickListener {
        boolean onItemLongClick(Obra obra, int position);
    }

    private OnItemLongClickListener listener;

    public void setOnItemLongClickListener(OnItemLongClickListener listener) {
        this.listener = listener;
    }

    public ObraAdapter(List<Obra> listaObras) {
        this.listaObras = listaObras;
    }

    @NonNull
    @Override
    public ObraViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_obra, parent, false);
        ObraViewHolder holder = new ObraViewHolder(view);

        // Clic largo para menú de edición/eliminación
        view.setOnLongClickListener(v -> {
            int position = holder.getAdapterPosition();
            if (listener != null && position != RecyclerView.NO_POSITION) {
                return listener.onItemLongClick(listaObras.get(position), position);
            }//if
            return false;
        });

        return holder;
    }//ObraViewHolder

    @Override
    public void onBindViewHolder(@NonNull ObraViewHolder holder, int position) {
        Obra obra = listaObras.get(position);
        holder.txtTitulo.setText(obra.getTitulo());
        holder.txtAutor.setText("Por: " + obra.getAutor());
        holder.txtTipo.setText(obra.getTipo().toUpperCase());
        holder.txtActos.setText(obra.getNumero_actos() + " actos");
    }//onBindVoewHolder

    @Override
    public int getItemCount() {
        return listaObras.size();
    }

    // ViewHolder (patrón de diseño)
    public static class ObraViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitulo, txtAutor, txtTipo, txtActos;

        public ObraViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitulo = itemView.findViewById(R.id.txtTitulo);
            txtAutor = itemView.findViewById(R.id.txtAutor);
            txtTipo = itemView.findViewById(R.id.txtTipo);
            txtActos = itemView.findViewById(R.id.txtActos);
        }//obreViewHolder
    }//static class
}//public class