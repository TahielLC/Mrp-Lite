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
        cliente: null,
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

  clienteFormatter = (cliente: Cliente) =>
    `${cliente.nombre} - ${cliente.cuit}`;

  onClienteSelect(cliente: Cliente): void {
    this.pedido.cliente = cliente;
  }

  save(): void {
    if (!this.pedido.cliente || !this.pedido.cliente.id) {
      alert("Debes seleccionar un cliente para este pedido.");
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
