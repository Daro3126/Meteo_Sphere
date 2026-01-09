import { Departement } from "../departement/departement.model";

export interface Station {
  idStation: number;
  num_poste: string;
  nom: string;
  latitude: number;
  longitude: number;
  altitude: number;
  id_departement: number;
  departement?: Departement;
}
