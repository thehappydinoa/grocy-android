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

package xyz.zedler.patrick.grocy.fragment.bottomSheetDialog;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.schedulers.Schedulers;
import xyz.zedler.patrick.grocy.R;
import xyz.zedler.patrick.grocy.activity.MainActivity;
import xyz.zedler.patrick.grocy.adapter.EndpointAdapter;
import xyz.zedler.patrick.grocy.database.AppDatabase;
import xyz.zedler.patrick.grocy.model.Server;
import xyz.zedler.patrick.grocy.model.ServerEndpoint;
import xyz.zedler.patrick.grocy.util.ServerUrlUtil;
import xyz.zedler.patrick.grocy.util.UiUtil;
import xyz.zedler.patrick.grocy.util.ViewUtil;

public class EndpointsBottomSheet extends BaseBottomSheetDialogFragment
    implements EndpointAdapter.EndpointAdapterListener {

  private static final String TAG = EndpointsBottomSheet.class.getSimpleName();
  private static final String ARG_SERVER = "server";

  private View root;
  private RecyclerView recyclerEndpoints;
  private TextView textEmpty;
  private MainActivity activity;
  private AppDatabase appDatabase;
  private Server server;
  private EndpointAdapter adapter;
  private AlertDialog dialogDelete;
  private AlertDialog dialogAdd;

  public static EndpointsBottomSheet newInstance(Server server) {
    EndpointsBottomSheet sheet = new EndpointsBottomSheet();
    Bundle args = new Bundle();
    args.putParcelable(ARG_SERVER, server);
    sheet.setArguments(args);
    return sheet;
  }

  @Override
  public View onCreateView(
      @NonNull LayoutInflater inflater,
      ViewGroup container,
      Bundle savedInstanceState
  ) {
    root = inflater.inflate(R.layout.fragment_bottomsheet_endpoints, container, false);
    activity = (MainActivity) requireActivity();
    appDatabase = AppDatabase.getAppDatabase(activity);

    if (getArguments() != null) {
      server = getArguments().getParcelable(ARG_SERVER);
    }
    if (server == null) {
      dismiss();
      return root;
    }

    TextView textTitle = root.findViewById(R.id.text_title);
    textTitle.setText(getString(R.string.title_endpoints));
    ViewUtil.centerText(textTitle);

    TextView textPrimaryUrl = root.findViewById(R.id.text_primary_url);
    textPrimaryUrl.setText(server.getGrocyServerUrl());

    MaterialSwitch switchAutoUrl = root.findViewById(R.id.switch_auto_url);
    switchAutoUrl.setChecked(server.isAutoUrlSwitching());
    switchAutoUrl.setOnCheckedChangeListener((buttonView, isChecked) -> {
      server.setAutoUrlSwitching(isChecked);
      appDatabase.serverDao().updateServer(server)
          .subscribeOn(Schedulers.io())
          .observeOn(AndroidSchedulers.mainThread())
          .subscribe(
              updated -> {},
              t -> Log.e(TAG, "updateServer", t)
          );
    });

    textEmpty = root.findViewById(R.id.text_empty);
    recyclerEndpoints = root.findViewById(R.id.recycler_endpoints);
    recyclerEndpoints.setLayoutManager(
        new LinearLayoutManager(activity, LinearLayoutManager.VERTICAL, false)
    );
    adapter = new EndpointAdapter(this);
    recyclerEndpoints.setAdapter(adapter);
    ViewUtil.setOnlyOverScrollStretchEnabled(recyclerEndpoints);

    appDatabase.serverEndpointDao().getEndpointsLive(server.getId())
        .observe(getViewLifecycleOwner(), endpoints -> {
          if (endpoints == null) {
            return;
          }
          adapter.updateData(endpoints);
          textEmpty.setVisibility(endpoints.isEmpty() ? View.VISIBLE : View.GONE);
          recyclerEndpoints.setVisibility(endpoints.isEmpty() ? View.GONE : View.VISIBLE);
        });

    root.findViewById(R.id.button_add).setOnClickListener(v -> showAddEndpointDialog());

    return root;
  }

  @Override
  public void onDestroyView() {
    if (dialogDelete != null) {
      dialogDelete.dismiss();
    }
    if (dialogAdd != null) {
      dialogAdd.dismiss();
    }
    super.onDestroyView();
    root = null;
  }

  @Override
  public void onEndpointDelete(ServerEndpoint endpoint) {
    dialogDelete = new MaterialAlertDialogBuilder(
        activity, R.style.ThemeOverlay_Grocy_AlertDialog_Caution
    ).setTitle(R.string.title_delete_endpoint)
        .setMessage(getString(R.string.msg_delete_endpoint, endpoint.getUrl()))
        .setPositiveButton(R.string.action_delete, (dialog, which) -> {
          performHapticHeavyClick();
          appDatabase.serverEndpointDao().deleteEndpointById(endpoint.getId())
              .subscribeOn(Schedulers.io())
              .observeOn(AndroidSchedulers.mainThread())
              .subscribe(
                  deleted -> {},
                  t -> Log.e(TAG, "deleteEndpoint", t)
              );
        })
        .setNegativeButton(R.string.action_cancel, (dialog, which) -> performHapticClick())
        .setOnCancelListener(dialog -> performHapticClick())
        .create();
    dialogDelete.show();
  }

  private void showAddEndpointDialog() {
    TextInputLayout inputLayout = new TextInputLayout(
        activity, null, com.google.android.material.R.attr.textInputFilledStyle
    );
    inputLayout.setHint(R.string.hint_server);
    int padding = UiUtil.dpToPx(activity, 24);
    inputLayout.setPadding(padding, UiUtil.dpToPx(activity, 8), padding, 0);

    TextInputEditText editText = new TextInputEditText(inputLayout.getContext());
    editText.setInputType(
        android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_URI
    );
    inputLayout.addView(editText);

    dialogAdd = new MaterialAlertDialogBuilder(activity)
        .setTitle(R.string.title_add_endpoint)
        .setView(inputLayout)
        .setPositiveButton(R.string.action_save, (dialog, which) -> {
          performHapticClick();
          String url = editText.getText() != null
              ? editText.getText().toString().trim() : "";
          if (url.isEmpty()) {
            return;
          }
          String normalized = ServerUrlUtil.normalizeUrl(url);
          addEndpoint(normalized);
        })
        .setNegativeButton(R.string.action_cancel, (dialog, which) -> performHapticClick())
        .setOnCancelListener(dialog -> performHapticClick())
        .create();
    dialogAdd.show();
    editText.requestFocus();
  }

  private void addEndpoint(String url) {
    appDatabase.serverEndpointDao().getMaxSortOrder(server.getId())
        .subscribeOn(Schedulers.io())
        .flatMap(maxOrder -> {
          ServerEndpoint endpoint = new ServerEndpoint();
          endpoint.setServerId(server.getId());
          endpoint.setUrl(url);
          endpoint.setSortOrder(maxOrder + 1);
          return appDatabase.serverEndpointDao().insertEndpoint(endpoint);
        })
        .observeOn(AndroidSchedulers.mainThread())
        .subscribe(
            id -> {},
            t -> Log.e(TAG, "addEndpoint", t)
        );
  }

  @Override
  public void applyBottomInset(int bottom) {
    if (root == null) return;
    RecyclerView recycler = root.findViewById(R.id.recycler_endpoints);
    if (recycler != null) {
      recycler.setPadding(
          recycler.getPaddingLeft(),
          recycler.getPaddingTop(),
          recycler.getPaddingRight(),
          UiUtil.dpToPx(activity, 8) + bottom
      );
    }
  }

  @NonNull
  @Override
  public String toString() {
    return TAG;
  }
}
