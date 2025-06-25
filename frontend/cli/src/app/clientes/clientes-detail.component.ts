import { CommonModule, UpperCasePipe, Location } from "@angular/common";
import { Component } from "@angular/core";
import { FormsModule } from "@angular/forms";
import { Cliente } from "./cliente";
import { ActivatedRoute } from "@angular/router";
import { ClienteService } from "./cliente.service";

@Component({
  selector: "app-clientes-detail",
  standalone: true,
  imports: [FormsModule, CommonModule],
  templateUrl: "clientes-detail.component.html",
  styles: ``,
})
export class ClientesDetailComponent {
  cliente!: Cliente;

  constructor(
    private route: ActivatedRoute,
    private clienteService: ClienteService,
    private location: Location
  ) {}

  goBack(): void {
    this.location.back();
  }

  save(): void {
    this.clienteService.save(this.cliente).subscribe((dataPackage) => {
      this.cliente = <Cliente>dataPackage.data;
      window.location.reload();
    });
  }

  get(): void {
    const id = this.route.snapshot.paramMap.get("id")!;
    if (id === "new") this.cliente = <Cliente>{ nombre: "" };
    else {
      this.clienteService
        .get(parseInt(id!))
        .subscribe((dataPackage) => (this.cliente = <Cliente>dataPackage.data));
    }
  }

  ngOnInit() {
    this.get();
  }
}
