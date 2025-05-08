import { Equipo } from "./equipos";

export interface Taller {
  id: number;
  codigo: string;
  nombre: string;
  equipos: Equipo[];
}
