import { Component, AfterViewInit, OnDestroy } from '@angular/core';
import { HttpClient, HttpClientModule } from '@angular/common/http';
import { Router } from '@angular/router';
import { forkJoin, map, of, Subscription, switchMap, Observable } from 'rxjs';
import * as L from 'leaflet';
import { CommonModule } from '@angular/common';
import { ApiService } from '../../services/api-service/api-service';
import { Observation } from '../../models/observation/observation.model';
import { Region } from '../../models/region/region.model';

@Component({
  selector: 'app-france-map',
  standalone: true,
  imports: [CommonModule, HttpClientModule],
  templateUrl: './france-map.html',
  styleUrls: ['./france-map.scss']
})
export class FranceMap implements AfterViewInit, OnDestroy {

  private map!: L.Map;
  private dataSub!: Subscription;

  constructor(
    private http: HttpClient,
    private api: ApiService,
    private router: Router
  ) {}

  ngAfterViewInit(): void {
    this.initMap();
    this.loadMapWithData();
  }

  ngOnDestroy(): void {
    this.dataSub?.unsubscribe();
    this.map?.remove();
  }

  // ----------------------------------------------------
  // INIT MAP
  // ----------------------------------------------------
  private initMap(): void {
    this.map = L.map('map', { center: [46.6, 2.5], zoom: 5.3 });

    L.tileLayer('https://{s}.tile.openstreetmap.fr/osmfr/{z}/{x}/{y}.png', {
      attribution: '&copy; OpenStreetMap FR'
    }).addTo(this.map);
  }

  // ----------------------------------------------------
  // COULEURS
  // ----------------------------------------------------
  private getColor(temp: number): string {
    if (temp <= 0) return '#08306b';      // bleu foncé
    if (temp <= 10) return '#6baed6';     // bleu clair
    if (temp <= 20) return '#31a354';     // vert
    if (temp <= 30) return '#ffae42';     // jaune/orange
    return '#d73027';                      // rouge
  }

  // ----------------------------------------------------
  // CHARGER TEMPERATURES
  // ----------------------------------------------------
  private loadRegionsTemperatures(): Observable<{ region: Region; temperature: number | null; }[]> {
    return this.api.getAllRegions().pipe(
      switchMap((regions: Region[]) => {
        const regionRequests = regions.map(region =>
          this.api.getDepartementsByRegion(region.idRegion).pipe(
            switchMap((res: any) => {
              const deps = res.departements ?? [];

              if (deps.length === 0) {
                return of({ region, temperature: null });
              }

              const obsRequests: Observable<Observation[]>[] = deps.map((d: any) =>
                this.api.getObservationsByDepartement(d.idDepartement)
              );

              return forkJoin(obsRequests).pipe(
                map((groups: Observation[][]) => {
                  const allObs = groups.flat();
                  const tmValues = allObs
                    .map(o => o.tm)
                    .filter((v): v is number => v !== null && v !== undefined);

                  const avg = tmValues.length
                    ? tmValues.reduce((a, b) => a + b, 0) / tmValues.length
                    : null;

                  return { region, temperature: avg };
                })
              );
            })
          )
        );

        return forkJoin(regionRequests);
      })
    );
  }

  // ----------------------------------------------------
  // CHARGER CARTE AVEC DONNEES
  // ----------------------------------------------------
  private loadMapWithData(): void {
    this.dataSub = forkJoin({
      geojson: this.http.get<any>('assets/regions.geojson'),
      stats: this.loadRegionsTemperatures()
    }).subscribe({
      next: ({ geojson, stats }) => {

        L.geoJSON(geojson, {
          style: (feature: any) => {
            if (!feature?.properties) return {};

            const nom: string = feature.properties.nom;
            const s = stats.find(x => x.region.nom === nom);
            const temp = s?.temperature ?? 12;

            return {
              color: '#333',
              weight: 1.2,
              fillColor: this.getColor(temp),
              fillOpacity: 0.75
            };
          },

          onEachFeature: (feature: any, layer: L.Layer) => {
            if (!feature?.properties) return;

            const nom: string = feature.properties.nom;
            const s = stats.find(x => x.region.nom === nom);
            if (!s) return;

            const tempTxt = s.temperature !== null
              ? s.temperature.toFixed(1) + '°C'
              : 'Non disponible';

            // Tooltip
            (layer as L.Path).bindTooltip(
              `<b>${nom}</b><br>Température moyenne : ${tempTxt}`,
              { sticky: true }
            );

            // Hover highlight
            layer.on('mouseover', () => (layer as L.Path).setStyle({ weight: 3 }));
            layer.on('mouseout', () => (layer as L.Path).setStyle({ weight: 1.2 }));

            // Click redirect
            layer.on('click', () => {
              this.router.navigate(['/stations/region', s.region.idRegion]);
            });
          }

        }).addTo(this.map);

        this.addLegend();
      },
      error: (err) => console.error('Erreur chargement carte', err)
    });
  }

  // ----------------------------------------------------
  // LEGEND
  // ----------------------------------------------------
  private addLegend(): void {
    const legend = (L.control as any)({ position: 'bottomright' });

    legend.onAdd = () => {
      const div = L.DomUtil.create('div', 'legend');

      div.style.backgroundColor = 'rgba(255, 255, 255, 0.9)';
      div.style.padding = '10px';
      div.style.borderRadius = '8px';
      div.style.boxShadow = '0 0 15px rgba(0,0,0,0.2)';
      div.style.lineHeight = '18px';
      div.style.color = '#333';
      div.style.fontSize = '14px';

      div.innerHTML = `<h4 style="margin:0 0 8px 0">Température moyenne</h4>`;

      const grades = [-10, 0, 10, 20, 30]; // seuils
      const colors = ['#08306b', '#6baed6', '#31a354', '#ffae42', '#d73027'];

      for (let i = 0; i < colors.length; i++) {
        const from = grades[i];
        const to = grades[i + 1];

        const colorBox = `<i style="
          background:${colors[i]};
          width:18px;
          height:18px;
          display:inline-block;
          margin-right:8px;
          vertical-align:middle;
        "></i>`;

        const label = to !== undefined
          ? `${from}–${to}°C`
          : `> ${from}°C`;

        div.innerHTML += `<div style="margin-bottom:4px">${colorBox}${label}</div>`;
      }

      return div;
    };

    legend.addTo(this.map);
  }
}
