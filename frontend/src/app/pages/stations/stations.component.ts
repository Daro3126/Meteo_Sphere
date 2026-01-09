import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { RouterModule, ActivatedRoute } from '@angular/router';
import { CommonModule } from '@angular/common';
import { ApiService } from '../../services/api-service/api-service';
import { Station } from '../../models/station/station.model';
import { TempStats } from '../../models/temp-stats/temp-stats-module';
import { loadVisibleStationsStats } from '../stations-list/load_visibles_stations';

@Component({
  selector: 'app-stations',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './stations.component.html',
  styleUrls: ['./stations.component.scss']
})
export class StationsComponent implements OnInit {

  regionName: string = '';
  stations: Station[] = [];
  filteredStations: Station[] = [];
  statsMap: { [id: number]: TempStats } = {};
  displayedCount = 4;

  constructor(
    private api: ApiService,
    private cd: ChangeDetectorRef,
    private route: ActivatedRoute
  ) {}

  ngOnInit(): void {
    const idRegion = Number(this.route.snapshot.paramMap.get('id')) || 0;

    this.api.getAllStations().subscribe({
      next: stations => {
        this.stations = stations;

        // Filtrer les stations par idRegion
        this.filteredStations = stations.filter(
          s => s.departement?.region?.idRegion === idRegion
        );

        // Déterminer le nom de la région pour l'affichage
        this.regionName = this.filteredStations[0]?.departement?.region?.nom ?? 'Inconnu';

        this.loadStatsForVisibleStations();
      },
      error: err => console.error(err)
    });
  }

  private loadStatsForVisibleStations() {
    const visibleStations = this.filteredStations.slice(0, this.displayedCount);
    loadVisibleStationsStats(this.api, visibleStations, this.statsMap, () =>
      this.cd.detectChanges()
    );
  }

  getStats(idStation: number): TempStats {
    return this.statsMap[idStation] ?? {};
  }

  loadMore() {
    this.displayedCount += 4;
    this.loadStatsForVisibleStations();
  }
}
