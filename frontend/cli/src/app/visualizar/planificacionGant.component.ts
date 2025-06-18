import { Planificacion } from "./planificacion";

import {
  Component,
  Input,
  OnChanges,
  SimpleChanges,
  AfterViewInit,
  ViewChild,
  ElementRef,
} from "@angular/core";

declare const google: any;

@Component({
  selector: "app-gantt-chart",
  template: `
    <div #timelineContainer style="width: 100%; height: 400px;"></div>
  `,
})
export class PlanificacionGanttComponent implements OnChanges, AfterViewInit {
  @Input() data: Planificacion[] = [];
  @ViewChild("timelineContainer", { static: true })
  timelineContainer!: ElementRef<HTMLDivElement>;

  private chart: any;

  ngAfterViewInit(): void {
    // Cargamos el paquete timeline y luego dibujamos
    google.charts.load("current", { packages: ["timeline"] });
    google.charts.setOnLoadCallback(() => this.drawChart());
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes["data"] && !changes["data"].firstChange) {
      this.drawChart();
    }
  }

  private drawChart(): void {
    // 1) Asegúrate de que this.data sea realmente un arreglo
    if (!Array.isArray(this.data) || this.data.length === 0) {
      // nada que dibujar, salimos
      return;
    }

    if (!this.timelineContainer?.nativeElement) return;

    const container = this.timelineContainer.nativeElement;
    const dataTable = new google.visualization.DataTable();

    dataTable.addColumn({ type: "string", id: "Equipo" });
    dataTable.addColumn({ type: "string", id: "Tarea" });
    dataTable.addColumn({ type: "date", id: "Inicio" });
    dataTable.addColumn({ type: "date", id: "Fin" });

    // this.data.forEach((p) =>
    //   dataTable.addRow([
    //     p.equipo.codigo,
    //     p.tarea.nombre,
    //     new Date(p.inicio),
    //     new Date(p.fin),
    //   ])
    // );
    // por esto:
    this.data.forEach((p) => {
      // extraemos solo la parte YYYY-MM-DD
      const [y1, m1, d1] = p.inicio.substring(0, 10).split("-").map(Number);
      const [y2, m2, d2] = p.fin.substring(0, 10).split("-").map(Number);

      // construimos fechas locales
      const inicioLocal = new Date(y1, m1 - 1, d1);
      const finLocal = new Date(y2, m2 - 1, d2);

      dataTable.addRow([
        p.equipo.codigo,
        p.tarea.nombre,
        inicioLocal,
        finLocal,
      ]);
    });

    const options = {
      timeline: { showRowLabels: true, colorByRowLabel: true },
      height: container.clientHeight,
    };

    if (!this.chart) {
      this.chart = new google.visualization.Timeline(container);
    }
    this.chart.draw(dataTable, options);
  }
}
