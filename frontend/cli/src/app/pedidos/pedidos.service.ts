import { HttpClient } from "@angular/common/http";
import { Injectable } from "@angular/core";
import { Observable } from "rxjs";
import { DataPackage } from "../data-package";
import { PedidoFabricacion } from "./pedido";

@Injectable({
  providedIn: "root",
})
export class PedidosService {
  private pedidosUrl = "rest/pedidos";
  constructor(private http: HttpClient) {}

  byPage(page: number, size: number): Observable<DataPackage> {
    return this.http.get<DataPackage>(
      `${this.pedidosUrl}/page?page=${page - 1}&size=${size}`
    );
  }
  save(pedido: PedidoFabricacion): Observable<DataPackage> {
    return pedido.id
      ? this.http.put<DataPackage>(this.pedidosUrl, pedido)
      : this.http.post<DataPackage>(this.pedidosUrl, pedido);
  }
  // opcional: eliminar
  remove(id: number): Observable<DataPackage> {
    return this.http.delete<DataPackage>(`${this.pedidosUrl}/${id}`);
  }

  // opcional: listar todo (sin paginar)
  findAll(): Observable<DataPackage> {
    return this.http.get<DataPackage>(this.pedidosUrl);
  }
}
