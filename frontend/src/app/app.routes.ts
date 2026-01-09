import { Routes } from '@angular/router';
import { StationsComponent } from './pages/stations/stations.component';
import { HomeComponent } from './pages/home/home.component';
import { LoginComponent } from './pages/login/login.component';
import { Dashboard } from './pages/dashboard/dashboard';
import { StationsList } from './pages/stations-list/stations-list';
import { FranceMap } from './pages/france-map/france-map';
import { ObservationsStations } from './pages/observations-stations/observations-stations';
import { Register } from './pages/register/register';
import { ProfilComponent } from './pages/profil/profil';
import { PrivateLayout } from './layout/private-layout/private-layout';

export const routes: Routes = [
  { path: '', component: LoginComponent },
  { path: 'register', component: Register },
  {
    path: '',
    component: PrivateLayout,
    children: [
      { path: 'home', component: HomeComponent },
      { path: 'dash', component: Dashboard },
      { path: 'stations/region/:id', component: StationsComponent },
      { path: 'profil', component: ProfilComponent },
      { path: 'liststations', component: StationsList },
      { path: 'map', component: FranceMap },
      { path: 'station/:id', component: ObservationsStations }
    ]
  },
  { path: '**', redirectTo: '' }
];

