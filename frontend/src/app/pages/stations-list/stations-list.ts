import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { Station } from '../../models/station/station.model';
import { ApiService } from '../../services/api-service/api-service';
import { TempStats } from '../../models/temp-stats/temp-stats-module';
import { loadVisibleStationsStats } from './load_visibles_stations';

@Component({
  selector: 'app-stations-list',
  standalone: true,
  imports: [CommonModule, RouterModule, FormsModule],
  templateUrl: './stations-list.html',
  styleUrls: ['./stations-list.scss']
})
export class StationsList implements OnInit {

  stations: Station[] = [];
  filteredStations: Station[] = [];
  statsMap: { [id: number]: TempStats } = {};
  displayedCount = 4;
  searchTerm = '';

  constructor(private api: ApiService, private cd: ChangeDetectorRef) {}

  ngOnInit(): void {
    this.api.getAllStations().subscribe({
      next: stations => {
        this.stations = stations;
        this.filteredStations = stations;

        this.loadStatsForVisibleStations();
      },
      error: err => console.error('getAllStations error:', err)
    });
  }

 
  private loadStatsForVisibleStations() {
    const visibleStations = this.filteredStations.slice(0, this.displayedCount);

    loadVisibleStationsStats(
      this.api,
      visibleStations,
      this.statsMap,
      () => this.cd.detectChanges()
    );
  }

  getStats(idStation: number): TempStats {
    return this.statsMap[idStation] ?? {};
  }

 
  loadMore() {
    this.displayedCount += 4;
    this.loadStatsForVisibleStations();
  }


  normalize(str: string = ''): string {
    return str.normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase();
  }

 
  onSearch() {
    const term = this.normalize(this.searchTerm);

    if (!term.trim()) {
      this.filteredStations = this.stations;
      this.displayedCount = 4;
      this.loadStatsForVisibleStations();
      return;
    }

    this.filteredStations = this.stations.filter(station =>
      this.normalize(station.nom).includes(term) ||
      this.normalize(station.departement?.nom).includes(term) ||
      this.normalize(station.departement?.region?.nom).includes(term)
    );

    // limiter l'affichage initial
    this.displayedCount = 4;
    this.loadStatsForVisibleStations();
  }
}
