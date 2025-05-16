import { Component } from "@angular/core";
import { ClienteService } from "./cliente.service";
import { ResultsPage } from "../results-page";
import { CommonModule } from "@angular/common";
import { ModalService } from "../modal/modal.service";
import { RouterModule } from "@angular/router";
import { PaginationComponent } from "../pagination/pagination.component";

@Component({
  selector: "app-cliente",
  standalone: true,
  imports: [CommonModule, RouterModule, PaginationComponent],
  templateUrl: "clientes.component.html",
  styleUrl: "clientes.component.css",
})
export class ClienteComponent {
  resultsPage: ResultsPage = <ResultsPage>{};
  currentPage: number = 1;
  pageSize: number = 10;

  constructor(
    private clienteService: ClienteService,
    private modalService: ModalService
  ) {}

  getClientes(): void {
    this.clienteService
      .byPage(this.currentPage, this.pageSize)
      .subscribe((dataPackage) => {
        this.resultsPage = <ResultsPage>dataPackage.data;
      });
  }

  ngOnInit(): void {
    this.getClientes();
  }
  remove(id: number): void {
    let that = this;
    this.modalService
      .confirm(
        "Eliminar cliente.",
        "¿Esta seguro de que quiere eliminar el cliente?",
        "Si elimina el cliente, no lo podra utilizar luego."
      )
      .then(function () {
        that.clienteService
          .remove(id)
          .subscribe((dataPackage) => that.getClientes());
      });
  }
  onPageChangeRequested(page: number): void {
    this.currentPage = page;
    this.getClientes();
  }
}
