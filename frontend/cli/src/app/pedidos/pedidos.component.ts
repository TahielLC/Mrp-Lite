import { Component } from "@angular/core";
import { ResultsPage } from "../results-page";
import { PedidosService } from "./pedidos.service";
import { ModalService } from "../modal/modal.service";
import { CommonModule } from "@angular/common";
import { RouterModule } from "@angular/router";
import { PaginationComponent } from "../pagination/pagination.component";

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
