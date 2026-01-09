import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { CommonModule } from '@angular/common';
import { ApiService } from '../../services/api-service/api-service';
import { Observation } from '../../models/observation/observation.model';
import { Station } from '../../models/station/station.model';
import { FormsModule } from '@angular/forms';

interface Metric {
  label: string;
  value: string | number;
  colorClass?: string;
  unit?: string;
}

interface ObservationGroup {
  periode: string;
  tempMetrics: Metric[];
  precipitationMetrics: Metric[];
  windMetrics: Metric[];
  otherMetrics: Metric[];
}

@Component({
  selector: 'app-observations-stations',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './observations-stations.html',
  styleUrl: './observations-stations.scss'
})
export class ObservationsStations implements OnInit {

   station!: Station;
  departementName = '';
  regionName = '';

  observations: Observation[] = [];
  periods: string[] = [];
  selectedPeriod: string | null = null;

  tempMetrics: Metric[] = [];
  precipitationMetrics: Metric[] = [];
  windMetrics: Metric[] = [];
  otherMetrics: Metric[] = [];

  constructor(private route: ActivatedRoute, private api: ApiService) {}

  ngOnInit(): void {
    const idStation = Number(this.route.snapshot.paramMap.get('id'));
    if (!idStation) return;

    // Récupérer les infos de la station
    this.api.getStationById(idStation).subscribe(station => {
      this.station = station;
      this.departementName = station.departement?.nom ?? '';
      this.regionName = station.departement?.region?.nom ?? '';
    });

    // Récupérer toutes les observations
    this.api.getObservationsByStation(idStation).subscribe(obsList => {
      this.observations = obsList;

      // Extraire les périodes disponibles pour le select
      this.periods = obsList.map(obs => {
        if (!obs.periode) return 'Période inconnue';
        return `${obs.periode.dateDebut} → ${obs.periode.dateFin}`;
      });
      // Sélectionner par défaut la première période
      this.selectedPeriod = this.periods[0];

      this.updateMetrics();
    });
  }

  updateMetrics(): void {
    if (!this.selectedPeriod) return;

    const obs = this.observations.find(o => {
      const period = o.periode ? `${o.periode.dateDebut} → ${o.periode.dateFin}` : 'Période inconnue';
      return period === this.selectedPeriod;
    });
    if (!obs) return;

    // Températures
    this.tempMetrics = [
      { label: 'Température moyenne', value: obs.tm ?? 'Non fourni', unit: '°C', colorClass: this.getTempColor(obs.tm) },
      { label: 'Température minimale', value: obs.tn ?? 'Non fourni', unit: '°C', colorClass: this.getTempColor(obs.tn) },
      { label: 'Température maximale', value: obs.tx ?? 'Non fourni', unit: '°C', colorClass: this.getTempColor(obs.tx) },
      { label: 'Température max absolue', value: obs.txab ?? 'Non fourni', unit: '°C' },
      { label: 'Température min absolue', value: obs.tnab ?? 'Non fourni', unit: '°C' }
    ];

    // Précipitations
    this.precipitationMetrics = [
      { label: 'Précipitations totales', value: obs.rr ?? 'Non fourni', unit: 'mm' },
      { label: 'Précipitations absolues', value: obs.rrab ?? 'Non fourni', unit: 'mm' },
      { label: 'Nb jours pluie ≥ 10mm', value: obs.nbjrr10 ?? 'Non fourni' }
    ];

    // Vent & événements
    this.windMetrics = [
      { label: 'Vitesse max du vent', value: obs.fxiab ?? 'Non fourni', unit: 'm/s' },
      { label: 'Nb jours vent ≥ 16 m/s', value: obs.nbjff16 ?? 'Non fourni' },
      { label: 'Ensoleillement instantané', value: obs.inst ?? 'Non fourni' }
    ];

    // Autres mesures
    this.otherMetrics = [
      { label: 'Nb jours de gelées', value: obs.nbjgelee ?? 'Non fourni' },
      { label: 'Humidité moyenne', value: obs.umm ?? 'Non fourni', unit: '%' },
      { label: 'Évapotranspiration potentielle', value: obs.etp ?? 'Non fourni', unit: 'mm' },
      { label: 'Rayonnement global', value: obs.glot ?? 'Non fourni', unit: 'W/m²' },
      { label: 'Nb jours grêle', value: obs.nbjgrel ?? 'Non fourni' },
      { label: 'Nb jours orages', value: obs.nbjorag ?? 'Non fourni' },
      { label: 'Nb jours brouillard', value: obs.nbjbrou ?? 'Non fourni' },
      { label: 'Nb jours instables', value: obs.nbsigma80 ?? 'Non fourni' },
      { label: 'Nb jours neige', value: obs.nbjneig ?? 'Non fourni' }
    ];
  }

  getTempColor(value: number | undefined): string {
    if (value === undefined || value === null) return '';
    if (value >= 35) return 'temp-red';
    if (value >= 25) return 'temp-orange';
    return 'temp-blue';
  }
}