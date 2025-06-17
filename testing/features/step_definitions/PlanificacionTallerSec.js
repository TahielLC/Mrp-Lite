// features/step_definitions/PlanificacionProducto.js
const assert = require("assert");
const { Given, When, Then } = require("cucumber");
const request = require("sync-request");

function realizarPeticion(method, url, body = null) {
  console.log(
    `Petición ${method} ${url}`,
    body ? `\n   Body: ${JSON.stringify(body)}` : ""
  );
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
  //console.log(`\n=== Given producto="${productoNombre}" ===`);
  const res = realizarPeticion(
    "GET",
    `http://mrpbackend:8080/productos/nombre/${encodeURIComponent(
      productoNombre.trim()
    )}`
  );
  assert.strictEqual(res.status, 200, `Producto "${productoNombre}" no existe`);
  //console.log(`Producto ID obtenido: ${res.data.id}`);
  this.productoId = res.data.id;
});

Given("el taller {string}", function (tallerCodigo) {
  // obtenemos ID de taller
  //console.log(`\n=== Given taller="${tallerCodigo}" ===`);
  const res = realizarPeticion(
    "GET",
    `http://mrpbackend:8080/talleres/codigo/${encodeURIComponent(
      tallerCodigo.trim()
    )}`
  );
  assert.strictEqual(res.status, 200, `Taller "${tallerCodigo}" no existe`);
  //console.log(`Taller ID obtenido: ${res.data.id}`);
  this.tallerId = res.data.id;
});

Given("el producto {string} EDF", function (productoNombre) {
  // obtenemos ID de producto
  //console.log(`\n=== Given producto="${productoNombre}" ===`);
  const res = realizarPeticion(
    "GET",
    `http://mrpbackend:8080/productos/nombre/${encodeURIComponent(
      productoNombre.trim()
    )}`
  );
  assert.strictEqual(res.status, 200, `Producto "${productoNombre}" no existe`);
  //console.log(`Producto ID obtenido: ${res.data.id}`);
  this.productoId = res.data.id;
});

Given("el taller {string} EDF", function (tallerCodigo) {
  // obtenemos ID de taller
  //console.log(`\n=== Given taller="${tallerCodigo}" ===`);
  const res = realizarPeticion(
    "GET",
    `http://mrpbackend:8080/talleres/codigo/${encodeURIComponent(
      tallerCodigo.trim()
    )}`
  );
  assert.strictEqual(res.status, 200, `Taller "${tallerCodigo}" no existe`);
  //console.log(`Taller ID obtenido: ${res.data.id}`);
  this.tallerId = res.data.id;
});

Given(
  "tomando como base de planificación la fecha {string}",
  function (fechaBase) {
    //console.log(`\n=== Given fechaBase="${fechaBase}" ===`);
    // guardamos la fecha en formato dd/MM/yyyy
    this.fechaBase = fechaBase;
  }
);

Given(
  "tomando como base de planificación la fecha de entrega {string}",
  function (fechaBase) {
    //console.log(`\n=== Given fechaBase="${fechaBase}" ===`);
    // guardamos la fecha en formato dd/MM/yyyy
    this.fechaBase = fechaBase;
  }
);

When("se solicita planificar con esquema de pronta entregar", function () {
  //console.log(
  //  `\n=== When planificar producto=${this.productoId} taller=${this.tallerId} base=${this.fechaBase} ===`
  // );
  const url =
    `http://mrpbackend:8080/planificacion/` +
    `producto/${this.productoId}/` +
    `taller/${this.tallerId}` +
    `?fechaBase=${encodeURIComponent(this.fechaBase)}`;
  this.response = realizarPeticion("POST", url);
  //console.log(`Este es url De PE` + url);
  //console.log(`Se guardó respuesta en this.response`);
});

When("se solicita planificar con entrega tardía edf", function () {
  //console.log(
  //   `\n=== When planificar producto=${this.productoId} taller=${this.tallerId} base=${this.fechaBase} ===`
  // );
  const url =
    `http://mrpbackend:8080/planificacion/` +
    `producto/${this.productoId}/` +
    `taller/${this.tallerId}` +
    `/EDF/` +
    `?fechaBase=${encodeURIComponent(this.fechaBase)}`;
  this.response = realizarPeticion("POST", url);
  //console.log(`Se guardó respuesta en this.response`);
});

Then(
  "se obtiene la {int} con {int} y {string}",
  function (planificacionEsperada, statusCode, mensajeEsperado) {
    //console.log(
    //   `\n=== Then planificacionEsperada=${planificacionEsperada}, statusCode=${statusCode}, mensaje="${mensajeEsperado}" ===`
    // );
    assert.strictEqual(this.response.status, statusCode);
    assert.strictEqual(
      this.response.message,
      mensajeEsperado,
      `Esperaba message "${mensajeEsperado}" pero recibí "${this.response.message}"`
    );

    //console.log("\n⏱️ Tiempos de inicio y fin de cada planificación:");
    this.response.data.forEach((p, idx) => {
      console.log(
        `  [${idx + 1}] Tarea="${p.tarea.nombre}" – Inicio=${p.inicio}, Fin=${
          p.fin
        }`
      );
    });
  }
);
