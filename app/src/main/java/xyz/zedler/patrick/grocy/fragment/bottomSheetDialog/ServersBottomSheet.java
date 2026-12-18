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

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.preference.PreferenceManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.schedulers.Schedulers;
import xyz.zedler.patrick.grocy.Constants;
import xyz.zedler.patrick.grocy.R;
import xyz.zedler.patrick.grocy.activity.MainActivity;
import xyz.zedler.patrick.grocy.adapter.ServerAdapter;
import xyz.zedler.patrick.grocy.database.AppDatabase;
import xyz.zedler.patrick.grocy.databinding.FragmentBottomsheetListSelectionBinding;
import xyz.zedler.patrick.grocy.model.Server;
import xyz.zedler.patrick.grocy.util.PrefsUtil;
import xyz.zedler.patrick.grocy.util.RestartUtil;
import xyz.zedler.patrick.grocy.util.UiUtil;
import xyz.zedler.patrick.grocy.util.ViewUtil;

public class ServersBottomSheet extends BaseBottomSheetDialogFragment
    implements ServerAdapter.ServerAdapterListener {

  private static final String TAG = ServersBottomSheet.class.getSimpleName();
  private static final String DIALOG_DELETE_SHOWING = "dialog_delete_showing";
  private static final String DIALOG_SWITCH_SHOWING = "dialog_switch_showing";

  private FragmentBottomsheetListSelectionBinding binding;
  private MainActivity activity;
  private AppDatabase appDatabase;
  private AlertDialog dialogDelete;
  private AlertDialog dialogSwitch;
  private Server serverToDelete;
  private Server serverToSwitch;

  @Override
  public View onCreateView(
      @NonNull LayoutInflater inflater,
      ViewGroup container,
      Bundle savedInstanceState
  ) {
    binding = FragmentBottomsheetListSelectionBinding.inflate(inflater, container, false);
    activity = (MainActivity) requireActivity();
    appDatabase = AppDatabase.getAppDatabase(activity);

    SharedPreferences sharedPrefs = PreferenceManager.getDefaultSharedPreferences(activity);
    String currentServerUrl = sharedPrefs.getString(Constants.PREF.SERVER_URL, null);

    binding.textListSelectionTitle.setText(R.string.title_servers);
    ViewUtil.centerText(binding.textListSelectionTitle);

    binding.recyclerListSelection.setLayoutManager(
        new LinearLayoutManager(activity, LinearLayoutManager.VERTICAL, false)
    );
    ServerAdapter adapter = new ServerAdapter(this);
    binding.recyclerListSelection.setAdapter(adapter);
    ViewUtil.setOnlyOverScrollStretchEnabled(binding.recyclerListSelection);

    appDatabase.serverDao().getServersLive().observe(getViewLifecycleOwner(), servers -> {
      if (servers == null) {
        return;
      }
      adapter.updateData(servers, currentServerUrl);
    });

    if (savedInstanceState != null) {
      if (savedInstanceState.getBoolean(DIALOG_DELETE_SHOWING)) {
        serverToDelete = savedInstanceState.getParcelable("server_to_delete");
        new Handler(Looper.getMainLooper()).postDelayed(this::showDeleteDialog, 1);
      }
      if (savedInstanceState.getBoolean(DIALOG_SWITCH_SHOWING)) {
        serverToSwitch = savedInstanceState.getParcelable("server_to_switch");
        new Handler(Looper.getMainLooper()).postDelayed(this::showSwitchDialog, 1);
      }
    }

    return binding.getRoot();
  }

  @Override
  public void onDestroyView() {
    if (dialogDelete != null) {
      dialogDelete.dismiss();
    }
    if (dialogSwitch != null) {
      dialogSwitch.dismiss();
    }
    super.onDestroyView();
  }

  @Override
  public void onDestroy() {
    super.onDestroy();
    binding = null;
  }

  @Override
  public void onSaveInstanceState(@NonNull Bundle outState) {
    super.onSaveInstanceState(outState);
    boolean deleteShowing = dialogDelete != null && dialogDelete.isShowing();
    outState.putBoolean(DIALOG_DELETE_SHOWING, deleteShowing);
    if (deleteShowing) {
      outState.putParcelable("server_to_delete", serverToDelete);
    }
    boolean switchShowing = dialogSwitch != null && dialogSwitch.isShowing();
    outState.putBoolean(DIALOG_SWITCH_SHOWING, switchShowing);
    if (switchShowing) {
      outState.putParcelable("server_to_switch", serverToSwitch);
    }
  }

  @Override
  public void onServerSelected(Server server) {
    serverToSwitch = server;
    showSwitchDialog();
  }

  @Override
  public void onServerDelete(Server server) {
    serverToDelete = server;
    showDeleteDialog();
  }

  private void showSwitchDialog() {
    if (serverToSwitch == null) {
      return;
    }
    dialogSwitch = new MaterialAlertDialogBuilder(activity)
        .setTitle(R.string.title_switch_server)
        .setMessage(getString(R.string.msg_switch_server, serverToSwitch.getDisplayName()))
        .setPositiveButton(R.string.action_switch, (dialog, which) -> {
          performHapticHeavyClick();
          switchToServer(serverToSwitch);
        })
        .setNegativeButton(R.string.action_cancel, (dialog, which) -> performHapticClick())
        .setOnCancelListener(dialog -> performHapticClick())
        .create();
    dialogSwitch.show();
  }

  private void showDeleteDialog() {
    if (serverToDelete == null) {
      return;
    }
    SharedPreferences sharedPrefs = PreferenceManager.getDefaultSharedPreferences(activity);
    String currentUrl = sharedPrefs.getString(Constants.PREF.SERVER_URL, null);
    boolean isCurrentServer = serverToDelete.getGrocyServerUrl() != null
        && serverToDelete.getGrocyServerUrl().equals(currentUrl);

    dialogDelete = new MaterialAlertDialogBuilder(
        activity, R.style.ThemeOverlay_Grocy_AlertDialog_Caution
    ).setTitle(R.string.title_delete_server)
        .setMessage(getString(
            isCurrentServer
                ? R.string.msg_delete_server_current
                : R.string.msg_delete_server,
            serverToDelete.getDisplayName()
        ))
        .setPositiveButton(R.string.action_delete, (dialog, which) -> {
          performHapticHeavyClick();
          deleteServer(serverToDelete, isCurrentServer);
        })
        .setNegativeButton(R.string.action_cancel, (dialog, which) -> performHapticClick())
        .setOnCancelListener(dialog -> performHapticClick())
        .create();
    dialogDelete.show();
  }

  private void switchToServer(Server server) {
    SharedPreferences sharedPrefs = PreferenceManager.getDefaultSharedPreferences(activity);
    PrefsUtil.clearServerRelatedSharedPreferences(sharedPrefs);

    SharedPreferences.Editor editor = sharedPrefs.edit();
    editor.putString(Constants.PREF.SERVER_URL, server.getGrocyServerUrl());
    editor.putString(Constants.PREF.API_KEY, server.getGrocyApiKey());
    if (server.getHomeAssistantServerUrl() != null) {
      editor.putString(Constants.PREF.HOME_ASSISTANT_SERVER_URL,
          server.getHomeAssistantServerUrl());
    }
    if (server.getHomeAssistantToken() != null) {
      editor.putString(Constants.PREF.HOME_ASSISTANT_LONG_LIVED_TOKEN,
          server.getHomeAssistantToken());
    }
    if (server.getGrocyVersion() != null) {
      editor.putString(Constants.PREF.GROCY_VERSION, server.getGrocyVersion());
    }
    editor.apply();

    dismiss();
    new Handler().postDelayed(() -> RestartUtil.restartApp(requireContext()), 300);
  }

  private void deleteServer(Server server, boolean isCurrentServer) {
    appDatabase.serverDao().deleteServerById(server.getId())
        .subscribeOn(Schedulers.io())
        .observeOn(AndroidSchedulers.mainThread())
        .subscribe(
            deleted -> {
              if (isCurrentServer) {
                SharedPreferences sharedPrefs =
                    PreferenceManager.getDefaultSharedPreferences(activity);
                PrefsUtil.clearServerRelatedSharedPreferences(sharedPrefs);
                dismiss();
                new Handler().postDelayed(
                    () -> RestartUtil.restartApp(requireContext()), 300
                );
              }
            },
            throwable -> {}
        );
  }

  @Override
  public void applyBottomInset(int bottom) {
    binding.recyclerListSelection.setPadding(
        binding.recyclerListSelection.getPaddingLeft(),
        binding.recyclerListSelection.getPaddingTop(),
        binding.recyclerListSelection.getPaddingRight(),
        UiUtil.dpToPx(activity, 8) + bottom
    );
  }

  @NonNull
  @Override
  public String toString() {
    return TAG;
  }
}
