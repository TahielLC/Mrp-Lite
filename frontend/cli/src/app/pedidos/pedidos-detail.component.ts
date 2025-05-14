import { Component } from "@angular/core";
import { PedidoFabricacion } from "./pedido";
import { ActivatedRoute, Router } from "@angular/router";
import { PedidosService } from "./pedidos.service";
import { CommonModule, Location } from "@angular/common";
import { FormsModule } from "@angular/forms";
import { ClienteService } from "../clientes/cliente.service";
import { Cliente } from "../clientes/cliente";
import {
  catchError,
  debounceTime,
  distinctUntilChanged,
  map,
  Observable,
  of,
  switchMap,
  tap,
} from "rxjs";
import { NgbTypeahead } from "@ng-bootstrap/ng-bootstrap";
import { Producto } from "../productos/producto";
import { ProductosService } from "../productos/productos.service";

@Component({
  selector: "app-pedidos-detail",
  standalone: true,
  imports: [CommonModule, FormsModule, NgbTypeahead],
  templateUrl: "pedidos-detail.component.html",
  styles: ``,
})
export class PedidosDetailComponent {
  pedido!: PedidoFabricacion;
  searching: boolean = false;
  searchFailed: boolean = false;
  clientes: Cliente[] = [];
  constructor(
    private route: ActivatedRoute,
    private service: PedidosService,
    private productoService: ProductosService,
    private clienteService: ClienteService,
    private location: Location,
    private router: Router
  ) {}

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get("id");
    if (idParam === "new") {
      this.pedido = {
        fecha_pedido: "",
        fecha_entrega: "",
        cantidad: 0,
        productos: null,
        clientes: null,
      };
    } else if (idParam) {
      const idNum = +idParam;
      this.service.findAll().subscribe((pkg) => {
        const list = pkg.data as PedidoFabricacion[];
        const found = list.find((p) => p.id === idNum);
        if (found) {
          this.pedido = found;
        } else {
          this.router.navigate(["/pedidos"]);
        }
      });
    } else {
      this.router.navigate(["/pedidos"]);
    }
  }

  searchCliente = (text$: Observable<string>): Observable<Cliente[]> =>
    text$.pipe(
      debounceTime(300),
      distinctUntilChanged(),
      tap(() => (this.searching = true)),
      switchMap((term) =>
        this.clienteService.search(term).pipe(
          map((response) => <Cliente[]>response.data),
          tap(() => (this.searchFailed = false)),
          catchError(() => {
            this.searchFailed = true;
            return of([]);
          })
        )
      ),
      tap(() => (this.searching = false))
    );
  searchProducto = (text$: Observable<string>): Observable<any[]> =>
    text$.pipe(
      debounceTime(300),
      distinctUntilChanged(),
      tap(() => (this.searching = true)),
      switchMap((term) =>
        this.productoService
          .search(term)
          .pipe(
            map((response) => {
              let productos = <Producto[]>response.data;
              return productos;
            })
          )
          .pipe(
            tap(() => (this.searchFailed = false)),
            catchError(() => {
              this.searchFailed = true;
              return of([]);
            })
          )
      ),
      tap(() => (this.searching = false))
    );
  productoFormatter = (p: Producto) => (p ? p.nombre : "");

  clienteFormatter = (cliente: Cliente) =>
    cliente ? `${cliente.nombre} (${cliente.cuit})` : "";

  onClienteSelect(cliente: Cliente): void {
    this.pedido.clientes = cliente;
  }
  save(): void {
    if (!this.pedido.clientes || !this.pedido.clientes.id) {
      alert("Debes seleccionar un cliente para este pedido.");
      return;
    }
    if (!this.pedido.productos?.id) {
      alert("Debes seleccionar un producto para este pedido.");
      return;
    }

    this.service
      .save(this.pedido)
      .subscribe(() => this.router.navigate(["/pedidos"]));
  }

  goBack(): void {
    this.location.back();
  }
}
