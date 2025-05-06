import { Routes } from "@angular/router";
import { ClienteComponent } from "./clientes/cliente.component";
import { ClientesDetailComponent } from "./clientes/clientes-detail.component";

export const routes: Routes = [
  // { path: "", component: HomeComponent, title: `${pageTitle} Home` },
  { path: "cliente", component: ClienteComponent },
  { path: "cliente/:id", component: ClientesDetailComponent },
];
