/*
 * This file is part of Grocy Android.
 *
 * Grocy Android is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Grocy Android is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with Grocy Android. If not, see http://www.gnu.org/licenses/.
 *
 * Copyright (c) 2020-2024 by Patrick Zedler and Dominic Zedler
 * Copyright (c) 2024-2026 by Patrick Zedler
 */

package xyz.zedler.patrick.grocy.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;
import java.util.List;
import xyz.zedler.patrick.grocy.R;
import xyz.zedler.patrick.grocy.model.Server;
import xyz.zedler.patrick.grocy.util.ResUtil;
import xyz.zedler.patrick.grocy.util.ViewUtil;

public class ServerAdapter extends RecyclerView.Adapter<ServerAdapter.ViewHolder> {

  private final List<Server> servers;
  private String selectedUrl;
  private final ServerAdapterListener listener;

  public ServerAdapter(ServerAdapterListener listener) {
    this.servers = new ArrayList<>();
    this.listener = listener;
  }

  public static class ViewHolder extends RecyclerView.ViewHolder {

    private final View container;
    private final TextView name;
    private final TextView description;
    private final ImageView imageSelected;
    private final MaterialButton delete;

    public ViewHolder(View view) {
      super(view);
      container = view.findViewById(R.id.container);
      name = view.findViewById(R.id.name);
      description = view.findViewById(R.id.description);
      imageSelected = view.findViewById(R.id.image_selected);
      delete = view.findViewById(R.id.delete);
    }
  }

  @NonNull
  @Override
  public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
    return new ViewHolder(
        LayoutInflater.from(parent.getContext()).inflate(
            R.layout.row_server_selection_sheet,
            parent,
            false
        )
    );
  }

  @SuppressLint("ClickableViewAccessibility")
  @Override
  public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
    Context context = holder.container.getContext();
    Server server = servers.get(holder.getAdapterPosition());

    String displayName = server.getAlias() != null && !server.getAlias().isEmpty()
        ? server.getAlias() : server.getGrocyServerUrl();
    holder.name.setText(displayName);

    String desc = server.getGrocyServerUrl();
    if (server.getGrocyVersion() != null) {
      desc += " (v" + server.getGrocyVersion() + ")";
    }
    if (server.getAlias() != null && !server.getAlias().isEmpty()) {
      holder.description.setText(desc);
      holder.description.setVisibility(View.VISIBLE);
    } else if (server.getGrocyVersion() != null) {
      holder.description.setText("v" + server.getGrocyVersion());
      holder.description.setVisibility(View.VISIBLE);
    } else {
      holder.description.setVisibility(View.GONE);
    }

    boolean isSelected = server.getGrocyServerUrl() != null
        && server.getGrocyServerUrl().equals(selectedUrl);

    if (isSelected) {
      holder.imageSelected.setVisibility(View.VISIBLE);
      holder.name.setTextColor(ResUtil.getColor(context, R.attr.colorOnSecondaryContainer));
      holder.container.setBackground(ViewUtil.getBgListItemSelected(context));
      holder.container.setOnClickListener(null);
    } else {
      holder.imageSelected.setVisibility(View.INVISIBLE);
      holder.name.setTextColor(ResUtil.getColor(context, R.attr.colorOnSurface));
      holder.container.setBackground(ViewUtil.getRippleBgListItemSurface(context));
      holder.container.setOnClickListener(v -> listener.onServerSelected(server));
    }

    holder.delete.setOnClickListener(v -> listener.onServerDelete(server));
  }

  @SuppressLint("NotifyDataSetChanged")
  public void updateData(List<Server> serversNew, String selectedUrl) {
    servers.clear();
    servers.addAll(serversNew);
    this.selectedUrl = selectedUrl;
    notifyDataSetChanged();
  }

  @Override
  public int getItemCount() {
    return servers.size();
  }

  @Override
  public long getItemId(int position) {
    return servers.get(position).getId();
  }

  public interface ServerAdapterListener {
    void onServerSelected(Server server);
    void onServerDelete(Server server);
  }
}
