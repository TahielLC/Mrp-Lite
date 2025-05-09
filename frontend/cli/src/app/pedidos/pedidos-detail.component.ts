import { Component } from "@angular/core";
import { PedidoFabricacion } from "./pedido";
import { ActivatedRoute, Router } from "@angular/router";
import { PedidosService } from "./pedidos.service";
import { CommonModule, Location } from "@angular/common";
import { FormsModule } from "@angular/forms";

@Component({
  selector: "app-pedidos-detail",
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: "pedidos-detail.component.html",
  styles: ``,
})
export class PedidosDetailComponent {
  pedido!: PedidoFabricacion;

  constructor(
    private route: ActivatedRoute,
    private service: PedidosService,
    private location: Location,
    private router: Router
  ) {}
  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get("id");
    if (idParam === "new") {
      this.pedido = { fecha_pedido: "", fecha_entrega: "", cantidad: 0 };
    } else if (idParam) {
      const idNum = +idParam;
      this.service.findAll().subscribe((pkg) => {
        const list = pkg.data as PedidoFabricacion[];
        const found = list.find((p) => p.id === idNum);
        if (found) {
          this.pedido = found;
        } else {
          // manejar caso no encontrado (redirigir o mostrar error)
          this.router.navigate(["/pedidos"]);
        }
      });
    } else {
      // idParam es null, regresar a listado
      this.router.navigate(["/pedidos"]);
    }
  }

  save(): void {
    this.service
      .save(this.pedido)
      .subscribe(() => this.router.navigate(["/pedidos"]));
  }
  goBack(): void {
    this.location.back();
  }
}
