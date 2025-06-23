import { Component } from "@angular/core";
import { Taller } from "./talleres";
import { ActivatedRoute } from "@angular/router";
import { TalleresService } from "./talleres.service";
import { TipoEquipoService } from "./tipoEquipos/tipoEquipos.service";
import { CommonModule, Location } from "@angular/common";
import { ModalService } from "../modal/modal.service";
import { Equipo } from "./equipos";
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
import { TipoEquipo } from "./tipoEquipos/tipoEquipos";
import { FormsModule } from "@angular/forms";
import { NgbTypeaheadModule } from "@ng-bootstrap/ng-bootstrap";
import { EquiposService } from "./equipos.service";

@Component({
  selector: "app-talleres-detail",
  standalone: true,
  imports: [CommonModule, FormsModule, NgbTypeaheadModule],
  templateUrl: "talleres-detail.component.html",
  styleUrl: "talleres-detail.component.css",
})
export class TalleresDetailComponent {
  taller!: Taller;
  equipo: Equipo = {
    id: 0,
    codigo: "",
    capacidad: 0,
    tipoEquipo: { id: 0, nombre: "" },
  };
  searching: boolean = false;
  searchFailed: boolean = false;
  allEquipos: Equipo[] = []; // <— catálogo completo de equipos

  constructor(
    private route: ActivatedRoute,
    private tallerService: TalleresService,
    private tipoEquipoService: TipoEquipoService,
    private equiposService: EquiposService, // <— inyección,
    private location: Location,
    private modalService: ModalService
  ) {}
  /**
   * Refresca la lista de todos los equipos disponibles.
   */
  private loadAllEquipos() {
    this.equiposService.byPage(1, 1000).subscribe((pkg) => {
      const data = (pkg.data as any).content || pkg.data;
      this.allEquipos = data as Equipo[];
    });
  }
  ngOnInit() {
    this.loadAllEquipos();
    this.get();
    this.equipo = {
      id: 0,
      codigo: "",
      capacidad: 0,
      tipoEquipo: { id: 0, nombre: "" },
    };
  }
  get() {
    const id = this.route.snapshot.paramMap.get("id");
    if (id === "new") {
      this.taller = <Taller>{
        codigo: "",
        nombre: "",
        equipos: <Equipo[]>[],
      };
    } else {
      this.tallerService.get(parseInt(id!)).subscribe((dataPackage) => {
        this.taller = <Taller>dataPackage.data;
      });
    }
  }
  goBack() {
    this.location.back();
  }
  save() {
    this.tallerService.save(this.taller).subscribe((dataPackage) => {
      this.taller = <Taller>dataPackage.data;
      window.location.reload();
    });
  }
  saveEquipo() {
    this.taller.equipos.forEach((equipo, index) => {
      this.equiposService.save(equipo).subscribe((dataPackage) => {
        this.taller.equipos[index] = <Equipo>dataPackage.data;
      });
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
              let equipos = <Equipo[]>response.data;
              return equipos;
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

  addEquipo() {
    this.taller.equipos.push(<Equipo>{
      codigo: "",
      tipoEquipo: <TipoEquipo>{},
    });
  }
  removeEquipo(equipo: Equipo) {
    this.modalService
      .confirm(
        "Eliminar equipo",
        "¿Esta seguro de borrar este equipo?",
        "El cambio no se confirmara hasta que no guarde el taller."
      )
      .then(() => {
        let equipos = this.taller.equipos;
        equipos.splice(equipos.indexOf(equipo), 1);
      });
  }
}
