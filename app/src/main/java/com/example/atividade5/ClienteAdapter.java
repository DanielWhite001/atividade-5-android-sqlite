package com.example.atividade5;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ClienteAdapter extends RecyclerView.Adapter<ClienteAdapter.ClienteHolder> {
    private final List<Cliente> dados = new ArrayList<>();

    public ClienteAdapter(List<Cliente> iniciais) {
        dados.addAll(iniciais);
        setHasStableIds(true);
    }

    public void atualizar(List<Cliente> novos) {
        dados.clear();
        dados.addAll(novos);
        notifyDataSetChanged();
    }

    @Override public int getItemCount() { return dados.size(); }
    @Override public long getItemId(int position) { return dados.get(position).getId(); }

    @NonNull @Override
    public ClienteHolder onCreateViewHolder(@NonNull ViewGroup pai, int tipo) {
        View linha = LayoutInflater.from(pai.getContext()).inflate(R.layout.item_cliente, pai, false);
        return new ClienteHolder(linha);
    }

    @Override
    public void onBindViewHolder(@NonNull ClienteHolder holder, int posicao) {
        Cliente cliente = dados.get(posicao);
        String nome = cliente.getNome();
        holder.nome.setText(nome);
        String[] partes = nome.trim().split("\\s+");
        String iniciais = inicial(partes[0]);
        if (partes.length > 1) iniciais += inicial(partes[partes.length - 1]);
        holder.avatar.setText(iniciais.toUpperCase(Locale.ROOT));
        holder.telefone.setText(formatarTelefone(cliente.getTelefone()));
    }

    private static String inicial(String parte) {
        return parte.isEmpty() ? "" : parte.substring(0, parte.offsetByCodePoints(0, 1));
    }

    private static String formatarTelefone(String numero) {
        return numero.replaceFirst("^(\\d{2})(\\d{4,5})(\\d{4})$", "($1) $2-$3");
    }

    static final class ClienteHolder extends RecyclerView.ViewHolder {
        final TextView nome, telefone, avatar;

        ClienteHolder(View linha) {
            super(linha);
            nome = linha.findViewById(R.id.tvNome);
            telefone = linha.findViewById(R.id.tvTelefone);
            avatar = linha.findViewById(R.id.tvAvatar);
        }
    }
}
