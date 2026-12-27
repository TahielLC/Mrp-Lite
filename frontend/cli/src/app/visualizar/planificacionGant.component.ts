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
import {
  debounceTime,
  distinctUntilChanged,
  switchMap,
  map,
  Observable,
  tap,
} from "rxjs";
import { TalleresService } from "../talleres/talleres.service";
import { Taller } from "../talleres/talleres";
import { catchError, of } from "rxjs";
import { NgbTypeaheadModule } from "@ng-bootstrap/ng-bootstrap";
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
  imports: [FormsModule, NgbTypeaheadModule],
})
export class PlanificacionGanttComponent implements OnInit {
  pedidoId?: number;
  tallerId?: number;
  planificaciones: Planificacion[] = [];
  searching = false;
  searchFailed = false;
  selectedTaller?: Taller; // Nueva propiedad para el taller seleccionado

  @ViewChild("timelineContainer", { static: true })
  timelineContainer!: ElementRef<HTMLDivElement>;

  private chart: any;

  constructor(
    private svc: PlanificacionService,
    private tallerService: TalleresService
  ) {}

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

  // private drawChart(): void {
  //   if (!this.planificaciones.length) return;
  //   const container =
  //     this.timelineContainer.nativeElement.querySelector("#timeline");
  //   if (!container) return;

  //   // 1) Creamos la DataTable sólo con fila, etiqueta, inicio y fin
  //   const dataTable = new google.visualization.DataTable();
  //   dataTable.addColumn({ type: "string", id: "Equipo" });
  //   dataTable.addColumn({ type: "string", id: "Tarea" });
  //   dataTable.addColumn({ type: "date", id: "Inicio" });
  //   dataTable.addColumn({ type: "date", id: "Fin" });

  //   // 2) Llenamos una fila por planificación, pero todas con el mismo "Equipo"
  //   this.planificaciones.forEach((p) => {
  //     const inicio = new Date(p.inicio);
  //     const fin = new Date(p.fin);

  //     // opcional: formatear fechas para incluirlas en la etiqueta
  //     const inicioFmt = this.formatDate(inicio);
  //     const finFmt = this.formatDate(fin);
  //     const tareaLabel = `${p.tareaNombre} (${inicioFmt} – ${finFmt})`;

  //     dataTable.addRow([p.equipoCodigo, tareaLabel, inicio, fin]);
  //   });

  //   // 3) Configuramos el Timeline para agrupar por fila (Equipo)
  //   const options = {
  //     backgroundColor: "#f5f5f5",
  //     timeline: {
  //       showRowLabels: true,
  //       groupByRowLabel: true,
  //       colorByRowLabel: true,
  //     },
  //     hAxis: {
  //       gridlines: { color: "#ddd" },
  //       format: "HH:mm",
  //     },
  //     height: container.clientHeight || 300,
  //   };

  //   // 4) Dibujamos
  //   if (!this.chart) {
  //     this.chart = new google.visualization.Timeline(container);
  //   }
  //   this.chart.draw(dataTable, options);
  // }
  private drawChart(): void {
    if (!this.planificaciones.length) return;
    const container =
      this.timelineContainer.nativeElement.querySelector("#timeline");
    if (!container) return;

    // 1) Creamos la DataTable con 5 columnas: Equipo, Tarea, Inicio, Fin y Tooltip
    const dataTable = new google.visualization.DataTable();
    dataTable.addColumn({ type: "string", id: "Equipo" });
    dataTable.addColumn({ type: "string", id: "Tarea" });
    dataTable.addColumn({ type: "date", id: "Inicio" });
    dataTable.addColumn({ type: "date", id: "Fin" });
    dataTable.addColumn({ type: "string", role: "tooltip", p: { html: true } });

    // 2) Llenamos filas
    this.planificaciones.forEach((p) => {
      const inicio = new Date(p.inicio);
      const fin = new Date(p.fin);
      const durMin = Math.round((fin.getTime() - inicio.getTime()) / 60000);

      // etiqueta «Tarea (dd/MM/yy – dd/MM/yy)»
      const inicioFmt = this.formatDate(inicio);
      const finFmt = this.formatDate(fin);
      const tareaLabel = `${p.tareaNombre} (${inicioFmt} – ${finFmt})`;

      // nuestro tooltip personalizado
      const tooltip = `
      <div style="padding:8px; font-size:0.9em">
        <strong>${p.tareaNombre}</strong><br/>
        ${this.formatDt(inicio)} – ${this.formatDt(fin)}<br/>
        Duración: <strong>${durMin} min</strong>
      </div>`;

      dataTable.addRow([p.equipoCodigo, tareaLabel, inicio, fin, tooltip]);
    });

    // 3) Opciones, indicando que el tooltip es HTML
    const options = {
      backgroundColor: "#f5f5f5",
      tooltip: { isHtml: true },
      timeline: {
        showRowLabels: true,
        groupByRowLabel: true,
        colorByRowLabel: true,
      },
      hAxis: {
        gridlines: { color: "#ddd" },
        format: "HH:mm",
      },
      height: container.clientHeight || 300,
    };

    // 4) Dibujamos
    if (!this.chart) {
      this.chart = new google.visualization.Timeline(container);
    }
    this.chart.draw(dataTable, options);
  }

  /** dd/MM/yyyy HH:mm */
  private formatDt(d: Date): string {
    const DD = d.getDate().toString().padStart(2, "0");
    const MM = (d.getMonth() + 1).toString().padStart(2, "0");
    const YYYY = d.getFullYear();
    const hh = d.getHours().toString().padStart(2, "0");
    const mi = d.getMinutes().toString().padStart(2, "0");
    return `${DD}/${MM}/${YYYY} ${hh}:${mi}`;
  }
  // helper para formatDate a dd/MM/yy
  private formatDate(d: Date): string {
    const DD = d.getDate().toString().padStart(2, "0");
    const MM = (d.getMonth() + 1).toString().padStart(2, "0");
    const YY = d.getFullYear().toString().slice(-2);
    return `${DD}/${MM}/${YY}`;
  }

  // Agregar el método para manejar la selección
  onTallerSelected(event: any) {
    this.selectedTaller = event.item;
    this.tallerId = this.selectedTaller?.id;
    console.log("Taller seleccionado:", this.selectedTaller);
  }

  // Agrega esta importación si no la tienes

  searchTaller = (text$: Observable<string>): Observable<Taller[]> =>
    text$.pipe(
      debounceTime(300),
      distinctUntilChanged(),
      tap(() => (this.searching = true)),
      switchMap((term) =>
        this.tallerService.search(term).pipe(
          map((pkg) => pkg.data as Taller[]), // Conversión explícita aquí
          catchError(() => {
            this.searchFailed = true;
            return of([]); // Si ocurre un error, devolvemos una lista vacía
          })
        )
      ),
      tap(() => (this.searching = false))
    );

  // Formateadores para el Typeahead
  resultFormatTaller = (value: any) => value.nombre;
  inputFormatTaller = (value: any) => (value ? value.nombre : null);
}
