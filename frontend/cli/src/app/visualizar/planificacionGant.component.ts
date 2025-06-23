import {
  Component,
  OnInit,
  AfterViewInit,
  ElementRef,
  ViewChild,
} from "@angular/core";
import { FormsModule } from "@angular/forms";
import {
  PlanificacionService,
  PlanificacionRaw,
} from "./planificacion.service";

interface Planificacion {
  equipoCodigo: string;
  tareaNombre: string;
  inicio: Date;
  fin: Date;
}
declare const google: any;
@Component({
  selector: "app-planificacion-gantt",
  templateUrl: "./planificacionGant.component.html",
  styleUrls: ["./planificacionGant.css"],
  standalone: true,
  imports: [FormsModule],
})
export class PlanificacionGanttComponent implements OnInit {
  pedidoId?: number;
  tallerId?: number;
  planificaciones: Planificacion[] = [];

  @ViewChild("timelineContainer", { static: true })
  timelineContainer!: ElementRef<HTMLDivElement>;

  private chart: any;

  constructor(private svc: PlanificacionService) {}

  ngOnInit() {
    // ya no cargamos aquí
  }
  cargarPlanificaciones() {
    console.log(
      ">> cargarPlanificaciones() llamado con",
      this.pedidoId,
      this.tallerId
    );
    if (!this.pedidoId || !this.tallerId) {
      alert("Debe indicar Pedido ID y Taller ID");
      return;
    }

    this.svc.getPlanificaciones(this.pedidoId, this.tallerId).subscribe({
      next: (pkg) => {
        // 1) No chequeamos pkg.success, confiamos en el 200 HTTP
        console.log("Datos recibidos:", pkg);

        // 2) Guardamos y dibujamos
        this.planificaciones = pkg.data.map((p) => ({
          equipoCodigo: p.equipo.codigo,
          tareaNombre: p.tarea.nombre,
          inicio: new Date(p.inicio),
          fin: new Date(p.fin),
        }));
        console.log(
          "Planificaciones cargadas, filas=",
          this.planificaciones.length
        );

        // 3) Cargamos y dibujamos en Charts
        google.charts.load("current", { packages: ["timeline"] });
        google.charts.setOnLoadCallback(() => {
          console.log("Google Charts listo, vamos a dibujar…");
          setTimeout(() => this.drawChart(), 0);
        });
      },
      error: (err) => {
        console.error("Error HTTP al obtener planificaciones", err);
        alert("Error al obtener planificaciones");
      },
    });
  }
  private drawChart() {
    if (!this.planificaciones.length) return;

    const container =
      this.timelineContainer.nativeElement.querySelector("#timeline");
    if (!container) return;

    // 1) Prepara la DataTable
    const dataTable = new google.visualization.DataTable();
    dataTable.addColumn({ type: "string", id: "Fila" }); // etiqueta de fila única
    dataTable.addColumn({ type: "string", id: "Tarea" });
    dataTable.addColumn({ type: "date", id: "Inicio" });
    dataTable.addColumn({ type: "date", id: "Fin" });

    // 2) Añade cada planificación en su propia fila
    this.planificaciones.forEach((p, idx) => {
      // Creamos un label único por fila (puede ser 'EQ1#0', 'EQ1#1', etc)
      const filaLabel = `${p.equipoCodigo}#${idx + 1}`;
      dataTable.addRow([filaLabel, p.tareaNombre, p.inicio, p.fin]);
    });

    // 3) Opciones: desactivar agrupamiento y colorear por fila
    const height = this.timelineContainer.nativeElement.clientHeight || 300;
    const options = {
      timeline: {
        showRowLabels: true,
        groupByRowLabel: false, // ← no agrupa filas con misma etiqueta
        colorByRowLabel: true,
      },
      height,
    };

    // 4) Dibuja
    this.chart = new google.visualization.Timeline(container as HTMLElement);
    this.chart.draw(dataTable, options);
  }
}
