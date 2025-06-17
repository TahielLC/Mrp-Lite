import { Component, OnInit } from "@angular/core";
import { PlanificacionService } from "./planificacion.service";
import { Planificacion } from "./planificacion";
import { PlanificacionGanttComponent } from "./planificacionGant.component";
import { CommonModule } from "@angular/common";

@Component({
  selector: "app-visualizar-planificacion",
  standalone: true,
  imports: [CommonModule, PlanificacionGanttComponent],
  templateUrl: "./visualizarPlanificacion.component.html",
})
export class VisualizarPlanificacionComponent implements OnInit {
  planificaciones: Planificacion[] = [];
  tallerNombre = "";
  tallerId!: number;

  error: string | null = null;

  constructor(private planificacionService: PlanificacionService) {}

  ngOnInit(): void {
    this.planificacionService.getPlanificaciones().subscribe({
      next: (resp: any) => {
        console.log("Backend:", resp);
        this.planificaciones = resp.data; // ↪ extraigo aquí el arreglo
      },
      error: (err) => {
        console.error(err);
        // opcional: mostrar un mensaje de error en la UI
      },
    });
  }
}
