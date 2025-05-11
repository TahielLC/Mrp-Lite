import { Component } from "@angular/core";
import { ResultsPage } from "../results-page";
import { PedidosService } from "./pedidos.service";
import { ModalService } from "../modal/modal.service";
import { CommonModule } from "@angular/common";
import { RouterModule } from "@angular/router";
import { PaginationComponent } from "../pagination/pagination.component";
import { ClienteService } from "../clientes/cliente.service";
import { Cliente } from "../clientes/cliente";

@Component({
  selector: "app-pedidos",
  standalone: true,
  imports: [CommonModule, RouterModule, PaginationComponent],
  templateUrl: "pedidos.component.html",
  styles: ``,
})
export class PedidosComponent {
  resultsPage: ResultsPage = <ResultsPage>{};
  currentPage = 1;
  pageSize = 10;

  constructor(
    private pedidosService: PedidosService,
    private clienteService: ClienteService,
    private modalService: ModalService
  ) {}

  ngOnInit(): void {
    this.loadPedidos();
  }

  loadPedidos(): void {
    this.pedidosService
      .byPage(this.currentPage, this.pageSize)
      .subscribe((pkg) => {
        this.resultsPage = pkg.data as ResultsPage;

        // 🔥 Por cada pedido, si trae cliente.id, cargamos el objeto completo
        this.resultsPage.content.forEach((ped: any) => {
          if (ped.cliente && ped.cliente.id) {
            this.clienteService.get(ped.cliente.id).subscribe((cpkg) => {
              ped.cliente = cpkg.data as Cliente;
            });
          }
        });
      });
  }
  remove(id: number): void {
    this.modalService
      .confirm(
        "Eliminar pedido",
        "¿Seguro que deseas eliminar este pedido?",
        "Esta acción no se puede deshacer."
      )
      .then(() =>
        this.pedidosService.remove(id).subscribe(() => this.loadPedidos())
      );
  }
  onPageChangeRequested(page: number): void {
    this.currentPage = page;
    this.loadPedidos();
  }
}
