package com.example.afmedicamentos;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;


import com.example.afmedicamentos.models.Medicamento;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Calendar;

public class CadastroMedicamentoActivity extends AppCompatActivity {

    // Variáveis dos campos da tela
    private TextInputEditText editTextNome;
    private TextInputEditText editTextDescricao;
    private TextInputEditText editTextHorario;
    private Button buttonSalvar;
    private Button buttonCancelar;

    // Firebase
    private DatabaseReference databaseReference;

    // Para saber se está editando ou criando novo
    private String medicamentoId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastro_medicamento);

        // Inicializar Firebase
        databaseReference = FirebaseDatabase.getInstance().getReference("medicamentos");

        // Conectar os componentes do XML com as variáveis Java
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        editTextNome = findViewById(R.id.editTextNome);
        editTextDescricao = findViewById(R.id.editTextDescricao);
        editTextHorario = findViewById(R.id.editTextHorario);
        buttonSalvar = findViewById(R.id.buttonSalvar);
        buttonCancelar = findViewById(R.id.buttonCancelar);

        // Configurar botão de voltar na toolbar
        toolbar.setNavigationOnClickListener(v -> finish());

        // Quando clicar no campo de horário, abre o seletor de hora
        editTextHorario.setOnClickListener(v -> mostrarSeletorHorario());

        // Quando clicar em Salvar
        buttonSalvar.setOnClickListener(v -> salvarMedicamento());

        // Quando clicar em Cancelar
        buttonCancelar.setOnClickListener(v -> finish());

        // Verificar se está editando um medicamento existente
        verificarEdicao();
    }

    // Abre o seletor de horário
    private void mostrarSeletorHorario() {
        // Pega a hora atual
        Calendar calendar = Calendar.getInstance();
        int hora = calendar.get(Calendar.HOUR_OF_DAY);
        int minuto = calendar.get(Calendar.MINUTE);

        // Cria e mostra o seletor de horário
        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    // Formata o horário (ex: 08:05)
                    String horarioFormatado = String.format("%02d:%02d", hourOfDay, minute);
                    editTextHorario.setText(horarioFormatado);
                },
                hora,
                minuto,
                true // true = formato 24h
        );
        timePickerDialog.show();
    }

    // Salva o medicamento no Firebase
    private void salvarMedicamento() {
        // Pega os valores digitados
        String nome = editTextNome.getText().toString().trim();
        String descricao = editTextDescricao.getText().toString().trim();
        String horario = editTextHorario.getText().toString().trim();

        // Validação: verificar se preencheu o nome
        if (nome.isEmpty()) {
            editTextNome.setError(getString(R.string.erro_nome_vazio));
            editTextNome.requestFocus();
            return;
        }

        // Validação: verificar se selecionou o horário
        if (horario.isEmpty()) {
            editTextHorario.setError(getString(R.string.erro_horario_vazio));
            editTextHorario.requestFocus();
            return;
        }

        // Criar objeto Medicamento
        Medicamento medicamento = new Medicamento(nome, descricao, horario);

        // Se está editando, usa o ID existente; senão, cria um novo ID
        String id = (medicamentoId != null) ? medicamentoId : databaseReference.push().getKey();
        medicamento.setId(id);

        // Salvar no Firebase
        databaseReference.child(id).setValue(medicamento)
                .addOnSuccessListener(aVoid -> {
                    // Sucesso
                    Toast.makeText(this, R.string.medicamento_salvo, Toast.LENGTH_SHORT).show();
                    finish(); // Fecha a tela e volta para a MainActivity
                })
                .addOnFailureListener(e -> {
                    // Erro
                    Toast.makeText(this, "Erro: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    // Verifica se está editando um medicamento
    private void verificarEdicao() {
        // Pega os dados passados pela MainActivity (se houver)
        medicamentoId = getIntent().getStringExtra("medicamentoId");

        if (medicamentoId != null) {
            // Está editando
            String nome = getIntent().getStringExtra("nome");
            String descricao = getIntent().getStringExtra("descricao");
            String horario = getIntent().getStringExtra("horario");

            // Preenche os campos
            editTextNome.setText(nome);
            editTextDescricao.setText(descricao);
            editTextHorario.setText(horario);
        }
    }
}

