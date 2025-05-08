import { TipoEquipo } from "./tipoEquipos/tipoEquipos";

export interface Equipo {
  id: number;
  codigo: string;
  capacidad: number;
  tipoEquipo: TipoEquipo;
}
