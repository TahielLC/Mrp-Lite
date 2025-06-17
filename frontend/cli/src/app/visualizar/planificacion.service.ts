import { Injectable } from "@angular/core";
import { Observable, of } from "rxjs";
import { Planificacion } from "./planificacion";
import { HttpClient } from "@angular/common/http";

@Injectable({ providedIn: "root" })
export class PlanificacionService {
  private apiUrl = "http://localhost:8080/planificacion";

  constructor(private http: HttpClient) {}

  // Obtiene todas las planificaciones
  getPlanificaciones(): Observable<Planificacion[]> {
    return this.http.get<Planificacion[]>(this.apiUrl);
  }

  // Ejemplo para obtener planificaciones filtradas por pedido y taller
  getPlanificacionesPorPedidoYTaller(
    pedidoId: number,
    tallerId: number
  ): Observable<Planificacion[]> {
    return this.http.get<Planificacion[]>(
      `${this.apiUrl}/pedido/${pedidoId}/taller/${tallerId}`
    );
  }
}
