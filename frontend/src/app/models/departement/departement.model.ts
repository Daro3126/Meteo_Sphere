import { Region } from "../region/region.model";
export interface Departement {
  idDepartement: number;
  nom: string;
  id_region: number;
  region?: Region; 
}
