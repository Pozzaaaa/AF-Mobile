package com.example.afmedicamentos.utils;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;


import com.example.afmedicamentos.R;
import com.example.afmedicamentos.models.Medicamento;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class MedicamentoWorker extends Worker {

    public MedicamentoWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        // Verifica os medicamentos no Firebase
        verificarMedicamentos();
        return Result.success();
    }

    private void verificarMedicamentos() {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance()
                .getReference("medicamentos");

        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                // Pega a hora atual
                Calendar calendar = Calendar.getInstance();
                SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
                String horaAtual = sdf.format(calendar.getTime());

                // Para cada medicamento no banco
                for (DataSnapshot data : snapshot.getChildren()) {
                    Medicamento medicamento = data.getValue(Medicamento.class);

                    if (medicamento != null) {
                        // Se o horário do medicamento é AGORA e ainda não foi consumido
                        if (medicamento.getHorario().equals(horaAtual) &&
                                !medicamento.isConsumido()) {

                            // Dispara a notificação
                            String titulo = getApplicationContext()
                                    .getString(R.string.hora_tomar);
                            String mensagem = medicamento.getNome();

                            NotificationHelper.mostrarNotificacao(
                                    getApplicationContext(),
                                    titulo,
                                    mensagem
                            );
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Erro ao acessar o banco
            }
        });
    }
}