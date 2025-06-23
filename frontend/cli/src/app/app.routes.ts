import { Routes } from "@angular/router";
import { ClienteComponent } from "./clientes/cliente.component";
import { ClientesDetailComponent } from "./clientes/clientes-detail.component";
import { HomeComponent } from "./home/home.component";
import { TipoEquiposComponent } from "./talleres/tipoEquipos/tipoEquipos.component";
import { TipoEquiposDetailComponent } from "./talleres/tipoEquipos/tipoEquipos-detail.component";
import { TalleresComponent } from "./talleres/talleres.component";
import { TalleresDetailComponent } from "./talleres/talleres-detail.component";
import { ProductosComponent } from "./productos/productos.component";
import { ProductosDetailComponent } from "./productos/productos-detail.component";
import { PedidosComponent } from "./pedidos/pedidos.component";
import { PedidosDetailComponent } from "./pedidos/pedidos-detail.component";
import { ReplanificacionComponent } from "./rePlanificacion/replanificacion.component";
import { PlanificacionGanttComponent } from "./visualizar/planificacionGant.component";

let pageTitle: string = "MRP Lite -";

export const routes: Routes = [
  { path: "", component: HomeComponent, title: `${pageTitle} Home` },
  { path: "cliente", component: ClienteComponent },
  { path: "cliente/:id", component: ClientesDetailComponent },
  {
    path: "talleres/equipos/tipos",
    component: TipoEquiposComponent,
    title: `${pageTitle} Tipo de Equipos`,
  },
  {
    path: "talleres/equipos/tipos/:id",
    component: TipoEquiposDetailComponent,
  },
  {
    path: "talleres",
    component: TalleresComponent,
    title: `${pageTitle} Talleres`,
  },
  { path: "talleres/:id", component: TalleresDetailComponent },

  {
    path: "productos",
    component: ProductosComponent,
    title: `${pageTitle} Productos`,
  },
  { path: "productos/:id", component: ProductosDetailComponent },
  // pedidos
  {
    path: "pedidos",
    component: PedidosComponent,
    title: `${pageTitle} Pedidos`,
  },
  {
    path: "pedidos/:id",
    component: PedidosDetailComponent,
    title: `${pageTitle} Pedido`,
  },
  //visualizar
  // {
  //   path: "planificacion",
  //   component: VisualizarPlanificacionComponent,
  //   title: "MRP Lite - Planificación Gantt",
  // },
  // {
  //   path: "visualizar",
  //   component: VisualizarPlanificacionComponent,
  //   title: "MRP Lite – Visualizar Gantt",
  // },
  {
    path: "gantt",
    component: PlanificacionGanttComponent,
    title: "MRP Lite – Gantt Planificaciones",
  },
];
