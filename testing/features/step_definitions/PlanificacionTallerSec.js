// features/step_definitions/PlanificacionProducto.js
const assert = require("assert");
const { Given, When, Then } = require("cucumber");
const request = require("sync-request");

function realizarPeticion(method, url, body = null) {
  try {
    const opts = method === "POST" || method === "PUT" ? { json: body } : {};
    const res = request(method, url, opts);
    return {
      status: res.statusCode,
      ...JSON.parse(res.getBody("utf8")),
    };
  } catch (err) {
    console.error(`${method} ${url} ->`, err.message);
    throw err;
  }
}

Given("el producto {string}", function (productoNombre) {
  // obtenemos ID de producto
  const res = realizarPeticion(
    "GET",
    `http://mrpbackend:8080/productos/nombre/${encodeURIComponent(
      productoNombre.trim()
    )}`
  );
  assert.strictEqual(res.status, 200, `Producto "${productoNombre}" no existe`);
  this.productoId = res.data.id;
});

Given("el taller {string}", function (tallerCodigo) {
  // obtenemos ID de taller
  const res = realizarPeticion(
    "GET",
    `http://mrpbackend:8080/talleres/codigo/${encodeURIComponent(
      tallerCodigo.trim()
    )}`
  );
  assert.strictEqual(res.status, 200, `Taller "${tallerCodigo}" no existe`);
  this.tallerId = res.data.id;
});

Given(
  "tomando como base de planificación la fecha {string}",
  function (fechaBase) {
    // guardamos la fecha en formato dd/MM/yyyy
    this.fechaBase = fechaBase;
  }
);

When("se solicita planificar con esquema de pronta entregar", function () {
  const url =
    `http://mrpbackend:8080/planificacion/` +
    `producto/${this.productoId}/` +
    `taller/${this.tallerId}` +
    `?fechaBase=${encodeURIComponent(this.fechaBase)}`;
  this.response = realizarPeticion("POST", url);
});

Then(
  "se obtiene la {int} con {int} y {string}",
  function (planificacionEsperada, statusCode, mensajeEsperado) {
    assert.strictEqual(this.response.status, statusCode);
    assert.strictEqual(
      this.response.message,
      mensajeEsperado,
      `Esperaba message "${mensajeEsperado}" pero recibí "${this.response.message}"`
    );
    // Verificamos número de planificaciones generadas
    assert.ok(Array.isArray(this.response.data), "data debería ser un array");
    assert.strictEqual(
      this.response.data.length,
      planificacionEsperada,
      `Esperaba ${planificacionEsperada} planificaciones pero recibí ${this.response.data.length}`
    );
  }
);
