import { Component, OnInit } from "@angular/core";

import { ProductosService } from "../productos/productos.service";
import { TalleresService } from "../talleres/talleres.service";
import { Planificacion } from "./planificacion";
import { PlanificacionService } from "./planificacion.service";

import { CommonModule } from "@angular/common";
import { RouterModule } from "@angular/router";
import { FormsModule } from "@angular/forms";

import Gantt from "frappe-gantt";

@Component({
  selector: "app-visualizar",
  standalone: true,
  imports: [CommonModule, RouterModule, FormsModule],
  templateUrl: "visualizar.component.html",
})
export class VisualizarComponent implements OnInit {
  pedidoId!: number;
  tallerId!: number;

  constructor(private planifSvc: PlanificacionService) {}

  cargar() {
    // 1) Llamar al servicio
    this.planifSvc.getPlanificaciones(this.pedidoId, this.tallerId).subscribe({
      next: (planis) => this.dibujarGantt(planis),
      error: (err) => console.error("Error al cargar planificaciones:", err),
    });
  }
  private cargarScriptFrappeGantt(): Promise<void> {
    return new Promise((resolve, reject) => {
      if ((window as any).Gantt) {
        resolve();
        return;
      }

      const script = document.createElement("script");
      script.src = "https://unpkg.com/frappe-gantt/dist/frappe-gantt.js";
      script.onload = () => resolve();
      script.onerror = () => reject("No se pudo cargar frappe-gantt.js");
      document.body.appendChild(script);
    });
  }

  private dibujarGantt(planis: Planificacion[]) {
    // 2) Convertir a formato Frappe
    const tasks = planis.map((p) => ({
      id: p.id.toString(),
      name: `${p.tarea.nombre} / ${p.equipo.codigo}`,
      start: p.inicio.substring(0, 10),
      end: p.fin.substring(0, 10),
      progress: 0,
      dependencies: "",
    }));

    // 3) Borrar contenido previo y crear nuevo Gantt
    const container = document.getElementById("gantt-target")!;
    container.innerHTML = ""; // limpiar
    new Gantt(container, tasks, {
      header_height: 50,
      column_width: 30,
      step: 24,
      view_mode: "Day", // vista inicial
      // (si quieres, puedes omitir view_modes y quedarte solo con view_mode)
      bar_height: 20,
      padding: 18,
      popup_trigger: "click",
    });
  }

  ngOnInit(): void {
    this.cargar();
  }
}
