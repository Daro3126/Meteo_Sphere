import { Station } from '../station/station.model';
import { Periode } from '../periode/periode.model';

export interface Observation {
  idObservation: number;
  station?: Station;
  periode?: Periode;
  nbjgelee?: number;
  nbsigma80?: number;
  tx?: number;
  tn?: number;
  tm?: number;
  txab?: number;
  rr?: number;
  rrab?: number;
  nbjorag?: number;
  nbjbrou?: number;
  nbjtx35?: number;
  nbjrr10?: number;
  glot?: number;
  tnab?: number;
  etp?: number;
  nbjff16?: number;
  nbjtx30?: number;
  inst?: number;
  nbjgrel?: number;
  umm?: number;
  nbjneig?: number;
  fxiab?: number;
  
}
