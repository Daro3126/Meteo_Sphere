import { Component, OnInit, ViewChild } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { BaseChartDirective } from 'ng2-charts';
import { forkJoin, Observable, of } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { Chart, registerables } from 'chart.js';
import { ChartDataset, ChartOptions } from 'chart.js';

import { ApiService } from '../../services/api-service/api-service';
import { Region } from '../../models/region/region.model';
import { Departement } from '../../models/departement/departement.model';
import { Observation } from '../../models/observation/observation.model';

Chart.register(...registerables);

@Component({
  selector: 'app-dashboard',
  imports: [CommonModule, FormsModule, BaseChartDirective],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class Dashboard implements OnInit {

  @ViewChild(BaseChartDirective) chart?: BaseChartDirective;

  public selectedRegion?: Region;
  public selectedDepartement?: Departement;
  public selectedStat: keyof Observation = 'tm';

  public regions: Region[] = [];
  public departements: Departement[] = [];
  public observations: Observation[] = [];

  public statsOptions: { key: keyof Observation, label: string }[] = [
    { key: 'tm', label: 'Température moyenne (tm)' },
    { key: 'tn', label: 'Température minimale (tn)' },
    { key: 'tx', label: 'Température maximale (tx)' },
    { key: 'rr', label: 'Précipitations (rr)' },
    { key: 'nbjgelee', label: 'Jours de gel' },
    { key: 'nbjorag', label: 'Jours d\'orage' },
    { key: 'umm', label: 'Humidité (umm)' }
  ];

  public lineChartData: { labels: string[], datasets: ChartDataset<'line'>[] } = {
    labels: [],
    datasets: []
  };

  public lineChartOptions: ChartOptions<'line'> = { responsive: true };
  public lineChartLegend = true;
  public lineChartType: 'line' = 'line';

  constructor(private apiService: ApiService) {}

  ngOnInit(): void {
    this.loadRegions();
    this.loadAllDepartements();
  }

  //-------------------------------------------------------
  private safeDate(d?: any): Date {
    return d ? new Date(d) : new Date('1970-01-01');
  }

  //-------------------------------------------------------
  loadRegions(): void {
    this.apiService.getAllRegions().subscribe({
      next: res => this.regions = res,
      error: err => console.error('Erreur chargement régions', err)
    });
  }

  //-------------------------------------------------------
  loadAllDepartements(): void {
    this.apiService.getAllDepartements().subscribe({
      next: res => this.departements = res,
      error: err => console.error('Erreur chargement départements', err)
    });
  }

  //-------------------------------------------------------
  onRegionChange(): void {
    if (!this.selectedRegion) {
      this.selectedDepartement = undefined;
      this.observations = [];
      this.loadAllDepartements(); // 🔥 Recharge la liste complète
      this.updateChart();
    return;
}


    this.selectedDepartement = undefined;
    this.observations = [];
    this.updateChart();

    // Charger les départements de la région sélectionnée
    this.apiService.getDepartementsByRegion(this.selectedRegion.idRegion).subscribe({
      next: (res: any) => {
        const deps = res.departements || [];
        // Filtrer les départements à afficher dans le select
        this.departements = deps;

        if (this.departements.length === 0) {
          this.observations = [];
          this.updateChart();
          return;
        }

        const obsRequests: Observable<Observation[]>[] = deps.map(
          (d: Departement) => this.apiService.getObservationsByDepartement(d.idDepartement).pipe(catchError(() => of([])))
        );

        forkJoin(obsRequests).subscribe({
          next: (results: Observation[][]) => {
            this.observations = results.flat();
            this.updateChart();
          },
          error: err => console.error('Erreur chargement observations par région', err)
        });
      },
      error: err => console.error('Erreur chargement départements', err)
    });
  }

  //-------------------------------------------------------
  onDepartementChange(): void {
    if (!this.selectedDepartement) return;

    this.selectedRegion = undefined;
    this.observations = [];
    this.updateChart();

    this.apiService.getObservationsByDepartement(this.selectedDepartement.idDepartement)
      .pipe(catchError(() => of([])))
      .subscribe({
        next: (res: Observation[]) => {
          this.observations = res;
          this.updateChart();
        },
        error: err => console.error('Erreur chargement observations par département', err)
      });
  }

  //-------------------------------------------------------
  updateChart(): void {
    if (!this.observations || this.observations.length === 0) {
      this.lineChartData = { labels: [], datasets: [] };
      this.chart?.update();
      return;
    }

    const sorted = [...this.observations].sort((a, b) =>
      this.safeDate(a.periode?.dateDebut).getTime() - this.safeDate(b.periode?.dateDebut).getTime()
    );

    const labels = sorted.map(obs =>
      obs.periode?.dateDebut
        ? new Date(obs.periode.dateDebut).toLocaleDateString()
        : 'Date inconnue'
    );

    const data = sorted.map(obs => (obs as any)[this.selectedStat] ?? 0);

    this.lineChartData = {
      labels: [...labels],
      datasets: [
        {
          label: this.statsOptions.find(s => s.key === this.selectedStat)?.label ?? '',
          data: [...data],
          borderColor: 'rgb(75, 192, 192)',
          fill: false,
          tension: 0.1
        }
      ]
    };

    this.chart?.update();
  }
}