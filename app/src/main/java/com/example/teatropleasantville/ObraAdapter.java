package com.example.teatropleasantville;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

// ESTE ES EL ADAPTER DE LA LAZY LIST
public class ObraAdapter extends RecyclerView.Adapter<ObraAdapter.ObraViewHolder> {

    private List<Obra> listaObras;

    public ObraAdapter(List<Obra> listaObras) {
        this.listaObras = listaObras;
    }//obraAdapter

    @NonNull
    @Override
    public ObraViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_obra, parent, false);
        return new ObraViewHolder(view);
    }//ViewHodler

    @Override
    public void onBindViewHolder(@NonNull ObraViewHolder holder, int position) {
        Obra obra = listaObras.get(position);
        holder.txtTitulo.setText(obra.getTitulo());
        holder.txtAutor.setText("Por: " + obra.getAutor());
        holder.txtTipo.setText(obra.getTipo().toUpperCase());
        holder.txtActos.setText(obra.getNumero_actos() + " actos");
    }//onBindViewHolder

    @Override
    public int getItemCount() {
        return listaObras.size();
    }//itemCount

    public static class ObraViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitulo, txtAutor, txtTipo, txtActos;

        public ObraViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitulo = itemView.findViewById(R.id.txtTitulo);
            txtAutor = itemView.findViewById(R.id.txtAutor);
            txtTipo = itemView.findViewById(R.id.txtTipo);
            txtActos = itemView.findViewById(R.id.txtActos);
        }//obraViewHolder
    }//obreViewHolder
}//ObraAdapter