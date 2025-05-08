import { Component } from "@angular/core";
import { TipoEquipo } from "./tipoEquipos";
import { ActivatedRoute } from "@angular/router";
import { TipoEquipoService } from "./tipoEquipos.service";
import { CommonModule, Location, UpperCasePipe } from "@angular/common";
import { FormsModule } from "@angular/forms";

@Component({
  selector: "app-tipo-equipos-detail",
  imports: [CommonModule, FormsModule, UpperCasePipe],
  templateUrl: "tipoEquipos-detail.component.html",
  styleUrl: "tipoEquipos-detail.component.css",
})
export class TipoEquiposDetailComponent {
  tipoEquipo!: TipoEquipo;

  constructor(
    private route: ActivatedRoute,
    private tipoEquiposService: TipoEquipoService,
    private location: Location
  ) {}

  goBack(): void {
    this.location.back();
  }
  save(): void {
    this.tipoEquiposService.save(this.tipoEquipo).subscribe((dataPackage) => {
      this.tipoEquipo = <TipoEquipo>dataPackage.data;
      this.goBack();
    });
  }
  get(): void {
    const id = this.route.snapshot.paramMap.get("id")!;
    if (id === "new") this.tipoEquipo = <TipoEquipo>{ nombre: "" };
    else {
      this.tipoEquiposService
        .get(parseInt(id!))
        .subscribe(
          (dataPackage) => (this.tipoEquipo = <TipoEquipo>dataPackage.data)
        );
    }
  }
  ngOnInit() {
    this.get();
  }
}
