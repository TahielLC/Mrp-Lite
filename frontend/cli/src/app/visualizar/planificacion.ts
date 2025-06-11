export interface Planificacion {
  id: number;
  inicio: string; // e.g. "2023-05-29T00:00:00.000+00:00"
  fin: string; // e.g. "2023-05-29T00:04:00.000+00:00"
  equipo: {
    codigo: string;
  };
  tarea: {
    nombre: string;
  };
}
