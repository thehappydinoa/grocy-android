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
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;
import java.util.List;
import xyz.zedler.patrick.grocy.R;
import xyz.zedler.patrick.grocy.model.ServerEndpoint;

public class EndpointAdapter extends RecyclerView.Adapter<EndpointAdapter.ViewHolder> {

  private final List<ServerEndpoint> endpoints;
  private final EndpointAdapterListener listener;

  public EndpointAdapter(EndpointAdapterListener listener) {
    this.endpoints = new ArrayList<>();
    this.listener = listener;
    setHasStableIds(true);
  }

  public static class ViewHolder extends RecyclerView.ViewHolder {

    private final TextView url;
    private final MaterialButton delete;

    public ViewHolder(View view) {
      super(view);
      url = view.findViewById(R.id.text_url);
      delete = view.findViewById(R.id.button_delete);
    }
  }

  @NonNull
  @Override
  public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
    return new ViewHolder(
        LayoutInflater.from(parent.getContext()).inflate(
            R.layout.row_endpoint_item, parent, false
        )
    );
  }

  @Override
  public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
    ServerEndpoint endpoint = endpoints.get(position);
    holder.url.setText(endpoint.getUrl());
    holder.delete.setOnClickListener(v -> listener.onEndpointDelete(endpoint));
  }

  @SuppressLint("NotifyDataSetChanged")
  public void updateData(List<ServerEndpoint> endpointsNew) {
    endpoints.clear();
    endpoints.addAll(endpointsNew);
    notifyDataSetChanged();
  }

  @Override
  public int getItemCount() {
    return endpoints.size();
  }

  @Override
  public long getItemId(int position) {
    return endpoints.get(position).getId();
  }

  public interface EndpointAdapterListener {
    void onEndpointDelete(ServerEndpoint endpoint);
  }
}
