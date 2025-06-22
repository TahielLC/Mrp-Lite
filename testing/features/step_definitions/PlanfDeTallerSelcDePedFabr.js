// features/step_definitions/PlanificacionPedido.js

const assert = require("assert");
const { Given, When, Then } = require("cucumber");
const request = require("sync-request");

/**
 * Realiza una petición síncrona y parsea JSON.
 */
function realizarPeticion(method, url, body = null) {
  const opts = ["POST", "PUT"].includes(method) ? { json: body } : {};
  const res = request(method, url, opts);
  const parsed = JSON.parse(res.getBody("utf8"));

  return { status: res.statusCode, ...parsed };
}

Given(
  "el pedido con {int} {string} {string} {string} {int}",
  function (cuit, fechaPedido, fechaEntrega, productoNombre, cantidad) {
    // 1) Obtener cliente
    const cliRes = realizarPeticion(
      "GET",
      `http://mrpbackend:8080/cliente/cuit/${cuit}`
    );
    assert.strictEqual(cliRes.status, 200, `Cliente CUIT=${cuit} no existe`);
    const clienteId = cliRes.data.id;

    // 2) Obtener producto
    const prodRes = realizarPeticion(
      "GET",
      `http://mrpbackend:8080/productos/nombre/${encodeURIComponent(
        productoNombre
      )}`
    );
    assert.strictEqual(
      prodRes.status,
      200,
      `Producto "${productoNombre}" no existe`
    );
    const productoId = prodRes.data.id;

    // 3) Crear PedidoFabricacion
    const pedidoBody = {
      fecha_pedido: fechaPedido.replace(/"/g, ""),
      fecha_entrega: fechaEntrega.replace(/"/g, ""),
      cantidad: cantidad,
      clientes: { id: clienteId },
      productos: { id: productoId },
    };
    const createRes = realizarPeticion(
      "POST",
      "http://mrpbackend:8080/pedidos",
      pedidoBody
    );
    // Asumo que tu endpoint de POST /pedidos devuelve el objeto creado en data
    assert.strictEqual(createRes.status, 200, "No se pudo crear el pedido");
    console.log(`Pedido creado con ID=${createRes.data.id}`);
    this.pedidoId = createRes.data.id;
  }
);

// El resto de los steps quedan igual:
Given("el {string} nombre", function (tallerCodigo) {
  console.log(`\n=== Given taller="${tallerCodigo}" ===`);
  const res = realizarPeticion(
    "GET",
    `http://mrpbackend:8080/talleres/codigo/${encodeURIComponent(tallerCodigo)}`
  );
  assert.strictEqual(res.status, 200, `Taller "${tallerCodigo}" no existe`);
  this.tallerId = res.data.id;
});

Given(
  "tomando como base de planificación la fecha {string} del pedido",
  function (fechaBase) {
    console.log(`\n=== Given fechaBase="${fechaBase}" ===`);
    const iso = fechaBase.replace(/"/g, ""); // "2023-05-29"
    const [year, month, day] = iso.split("-"); // ["2023","05","29"]
    this.fechaBase = `${day}/${month}/${year}`; // "29/05/2023"
    console.log(`    Reformateada a dd/MM/yyyy: ${this.fechaBase}`);
  }
);
// El resto de los steps quedan igual:
Given("el {string} nombre EDF", function (tallerCodigo) {
  console.log(`\n=== Given taller="${tallerCodigo}" ===`);
  const res = realizarPeticion(
    "GET",
    `http://mrpbackend:8080/talleres/codigo/${encodeURIComponent(tallerCodigo)}`
  );
  assert.strictEqual(res.status, 200, `Taller "${tallerCodigo}" no existe`);
  this.tallerId = res.data.id;
});

Given(
  "tomando como base de planificación la fecha {string} del pedido EDF",
  function (fechaBase) {
    console.log(`\n=== Given fechaBase="${fechaBase}" ===`);
    const iso = fechaBase.replace(/"/g, ""); // "2023-05-29"
    const [year, month, day] = iso.split("-"); // ["2023","05","29"]
    this.fechaBase = `${day}/${month}/${year}`; // "29/05/2023"
    console.log(`    Reformateada a dd/MM/yyyy: ${this.fechaBase}`);
  }
);
//// When para pronta entrega
When(
  "se solicita planificar con esquema de pronta entrega mejorado",
  function () {
    console.log(
      `\n=== When planificar pedido=${this.pedidoId} taller=${this.tallerId} base=${this.fechaBase} ===`
    );
    const url =
      `http://mrpbackend:8080/planificacion/` +
      `pedido/${this.pedidoId}/` +
      `taller/${this.tallerId}` +
      `?fechaBase=${encodeURIComponent(this.fechaBase)}`;
    this.response = realizarPeticion("POST", url);
  }
);

// ** NUEVO ** When para entrega tardía (EDF)
When("se solicita planificar con entrega tardía EDF", function () {
  console.log(
    `\n=== When entrega tardía EDF pedido=${this.pedidoId} taller=${this.tallerId} fechaEntrega=${this.fechaBase} ===`
  );
  const url =
    `http://mrpbackend:8080/planificacion/` +
    `pedido/${this.pedidoId}/` +
    `taller/${this.tallerId}/late` +
    `?fechaEntrega=${encodeURIComponent(this.fechaBase)}`;
  this.response = realizarPeticion("POST", url);
});

// Then compartido (puede validar ambos casos)
Then(
  "se obtiene la {string} con {int} y {string}",
  function (planificacionEsperada, statusCode, mensajeEsperado) {
    assert.strictEqual(this.response.status, statusCode);
    assert.strictEqual(this.response.message, mensajeEsperado);

    assert.ok(Array.isArray(this.response.data), "data debería ser un array");
    if (planificacionEsperada !== "agregar") {
      const esperado = parseInt(planificacionEsperada, 10);
      assert.strictEqual(
        this.response.data.length,
        esperado,
        `Esperaba ${esperado} planificaciones, recibí ${this.response.data.length}`
      );
    }

    console.log("\n🔍 Planificaciones generadas:");

    // console.log(JSON.stringify(this.response.data, null, 2));
  }
);
