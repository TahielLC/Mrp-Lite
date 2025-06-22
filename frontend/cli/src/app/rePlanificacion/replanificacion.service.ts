import { Injectable } from "@angular/core";
import { HttpClient, HttpParams } from "@angular/common/http";
import { Observable } from "rxjs";

export interface ReplanificacionResultado {
  replanificados: number;
  noPlanificables: number;
}

export interface DataPackage<T = any> {
  data: T;
  message: string;
  success: boolean;
}

@Injectable({
  providedIn: "root",
})
export class ReplanificacionService {
  private base = "rest/replanificacion";

  constructor(private http: HttpClient) {}

  replanificarTodosPE(
    fechaBase: string
  ): Observable<DataPackage<ReplanificacionResultado>> {
    const params = new HttpParams().set("fechaBase", fechaBase);
    return this.http.post<DataPackage<ReplanificacionResultado>>(
      `${this.base}/pe`,
      null,
      { params }
    );
  }

  replanificarTodosEDF(
    fechaEntrega: string
  ): Observable<DataPackage<ReplanificacionResultado>> {
    const params = new HttpParams().set("fechaEntrega", fechaEntrega);
    return this.http.post<DataPackage<ReplanificacionResultado>>(
      `${this.base}/edf`,
      null,
      { params }
    );
  }
}
