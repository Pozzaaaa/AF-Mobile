package com.example.afmedicamentos.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.afmedicamentos.R;
import com.example.afmedicamentos.models.Medicamento;




import java.util.ArrayList;
import java.util.List;

public class MedicamentoAdapter extends RecyclerView.Adapter<MedicamentoAdapter.MedicamentoViewHolder> {

    // Lista de medicamentos
    private List<Medicamento> listaMedicamentos = new ArrayList<>();

    // Interfaces para clicks
    private OnItemClickListener onItemClickListener;
    private OnItemLongClickListener onItemLongClickListener;
    private OnMarcarConsumidoListener onMarcarConsumidoListener;

    // Interfaces para os clicks
    public interface OnItemClickListener {
        void onItemClick(Medicamento medicamento);
    }

    public interface OnItemLongClickListener {
        void onItemLongClick(Medicamento medicamento);
    }

    public interface OnMarcarConsumidoListener {
        void onMarcarConsumido(Medicamento medicamento);
    }

    // Métodos para setar os listeners
    public void setOnItemClickListener(OnItemClickListener listener) {
        this.onItemClickListener = listener;
    }

    public void setOnItemLongClickListener(OnItemLongClickListener listener) {
        this.onItemLongClickListener = listener;
    }

    public void setOnMarcarConsumidoListener(OnMarcarConsumidoListener listener) {
        this.onMarcarConsumidoListener = listener;
    }

    // Atualiza a lista de medicamentos
    public void setMedicamentos(List<Medicamento> medicamentos) {
        this.listaMedicamentos = medicamentos;
        notifyDataSetChanged(); // Avisa que a lista mudou
    }

    @NonNull
    @Override
    public MedicamentoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Infla o layout do item
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_medicamento, parent, false);
        return new MedicamentoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MedicamentoViewHolder holder, int position) {
        // Pega o medicamento da posição
        Medicamento medicamento = listaMedicamentos.get(position);

        // Preenche os campos
        holder.textViewNome.setText(medicamento.getNome());
        holder.textViewHorario.setText(medicamento.getHorario());
        holder.textViewDescricao.setText(medicamento.getDescricao());

        // Muda a cor do ícone se foi consumido ou não
        if (medicamento.isConsumido()) {
            // Verde = já tomou
            holder.imageViewStatus.setColorFilter(Color.GREEN);
            holder.buttonMarcarConsumido.setImageResource(android.R.drawable.checkbox_on_background);
        } else {
            // Cinza = ainda não tomou
            holder.imageViewStatus.setColorFilter(Color.GRAY);
            holder.buttonMarcarConsumido.setImageResource(android.R.drawable.checkbox_off_background);
        }

        // Click curto = editar
        holder.itemView.setOnClickListener(v -> {
            if (onItemClickListener != null) {
                onItemClickListener.onItemClick(medicamento);
            }
        });

        // Click longo = excluir
        holder.itemView.setOnLongClickListener(v -> {
            if (onItemLongClickListener != null) {
                onItemLongClickListener.onItemLongClick(medicamento);
            }
            return true;
        });

        // Click no botão de marcar consumido
        holder.buttonMarcarConsumido.setOnClickListener(v -> {
            if (onMarcarConsumidoListener != null) {
                onMarcarConsumidoListener.onMarcarConsumido(medicamento);
            }
        });
    }

    @Override
    public int getItemCount() {
        return listaMedicamentos.size();
    }

    // ViewHolder: guarda as referências dos componentes
    static class MedicamentoViewHolder extends RecyclerView.ViewHolder {
        TextView textViewNome;
        TextView textViewHorario;
        TextView textViewDescricao;
        ImageView imageViewStatus;
        ImageButton buttonMarcarConsumido;

        public MedicamentoViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewNome = itemView.findViewById(R.id.textViewNome);
            textViewHorario = itemView.findViewById(R.id.textViewHorario);
            textViewDescricao = itemView.findViewById(R.id.textViewDescricao);
            imageViewStatus = itemView.findViewById(R.id.imageViewStatus);
            buttonMarcarConsumido = itemView.findViewById(R.id.buttonMarcarConsumido);
        }
    }
}
