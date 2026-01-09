import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { Router } from '@angular/router';


interface Station {
  name: string;
  region: string;
  department: string;
  temperature: number;
  humidity: number;
  wind: number;
  sunlight: number;
}

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CommonModule, FormsModule, MatIconModule, MatButtonModule],
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.scss']
})
export class HomeComponent {
  
  menuOpen = false;
  searchQuery: string = 'Dijon'; 
  selectedStation: Station | null;
  navigateTo(path: string): void {
    this.router.navigate([path]);
    this.menuOpen = false;
  }

  stations: Station[] = [
    { name: 'Dijon', region: 'Bourgogne-Franche-Comté', department: 'Dijon', temperature: 18, humidity: 65, wind: 12, sunlight: 70 },
    { name: 'Lyon', region: 'Auvergne-Rhône-Alpes', department: 'Lyon', temperature: 20, humidity: 60, wind: 10, sunlight: 80 },
    { name: 'Paris', region: 'Île-de-France', department: 'Paris', temperature: 22, humidity: 55, wind: 8, sunlight: 75 },
    { name: 'Marseille', region: 'Provence-Alpes-Côte d’Azur', department: 'Marseille', temperature: 25, humidity: 50, wind: 15, sunlight: 90 },
    { name: 'Bordeaux', region: 'Nouvelle-Aquitaine', department: 'Bordeaux', temperature: 19, humidity: 70, wind: 11, sunlight: 65 },
    { name: 'Dunkerque', region: 'Hauts-de-France', department: 'Dunkerque', temperature: 16, humidity: 75, wind: 20, sunlight: 50 }
  ];

  filteredStations: Station[] = [];

  constructor(private router :Router) {
    
    this.selectedStation = this.stations.find(s => s.name === 'Dijon') || null;
  }

  
  filterStations() {
    const query = this.searchQuery.trim().toLowerCase();
    if (!query) {
      this.filteredStations = [];
      return;
    }
    this.filteredStations = this.stations.filter(s => s.name.toLowerCase().startsWith(query));
  }

  
  selectStation(station: Station) {
    this.selectedStation = station;
    this.searchQuery = station.name;
    this.filteredStations = [];
  }
}
