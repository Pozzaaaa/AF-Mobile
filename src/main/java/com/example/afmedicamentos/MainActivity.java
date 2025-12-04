    package com.example.afmedicamentos;
    import androidx.work.PeriodicWorkRequest;
    import androidx.work.WorkManager;

    import android.app.Dialog;
    import android.widget.Button;
    import android.widget.ImageView;
    import com.bumptech.glide.Glide;

    import java.util.Random;
    import retrofit2.Call;
    import retrofit2.Callback;
    import retrofit2.Response;

    import java.util.concurrent.TimeUnit;
    import android.Manifest;
    import android.content.pm.PackageManager;
    import android.os.Build;
    import androidx.core.app.ActivityCompat;
    import androidx.core.content.ContextCompat;

    import android.app.AlertDialog;
    import android.content.Intent;
    import android.os.Bundle;
    import android.view.View;
    import android.widget.TextView;
    import android.widget.Toast;

    import androidx.annotation.NonNull;
    import androidx.appcompat.app.AppCompatActivity;
    import androidx.recyclerview.widget.LinearLayoutManager;
    import androidx.recyclerview.widget.RecyclerView;

    import com.example.afmedicamentos.adapters.MedicamentoAdapter;
    import com.example.afmedicamentos.api.RetrofitClient;
    import com.example.afmedicamentos.models.Medicamento;
    import com.example.afmedicamentos.models.Pokemon;
    import com.example.afmedicamentos.utils.MedicamentoWorker;
    import com.example.afmedicamentos.utils.NotificationHelper;
    import com.google.android.material.floatingactionbutton.FloatingActionButton;
    import com.google.firebase.database.DataSnapshot;
    import com.google.firebase.database.DatabaseError;
    import com.google.firebase.database.DatabaseReference;
    import com.google.firebase.database.FirebaseDatabase;
    import com.google.firebase.database.ValueEventListener;

    import java.util.ArrayList;
    import java.util.List;

    public class MainActivity extends AppCompatActivity {

        // Componentes da tela
        private RecyclerView recyclerView;
        private TextView textViewVazio;
        private FloatingActionButton fabAdicionar;

        // Adapter e lista
        private MedicamentoAdapter adapter;
        private List<Medicamento> listaMedicamentos = new ArrayList<>();

        // Firebase
        private DatabaseReference databaseReference;

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_main);

            // Criar canal de notificação
            NotificationHelper.criarCanalNotificacao(this);

            // Pedir permissão de notificação (Android 13+)
            solicitarPermissaoNotificacao();

            // Agendar verificação periódica de medicamentos
            agendarVerificacaoMedicamentos();

            // Inicializar Firebase
            databaseReference = FirebaseDatabase.getInstance().getReference("medicamentos");

            // Conectar componentes
            recyclerView = findViewById(R.id.recyclerViewMedicamentos);
            textViewVazio = findViewById(R.id.textViewVazio);
            fabAdicionar = findViewById(R.id.fabAdicionar);

            // Botão Pokemon
            Button buttonPokemon = findViewById(R.id.buttonNaruto);
            buttonPokemon.setOnClickListener(v -> buscarPokemonAleatorio());

            // Configurar RecyclerView
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            adapter = new MedicamentoAdapter();
            recyclerView.setAdapter(adapter);

            // Configurar listeners do adapter
            adapter.setOnItemClickListener(this::editarMedicamento);
            adapter.setOnItemLongClickListener(this::confirmarExclusao);
            adapter.setOnMarcarConsumidoListener(this::marcarConsumido);

            // Botão de adicionar
            fabAdicionar.setOnClickListener(v -> abrirCadastro());

            // Carregar medicamentos do Firebase
            carregarMedicamentos();
        }

        // Carrega os medicamentos do Firebase
        private void carregarMedicamentos() {
            databaseReference.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    listaMedicamentos.clear();

                    // Para cada medicamento no Firebase
                    for (DataSnapshot data : snapshot.getChildren()) {
                        Medicamento medicamento = data.getValue(Medicamento.class);
                        if (medicamento != null) {
                            medicamento.setId(data.getKey());
                            listaMedicamentos.add(medicamento);
                        }
                    }

                    // Atualiza o adapter
                    adapter.setMedicamentos(listaMedicamentos);

                    // Mostra/esconde mensagem de lista vazia
                    if (listaMedicamentos.isEmpty()) {
                        textViewVazio.setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                    } else {
                        textViewVazio.setVisibility(View.GONE);
                        recyclerView.setVisibility(View.VISIBLE);
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Toast.makeText(MainActivity.this,
                            "Erro: " + error.getMessage(),
                            Toast.LENGTH_SHORT).show();
                }
            });
        }

        // Abre a tela de cadastro (novo medicamento)
        private void abrirCadastro() {
            Intent intent = new Intent(this, CadastroMedicamentoActivity.class);
            startActivity(intent);
        }

        // Abre a tela de edição
        private void editarMedicamento(Medicamento medicamento) {
            Intent intent = new Intent(this, CadastroMedicamentoActivity.class);
            intent.putExtra("medicamentoId", medicamento.getId());
            intent.putExtra("nome", medicamento.getNome());
            intent.putExtra("descricao", medicamento.getDescricao());
            intent.putExtra("horario", medicamento.getHorario());
            startActivity(intent);
        }

        // Confirma antes de excluir
        private void confirmarExclusao(Medicamento medicamento) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.excluir)
                    .setMessage(R.string.confirmar_exclusao)
                    .setPositiveButton(R.string.sim, (dialog, which) -> excluirMedicamento(medicamento))
                    .setNegativeButton(R.string.nao, null)
                    .show();
        }

        // Exclui o medicamento do Firebase
        private void excluirMedicamento(Medicamento medicamento) {
            databaseReference.child(medicamento.getId()).removeValue()
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, R.string.medicamento_excluido, Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Erro: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        }

        // Marca/desmarca como consumido
        private void marcarConsumido(Medicamento medicamento) {
            // Inverte o status
            boolean novoStatus = !medicamento.isConsumido();

            // Atualiza no Firebase
            databaseReference.child(medicamento.getId())
                    .child("consumido")
                    .setValue(novoStatus)
                    .addOnSuccessListener(aVoid -> {
                        String mensagem = novoStatus ?
                                getString(R.string.ja_tomado) :
                                getString(R.string.marcar_consumido);
                        Toast.makeText(this, mensagem, Toast.LENGTH_SHORT).show();
                    });
        }

        // Solicita permissão de notificação
        private void solicitarPermissaoNotificacao() {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(this,
                            new String[]{Manifest.permission.POST_NOTIFICATIONS}, 100);
                }
            }
        }


        private void agendarVerificacaoMedicamentos() {
            PeriodicWorkRequest workRequest = new PeriodicWorkRequest.Builder(
                    MedicamentoWorker.class,
                    15, // Intervalo
                    TimeUnit.SECONDS // Unidade de tempo
            ).build();

            WorkManager.getInstance(this).enqueue(workRequest);
        }

        // Busca um Pokemon aleatório
        private void buscarPokemonAleatorio() {
            // ID aleatório entre 1 e 898 (total de Pokémon na API)
            int randomId = new Random().nextInt(898) + 1;

            android.util.Log.d("POKEMON_API", "Buscando Pokemon ID: " + randomId);

            // Chama a API
            RetrofitClient.getApiService().getPokemon(randomId)
                    .enqueue(new Callback<Pokemon>() {
                        @Override
                        public void onResponse(Call<Pokemon> call, Response<Pokemon> response) {
                            android.util.Log.d("POKEMON_API", "Código de resposta: " + response.code());

                            if (response.isSuccessful() && response.body() != null) {
                                android.util.Log.d("POKEMON_API", "Pokemon encontrado: " + response.body().getName());
                                mostrarDialogPokemon(response.body());
                            } else {
                                android.util.Log.e("POKEMON_API", "Resposta sem sucesso");
                                Toast.makeText(MainActivity.this,
                                        "Pokemon não encontrado. Tente novamente!",
                                        Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<Pokemon> call, Throwable t) {
                            android.util.Log.e("POKEMON_API", "Erro de conexão: " + t.getMessage());
                            t.printStackTrace();

                            Toast.makeText(MainActivity.this,
                                    "Erro ao buscar Pokemon: " + t.getMessage(),
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
        }

        // Mostra o dialog com as informações do Pokemon
        private void mostrarDialogPokemon(Pokemon pokemon) {
            Dialog dialog = new Dialog(this);
            dialog.setContentView(R.layout.dialog_naruto_character);

            ImageView imageView = dialog.findViewById(R.id.imageViewCharacter);
            TextView textViewName = dialog.findViewById(R.id.textViewCharacterName);
            TextView textViewInfo = dialog.findViewById(R.id.textViewCharacterInfo);
            Button buttonFechar = dialog.findViewById(R.id.buttonFechar);

            // Preenche os dados
            textViewName.setText(pokemon.getName());

            // Informações extras
            String info = "Altura: " + (pokemon.getHeight() / 10.0) + " m\n";
            info += "Peso: " + (pokemon.getWeight() / 10.0) + " kg\n";

            if (pokemon.getTypes() != null && !pokemon.getTypes().isEmpty()) {
                info += "Tipo: ";
                for (int i = 0; i < pokemon.getTypes().size(); i++) {
                    info += pokemon.getTypes().get(i).getType().getName();
                    if (i < pokemon.getTypes().size() - 1) {
                        info += ", ";
                    }
                }
            }

            textViewInfo.setText(info);

            // Carrega a imagem (artwork oficial de alta qualidade)
            String imageUrl = null;
            if (pokemon.getSprites() != null &&
                    pokemon.getSprites().getOther() != null &&
                    pokemon.getSprites().getOther().getOfficialArtwork() != null) {
                imageUrl = pokemon.getSprites().getOther().getOfficialArtwork().getFrontDefault();
            }

            if (imageUrl != null) {
                Glide.with(this)
                        .load(imageUrl)
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .into(imageView);
            }

            // Botão fechar
            buttonFechar.setOnClickListener(v -> dialog.dismiss());

            dialog.show();
        }
    }