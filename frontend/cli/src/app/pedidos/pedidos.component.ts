import { Component } from "@angular/core";
import { ResultsPage } from "../results-page";
import { PedidosService } from "./pedidos.service";
import { ModalService } from "../modal/modal.service";
import { CommonModule } from "@angular/common";
import { RouterModule } from "@angular/router";
import { PaginationComponent } from "../pagination/pagination.component";
import { ClienteService } from "../clientes/cliente.service";
import { Cliente } from "../clientes/cliente";
import { ReplanificacionService } from "../rePlanificacion/replanificacion.service";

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

  // para el botón de replanificar
  pendientesCount = 0;
  cargandoReplan = false;

  constructor(
    private pedidosService: PedidosService,
    private clienteService: ClienteService,
    private modalService: ModalService,
    private replanService: ReplanificacionService
  ) {}

  ngOnInit(): void {
    this.loadPedidos();
  }

  loadPedidos(): void {
    this.pedidosService
      .byPage(this.currentPage, this.pageSize)
      .subscribe((pkg) => {
        this.resultsPage = pkg.data as ResultsPage;

        // 1) Recalcula cuántos pedidos no están en PLANIFICADO:
        this.pendientesCount = this.resultsPage.content.filter(
          (p: any) => p.estadoPedido !== "PLANIFICADO"
        ).length;

        // 2) Carga completa de cada cliente
        this.resultsPage.content.forEach((ped: any) => {
          // tu propiedad se llama "clientes"
          if (ped.clientes && ped.clientes.id) {
            this.clienteService.get(ped.clientes.id).subscribe({
              next: (cpkg) => (ped.clientes = cpkg.data as Cliente),
              error: () => {
                // si falla, puedes dejar el objeto mínimo o un placeholder
                console.warn(`Cliente ${ped.clientes.id} no encontrado`);
              },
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
  onReplanPEAll() {
    const today = new Date();
    const dd = String(today.getDate()).padStart(2, "0");
    const mm = String(today.getMonth() + 1).padStart(2, "0");
    const yyyy = today.getFullYear();
    const fechaBase = `${dd}/${mm}/${yyyy}`;

    this.cargandoReplan = true;
    this.replanService.replanificarTodosPE(fechaBase).subscribe(
      (pkg) => {
        alert(pkg.message);
        this.loadPedidos();
        this.cargandoReplan = false;
      },
      (err) => {
        alert("Error replanificando PE masivo");
        this.cargandoReplan = false;
      }
    );
  }

  onReplanEDFAll() {
    // usaremos hoy como default, aunque cada pedido usa su propia fecha_entrega
    const today = new Date();
    const dd = String(today.getDate()).padStart(2, "0");
    const mm = String(today.getMonth() + 1).padStart(2, "0");
    const yyyy = today.getFullYear();
    const fechaEntrega = `${dd}/${mm}/${yyyy}`;

    this.cargandoReplan = true;
    this.replanService.replanificarTodosEDF(fechaEntrega).subscribe(
      (pkg) => {
        alert(pkg.message);
        this.loadPedidos();
        this.cargandoReplan = false;
      },
      (err) => {
        alert("Error replanificando EDF masivo");
        this.cargandoReplan = false;
      }
    );
  }
  // onReplanPE(pedidoId: number) {
  //   const today = new Date().toISOString().substring(0, 10);
  //   this.replanService.replanificarPedidoPE(pedidoId, today).subscribe(
  //     (pkg) => {
  //       alert(pkg.message);
  //       this.loadPedidos();
  //     },
  //     (_) => alert("Error al replanificar PE")
  //   );
  // }

  // onReplanEDF(pedidoId: number) {
  //   const pedido = this.resultsPage.content.find((p) => p.id === pedidoId);
  //   if (!pedido || !pedido.fecha_entrega) {
  //     alert("No se encontró la fecha de entrega para este pedido.");
  //     return;
  //   }

  //   // Formateo manual para asegurar dd/MM/yyyy
  //   const fecha = new Date(pedido.fecha_entrega);
  //   const day = fecha.getDate().toString().padStart(2, "0");
  //   const month = (fecha.getMonth() + 1).toString().padStart(2, "0");
  //   const year = fecha.getFullYear();
  //   const fechaEntrega = `${day}/${month}/${year}`;

  //   this.replanService.replanificarPedidoEDF(pedidoId, fechaEntrega).subscribe(
  //     (pkg) => {
  //       alert(pkg.message);
  //       this.loadPedidos();
  //     },
  //     (_) => alert("Error al replanificar EDF")
  //   );
  // }
}
