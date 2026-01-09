// load_visibles_stations.ts
import { Directive, ElementRef, EventEmitter, Output } from '@angular/core';
import { forkJoin } from 'rxjs';
import { ApiService } from '../../services/api-service/api-service';
import { TempStats } from '../../models/temp-stats/temp-stats-module';

export function loadVisibleStationsStats(
  api: ApiService,
  visibleStations: { idStation: number }[],
  statsMap: { [id: number]: TempStats },
  onStatsLoaded: () => void
) {
  visibleStations.forEach(station => {
    const id = station.idStation;

    if (id != null && !statsMap[id]) {
      forkJoin({
        moyenne: api.getAverageTemperatureByStation(id),
        min: api.getMinTemperatureByStation(id),
        max: api.getMaxTemperatureByStation(id)
      }).subscribe({
        next: stats => {
          statsMap[id] = stats;
          onStatsLoaded();
        },
        error: () => {
          statsMap[id] = { moyenne: undefined, min: undefined, max: undefined };
        }
      });
    }
  });
}