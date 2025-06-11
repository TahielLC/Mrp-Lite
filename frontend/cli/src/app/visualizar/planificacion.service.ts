import { Injectable } from "@angular/core";
import { HttpClient } from "@angular/common/http";
import { map, Observable } from "rxjs";

import { DataPackageList } from "../../data-package-list";
import { Planificacion } from "./planificacion";
import { DataPackage } from "../data-package";

@Injectable({ providedIn: "root" })
export class PlanificacionService {
  private baseUrl = "http://localhost:8080/planificacion";

  constructor(private http: HttpClient) {}

  /**
   * Recupera las planificaciones de un pedido y taller.
   * Devuelve un Observable de Planificacion[], casteando internamente el campo data.
   */
  getPlanificaciones(
    pedidoId: number,
    tallerId: number
  ): Observable<Planificacion[]> {
    const url = `${this.baseUrl}/pedido/${pedidoId}/taller/${tallerId}`;
    return this.http.get<DataPackage>(url).pipe(
      map((pkg) => {
        if (pkg.status !== 200) {
          // Si el backend devuelve un error lógico
          throw new Error(pkg.message);
        }
        // Aquí casteamos pkg.data (object) a Planificacion[]
        return pkg.data as Planificacion[];
      })
    );
  }
}
