import { Component } from "@angular/core";
import { CommonModule } from "@angular/common";
import { FormsModule } from "@angular/forms";
import {
  ReplanificacionService,
  ReplanificacionResultado,
} from "./replanificacion.service";

@Component({
  selector: "app-replanificacion",
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: "./replanificacion.component.html",
})
export class ReplanificacionComponent {
  // Bind al <input type="date">
  fechaBase: string = new Date().toISOString().substring(0, 10);

  // Para mostrar el resultado
  resultado?: ReplanificacionResultado;
  mensaje?: string;
  cargando = false;
  error?: string;

  constructor(private replanSvc: ReplanificacionService) {}

  lanzarReplanificacion() {
    this.error = undefined;
    this.mensaje = undefined;
    this.resultado = undefined;
    this.cargando = true;
  }
}
