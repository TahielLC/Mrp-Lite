import { Injectable } from "@angular/core";
import { Observable, of } from "rxjs";
import { Planificacion } from "./planificacion";

@Injectable({ providedIn: "root" })
export class PlanificacionService {
  private mockPlanificaciones: Planificacion[] = [
    {
      id: 1,
      inicio: "2025-01-01T00:00:00.000+00:00",
      fin: "2025-01-06T00:00:00.000+00:00",
      equipo: { codigo: "EQ1T1" },
      tarea: { nombre: "Tarea 1 EQ1T1" },
    },
    {
      id: 2,
      inicio: "2025-01-07T00:00:00.000+00:00",
      fin: "2025-01-17T00:00:00.000+00:00",
      equipo: { codigo: "EQ2T1" },
      tarea: { nombre: "Tarea 2 EQ2T1" },
    },
  ];

  constructor() {}

  getPlanificaciones(): Observable<Planificacion[]> {
    return of(this.mockPlanificaciones);
  }
}
