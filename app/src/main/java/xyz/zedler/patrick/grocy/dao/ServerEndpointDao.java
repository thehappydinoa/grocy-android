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

package xyz.zedler.patrick.grocy.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import io.reactivex.rxjava3.core.Single;
import java.util.List;
import xyz.zedler.patrick.grocy.model.ServerEndpoint;

@Dao
public interface ServerEndpointDao {

  @Query("SELECT * FROM server_endpoint_table WHERE server_id = :serverId ORDER BY sort_order ASC")
  LiveData<List<ServerEndpoint>> getEndpointsLive(int serverId);

  @Query("SELECT * FROM server_endpoint_table WHERE server_id = :serverId ORDER BY sort_order ASC")
  Single<List<ServerEndpoint>> getEndpoints(int serverId);

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  Single<Long> insertEndpoint(ServerEndpoint endpoint);

  @Query("DELETE FROM server_endpoint_table WHERE id = :id")
  Single<Integer> deleteEndpointById(int id);

  @Query("DELETE FROM server_endpoint_table WHERE server_id = :serverId")
  Single<Integer> deleteEndpointsByServerId(int serverId);

  @Query("SELECT COALESCE(MAX(sort_order), 0) FROM server_endpoint_table WHERE server_id = :serverId")
  Single<Integer> getMaxSortOrder(int serverId);
}
