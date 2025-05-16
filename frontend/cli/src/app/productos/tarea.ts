import { TipoEquipo } from "../talleres/tipoEquipos/tipoEquipos";

export interface Tarea {
  id?: number;
  nombre: string;
  orden: number;
  tiempo: number;
  tipoEquipo: TipoEquipo;
}
