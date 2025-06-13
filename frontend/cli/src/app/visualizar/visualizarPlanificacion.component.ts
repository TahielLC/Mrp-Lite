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

  constructor(private planificacionService: PlanificacionService) {}

  ngOnInit(): void {
    this.planificacionService.getPlanificaciones().subscribe((data) => {
      this.planificaciones = data;
    });
  }
}
