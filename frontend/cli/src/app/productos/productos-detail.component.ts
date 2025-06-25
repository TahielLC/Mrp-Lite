import { Component } from "@angular/core";
import { Producto } from "./producto";
import { ActivatedRoute } from "@angular/router";
import { ProductosService } from "./productos.service";
import { TipoEquipoService } from "../talleres/tipoEquipos/tipoEquipos.service";
import { CommonModule, Location } from "@angular/common";
import { ModalService } from "../modal/modal.service";
import { Tarea } from "./tarea";
import {
  catchError,
  debounceTime,
  distinctUntilChanged,
  map,
  Observable,
  of,
  switchMap,
  tap,
} from "rxjs";
import { TipoEquipo } from "../talleres/tipoEquipos/tipoEquipos";
import { FormsModule } from "@angular/forms";
import { NgbTypeahead, NgbTypeaheadModule } from "@ng-bootstrap/ng-bootstrap";
import { TareasService } from "./tareas.service";

@Component({
  selector: "app-productos-detail",
  imports: [CommonModule, FormsModule, NgbTypeaheadModule],
  templateUrl: "productos-detail.component.html",
  styleUrl: "productos-detail.component.css",
})
export class ProductosDetailComponent {
  producto!: Producto;
  tarea: Tarea = {
    id: 0,
    nombre: "",
    orden: 0,
    tiempo: 0,
    tipoEquipo: { id: 0, nombre: "" },
  };
  searching: boolean = false;
  searchFailed: boolean = false;
  allTareas: Tarea[] = [];

  constructor(
    private route: ActivatedRoute,
    private productoService: ProductosService,
    private tipoEquipoService: TipoEquipoService,
    private tareasService: TareasService,
    private location: Location,
    private modalService: ModalService
  ) {}

  /**
   * Refresca la lista de todos los equipos disponibles.
   */
  private loadAllTareas() {
    this.tareasService.byPage(1, 1000).subscribe((pkg) => {
      const data = (pkg.data as any).content || pkg.data;
      this.allTareas = data as Tarea[];
    });
  }
  ngOnInit() {
    this.loadAllTareas();
    this.get();
    this.tarea = {
      id: 0,
      nombre: "",
      orden: 0,
      tiempo: 0,
      tipoEquipo: { id: 0, nombre: "" },
    };
  }

  get() {
    const id = this.route.snapshot.paramMap.get("id");
    if (id === "new") {
      this.producto = <Producto>{
        nombre: "",
        tareas: <Tarea[]>[],
      };
    } else {
      this.productoService.get(+id!).subscribe((pkg) => {
        this.producto = pkg.data as Producto;
        if (!this.producto.tareas) {
          this.producto.tareas = [];
        }
      });
    }
  }
  goBack() {
    this.location.back();
  }
  save() {
    this.productoService.save(this.producto).subscribe((dataPackage) => {
      this.producto = <Producto>dataPackage.data;
      window.location.reload();
    });
  }
  saveTarea() {
    this.producto.tareas.forEach((t, idx) => {
      // clonamos para no mutar el original
      const payload: any = { ...t };
      if (!t.id || t.id === 0) {
        delete payload.id;
      }

      this.tareasService.save(payload).subscribe(
        (pkg) => {
          this.producto.tareas[idx] = pkg.data as Tarea;
        },
        (err) => console.error("Error guardando tarea", err)
      );
    });
  }

  searchTipoEquipo = (text$: Observable<string>): Observable<any[]> =>
    text$.pipe(
      debounceTime(300),
      distinctUntilChanged(),
      tap(() => (this.searching = true)),
      switchMap((term) =>
        this.tipoEquipoService
          .search(term)
          .pipe(
            map((response) => {
              let tareas = <Tarea[]>response.data;
              return tareas;
            })
          )
          .pipe(
            tap(() => (this.searchFailed = false)),
            catchError(() => {
              this.searchFailed = true;
              return of([]);
            })
          )
      ),
      tap(() => (this.searching = false))
    );
  resultFormat(value: any) {
    return value.nombre;
  }

  inputFormat(value: any) {
    return value ? value.nombre : null;
  }
  addTarea() {
    // Clonamos la plantilla y borramos id
    const nueva = { ...this.tarea };
    delete (nueva as any).id;
    this.producto.tareas.push(nueva);
  }

  removeTarea(tarea: Tarea) {
    this.modalService
      .confirm(
        "Eliminar tarea",
        "¿Esta seguro de borrar este tarea?",
        "El cambio no se confirmara hasta que no guarde el producto."
      )
      .then(() => {
        let tareas = this.producto.tareas;
        tareas.splice(tareas.indexOf(tarea), 1);
      });
  }
}
