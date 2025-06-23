import { Injectable } from "@angular/core";
import { HttpClient } from "@angular/common/http";
import { Observable } from "rxjs";

export interface PlanificacionRaw {
  id: number;
  inicio: string; // ISO timestamp
  fin: string; // ISO timestamp
  equipo: { codigo: string };
  tarea: { nombre: string };
}

export interface DataPackage<T = any> {
  data: T;
  message: string;
  success: boolean;
}

@Injectable({ providedIn: "root" })
export class PlanificacionService {
  private baseUrl = "rest/planificacion";

  constructor(private http: HttpClient) {}

  /**
   * GET /rest/planificacion/pedido/{pedidoId}/taller/{tallerId}
   */
  getPlanificaciones(
    pedidoId: number,
    tallerId: number
  ): Observable<DataPackage<PlanificacionRaw[]>> {
    return this.http.get<DataPackage<PlanificacionRaw[]>>(
      `${this.baseUrl}/pedido/${pedidoId}/taller/${tallerId}`
    );
  }
}
