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

  private drawChart() {
    if (!this.planificaciones.length) return;
    const container =
      this.timelineContainer.nativeElement.querySelector("#timeline");
    if (!container) return;

    const dataTable = new google.visualization.DataTable();
    dataTable.addColumn({ type: "string", id: "Fila" }); // fila
    dataTable.addColumn({ type: "string", id: "Tarea" }); // etiqueta
    dataTable.addColumn({ type: "date", id: "Inicio" }); // inicio
    dataTable.addColumn({ type: "date", id: "Fin" }); // fin
    dataTable.addColumn({ type: "string", role: "style" }); // style (color)

    // Rellenamos filas
    this.planificaciones.forEach((p, idx) => {
      const filaLabel = `${p.equipoCodigo}#${idx + 1}`;
      const color = "#4285F4"; // Color sólido para la barra

      // Formateamos las fechas a dd/MM/aa
      const inicioFormatted = this.formatDate(p.inicio);
      const finFormatted = this.formatDate(p.fin);

      // Concatenamos la tarea con las fechas
      const tareaLabel = `${p.tareaNombre} (${inicioFormatted} - ${finFormatted})`;

      dataTable.addRow([
        filaLabel,
        tareaLabel,
        p.inicio,
        p.fin,
        `fill-color: ${color}`, // Estilo de la barra
      ]);
    });

    const height = this.timelineContainer.nativeElement.clientHeight || 300;
    const options = {
      backgroundColor: "#f5f5f5",
      timeline: {
        showRowLabels: true,
        groupByRowLabel: false,
        colorByRowLabel: false, // Ya coloreamos manualmente
      },
      hAxis: {
        gridlines: { color: "#ddd" },
      },
      height,
    };

    this.chart = new google.visualization.Timeline(container);
    this.chart.draw(dataTable, options);
  }

  // Método para formatear fechas
  private formatDate(date: Date): string {
    const day = date.getDate().toString().padStart(2, "0");
    const month = (date.getMonth() + 1).toString().padStart(2, "0");
    const year = date.getFullYear().toString().slice(-2); // Últimos 2 dígitos
    return `${day}/${month}/${year}`;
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
